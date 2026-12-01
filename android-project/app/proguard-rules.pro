# Osthar Keyboard R8 / ProGuard Optimization Rules
-optimizationpasses 5
-allowaccessmodification
-repackageclasses 'o'

# Keep InputMethodService and custom Views instantiated from XML
-keep public class com.osthar.keyboard.ime.OstharIME { *; }
-keep public class com.osthar.keyboard.ime.OstharKeyboardView { *; }
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# Keep Room entities & DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Keep ViewBinding
-keepclassmembers class * implements androidx.viewbinding.ViewBinding {
    public static *** bind(android.view.View);
    public static *** inflate(android.view.LayoutInflater);
}

# Keep Lottie
-keep class com.airbnb.lottie.** { *; }

# Strip debug logs in release for maximum speed
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
