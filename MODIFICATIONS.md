# Dated modification notices / إشعار التعديلات المؤرّخ

**2026-12-01 — SaeedAB22.** Independent modifications to QuickLaunch by AhmedTheGeek and contributors, based on upstream `250ec62b801245273120ead3e4753856327bb82d`.

Added Smart Calculator, Arabic/English currency parsing and target picker, remembered selections, HTTPS rate caching and background refresh. Removed the global keyboard/Accessibility shortcut and disclosure. Changed the release package to `com.saeed.quicklaunch`, version 1.0.2 (10); added Arabic resources/tests and version-scoped theme fixes.

Publication retains the existing signed APK and all runtime/build inputs unchanged. It adds bilingual documentation, GPL/third-party notices, source manifests, and verification/publishing tools. Public HEAD excludes internal development records, obsolete store marketing, and a private-history-dependent emulator comparison script; the unchanged instrumentation tests remain available. Original public upstream history is retained.

بتاريخ 1 ديسمبر 2026 أضاف SaeedAB22 الحساب وتحويل العملات والاختيار والحفظ والتحديث، وأزال خدمة الاختصار العام وتسهيلات الاستخدام، مع حزمة مستقلة وتعريب واختبارات. النشر العام يبقي APK ومدخلات التطبيق كما هي، ويضيف الوثائق وأدوات التحقق دون أسرار أو تاريخ تطوير خاص.

## Modified or added application files

- `app/build.gradle.kts`
- `app/src/androidTest/java/com/ahmedgeek/quicklaunch/smart/SmartSearchIntegrationTest.kt`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/ahmedgeek/quicklaunch/QuickLaunchApp.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/overlay/OverlayRootView.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/smart/Calculator.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/smart/CurrencyPicker.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/smart/CurrencyQueries.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/smart/RateBook.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/smart/RateRefreshJob.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/smart/RateStore.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/smart/SmartResult.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/ui/LauncherPanel.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/ui/ResultRow.kt`
- `app/src/main/java/com/ahmedgeek/quicklaunch/ui/ResultsView.kt`
- `app/src/main/res/drawable/ic_smart_calculator.xml`
- `app/src/main/res/drawable/ic_smart_currency.xml`
- `app/src/main/res/layout/activity_launch.xml`
- `app/src/main/res/layout/row_result.xml`
- `app/src/main/res/values-ar/smart_search.xml`
- `app/src/main/res/values-ar/strings.xml`
- `app/src/main/res/values-v27/themes.xml`
- `app/src/main/res/values-v28/themes.xml`
- `app/src/main/res/values-v31/themes.xml`
- `app/src/main/res/values/picker_ids.xml`
- `app/src/main/res/values/smart_search.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/themes.xml`
- `app/src/test/java/com/ahmedgeek/quicklaunch/smart/CalculatorTest.kt`
- `app/src/test/java/com/ahmedgeek/quicklaunch/smart/CurrencyQueriesTest.kt`
- `app/src/test/java/com/ahmedgeek/quicklaunch/smart/RateBookTest.kt`

## 2026-12-01 — QuickLaunch 1.1.0

Added offline unit conversions, a bilingual target picker, elapsed-time and duration calculations, and Gregorian calendar queries. The permission set and permanent signing certificate are unchanged.


## 2026-12-02 — QuickLaunch 1.2.0

SaeedAB22 added an input-only empty launcher, improved picker contrast, and added English command keywords for Quick Actions with localized results. Short commands require explicit confirmation. App ranking, offline utilities and Arabic content remain available. The release promotes the accepted APK with its existing signature. Upstream credit and GPL-3.0 terms remain with the source.
