# Quick Launch — technical notes

How it works, why it is built the way it is, and how to build it. For the short version see the
[README](../README.md).

## What it does

- Searches installed apps (personal and work profile) as you type. Ranking: exact > prefix >
  word prefix > initials (`mbs` → Meta Business Suite, `yt` → YouTube) > substring > fuzzy,
  with a boost for apps you launch often (7-day half-life).
  A trailing space marks a complete word (`my ` finds My Tello, not MyDyson), and a query with a
  space never matches fuzzily.
- **Input-only start.** An empty or whitespace-only query shows only the search input. The divider, results, setup rows and footer use GONE visibility and consume no space. The ranker clears blank-query results without waiting for the app index. Usage and local launch history still boost matches after typing.
- **Open an explicit URL.** Type or paste an HTTP(S) URL into search. Enter opens it with ACTION_VIEW. Smart result copy is unchanged. Invocation does not read the clipboard.
- **Optional access.** Search for QuickLaunch to see the existing usage and overlay setup affordances when available. The access settings also remain available through Android.
- Enter launches the top or arrow-selected result. Up/Down (also Tab, Ctrl+N/P, Ctrl+J/K) move
  the selection. Ctrl+1..9 launch that row directly. Esc, Back, tapping outside, Home or Recents close it.
- **Pins.** The highlighted row carries a 48dp pin button at its trailing edge (outline when the
  app can be pinned, filled when it is pinned); Ctrl+D toggles the same row. On touch, type until
  the app is the top row, then tap the pin. While typing there is one ranked list and a
  pin is only a within-tier nudge (`Ranker.PIN_BOOST`), smaller than a heavily used app's frecency
  boost, so match quality still decides. The order is a list of entry keys in `pins.bin`;
  `PinStore.attach` writes each entry's position onto `AppEntry.pinOrder` after every load or
  revalidation so ranking reads a field, never a map. The button is laid out on every row and only
  its alpha and clickability change, so rows never relayout and taps on idle rows launch as usual.
  The header and hairline are plain children of the results view, re-inserted at a new child index
  only when the pinned boundary moves. The footer (physical keyboards only) shows Enter, Ctrl+D and
  Esc keycaps; the Ctrl+D hint hides itself when the row would not fit, using the widths of the laid
  out hints rather than re-measuring them.
- **Long-press a result** for a small menu with *App info* (the system screen, via
  `LauncherApps.startAppDetailsActivity`) and *Add to Home screen*. The menu is drawn inside the
  panel's own window (`RowMenu`): a PopupWindow would take window focus, and the overlay reads focus
  loss as "dismiss". A transparent catcher under the menu makes the first tap anywhere else close only
  the menu. Add to Home screen pins a shortcut published by Quick Launch whose intent is the app's own
  launcher activity (`HomeShortcuts`); only the default home app may pin another app's shortcuts. The
  icon is passed as the full 108dp adaptive layer so the home app masks it like the real one. Personal
  profile only, since the pinned shortcut runs in our user.
- **Long-press a result and drag it** to open it in split screen next to the app you came from.
  The long press opens the menu at once and keeps the row armed; move past the touch slop while still
  holding and the menu closes and the row starts a system drag instead (`ResultsView`), the way a home
  screen icon works. This uses the same system drag protocol a launcher uses, so Android shows
  its own drop zones. Personal profile apps only, Android 12+, and it needs instant mode: in the
  fallback activity the system pairs the drop with our own window, so the app simply opens full screen.
- Translucent floating card that follows the system light/dark setting, with blur behind (Android 12+). Full width on phones; on tablets, foldables
  and landscape it is a centered 560dp palette.
- Search and calculations stay on-device. Reference rates are fetched over HTTPS.

## Two ways it can appear

| Mode | How | Appearance |
|---|---|---|
| **Instant** (recommended) | Grant **Display over other apps**. Tap the hint at the bottom of the card, or Settings → Apps → Quick Launch → Display over other apps. | Drawn as a system overlay window: shows on the next frame, no animation at all. |
| Fallback | Nothing to grant. | Android forces a ~330 ms fade on activities that open in their own task, and apps cannot override it. Everything else is identical. |

Instant mode also falls back automatically over apps that hide non-system overlays (Settings,
permission dialogs, some secure screens): if the overlay is not focused within ~0.9 s of drawing,
it steps aside and the activity host opens instead.

## Triggering it on Samsung

