# Regras ProGuard do Console Launcher.
# Nada é ofuscado de forma agressiva; o launcher usa apenas APIs públicas do Android.
-keep class com.consolelauncher.** { *; }
-keepattributes *Annotation*
