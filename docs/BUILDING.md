# Building the corresponding source / بناء المصدر

Release tag `v1.2.0` contains the unchanged app code, resources, ProGuard rules, Gradle definitions, wrapper, and tests for 1.2.0 (14). Publication adds documentation and verification/packaging scripts. `release/source-files.sha256` identifies 112 unchanged application/build-input files. The distributed APK was not rebuilt or re-signed.

The complete source ZIP attached to the release also includes pinned dependency source JARs and POMs from `third_party/sources.json`, retaining original notices. Source JARs are standard ZIP archives. Kotlin stdlib-common 2.1.21 is a metadata bridge; common/JVM sources are in the kotlin-stdlib source JAR. Standard Android SDK/build tools are available separately from their official providers.

## Build

Use JDK 21, SDK platform 36, build-tools 35.0.0, and platform-tools. The wrapper pins Gradle 8.14.2; AGP 8.10.1 and Kotlin 2.1.21 are in the version catalog. Open the root project in Android Studio, or run in a prepared cloud runner:

```sh
chmod +x gradlew
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease --no-daemon
```

`scripts/setup-cloud.sh` is an optional Linux x86_64 bootstrap that presents Android SDK licenses. Public CI provisions the SDK and runs the build tasks above.

Debug: `app/build/outputs/apk/debug/app-debug.apk`, package `com.saeed.quicklaunch.debug`. Release: `app/build/outputs/apk/release/app-release.apk`. Without `keystore.properties`, the inherited release build uses a local debug certificate. **That is a development build, not the permanently signed distribution.** The publishing workflow rejects the wrong certificate.

Sign your own build through Android Studio or a local ignored `keystore.properties` with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword` referencing your own keystore. Keep keys/passwords out of Git. Your signature cannot replace a different-signer installation; use Debug or a separate application ID to coexist. No distributor secret is required to build/install/run your own version. Rebuild hashes can differ because signatures/build metadata differ.

## العربية

يتضمن الوسم `v1.2.0` كود التطبيق وموارده وتعريفات Gradle وProGuard وWrapper والاختبارات. مدخلات البناء والتطبيق الـ112 موثقة بالبصمات ولم تُغيّر للنشر. أضيفت الوثائق وأدوات الفحص والتغليف؛ لم يُعد بناء APK أو توقيعه.

أرشيف المصدر الكامل يضم مصادر المكتبات وPOMs بإصداراتها وبصماتها مع إشعاراتها الأصلية؛ sources.jar أرشيف ZIP قياسي. افتح المشروع في Android Studio أو بيئة مجهزة بـJDK 21 وSDK 36 وbuild-tools 35.0.0، ونفّذ مهام البناء أعلاه. يحتاج استخدام أدوات SDK إلى قبول رخصها الرسمية.

نسخة Debug منفصلة. دون مفتاح محلي يستخدم إعداد Release شهادة تطوير؛ بوابة النشر ترفضها. وقّع بناءك بمفتاحك عبر Android Studio أو keystore.properties محلي مستثنى من Git. لا تحتاج مفتاح الموزّع لبناء وتشغيل نسختك، لكن تحديث حزمة قائمة يتطلب الشهادة المطابقة.
