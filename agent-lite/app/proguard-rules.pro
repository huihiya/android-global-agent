# Keep native JNI signatures (whisper.cpp / libagentasr.so)
-keep class com.dsh.agentlite.WhisperAsr {
    static native <methods>;
    native <methods>;
}

-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}

# Keep generated config / pinned CA / COUI specs intact
-keep class com.dsh.agentlite.DevConfig { *; }
-keep class com.dsh.agentlite.PinnedCa { *; }
-keep class com.dsh.agentlite.coui.CouiSpecs { *; }
-keep class com.dsh.agentlite.coui.CouiSpecs$* { *; }

# Preserve readable line numbers for crash diagnostics
-keepattributes SourceFile,LineNumberTable

# Allow R8 full optimization/inlining while ignoring optional desktop/test annotations
-dontwarn kotlin.annotations.jvm.**
-dontwarn org.jetbrains.annotations.**
-dontwarn javax.annotation.**
