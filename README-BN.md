# SHADOW — Step 1

## Android Studio / GitHub Actions
- Project root: `shadow-assistant/`
- App module: `app/`
- Manifest অবশ্যই থাকবে: `app/src/main/AndroidManifest.xml`
- Main Kotlin file: `app/src/main/java/com/shadow/assistant/MainActivity.kt`
- Package: `com.shadow.assistant`
- compileSdk/targetSdk: 34; minSdk: 24
- Gradle wrapper: Gradle 8.4
- JDK: 17

## GitHub Actions build command
```bash
./gradlew :app:assembleDebug
```

## এই ধাপে যা আছে
- Dark SHADOW UI এবং orb/status
- বাংলা/English text input
- Auto/বাংলা/English language toggle
- Android SpeechRecognizer
- Android TextToSpeech, slightly higher pitch
- Gemini/Groq/OpenRouter key local preference storage
- Test Shadow Voice

## গুরুত্বপূর্ণ সীমাবদ্ধতা
<<<<<<< HEAD
- API key local app preferences-এ save হয়। Groq/OpenRouter Chat Completions কল real; key না থাকলে বা HTTP/network error হলে লাল error card দেখায় (কোনো fake উত্তর নেই)।
- Bangla TTS কাজ করতে ডিভাইসে Bangla voice data install থাকতে হবে (Settings › Text-to-speech)।
- 3D character `CharacterView.kt`-এ Canvas দিয়ে আঁকা (শেডেড 3D-style); আসল glTF/mesh মডেল নয়।
- Android TTS engine-এ female voice থাকলে নামের ভিত্তিতে সেটি বেছে নেওয়ার চেষ্টা করা হয়। সব ডিভাইসে voice gender metadata থাকে না, তাই female voice নিশ্চিত করা যায় না।
- Speech recognition-এর ভাষা ও TTS voice availability ডিভাইসের speech services-এর ওপর নির্ভর করে।
- Release APK-তে API key client-side রাখা নিরাপদ নয়। Production-এ server-side proxy ব্যবহার করা উচিত।

## Step 2 আপডেট
- `AiClient.kt` — Groq/OpenRouter
- `CharacterView.kt` — idle + speaking animation
- `res/drawable/shadow_face.xml` (launcher), `shadow_char.xml` (avatar), `ic_speaker.xml`
=======
- API key এখন local app preferences-এ save হয়; বাস্তব AI API request এখনো যুক্ত নয়।
- Android TTS engine-এ female voice থাকলে নামের ভিত্তিতে সেটি বেছে নেওয়ার চেষ্টা করা হয়। সব ডিভাইসে voice gender metadata থাকে না, তাই female voice নিশ্চিত করা যায় না।
- Speech recognition-এর ভাষা ও TTS voice availability ডিভাইসের speech services-এর ওপর নির্ভর করে।
- Release APK-তে API key client-side রাখা নিরাপদ নয়। Production-এ server-side proxy ব্যবহার করা উচিত।
>>>>>>> fe4ef7e0f139e37a1c9997820d3e59ee87202886
