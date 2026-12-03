-dontwarn com.mapbox.maps.plugin.lifecycle.LifecycleUtils

-dontwarn org.xmlpull.v1.**
-dontwarn org.kxml2.io.**
-dontwarn android.content.res.**
-dontwarn org.slf4j.impl.StaticLoggerBinder

-keep class org.xmlpull.** { *; }
-keepclassmembers class org.xmlpull.** { *; }

-keep class com.mapsindoors.log.model.** { *; }
-keep class com.mapsindoors.log.enums.** { *; }

# The MapsIndoors SDK depends on OkHttp 4.10.0, whose own rules do not tell R8 that these optional TLS providers may be absent, so a release build with R8 (Flutter's default) fails on missing classes. The Mapbox SDK's rules happen to cover them, but only in the Mapbox plugin, and only for as long as Mapbox keeps them.
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.conscrypt.*
-dontwarn org.openjsse.**
