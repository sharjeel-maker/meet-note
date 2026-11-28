# MeetNote 🎙️

**MeetNote** is a free, 100% offline, privacy-first Android application built with Kotlin, Jetpack Compose, and Material 3 Expressive. It records meetings and conversations, transcribes them in high-accuracy English using `whisper.cpp`, suppresses ambient noise and music using RNNoise and Silero VAD, generates structured summaries, and allows exporting or sharing notes via PDF or plain text—without sending a single byte of data to the cloud.

---

## 🌟 Key Features

1. **100% Offline & Private**
   - No accounts, no API keys, no internet connection required.
   - All audio processing, AI transcription, and summarization occur locally on device.

2. **Real-Time Audio Cleanup Pipeline**
   - Integrated C/C++ native pipeline via JNI (`meetnote_native`).
   - 80Hz High-Pass Filter removes mic thumps and wind rumble.
   - RNNoise Spectral Noise Gate filters out background chatter, fan noise, and music.
   - Silero VAD ONNX engine detects voice presence and warns if room noise level is too high.

3. **High-Accuracy Offline English Transcription**
   - Powered by native `whisper.cpp` JNI engine (`ggml-base.en-q5_1.bin`).
   - Customized initial prompt injection using user's Custom Vocabulary dictionary to accurately capture technical terms and names.
   - Automatic post-processing removes speech repetition loops and restores clean punctuation.

4. **Extractive AI Summarizer**
   - Offline TF-IDF keyword extraction generates key takeaways, executive overview, key decisions, and action items (`will`, `need to`, `agreed`, `decided`).

5. **Full-Text Search & Library (Room FTS4)**
   - Fast full-text search across titles, summaries, and full transcript content stored in local SQLite database.

6. **Audio Player & Speed Control**
   - Built-in playback controller with variable speed (1.0x, 1.5x, 2.0x).

7. **PDF & Text Export / Share Sheet**
   - Clean A4 PDF report generator and WhatsApp-friendly formatted plain text share sheet.

8. **On-Demand Extra Packs (`PackManager`)**
   - Optional modular downloads: Speaker Diarization (~35MB), Max Accuracy Whisper Model (~180MB), and Local LLM Summarizer (~500MB).

---

## 🏗️ Architecture & Tech Stack

- **Min SDK**: 26 (Android 8.0+)
- **Target SDK**: 34 (Android 14)
- **UI Framework**: Jetpack Compose + Material 3 Expressive
- **Database**: Room Database with FTS4 full-text search
- **Native / JNI**: CMake, C++17, C static libraries (RNNoise, Whisper C++ JNI)
- **Concurrency**: Kotlin Coroutines & Flows
- **ABI Target**: `arm64-v8a` (optimized for size < 95 MB target)

---

## 📂 Project Structure

```
meet-note/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── cpp/
│           │   ├── CMakeLists.txt
│           │   ├── rnnoise/ (rnnoise.h, rnnoise_c.c)
│           │   └── whisper_jni.cpp
│           ├── java/com/meetnote/app/
│           │   ├── MeetNoteApp.kt
│           │   ├── activity/MainActivity.kt
│           │   ├── audio/ (AudioCleanupPipeline, VadProcessor, AudioEncoder, ChunkManager, RecorderService)
│           │   ├── data/ (AppDatabase, entities, DAOs, repositories)
│           │   ├── packmanager/PackManager.kt
│           │   ├── sharing/ShareManager.kt
│           │   ├── summary/ExtractiveSummarizer.kt
│           │   ├── transcription/ (WhisperEngine, TranscriptPostProcessor, CustomVocabulary)
│           │   └── ui/ (theme, components, screens, navigation)
│           └── res/
└── build.gradle.kts
```

---

## 🚀 Getting Started & Building

1. Clone this repository:
   ```bash
   git clone https://github.com/sharjeel-maker/meet-note.git
   ```
2. Open the project folder in **Android Studio (Ladybug or newer)**.
3. Ensure Android NDK (version 26+) and CMake are installed via Android SDK Manager.
4. Sync Gradle and build the app:
   ```bash
   ./gradlew assembleDebug
   ```
5. Run on an Android device or emulator running Android 8.0 (API 26) or higher.

---

## 🔒 Privacy & Security

MeetNote requests only necessary permissions:
- `RECORD_AUDIO`: To capture meeting audio locally.
- `FOREGROUND_SERVICE` & `MICROPHONE`: To continue recording reliably when screen is locked or app is in background.
- `POST_NOTIFICATIONS`: To show active recording status and controls in status bar.
- `READ_PHONE_STATE`: To gracefully pause recording during incoming phone calls.

No network permissions (`INTERNET`) are used. Your data never leaves your device.

---

## 📜 License

Licensed under the MIT License.
