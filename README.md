# MY Personal AI Agent

تطبيق Android تأسيسي لمساعد شخصي ذكي، بواجهة عربية RTL وهوية Navy / Silver / Electric Blue.

## الحالة الحالية
- واجهة Jetpack Compose أولية.
- إدخال نصي.
- إدخال صوتي عبر Android Speech Recognizer.
- لا يوجد اتصال فعلي بنموذج AI بعد؛ ردود المساعد الحالية توضيحية.
- لا توجد مفاتيح API داخل التطبيق.

## البناء
يتطلب Android SDK وJDK 17 وGradle 8.9+ متوافقًا مع Android Gradle Plugin 8.7.3.

```bash
gradle :app:assembleDebug
```

الناتج:
`app/build/outputs/apk/debug/app-debug.apk`

يمكن تشغيل بناء تلقائي عبر GitHub Actions عند رفع المشروع إلى مستودع GitHub خاص.

## المرحلة التالية
إضافة Backend آمن لاستدعاء نموذج AI، تخزين الذاكرة، وإدارة المهام. لا تضع مفاتيح API في تطبيق Android؛ تحفظ في أسرار الخادم أو GitHub Actions.
