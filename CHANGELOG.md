# QuickLaunch 1.2.0 Stable

- **Minimal Search.** The launcher opens to the search field alone. Type to see results, then clear the query to return to the empty field.
- **Quick Actions.** Open Android settings from English keywords. Use `g`, `yt`, `m`, `gh`, `wa`, `tel`, `mail`, `t`, and `a` to search or hand an action to the relevant app. The English aliases `maps`, `timer`, and `alarm` still work. Actions require confirmation.
- **Arabic and offline tools.** Arabic app search, interface, payloads and utility inputs remain supported. Selected units and currencies are legible in dark mode.
- Version code 14. The owner accepted the existing signed APK after testing. It passed 72 unit tests, 14 Android emulator tests, and signed upgrades over 1.1.0 Stable and 1.2.0 RC01.

## العربية

- تبدأ الواجهة بخانة بحث فارغة وتعرض النتائج عند الكتابة.
- تدعم الإجراءات السريعة أوامر قصيرة للبحث والخرائط والاتصال والبريد والمؤقت والمنبه. يبدأ التنفيذ بعد تأكيد الاختيار.
- يبقى البحث عن التطبيقات والواجهة ومحتوى الأوامر والأرقام والأدوات بالعربية مدعومًا. أصبح الخيار المحدد في قوائم الوحدات والعملات أوضح في الوضع الداكن.
- رقم الإصدار 14. وافق المالك على ملف APK الموقّع نفسه بعد الاختبار.

[Command and compatibility guide](docs/TECHNICAL.md#quick-actions)

# QuickLaunch 1.1.0 Stable

QuickLaunch adds offline unit conversion, including engineering and oilfield units, an Arabic and English target picker, duration arithmetic, overnight clock intervals, and local Gregorian date calculations. Search, calculator, currency conversion and existing settings are preserved.

All 62 unit, five Android emulator, and 26 owner-reported physical acceptance tests passed. The release APK is the accepted RC01 file with the existing permanent signature.

## العربية

يضيف الإصدار تحويل الوحدات دون اتصال، بما فيها الوحدات الهندسية والنفطية، واختيار الوحدات بالعربية والإنجليزية، وحساب المدد والأوقات التي تمتد إلى اليوم التالي، وحساب التواريخ الميلادية. يحتفظ الإصدار ببيانات التطبيق وإعداداته عند التحديث بالتوقيع نفسه.

# Release notes / ملاحظات الإصدار

## 1.0.2 Stable — 2026-12-01

Package: `com.saeed.quicklaunch` · versionCode **10** · Android 8.0+.

### English

- First public release of the independent SaeedAB22 distribution.
- Inline calculator, copyable results, Arabic/English currency queries, searchable target picker, recent choices, and cached reference rates for offline conversions.
- Removed the global Ctrl+Space service, Accessibility service, disclosure, and setup row. Keyboard navigation remains inside the launcher.
- Optional overlay and usage access. Publication adds no permissions.
- Existing tested, permanently signed APK shipped unchanged: no rebuild, repackaging, certificate replacement, or version increment.
- Corresponding source, GPL-3.0, attribution, bilingual documentation/privacy/install instructions, checksums, and certificate-pinned publishing workflow.

### العربية

- أول نشر عام مستقل لنسخة SaeedAB22 المعدّلة.
- آلة حاسبة ونسخ النتائج وتحويل عملات بالعربية والإنجليزية، وبحث عن عملة الهدف وحفظ الخيارات الأخيرة والأسعار للاستخدام دون اتصال.
- إزالة الاختصار العام وخدمة تسهيلات الاستخدام وصفحة الإفصاح وخانة إعدادها؛ يبقى التنقل بلوحة المفاتيح داخل التطبيق.
- الظهور فوق التطبيقات والوصول إلى الاستخدام اختياريان؛ النشر لا يضيف صلاحيات.
- توزيع APK المختبر والموقّع بالمفتاح الدائم نفسه، دون إعادة بناء أو تغليف أو تغيير الشهادة أو الإصدار.
- توفير المصدر والترخيص والنسبة ووثائق الخصوصية والتثبيت باللغتين، وآلية نشر تتحقق من شهادة التوقيع.

## Earlier modified milestones

1.0.1 introduced the inline currency picker and recent targets. Earlier Smart Search work added decimal calculation, currency parsing, cache validation, and background refresh. These extend the upstream launcher, pinning, keyboard navigation, clipboard links, and tablet/foldable support. Upstream Git history is retained.
