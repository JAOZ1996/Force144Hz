# ProGuard rules for Force144Hz

-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception

# Keep classes
-keep class com.gt30pro.force144hz.** { *; }