# Privacy policy / سياسة الخصوصية

Effective **2026-12-02** — QuickLaunch SaeedAB22 Community Edition 1.2.0.

## English

**Local data:** installed launcher-app indexes, pins, launch-ranking data, currency preferences, and cached reference rates stay in app-private storage. Optional Usage access supports ranking typed search results. Android backup is disabled in the manifest. Clearing app data or uninstalling removes saved files.

**Clipboard:** Use Android’s paste action to enter a URL. QuickLaunch does not read the clipboard on opening. Tapping a calculation/conversion result copies it to the system clipboard, governed by Android and other authorized apps.

**Networking:** the app fetches general USD-relative rates from `https://open.er-api.com/v6/latest/USD`, operated by [ExchangeRate-API](https://www.exchangerate-api.com). Refresh is approximately daily when connected; Android controls timing and retries. Requests do not include entered search text, conversion amounts, installed-app lists, pins, or usage history. The provider and network infrastructure can observe normal connection data, including IP address, request time, and the generic `QuickLaunch/reference-rates` user agent. The provider's [privacy policy](https://www.exchangerate-api.com/privacy) governs its service. Cached rates remain usable after refresh failures.

**External actions:** Confirming a Quick Action, opening a link or launching an app hands the action to Android and the selected destination. Search terms, a phone number or an email recipient are shared with that destination only upon confirmation. GitHub downloads/issues and visits to provider attribution links follow those services' policies. There is no app account system, analytics SDK, advertising, or developer-operated collection endpoint. Android diagnostic logs may contain app identifiers on launch failures or when debug logging is enabled; the app has no log uploader.

**Permissions:** overlay access displays the panel; usage access supports typed app ranking; Internet/network-state permissions support rates and connectivity; boot completion supports persisted rate jobs. The normal `SET_ALARM` permission lets QuickLaunch delegate confirmed timers and alarms to the system Clock app. AndroidX adds a signature-protected receiver permission and a platform-protected profile receiver. No Accessibility service or contact, location, microphone, camera, or storage permission is requested.

**Control/contact:** revoke overlay/usage access in Android Settings, restrict networking through available OS controls, or clear app storage. Use [repository issues](https://github.com/SaeedAB22/QuickLaunch-Public/issues) for questions; issues are public, so do not post private information. Future policy changes will be dated here.

## العربية

**البيانات المحلية:** فهرس التطبيقات والمفضلة وترتيب الفتح وتفضيلات العملات والأسعار المحفوظة تبقى في مساحة التطبيق الخاصة. الوصول إلى الاستخدام اختياري لترتيب نتائج البحث. النسخ الاحتياطي معطّل في Manifest؛ مسح بيانات التطبيق أو حذفه يزيل ملفاته.

**الحافظة:** يمكن لصق رابط عبر Android. التطبيق لا يقرأ الحافظة عند فتح اللوحة. لمس نتيجة حساب أو تحويل ينسخها إلى حافظة النظام الخاضعة لقواعد Android والتطبيقات المصرّح لها.

**الشبكة:** يحمّل التطبيق أسعارًا عامة نسبةً للدولار من `https://open.er-api.com/v6/latest/USD` التابع لـ[ExchangeRate-API](https://www.exchangerate-api.com)، يوميًا تقريبًا عند الاتصال، ويتحكم Android في التوقيت وإعادة المحاولة. لا يتضمن الطلب نص البحث أو المبلغ أو قائمة التطبيقات أو المفضلة أو سجل الاستخدام. قد يرى المزوّد والبنية الشبكية عنوان IP ووقت الطلب واسم العميل العام `QuickLaunch/reference-rates`. تنطبق [سياسة المزوّد](https://www.exchangerate-api.com/privacy) على خدمته. تبقى الأسعار المحفوظة متاحة عند فشل التحديث.

**الإجراءات الخارجية:** عند تأكيد إجراء سريع أو فتح رابط أو تطبيق تُرسل البيانات اللازمة إلى Android والوجهة المختارة. استخدام GitHub أو روابط مزوّد الأسعار يخضع لسياساتهما. لا توجد حسابات أو إعلانات أو SDK تحليلات أو خادم جمع بيانات تابع للموزّع. قد تتضمن سجلات Android معرّفات تطبيقات عند فشل فتحها أو تفعيل سجل التصحيح؛ لا توجد أداة لرفع السجلات من التطبيق.

**الصلاحيات:** الظهور للوحة، والاستخدام لترتيب نتائج البحث، والإنترنت وحالة الشبكة للأسعار، والإقلاع للمهام المستمرة. تتيح صلاحية `SET_ALARM` العادية إحالة المؤقتات والمنبهات المؤكدة إلى تطبيق الساعة. تضيف AndroidX صلاحية استقبال محمية بالتوقيع ومستقبلًا محميًا بصلاحية النظام. لا توجد خدمة تسهيلات استخدام أو صلاحيات جهات اتصال أو موقع أو ميكروفون أو كاميرا أو تخزين.

**التحكم والتواصل:** اسحب صلاحيات الظهور والاستخدام من إعدادات Android، أو قيّد الشبكة إن أتاح النظام ذلك، أو امسح بيانات التطبيق. الأسئلة عبر [Issues](https://github.com/SaeedAB22/QuickLaunch-Public/issues)، وهي عامة؛ لا تضف بيانات حساسة. تؤرّخ أي تعديلات مستقبلية لهذه السياسة.
