# Secure future releases / نشر التحديثات بأمان

## English

1. Keep development and signing in the private development repository/cloud environment. Retain the existing permanent signing identity and an encrypted owner-controlled backup. Do not put keys, passwords, tokens, or recovery data in the public repository. This public workflow uses only GitHub's short-lived repository token and never signs APKs.
2. For a new update, increase versionCode above 14, keep `com.saeed.quicklaunch`, and sign with the pinned permanent certificate. Pass unit/lint/emulator checks and test the signed update on a physical device with data retained.
3. Export the reviewed corresponding source as a clean commit over this public repository. Exclude private history, notes, logs and signing files. Preserve attribution/license. Update release notes, `release/release.json` (version, code, exact APK hash/size), `release/source-files.sha256`, and dependency sources/checksums after review. Keep `release/signing-certificate.sha256` unchanged. Review changed permissions and update audit policy only for intentional changes.
4. Scan complete history and the clean source, inspect the signed APK, and check dependency advisories. Ordinary public CI builds and tests. A promotion of an accepted artifact uses its existing passing CI evidence and runs secret scanning, source input checks and signed APK verification without rebuilding. Development APKs are never uploaded as public releases.
5. Stage the already permanently signed APK as `distribution/QuickLaunch.apk` in the reviewed public source commit. It is public candidate data, so inspect it before committing. Keep bilingual release notes in CHANGELOG.md. No private keys or signing configuration accompany the APK.
6. In Actions → **Verify and publish**, select **main**, enter `v<version>` and run. The workflow requires successful checks, version/hash/size/source checks, the pinned signing certificate, expected permissions, no debuggable flag or Accessibility service, and disabled backup/cleartext. It downloads pinned library sources over HTTPS, validates checksums, and creates the complete-source archive. It then creates the matching source tag and draft (or validates an existing draft/tag), attaches the exact APK, source, notices and hashes, and publishes. It refuses replacement of an already published release. It does not re-sign the APK.
7. The job downloads the public APK with no authentication header and compares bytes. Independently verify the repository, APK, source archive, hashes and certificate anonymously. Never replace existing release assets silently; publish a new version for application changes.

If validation fails, the draft remains unpublished (unless failure occurs in the final post-publication availability check). Fix the actual mismatch; never bypass signature checks or switch keys. GitHub admin access can edit workflows and fingerprint policy, so repository owners must protect their account and review policy changes. This process does not claim hardware-enforced key protection or immutable releases.

## العربية

1. أبقِ التطوير والتوقيع في البيئة الخاصة، مع المفتاح الدائم ونسخة احتياطية مشفّرة يسيطر عليها المالك. لا تنقل الأسرار إلى المستودع العام. آلية النشر العامة لا توقّع الملفات؛ تستخدم رمز GitHub المؤقت للمستودع فقط.
2. في التحديث المقبل زد versionCode فوق 14، وحافظ على الحزمة وشهادة التوقيع. اختبر البناء والمحاكي والتحديث الفعلي مع بقاء البيانات.
3. انشر لقطة مصدر مدققة دون التاريخ والملاحظات والسجلات الخاصة. حدّث ملاحظات الإصدار وبيانات release.json وبصمات مدخلات البناء ومصادر المكتبات، وأبقِ بصمة الشهادة ثابتة. أي تغيير صلاحيات يحتاج مراجعة مقصودة.
4. شغّل فحص الأسرار والاعتماديات. يبني CI العام التطبيق ويختبره في التشغيل العادي. عند ترقية APK مقبول، تُفحص الأسرار ومدخلات المصدر والتوقيع والصلاحيات دون إعادة البناء.
5. أضف APK الموقّع مسبقًا إلى `distribution/QuickLaunch.apk` في commit المصدر العام المدقق. الملف يصبح مرشحًا عامًا؛ افحصه قبل إضافته. ضع ملاحظات الإصدار باللغتين في CHANGELOG.md دون مفاتيح أو إعدادات توقيع سرية.
6. افتح Actions ثم Verify and publish، واختر main وأدخل `v<version>`. تُفحص مطابقة المصدر والإصدار والحجم والبصمة والشهادة والصلاحيات، وتُحمّل مصادر المكتبات وتُراجع بصماتها. بعدها يُنشأ الوسم المطابق ومسودة الإصدار، وتُرفق الملفات والإشعارات ثم تُنشر. تُرفض الكتابة فوق إصدار منشور، ولا يُعاد توقيع APK.
7. تتحقق الآلية من التنزيل العام دون ترويسة مصادقة ومطابقة البايتات. تحقّق أيضًا من المصدر والشهادة. لا تستبدل ملفات إصدار قائم بصمت؛ أنشئ إصدارًا جديدًا لتعديلات التطبيق.

عند فشل الفحص تبقى المسودة غير منشورة، باستثناء فشل فحص الإتاحة الأخير بعد النشر. أصلح السبب ولا تتجاوز فحص الشهادة أو تغيّر المفتاح. يستطيع مدير المستودع تعديل سياسة النشر؛ حماية حسابه ومراجعة التغييرات تظل ضرورية.
