# Tiop-specific R8 rules. The AndroidX and Compose libraries ship their own.

# Claude's library (anthropic-java) writes and reads its JSON with Jackson, by reflection. It refers to reflection
# and bean classes Android lacks, on paths Tiop never takes.
-dontwarn java.lang.reflect.AnnotatedParameterizedType
-dontwarn java.lang.reflect.AnnotatedType
-dontwarn java.beans.ConstructorProperties
-dontwarn java.beans.Transient
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod
-keep class com.anthropic.** { *; }
-keep class com.fasterxml.jackson.** { *; }

# The answers of the models are read by reflection into the classes of :core:ai, which also give their JSON schema.
-keep class com.tiop.core.ai.** { <fields>; <init>(...); }
