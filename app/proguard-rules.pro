# ProGuard / R8 rules for Calc580 release build
-keepattributes *Annotation*
-keep class com.calc580.core.** { *; }
-keep class com.calc580.modes.** { *; }
-keep class com.calc580.calculator.** { *; }
-dontwarn java.lang.invoke.**
