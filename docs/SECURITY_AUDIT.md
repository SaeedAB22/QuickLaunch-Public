# Release security audit

## QuickLaunch 1.2.0 Stable

Publication checks the accepted APK and its permanent signer, verifies the 112 matching application/build inputs, and scans the public snapshot and reachable public history. The accepted candidate had 72 passing unit tests, 14 passing Android emulator tests, and two signed upgrades. The owner confirmed successful testing and approved promotion. The only permission added since 1.1.0 is the normal `SET_ALARM` permission for confirmed Clock actions. The APK is 187,066 bytes and version code 14. Its permission policy, digest and signing requirements are enforced by the release workflow.

## QuickLaunch 1.1.0 Stable

The accepted APK is 174,778 bytes, version code 11, and uses the existing permanent signing certificate. The release audit compared 105 build inputs with the accepted build source, verified the APK bytes and certificate, scanned public Git history and the staged source for secrets, and queried OSV for all 25 unchanged runtime coordinates. The scan and the advisory query returned no findings. The permissions are unchanged from 1.0.2. All 20 lint warnings were reviewed and classified as non-blocking.

# Release security audit / تدقيق أمان الإصدار

Date: **2026-12-01** · QuickLaunch **1.0.2 (10)** · `com.saeed.quicklaunch`.

## English

### Scope and evidence

- Reviewed the reachable private main/development branches and release tags. All 42 main-history commits were accounted for: 27 upstream commits plus 15 development/merge commits. Existing tags and the other branch point within that history. Unreachable/deleted remote objects and provider infrastructure are outside this audit.
- Gitleaks 8.30.1, downloaded from its official release and SHA-256 verified, scanned the complete 27-commit upstream history, every one of the 124 additional unique private-history file blobs, commit metadata, current source, and extracted APK files. Git object hashes of all additional history blobs were independently verified. **No credential findings.** No signing-key/container or credential-file paths were found in the reviewed history. Scanner output was redacted.
- Inspected manifest, exported components, clipboard handling, arithmetic/input bounds, app launch intents, local storage/logging, HTTPS rate transport and cache validation, build/release configuration, dependency versions/licenses, APK contents, and signing continuity.
- OSV query of 25 resolved Maven modules returned **no known advisories** for the queried versions. Coordinates and results are retained in `third_party/osv-audit.json`. This is a dated advisory lookup, not proof that vulnerabilities cannot exist.
- The existing source pipeline's unit tests, lint, debug/release builds, permission audit, Android emulator integration, and permanent-signing jobs all completed successfully. Physical installation/device acceptance is **reported by the owner**, not newly observed in this publication session. No new physical-device claims are made.
- All **99 app/build input files** in this public source match the already-signed release source by Git blob hash, with SHA-256 values in `release/source-files.sha256`. Tests and runtime resources are included. Only distribution documentation/tools and non-build marketing/internal files differ.

### APK verification

| Check | Result |
| --- | --- |
| Exact bytes retained | 158,226 bytes; no rebuild or re-signing |
| APK SHA-256 | `5454ea78b12b7939a7fa02478ea4ab41823e50258d855d844ecb03b9a717b943` |
| Signature | Android apksigner verification passed; v2 and v3; one RSA-4096 signer |
| Certificate SHA-256 | `20ae22843fa7695375b9d3018e12ece8ce2a6a0bc3babcef0856bae9f2654bf3` |
| Identity | `com.saeed.quicklaunch`, 1.0.2, versionCode 10 |
| SDK | Minimum 26, target 36 |
| Debuggable, Accessibility service | Neither present |
| Backup, cleartext traffic | Both disabled |
| Secrets in distribution | No scanner findings; no keystore/password/token files included |

Permissions are exactly Internet, network state, boot completion, optional overlay, optional usage access, and AndroidX's signature-protected local receiver permission. The entry activity is exported for launching and does not consume arbitrary intent payloads. The launch activity, rate job and initialization provider are not exported. AndroidX's exported profile-install receiver is protected by Android's `DUMP` permission.

Rates use one fixed HTTPS endpoint, default TLS validation, no redirects, bounded response size/read time, validated currency data and atomic private cache replacement. Search text and amounts are not added to requests. Calculator input/nesting/operand limits are bounded. Clipboard links require an explicit user action to open. App identifiers can appear in OS diagnostic logs on failures/debug logging; they are not uploaded by the app.

### Distribution controls and limitations

