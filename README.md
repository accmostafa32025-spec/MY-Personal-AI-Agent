# MY Personal AI Agent

تطبيق Android تأسيسي لمساعد شخصي ذكي، بواجهة عربية RTL وهوية Navy / Silver / Electric Blue.

## حالة التطبيق
- واجهة Jetpack Compose أولية.
- إدخال نصي وصوتي عبر Android Speech Recognizer.
- APK تجريبي تم بناؤه بنجاح عبر GitHub Actions.
- ردود المحادثة داخل التطبيق ما زالت تجريبية حتى استكمال ربط الخادم.
- لا توجد مفاتيح API داخل تطبيق Android أو مستودع GitHub.

## Backend (Cloudflare Workers)

يوجد خادم أولي في `worker/src/index.ts` يدعم:
- `GET /health` لفحص الخدمة.
- `POST /v1/chat` للمحادثة.
- مزودي OpenAI Responses API وGemini Interactions API.
- رمز وصول شخصي عبر `APP_ACCESS_TOKEN`.
- حدود لحجم الطلب وعدد الرسائل والتحقق من الأدوار.
- مفاتيح المزودين تحفظ كـ Cloudflare encrypted secrets فقط.

### إعداد أسرار الخادم

من لوحة Cloudflare > Workers & Pages > أنشئ Worker واربطه بهذا المشروع، ثم أضف الأسرار التالية من Settings > Variables and Secrets كنوع Secret:
- `APP_ACCESS_TOKEN` — رمز عشوائي طويل خاص بالتطبيق.
- `OPENAI_API_KEY` — مفتاح OpenAI API.
- `GEMINI_API_KEY` — مفتاح Gemini API.

لا تضع القيم في ملفات المشروع أو GitHub أو ترسلها في المحادثات. لا تشارك رمز الوصول مع أي شخص.

ملف `wrangler.toml` يحدد إعدادات النشر الأساسية. يمكن النشر باستخدام Wrangler:
```bash
npx wrangler deploy
```

بعد النشر اختبر:
```
GET https://YOUR-WORKER.workers.dev/health
```

ثم استخدم عنوان الخادم في إعداد التطبيق. لا يعتبر الـBackend جاهزًا للاستخدام حتى تُضبط الأسرار ويُختبر الاتصال الفعلي.

## البناء
يتطلب Android SDK وJDK 17 وGradle 8.9+ متوافقًا مع Android Gradle Plugin 8.7.3.

```bash
gradle :app:assembleDebug
```

الناتج:
`app/build/outputs/apk/debug/app-debug.apk`

## ملاحظات أمنية
- لا تضع أي API key أو APP_ACCESS_TOKEN في APK أو Git.
- رمز التطبيق الشخصي يجب إدخاله من المستخدم وتخزينه محليًا بطريقة آمنة قبل تفعيل الاتصال.
- قبل الاستخدام العام، أضف مصادقة مستخدم ومراقبة استخدام وحدود إنفاق/طلبات على مستوى الخادم.
- استدعاءات OpenAI API تخضع لفوترة API مستقلة عن اشتراك ChatGPT.
