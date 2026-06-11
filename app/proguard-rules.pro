# SmartBusPass ProGuard Rules

# ── Keep app model classes (used with Firebase Firestore) ──────────────────
-keep class com.smartbuspass.app.model.** { *; }

# ── Firebase ───────────────────────────────────────────────────────────────
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**

# ── Glide ──────────────────────────────────────────────────────────────────
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** { *; }

# ── ZXing ──────────────────────────────────────────────────────────────────
-keep class com.google.zxing.** { *; }
-keep class com.journeyapps.barcodescanner.** { *; }

# ── ViewBinding ────────────────────────────────────────────────────────────
-keep class * implements androidx.viewbinding.ViewBinding { *; }

# ── Lottie ─────────────────────────────────────────────────────────────────
-dontwarn com.airbnb.lottie.**
-keep class com.airbnb.lottie.** { *; }

# ── Navigation ─────────────────────────────────────────────────────────────
-keepnames class androidx.navigation.fragment.NavHostFragment
