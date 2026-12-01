package com.ahmedgeek.quicklaunch.smart

import android.app.job.JobParameters
import android.app.job.JobService
import com.ahmedgeek.quicklaunch.QuickLaunchApp
import java.util.concurrent.atomic.AtomicBoolean

class RateRefreshJob : JobService() {
    private val running = mutableMapOf<Int, AtomicBoolean>()

    override fun onStartJob(params: JobParameters): Boolean {
        val cancelled = AtomicBoolean()
        running[params.jobId] = cancelled
        QuickLaunchApp.get(this).rates.runJob(params.extras.getLong("manualRequestedAt"), cancelled::get) { retry ->
            if (running[params.jobId] === cancelled) {
                running.remove(params.jobId)
                jobFinished(params, retry)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        running.remove(params.jobId)?.set(true)
        return true
    }
}