- **Good Lock → One Hand Operation+**: pick a gesture → *Open app* → Quick Launch.
- **Side key**: Settings → Advanced features → Side button → Double press → Open app → Quick Launch.
- **Android 16 / One UI 8 keyboards**: Settings → General management → Physical keyboard →
  Keyboard shortcuts → assign Meta + a key to Quick Launch.
- Add Quick Launch to *Battery → Never sleeping apps* so One UI keeps the process warm.

## Performance (release build, API 36 emulator, instant mode)

| Metric | Result |
|---|---|
| Trigger → overlay on screen, process warm | 60–90 ms |
| Trigger → overlay on screen, process cold (AOT compiled) | 120–190 ms |
| Our own code in `Application.onCreate` | < 1 ms |
| Keystroke → list updated | < 1 ms, no frames over 16 ms |
| Enter → target activity started | ~9 ms |
| Keyboard after the card (Gboard, emulator) | 200–300 ms, does not block the card |

Why the keyboard is requested *after* the first frame: on Android 15+ an IME requested at window
creation joins the pending window transition, and WindowManager then holds the overlay until the
keyboard has drawn. Requesting it one frame later cut trigger-to-visible from ~300 ms to ~70 ms.

A baseline profile is bundled and installed on first run; Android compiles it during the next idle
background dexopt (usually overnight while charging). To get the fast cold start immediately:

```
adb shell cmd package compile -m speed-profile -f com.ahmedgeek.quicklaunch
```

## Build

```
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :app:assembleRelease :app:testDebugUnitTest
adb install -r app/build/outputs/apk/release/app-release.apk
```

Release builds are signed with the key in `keystore.properties` when present, otherwise debug-signed
so the project builds on any machine. minSdk 26, targetSdk 35, Kotlin, Android Views only (no Compose, AppCompat,
Material or RecyclerView: fewer classes to load on a cold start).

## Layout

```
QuickLaunchApp        Application: singletons, cache warm-up, LauncherApps callback
EntryActivity         launcher entry, never draws: shows the overlay or the fallback activity
LaunchActivity        fallback host for the panel (activity window)
overlay/              OverlayController (TYPE_APPLICATION_OVERLAY window), OverlayRootView
ui/LauncherPanel      the search UI shared by both hosts: input, ranking, keys, launch
ui/ResultsView        8 pre-inflated rows plus one link slot, no adapter, no animations
ui/IconLoader         icons rasterized off-main, memory + disk cache
index/                AppIndex (enumerate, revalidate, snapshot), IndexStore (binary cache)
search/               TextNormalizer, Ranker (tiered scorer), FrecencyStore, PinStore
clipboard/            LinkDetector (pure URL check for explicitly entered or pasted text)
launch/AppLauncher    LauncherApps.startMainActivity, handles work profiles
```

## Known limits

- Opening Quick Launch over a video app that auto-enters picture-in-picture (YouTube) sends that
  app into PiP. Any activity launched into a new task pauses the foreground app with "user leaving"
  semantics, which is the PiP trigger, and only the caller could suppress it. Deliberately left as
  is; the fix would be an assistant-role or Quick Settings tile trigger, which never start an activity.

- Background-activity-launch from an overlay relies on the "visible overlay window" exemption.
  Android logs it as allowed on API 36; if a future release removes it, the fallback activity
  mode still works.
- Gboard rebuilds its keyboard view on every show (150–500 ms on the emulator). Samsung Keyboard
  behaves differently; measure on device.

## License

GPL-3.0. See [LICENSE](../LICENSE).

## Smart Tools 1.1

All unit, duration, and calendar calculations run locally. `Units.kt` is the complete coefficient and alias table. Measurements convert through one canonical base per dimension, using decimal arithmetic with 34 significant digits internally and half-even rounding to 12 significant digits for display. Copying a measurement includes its displayed target unit. The unit picker shares the currency picker's view and keyboard behavior and stores up to eight targets per dimension in separate preference keys.

