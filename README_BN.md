# FF VOICE — Native Android source project

এই ZIP একটি Android Studio/Kotlin native project; HTML-only নয়।

## Build
1. Android Studio-তে `FF_VOICE` folder open করুন।
2. Gradle sync শেষ হলে Build > Build APK(s) চাপুন।
3. ফোনে ইনস্টল করে প্রথমে Settings থেকে “Display over other apps” অনুমতি দিন।

## এই সোর্সে যা বাস্তবে আছে
- Native Android app shell এবং dark/cyan gaming UI.
- Gallery/Audio picker দিয়ে audio file বাছাই এবং external player-এ play.
- Android Text-to-Speech দিয়ে লেখা থেকে WAV file তৈরি.
- Android overlay permission নিয়ে অন্য অ্যাপের ওপর draggable floating panel.
- Floating panel-এর service বন্ধ ও panel বন্ধ করার আলাদা control.

## গুরুত্বপূর্ণ সীমাবদ্ধতা — ভুয়া দাবি নয়
- Android-এর সাধারণ third-party app API দিয়ে Free Fire/WhatsApp/সব অ্যাপের microphone input-কে system-wide virtual microphone দিয়ে বদলানো যায় না। Overlay দেখানো যায়, কিন্তু সেটি নিজে থেকে অন্য অ্যাপের mic audio বদলায় না। Shizuku-ও এই সীমাবদ্ধতা দূর করে না।
- Login Key/Redeem Code-এর নিরাপদ যাচাই চালু করতে `https://ffvoicekey.auraffx.bond/` সাইটের owner-provided API endpoint, request/response schema এবং server-side expiry rules প্রয়োজন। সাইটের public page-এ শুধু LOGIN KEY ও REDEEM CODE বাটন দেখা যায়; API contract প্রকাশিত নেই। তাই এই project random key গ্রহণ করে না এবং fake verification করে না।
- এক key-তে সর্বোচ্চ ১ দিনের validity এবং redeem-এ প্রতিবার ২ দিন যোগ করার নিয়ম server-side-এ enforce করতে হবে। ফোনের local clock দিয়ে এটি নিরাপদে enforce করা যায় না।
- PIN বা admin secret APK-তে রাখলে decompile করে বের করা সম্ভব। URL পরিবর্তন server-authenticated owner flow দিয়ে করতে হবে। এই project-এ PIN-কে plaintext হিসেবে সংরক্ষণ করা হয়নি।

## Next integration needed
Key website owner-এর API docs বা backend source দিন। তারপর login, redeem, expiry, one-day cap এবং URL update flow নিরাপদভাবে যুক্ত করা যাবে।
