# Third-party notices / إشعارات المكتبات

QuickLaunch includes unmodified library code from AndroidX/Android Open Source Project, JetBrains Kotlin and annotations, kotlinx.coroutines, Google Guava ListenableFuture, and JSpecify contributors. Original copyright notices and Apache License 2.0 terms remain applicable. [Apache-2.0 text](LICENSES/Apache-2.0.txt) accompanies the GPL-3.0 application distribution; original library notices are not removed.

[third_party/sources.json](third_party/sources.json) records all 25 resolved modules, source/POM URLs, and SHA-256 values. All available source JARs and POMs are included under `third_party/sources/` inside the release's complete source ZIP, with embedded notices intact. Runtime shrinking can remove unused library portions; full resolved sources are provided.

Direct modules: AndroidX core 1.16.0, profileinstaller 1.4.1, Kotlin stdlib 2.1.21. Transitives include AndroidX annotation, collection, concurrent-futures, core-viewtree, interpolator, lifecycle, arch core, startup, tracing and versionedparcelable; kotlinx.coroutines 1.6.4; Guava listenablefuture 1.0; JetBrains annotations 13.0; and JSpecify 1.0.0. Metadata modules are identified in the manifest.

Rates are fetched from [ExchangeRate-API Open Access](https://www.exchangerate-api.com/docs/free); the app retains its attribution link. No production exchange-rate dataset is redistributed. Test fixtures are synthetic. Provider terms govern the data service.

يتضمن التطبيق أجزاء غير معدلة من المكتبات أعلاه. تبقى إشعارات الحقوق وشروط Apache-2.0 سارية والنص مرفق. مصادر المكتبات وملفات تعريفها ضمن أرشيف المصدر الكامل مع قائمة الإصدارات والروابط والبصمات. أسعار العملات تُحمّل من المزوّد مع نسبتها إليه؛ لا تتضمن الحزمة قاعدة أسعار حقيقية، وبيانات الاختبار اصطناعية.
