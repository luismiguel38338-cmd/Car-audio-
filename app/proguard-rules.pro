# Add project specific ProGuard rules here.
# Keep rules for Audio DSP Pro release optimization & reflection safety.

-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile

# Preserve entry points, widgets & broadcast receivers
-keep class com.caraudiodsp.MainActivity { *; }
-keep class com.caraudiodsp.receiver.AudioSessionReceiver { *; }
-keep class com.caraudiodsp.widget.** { *; }

# Preserve ViewModel constructors invoked by ViewModelProvider
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# Preserve local models and preferences store
-keep class com.caraudiodsp.model.** { *; }
-keep class com.caraudiodsp.data.** { *; }
-keepclassmembers class com.caraudiodsp.model.** { *; }

# Preserve Android Media3 reflection classes
-keep class androidx.media3.** { *; }
-dontwarn com.google.errorprone.annotations.**
