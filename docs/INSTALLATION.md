# Installation and compatibility / التثبيت والتوافق

## English

Download `QuickLaunch.apk` from [this distribution's releases](https://github.com/SaeedAB22/QuickLaunch-Public/releases/latest). Open it in Android's installer, permit the download source if asked, and keep Play Protect enabled. Open the app and enable overlay/usage access as needed. Invoke it from its icon or a system/external shortcut.

| Existing installation | Expected result |
| --- | --- |
| `com.saeed.quicklaunch`, same permanent certificate | Install over it and retain data; this 1.2.0 (14) APK is unchanged. |
| Same package, different certificate | Android rejects the update. Obtain the matching-signer build; do not uninstall to bypass this if you need its data. |
| `com.saeed.quicklaunch.debug` | Separate debug package; stable installs alongside it. |
| Upstream `com.ahmedgeek.quicklaunch` | Separate package; data is not migrated automatically. |
| Higher versionCode installed | Android may reject a downgrade; use a newer matching-signer build. |

Android 8.0+ required. No root, computer, store account, or Accessibility service is needed. Future updates preserve the package and permanent certificate and increase versionCode. Reinstalling this same version may appear as an update/reinstall.

You may build GPL source and sign it with your own key. Debug has a separate package. Your signature cannot update a distributor-signed package in place; no distributor key is needed to install your own build. See [BUILDING.md](BUILDING.md).

## العربية

نزّل `QuickLaunch.apk` من [إصدارات هذه النسخة](https://github.com/SaeedAB22/QuickLaunch-Public/releases/latest)، وافتحه بمثبّت Android واسمح بمصدر التنزيل عند طلب النظام مع إبقاء Play Protect مفعّلًا. افتح التطبيق وامنحه صلاحيات الظهور والاستخدام حسب حاجتك، واستدعه من الأيقونة أو اختصار خارجي/اختصار النظام.

| النسخة الموجودة | النتيجة |
| --- | --- |
| `com.saeed.quicklaunch` بالشهادة الدائمة نفسها | تثبيت فوقها مع الحفاظ على البيانات؛ APK مطابق للنسخة المختبرة. |
| الحزمة نفسها بشهادة أخرى | يرفض النظام التحديث؛ احصل على نسخة بالشهادة المطابقة، ولا تحذف التطبيق لتجاوز الفحص إذا احتجت بياناته. |
| `com.saeed.quicklaunch.debug` | حزمة منفصلة؛ تثبّت المستقرة بجانبها. |
| الأصلية `com.ahmedgeek.quicklaunch` | حزمة منفصلة دون نقل تلقائي للبيانات. |
| versionCode أعلى | قد يُرفض الرجوع لإصدار أقدم؛ استخدم إصدارًا أحدث بالشهادة نفسها. |

يحتاج Android 8.0 فأحدث دون روت أو كمبيوتر أو حساب متجر أو خدمة تسهيلات استخدام. تحافظ التحديثات المقبلة على الحزمة والشهادة وتزيد versionCode. يمكنك بناء المصدر وتوقيعه بمفتاحك دون مفتاح الموزّع؛ نسخة Debug منفصلة.
