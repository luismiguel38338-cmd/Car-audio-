# Add project specific ProGuard rules here.
# Keep rules for Audio DSP Pro release optimization & reflection safety.

-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile

# Preserve entry points, widgets & broadcast receivers
-keep class com.example.MainActivity { *; }
-keep class com.example.receiver.AudioSessionReceiver { *; }
-keep class com.example.widget.** { *; }

# Preserve ViewModel constructors invoked by ViewModelProvider
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# Preserve local models and preferences store
-keep class com.example.model.** { *; }
-keep class com.example.data.** { *; }
-keepclassmembers class com.example.model.** { *; }

# Preserve Android Media3 reflection classes
-keep class androidx.media3.** { *; }
-dontwarn com.google.errorprone.annotations.**