| Dimension | Canonical basis and reference |
| --- | --- |
| Length and area | Meter and square meter. Inch = 0.0254 m, international foot = 0.3048 m, mile = 1609.344 m, nautical mile = 1852 m. Square factors use the corresponding squared lengths. |
| Volume and flow | Liter and liter per minute. US liquid gallon = 3.785411784 L, Imperial gallon = 4.54609 L, oil barrel = exactly 42 US gallons. GPM means US gallons per minute and BPM means oil barrels per minute. |
| Mass and density | Kilogram and kg/m³. Avoirdupois pound = 0.45359237 kg. PPG is pound-mass per US liquid gallon. |
| Temperature | Kelvin. Celsius adds 273.15. Fahrenheit adds 459.67 and scales by 5/9. Inputs below absolute zero are rejected before calculation. |
| Speed and pressure | Meter per second and pascal. PSI uses standard pound-force and the international inch. Standard atmosphere = 101325 Pa and Torr = 1/760 atmosphere. Gauge and absolute pressure require explicit engineering context and are not mixed. |
| Energy, power, force, torque | Joule, watt, newton, and N·m as separate dimensions. Thermochemical calorie = 4.184 J. International Table BTU = 1055.05585262 J. Standard pound-force = 4.4482216152605 N. Mechanical horsepower = 550 ft·lbf/s. Torque never converts to energy. |
| Standard gas volume | Standard cubic feet. MCF = 1,000 SCF and MMSCF = 1,000,000 SCF in this oilfield convention. Scale conversions assume identical standard conditions. Actual volume conversion requires reference conditions and is outside scope. |
| Digital storage | Bytes. KB through TB use powers of 1000, while KiB through TiB use powers of 1024. Capital B denotes bytes. |
| Duration | Seconds. Day and week duration conversions mean 24 hours and seven such days. A bare clock interval is wall-clock arithmetic with a next-day interpretation when the end is earlier. A dated civil-day difference uses local calendar dates across DST without treating each day as 24 elapsed hours. |

Calendar calculations use the device time zone and the ISO Gregorian calendar. Shift and difference examples use ISO dates and localized display labels. Ambiguous numeric dates, months and years as fixed durations, and Hijri dates are outside the supported grammar. Explicit unit destinations take precedence over saved defaults. An inline pick updates the open query and stores the choice for subsequent queries.

## Quick Actions

`ActionQuery` matches whole English settings keywords and exact, case-insensitive command tokens followed by whitespace and a valid nonempty payload. A standalone token stays an ordinary query. It preserves web search text and validates structured payloads separately. `QuickActions` supplies localized row content, validates Android settings availability, encodes URIs, and dispatches only after row tap or keyboard confirmation. To add a command, add a token and its typed payload validation, map it to an allowlisted intent and localized label, and test collisions and intent data. Unrecognized or incomplete inputs continue through normal smart utilities, URL detection, and app matching. For open-text commands, the action leads. The existing ranker evaluates the full query first and fills available app slots with distinct payload matches. This second pass applies to Google, YouTube, Maps and GitHub.

- Settings aliases include Wi-Fi, Bluetooth, Battery, Display, Hotspot, VPN, Storage, Sound, Notifications, Apps, Accessibility, Location, Airplane mode, Date and time, and Language in English. Result labels remain localized. The app resolves exported system handlers only. Battery uses the power usage summary or Battery Saver settings when only the latter is available. Hotspot can open the documented Wireless settings destination. Notifications use All App Notifications on supported builds and fall back to App settings if unavailable.
- The canonical link commands are `g`, `yt`, `m`, `gh`, `wa`, `tel`, and `mail`. `maps` is a compatibility alias for `m`. The parser preserves Unicode in search text. YouTube prefers its app. Maps tries native `geo:` search before HTTPS. WhatsApp tries its standard and Business apps, then the official HTTPS handoff. Saudi local mobile numbers must have 10 digits and begin with `05`. Other WhatsApp numbers require an explicit `+` or `00` international number. Phone formatting is retained for `ACTION_DIAL`. Email accepts one validated mailbox and supplies only an encoded `mailto:` recipient.
- `t` and its alias `timer` accept hours, minutes and seconds in descending order, whole-second totals from 1 to 86,400, and Arabic dual-hour phrases including `ساعتين ونصف`. `a` and its alias `alarm` accept hours and minutes in 24-hour time or 12-hour time with an explicit period. The normal install-time permission `com.android.alarm.permission.SET_ALARM` supports Android's Clock intents. It does not request exact-alarm privileges. The Clock app may honor the direct-create request or show prefilled UI. QuickLaunch does not retry successfully dispatched Clock intents.
- Parsing and rendering stay local. Web and app queries, phone numbers and email addresses are handed to the selected destination only after confirmation. No new package-visibility declaration, account access, analytics, background service or runtime dependency is required.
- The unit and currency pickers share a local theme-aware state drawable. Checked options survive filtering, keyboard selection stays distinct from the checked target, and both normal and activated text use the active QuickLaunch palette.
