# Keep JNI methods for whisper.cpp and RNNoise
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep Room entities and generated classes
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# ONNX runtime
-keep class ai.onnxruntime.** { *; }
