# NEGM MOVIES VIP — شركة النجم للأفلام (Al Najm Films)

<p align="center">
  <img src="web/assets/vn-logo.png" alt="NEGM MOVIES VIP Logo" width="140" />
</p>

منصة **NEGM MOVIES VIP** (تطبيق أندرويد أصلي بـ Kotlin + Jetpack Compose + موقع ويب متكامل متوافق مع GitHub Pages).

- **الهوية التجارية:** شركة النجم للأفلام — Al Najm Films
- **المدير التنفيذي:** محمد أحمد نجم (Mohamed Ahmed Negm)
- **الموقع الرسمي:** *(قيد الإعداد — أضفه من إعدادات التطبيق وملفات الويب فور جاهزيته)*

## هيكل المشروع

- `app/` — تطبيق الأندرويد (Kotlin + Jetpack Compose + Material 3 + DataStore + Retrofit/Moshi + Coil + Safe Firebase Wrapper + نفس السيرفرات الأصلية `vidsrc.me` / `vidsrc.to` / `multiembed.mov`).
- `index.html` + `.nojekyll` — تحويل تلقائي فوري إلى موقع الويب داخل `web/` عند تفعيل GitHub Pages من الفرع الرئيسي، لمنع ظهور صفحة README كصفحة رئيسية.
- `web/` — موقع الويب الكامل (`index.html`, `styles.css`, `app.js`, `sw.js`, `manifest.json`, `robots.txt`, `sitemap.xml`, `404.html`) نسخة مطابقة لتطبيق الأندرويد ومتوافق مع **GitHub Pages**.
- `.github/workflows/build-apk.yml` — يبني ملف `NEGM-MOVIES-VIP-debug.apk` تلقائياً ويرفعه إلى **Artifacts** و**GitHub Releases**.
- `.github/workflows/deploy-pages.yml` — ينشر مجلد `web/` تلقائياً عند اختيار **GitHub Actions** كمصدر لـ Pages.
- `firebase/` — قواعد الأمان `firestore.rules` وCloud Functions لجدولة إشعارات FCM في الخلفية بدون مؤقتات JavaScript.

## إعداد Firebase (اختياري)

التطبيق يعمل بالكامل في **الوضع المحلي** حتى عند غياب `google-services.json` على GitHub (بدون Crash أو فشل بناء). لتفعيل السحابة وFCM وGoogle Sign-In:
1. أضف `app/google-services.json` من مشروع Firebase الخاص بك.
2. انشر `firebase/firestore.rules` و`firebase/functions/` على Firebase.
3. أضف `TMDB_API_KEY` في GitHub Secrets أو مباشرة من شاشة الإعدادات داخل التطبيق/الموقع.

## حقوق المحتوى

© 2026 NEGM MOVIES — Al Najm Films. تخضع الأفلام والملصقات والشعارات لحقوق أصحابها وتراخيصهم.
