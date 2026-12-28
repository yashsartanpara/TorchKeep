# No reflection-based serialization is used (org.json by hand), so defaults are enough.

# Debug logs (More → Debug logs) show where a failure happened. Keep TorchKeep's own class and
# method names and line numbers readable there; the source is public, so this hides nothing.
-keepattributes SourceFile,LineNumberTable
-keepnames class com.captaintorch.vault.** { *; }

# ML Kit (photo scan, QR/barcode) creates these by reflection. Its own rules keep the classes but not
# the constructors, so without this every photo scan fails in release builds while debug works.
-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }
