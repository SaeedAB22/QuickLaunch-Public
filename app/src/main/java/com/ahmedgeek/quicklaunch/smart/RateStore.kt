package com.ahmedgeek.quicklaunch.smart

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.AtomicFile
import com.ahmedgeek.quicklaunch.Bg
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URL
import java.util.concurrent.Executors
import javax.net.ssl.HttpsURLConnection

internal class RateStore(private val context: Context) {
    private val prefs by lazy { context.getSharedPreferences("smart_search", Context.MODE_PRIVATE) }
    private val cache by lazy { AtomicFile(File(context.filesDir, "exchange-rates.json")) }
    private val scheduler by lazy { context.getSystemService(JobScheduler::class.java) }
    private val worker = Executors.newSingleThreadExecutor { Thread(it, "ql-rates") }
    private val listeners = mutableSetOf<() -> Unit>()
    private val connectivity by lazy { context.getSystemService(ConnectivityManager::class.java) }
    private var online = false
    private val networkObserver = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            Bg.main.post { updateConnection() }
        }
        override fun onLost(network: Network) {
            Bg.main.post { updateConnection() }
        }
    }
    private var requested = false
    @Volatile private var loaded = false

    @Volatile var book: RateBook? = null
        private set
    var status = Status.IDLE
        private set
    enum class Status { IDLE, QUEUED, UPDATING, FAILED }

    val defaultCurrency: String
        get() = prefs.getString("target", "SAR")?.takeIf { it in codes } ?: "SAR"

    val recentCurrencies: List<String>
        get() = prefs.getString("recent_targets", "").orEmpty().split(',')
            .filter { it in codes }.distinct()

    fun selectCurrency(code: String) {
        require(code in codes)
        val recent = (listOf(code) + recentCurrencies).distinct().take(8)
        prefs.edit().putString("target", code).putString("recent_targets", recent.joinToString(",")).apply()
    }

    val codes: Set<String> get() = book?.rates?.keys ?: CurrencyQueries.initialCodes

    fun listen(listener: () -> Unit) {
        if (listeners.isEmpty()) {
            online = hasValidatedNetwork()
            connectivity.registerDefaultNetworkCallback(networkObserver)
        }
        listeners.add(listener)
    }

    fun unlisten(listener: () -> Unit) {
        if (listeners.remove(listener) && listeners.isEmpty()) {
            connectivity.unregisterNetworkCallback(networkObserver)
        }
    }

    private fun notifyChanged() { listeners.toList().forEach { it() } }

    private fun hasValidatedNetwork(): Boolean = connectivity.getNetworkCapabilities(connectivity.activeNetwork)
        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true

    private fun updateConnection() {
        if (listeners.isEmpty()) return
        val connected = hasValidatedNetwork()
        if (connected == online) return
        online = connected
        notifyChanged()
    }

    fun isOnline(): Boolean = online

    fun opened() {
        if (scheduler.getPendingJob(PERIODIC) == null) {
            scheduler.schedule(job(PERIODIC).setPeriodic(DAY_MS, 2 * 3_600_000L).build())
        }
        if (!loaded) {
            if (requested) return
            requested = true
            worker.execute {
                load()
                Bg.main.post {
                    requested = false
                    notifyChanged()
                    scheduleIfStale()
                }
            }
        } else scheduleIfStale()
    }

    private fun scheduleIfStale() {
        if (book?.needsRefresh(System.currentTimeMillis()) != false) queue()
    }


    private fun queue() {
        if (status == Status.UPDATING) return
        if (scheduler.getPendingJob(ON_DEMAND) != null) return
        val result = scheduler.schedule(job(ON_DEMAND)
            .setBackoffCriteria(30 * 60_000L, JobInfo.BACKOFF_POLICY_EXPONENTIAL).build())
        status = if (result == JobScheduler.RESULT_SUCCESS) Status.QUEUED else Status.FAILED
        notifyChanged()
    }

    private fun job(id: Int): JobInfo.Builder =
        JobInfo.Builder(id, ComponentName(context, RateRefreshJob::class.java))
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setPersisted(true)

    fun runJob(manualRequestedAt: Long, cancelled: () -> Boolean, finished: (Boolean) -> Unit) {
        status = Status.UPDATING
        notifyChanged()
        worker.execute {
            load()
            val outcome = if (cancelled()) true else
                runCatching {
                    val now = System.currentTimeMillis()
                    val lastFetch = book?.fetchedAt ?: 0L
                    if (manualRequestedAt > lastFetch || book?.needsRefresh(now) != false) {
                        val raw = download()
                        val fetched = System.currentTimeMillis()
                        val candidate = RateBook.decode(raw, fetched, fetched)
                        require(candidate.updatedAt >= (book?.updatedAt ?: 0L))
                        if (!cancelled()) {
                            persist(candidate.encodeCache(raw))
                            book = candidate
                        }
                    }
                }.isSuccess
            Bg.main.post {
                if (status == Status.UPDATING) status = if (outcome) Status.IDLE else Status.FAILED
                notifyChanged()
                finished(!outcome)
            }
        }
    }

    private fun load() {
        if (loaded) return
        book = runCatching {
            val raw = cache.openRead().use { it.readBounded(RateBook.MAX_BYTES * 2) }
            RateBook.decodeCache(raw, System.currentTimeMillis())
        }.getOrNull()
        loaded = true
    }

    private fun persist(serialized: String) {
        val stream = cache.startWrite()
        try {
            stream.write(serialized.toByteArray(Charsets.UTF_8))
            cache.finishWrite(stream)
        } catch (e: Exception) {
            cache.failWrite(stream)
            throw e
        }
    }

    private fun download(): String {
        val connection = URL(RateBook.ENDPOINT).openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "QuickLaunch/reference-rates")
            check(connection.responseCode == 200)
            return connection.inputStream.use { it.readBounded(RateBook.MAX_BYTES) }
        } finally {
            connection.disconnect()
        }
    }

    private fun java.io.InputStream.readBounded(limit: Int): String {
        val buffer = ByteArray(4096)
        val output = ByteArrayOutputStream()
        val deadline = android.os.SystemClock.elapsedRealtime() + 16_000
        while (true) {
            val count = read(buffer)
            if (count == -1) break
            require(output.size() + count <= limit && android.os.SystemClock.elapsedRealtime() <= deadline)
            output.write(buffer, 0, count)
        }
        return output.toString(Charsets.UTF_8.name())
    }

    private companion object {
        const val ON_DEMAND = 4921
        const val PERIODIC = 4922
    }
}
