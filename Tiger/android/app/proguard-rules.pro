# Tiger Device Spoofer ProGuard Rules

# Keep Rust JNI bridge methods
-keep class com.tiger.mask.native.RustBridge { *; }

# Keep MethodChannel handler
-keep class com.tiger.mask.bridge.TigerMethodChannel { *; }

# Keep ConfigProvider
-keep class com.tiger.mask.config.ModuleConfigProvider { *; }

# Keep OneKeyProvider
-keep class com.tiger.mask.onekey.OneKeyProvider { *; }

# Keep BootGuard components
-keep class com.tiger.mask.boot.** { *; }

# Keep Xposed module entry point and hooks (loaded by LSPosed by class name
# from assets/xposed_init, so R8 must not rename or strip them)
-keep class com.tiger.xposed.Main { *; }
-keep class com.tiger.xposed.** { *; }
-keep class de.robv.android.xposed.** { *; }

# Xposed API is compileOnly (provided by LSPosed at runtime), so R8 must
# not fail on the missing classes.
-dontwarn de.robv.android.xposed.**
