# Privacy policy / سياسة الخصوصية

Effective **2026-12-01** — QuickLaunch SaeedAB22 Community Edition 1.0.2.

## English

**Local data:** installed launcher-app indexes, pins, launch-ranking data, currency preferences, and cached reference rates stay in app-private storage. Optional Usage access supports the most-used list. Android backup is disabled in the manifest. Clearing app data or uninstalling removes saved files.

**Clipboard:** the focused panel may inspect clipboard text to offer a web link. Sensitive-flagged clips are skipped where supported by Android. Clipboard text is not sent to the rate provider. Tapping a calculation/conversion result copies it to the system clipboard, governed by Android and other authorized apps.

**Networking:** the app fetches general USD-relative rates from `https://open.er-api.com/v6/latest/USD`, operated by [ExchangeRate-API](https://www.exchangerate-api.com). Refresh is approximately daily when connected; Android controls timing and retries. Requests do not include entered search text, conversion amounts, installed-app lists, pins, or usage history. The provider and network infrastructure can observe normal connection data, including IP address, request time, and the generic `QuickLaunch/reference-rates` user agent. The provider's [privacy policy](https://www.exchangerate-api.com/privacy) governs its service. Cached rates remain usable after refresh failures.

**External actions:** opening a link or application hands the action to Android and that application. GitHub downloads/issues and visits to provider attribution links follow those services' policies. There is no app account system, analytics SDK, advertising, or developer-operated collection endpoint. Android diagnostic logs may contain app identifiers on launch failures or when debug logging is enabled; the app has no log uploader.

**Permissions:** overlay access displays the panel; usage access supports the optional most-used list; Internet/network-state permissions support rates and connectivity; boot completion supports persisted rate jobs. AndroidX adds a signature-protected receiver permission and a platform-protected profile receiver. No Accessibility service or contact, location, microphone, camera, or storage permission is requested.

**Control/contact:** revoke overlay/usage access in Android Settings, restrict networking through available OS controls, or clear app storage. Use [repository issues](https://github.com/SaeedAB22/QuickLaunch-Public/issues) for questions; issues are public, so do not post private information. Future policy changes will be dated here.

## العربية

**البيانات المحلية:** فهرس التطبيقات والمفضلة وترتيب الفتح وتفضيلات العملات والأسعار المحفوظة تبقى في مساحة التطبيق الخاصة. الوصول إلى الاستخدام اختياري لقائمة الأكثر استخدامًا. النسخ الاحتياطي معطّل في Manifest؛ مسح بيانات التطبيق أو حذفه يزيل ملفاته.

**الحافظة:** قد يقرأ التطبيق نص الحافظة عند تركيز اللوحة لاقتراح رابط ويب. يتجاهل المحتوى المصنّف حساسًا حيث يدعم Android ذلك، ولا يرسله إلى مزوّد الأسعار. لمس نتيجة حساب أو تحويل ينسخها إلى حافظة النظام الخاضعة لقواعد Android والتطبيقات المصرّح لها.

**الشبكة:** يحمّل التطبيق أسعارًا عامة نسبةً للدولار من `https://open.er-api.com/v6/latest/USD` التابع لـ[ExchangeRate-API](https://www.exchangerate-api.com)، يوميًا تقريبًا عند الاتصال، ويتحكم Android في التوقيت وإعادة المحاولة. لا يتضمن الطلب نص البحث أو المبلغ أو قائمة التطبيقات أو المفضلة أو سجل الاستخدام. قد يرى المزوّد والبنية الشبكية عنوان IP ووقت الطلب واسم العميل العام `QuickLaunch/reference-rates`. تنطبق [سياسة المزوّد](https://www.exchangerate-api.com/privacy) على خدمته. تبقى الأسعار المحفوظة متاحة عند فشل التحديث.

**الإجراءات الخارجية:** فتح رابط أو تطبيق يحيل الإجراء إلى Android والتطبيق المختار. استخدام GitHub أو روابط مزوّد الأسعار يخضع لسياساتهما. لا توجد حسابات أو إعلانات أو SDK تحليلات أو خادم جمع بيانات تابع للموزّع. قد تتضمن سجلات Android معرّفات تطبيقات عند فشل فتحها أو تفعيل سجل التصحيح؛ لا توجد أداة لرفع السجلات من التطبيق.

**الصلاحيات:** الظهور للوحة، والاستخدام لقائمة الأكثر استخدامًا، والإنترنت وحالة الشبكة للأسعار، والإقلاع للمهام المستمرة. تضيف AndroidX صلاحية استقبال محمية بالتوقيع ومستقبلًا محميًا بصلاحية النظام. لا توجد خدمة تسهيلات استخدام أو صلاحيات جهات اتصال أو موقع أو ميكروفون أو كاميرا أو تخزين.

**التحكم والتواصل:** اسحب صلاحيات الظهور والاستخدام من إعدادات Android، أو قيّد الشبكة إن أتاح النظام ذلك، أو امسح بيانات التطبيق. الأسئلة عبر [Issues](https://github.com/SaeedAB22/QuickLaunch-Public/issues)، وهي عامة؛ لا تضف بيانات حساسة. تؤرّخ أي تعديلات مستقبلية لهذه السياسة.
