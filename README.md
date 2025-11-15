# Prochan Mihon/Tachiyomi Extension — Repository Template

هذا المجلد يحتوي على ملفات جاهزة لتساعدك تبني إضافة **Prochan** وتستضيفها كـ Repository لِـ Mihon/Tachiyomi.

## ما الموجود في الأرشيف
- `Prochan.kt` — ملف مصدر Kotlin (skeleton) للإضافة.
- `index.min.json` — ملف المستودع (repo manifest). غيّر رابط الـ `url` بعد رفع الـ APK.
- `README.md` — هذا الملف مع التعليمات.

---

## خطوات سريعة لبناء ورفع الإضافة (بدون خبرة سابقة)

### 1) إعداد مشروع Tachiyomi extension (استخدم قالب مصدر)
- أنشئ مشروع Android Studio جديد أو استخدم قالب امتدادات Tachiyomi إذا تملك واحداً.
- داخل `src/main/java` ضع ملف `Prochan.kt` في الحزمة `eu.prochan`.

### 2) بناء ملف الـ APK
- افتح المشروع في Android Studio أو استعمل Gradle من سطر الأوامر.
- شغّل:
```
./gradlew assembleRelease
```
- ستجد الـ APK في `module/build/outputs/apk/release/`

> ملاحظة: إذا تواجه أخطاء بناء، غالباً تحتاج تعديلات على `build.gradle` (SDK versions أو اعتماديات Tachiyomi). أقدر أساعدك في هذا إذا أعطيتني رسالة الخطأ.

### 3) رفع الملفات على GitHub Pages
- أنشئ مستودع جديد GitHub باسم مثل `prochan-repo`.
- في جذر المستودع، ارفع ملف `prochan.apk` و `index.min.json` (يمكن أيضاً وضعهم داخل مجلد `repo/`).
- فعّل GitHub Pages: `main` branch و `/(root)` folder.
- عنوان الوصول سيكون:
```
https://USERNAME.github.io/prochan-repo/index.min.json
```
- حدّث `index.min.json` في المستودع ليشير حقلاً `url` إلى الرابط الكامل للـ APK.

### 4) إضافة المستودع داخل Mihon
- افتح Mihon → Settings → Extensions → Repository
- ألصق رابط GitHub Pages (مثال):
```
https://USERNAME.github.io/prochan-repo/index.min.json
```

---
## ملاحظات مهمة
- بعض الفصول قد تكون "مقفلة" أو محمّية بطبقات جافاسكربت؛ تحسين استخراج الصور قد يحتاج تحليل إضافي أو محاكاة طلبات API.
- إذا تريد، أستطيع تجهيز GitHub repo كامل (أرفع الملفات وأجعل الرابط جاهز) لكن سأحتاج صلاحية رفع أو أن تعطيني اسم مستخدم GitHub لأعد لك ملف ZIP جاهز للرفع.

---
إذا تريدني أجهز لك ملف ZIP يحتوي الملفات الآن أو تحب أرفعها لك على GitHub (أحتاج اسم مستخدم أو تفويض)، قل فقط أي خيار تفضّل.
