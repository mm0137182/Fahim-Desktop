# Fahim Desktop

تطبيق Android تجريبي لفتح المواقع داخل WebView بوضع عرض مكتبي.

## البناء
يعمل GitHub Actions عند الدفع إلى فرع main، وينتج APK تجريبيًا في:
app/build/outputs/apk/debug/app-debug.apk

## تنبيه
يضبط التطبيق User-Agent الخاص بـ WebView فقط ليشير إلى Windows Chrome. لا يحوّل Android إلى Windows ولا يغيّر navigator.platform أو Client Hints أو خصائص نظام التشغيل، ولا يضمن اجتياز فحوص المنصة لدى فهيم.

لا يمنح التطبيق صلاحيات الكاميرا أو الميكروفون أو الموقع تلقائيًا.