The development repository remains private. The public repository retains only the original public upstream history and reviewed release source/docs. Private planning, delivery notes, logs, credentials and development history are excluded. Public source/license/notices accompany the APK; complete dependency sources are packaged beside it. No exchange-rate dataset is redistributed.

The inherited build configuration can create a debug-signed release-shaped APK without a local upload key. This is unsuitable for distribution; the public publishing gate blocks it by pinned certificate and exact hash. All actions in the new public workflow are pinned to verified commit SHAs; source history is scanned, builds/tests must pass, and only an explicitly staged draft can be published from main. The public workflow never accesses signing credentials.

No critical/high release-blocking issue was identified in this scoped review. Automated secret scans can miss unknown patterns, advisory databases can be incomplete, and this was not an independent penetration test or formal certification. No guarantee of Play Protect reputation is made. Update compatibility is established by preserving the exact existing signed APK and package; other certificates cannot update it. [Branding findings and limits](../NOTICE.md) distinguish GPL source permission from unverified trademark rights; no endorsement or trademark clearance is claimed.

Anonymous publication/download checks are recorded in the release workflow and the final verification report. They must compare the downloaded public bytes with the reviewed APK and inspect the complete-source archive, not merely report a successful page load.

## العربية

شمل التدقيق تاريخ الفرعين والوسوم المتاحة: 42 commit، منها 27 أصلية و15 تطويرًا/دمجًا. فُحص التاريخ الأصلي و124 نسخة فريدة إضافية من ملفات تاريخ التطوير وبيانات commits والمصدر الحالي ومحتويات APK باستخدام Gitleaks 8.30.1 موثّق البصمة؛ **لم تُكتشف بيانات اعتماد**. طوبقت ملفات التاريخ مع بصمات Git. لا يشمل الفحص كائنات محذوفة غير قابلة للوصول أو بنية مزوّد الخدمة.

راجعت الصلاحيات والمكوّنات المكشوفة والحافظة والحسابات وحدود المدخلات والتخزين والسجلات وHTTPS والتحقق من الأسعار وتخزينها وبناء التطبيق وتوقيعه وترخيص اعتمادياته. لم يُرجع OSV ثغرات معروفة للإصدارات الـ25 المستعلَم عنها؛ هذه نتيجة مؤرخة وليست ضمانًا بعدم وجود ثغرات.

نجحت وظائف الاختبارات وLint والبناء والمحاكي وفحص الصلاحيات والتوقيع الدائم في خط البناء الموجود. نجاح الجهاز الفعلي **تأكيد من المالك**، ولم أعد اختباره ماديًا خلال النشر. ملفات التطبيق والبناء الـ99 مطابقة لمصدر APK المختبر. تغييرات النشر تخص الوثائق والأدوات واستبعاد المواد الداخلية/التسويقية غير اللازمة للبناء.

فُحص APK بأداة Android الرسمية: توقيع v2 وv3 بشهادة RSA-4096 واحدة، بالحزمة والإصدار والحجم والبصمات أعلاه. لا يوجد debuggable أو خدمة تسهيلات استخدام؛ النسخ الاحتياطي وHTTP الصريح معطّلان. المكوّنات الداخلية غير مكشوفة، ومستقبل AndroidX المكشوف محمي بصلاحية النظام. أسعار عامة فقط تُطلب عبر HTTPS دون نص البحث أو المبلغ، مع حدود للحجم والوقت والتحقق قبل حفظ نسخة خاصة بصورة ذرية.

مستودع التطوير يبقى خاصًا. المستودع العام يحمل تاريخ المصدر الأصلي العام ولقطة مدققة، دون تاريخ التطوير الخاص أو ملاحظاته أو أسراره. المصادر وإشعارات الحقوق ومصادر المكتبات متاحة بجانب APK. لم يُعد بناء الملف أو توقيعه؛ يحافظ على توافق الشهادة والحزمة الحالية.

إعداد البناء الموروث يمكنه إنتاج ملف Release بشهادة تطوير؛ بوابة النشر تمنع توزيعه بفحص الشهادة والبصمة. أدوات Actions الجديدة مثبتة على commits، ولا تتعامل مع مفاتيح التوقيع. لا توجد مشكلة حرجة أو عالية تمنع النشر ضمن نطاق المراجعة، لكن الفحص ليس شهادة أمان أو اختبار اختراق مستقلًا، وقد تفوت الماسحات أو قواعد الثغرات بعض الحالات. لا ندّعي ضمان سمعة Play Protect أو حسم حقوق العلامة؛ [تفاصيل النسبة والهوية](../NOTICE.md).
