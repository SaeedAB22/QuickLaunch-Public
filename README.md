# QuickLaunch — SaeedAB22 Community Edition

[العربية](README.ar.md) · **English**

A fast Android app launcher with an inline calculator, currency converter, and offline Smart Tools. This is an **independent modified distribution** maintained by [SaeedAB22](https://github.com/SaeedAB22), based on [QuickLaunch by AhmedTheGeek](https://github.com/AhmedTheGeek/QuickLaunch). It is not an official upstream release and is not endorsed by the upstream author.

[**Illustrative feature demonstration · MP4 download · 50 seconds**](https://raw.githubusercontent.com/SaeedAB22/QuickLaunch-Public/main/docs/media/QuickLaunch-1.2.0-demo.mp4)

[![QuickLaunch 1.2.0 illustrative feature demonstration](docs/media/QuickLaunch-1.2.0-demo-preview.png)](https://raw.githubusercontent.com/SaeedAB22/QuickLaunch-Public/main/docs/media/QuickLaunch-1.2.0-demo.mp4)

**[Download QuickLaunch.apk — 1.2.0 Stable](https://github.com/SaeedAB22/QuickLaunch-Public/releases/download/v1.2.0/QuickLaunch.apk)** · [Releases and complete source](https://github.com/SaeedAB22/QuickLaunch-Public/releases/latest)

| Detail | Value |
| --- | --- |
| Version | 1.2.0 Stable · versionCode 14 |
| Android | 8.0+ (API 26); target API 36 |
| Package | `com.saeed.quicklaunch` |
| APK size | 187,066 bytes |
| License | GPL-3.0; see [LICENSE](LICENSE) |

## Features

- Open to a focused, empty search field. Search installed apps and launch with a tap or keyboard. Pins and usage can rank typed matches.
- Use short commands for web searches, Maps, messaging and Clock actions. [Command guide](docs/TECHNICAL.md#quick-actions)
- Calculate expressions in search; tap the result to copy it.
- Convert currencies with Arabic/English queries, a searchable target picker, and remembered recent choices. Saved reference rates work offline after the first successful download.
- Convert physical and oilfield units, choose compatible targets, and calculate durations, overnight elapsed time and Gregorian dates offline.
- Phone, tablet, foldable, and DeX layouts; background blur on Android 12+.
- Optional overlay and usage access. No Accessibility service, analytics SDK, advertisements, or account requirement.

## Install and update

1. Download **QuickLaunch.apk** from this repository's release page and open it with Android's package installer. Allow installation from that source if asked; keep Play Protect enabled.
2. Open QuickLaunch. Type `QuickLaunch` to view optional setup. **Display over other apps** enables the floating panel. Optional Usage access improves typed app ranking.
3. Open from the icon, Samsung Side button, One Hand Operation+, or a system shortcut that opens the app. The former built-in global Ctrl+Space service was removed; keyboard navigation still works inside the panel.

Install over the existing permanently signed `com.saeed.quicklaunch` installation to retain data. This is the same tested APK, without repackaging or certificate changes. Debug and upstream packages have separate identities. [Compatibility details](docs/INSTALLATION.md).

## Privacy and authenticity

Search, calculations, pins, and preferences remain local. General exchange rates download over HTTPS; the provider receives ordinary connection data, including IP address, while exchange-rate requests exclude search text and amounts. Confirming a Quick Action hands its payload to the selected destination. [Bilingual privacy policy](PRIVACY.md).

[APK and certificate SHA-256, verification report, and license notices](https://github.com/SaeedAB22/QuickLaunch-Public/tree/dd8616e95c9d93f04d56a49bd0a2139e10dd527f/v1.2.0)

## Source and credits

Complete application source and build definitions are in this repository. The [complete 1.2.0 corresponding source ZIP](https://raw.githubusercontent.com/SaeedAB22/QuickLaunch-Public/dd8616e95c9d93f04d56a49bd0a2139e10dd527f/v1.2.0/QuickLaunch-1.2.0-source.zip) includes build files and pinned dependency source archives and POMs. Release notes link to each version’s source and verification records. [Build your own copy](docs/BUILDING.md) with your own signing key.

Original code and icon: AhmedTheGeek and contributors. Modifications and distribution: SaeedAB22. [Attribution and branding](NOTICE.md) · [Dated modification notices](MODIFICATIONS.md) · [Third-party notices](THIRD_PARTY_NOTICES.md). Upstream Git history is retained; private development history and notes are excluded.

[Release notes](CHANGELOG.md) · [Security audit](docs/SECURITY_AUDIT.md) · [Future releases](docs/RELEASING.md) · [Issues](https://github.com/SaeedAB22/QuickLaunch-Public/issues)

Provided without warranty under GPL-3.0. Currency rates are indicative reference data, not transaction quotes.
