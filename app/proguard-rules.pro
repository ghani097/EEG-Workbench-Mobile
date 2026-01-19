# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the SDK tools.

# Keep LSL related classes
-keep class com.eegworkbench.mobile.data.lsl.** { *; }

# Keep data models
-keep class com.eegworkbench.mobile.domain.model.** { *; }

# Hilt
-keepclasseswithmembers class * {
    @dagger.hilt.android.lifecycle.HiltViewModel <init>(...);
}
