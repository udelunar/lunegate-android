# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
-keep class com.eurekup.lunegate.data.logging.** { *; }
-keep class com.eurekup.lunegate.data.network.model.** { *; }

-keep class com.eurekup.lunegate.data.firebase.mapper.** { *; }
-keep class com.eurekup.lunegate.data.firebase.model.** { *; }

-keep class com.eurekup.lunegate.data.datasource.PreferencesDatasource$Companion { *; }
-keep class com.eurekup.lunegate.data.datasource.FirebaseMessagingDatasource$DatabaseChat { *; }
-keep class com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource$DatabaseRoutes { *; }
-keep class com.eurekup.lunegate.data.datasource.FirebaseStorageDatasource$DatabaseRoutes { *; }

-keep class com.eurekup.lunegate.domain.model.** { *; }

-keepnames class com.eurekup.lunegate.ui.commons.LunegateGlideModule

#noinspection ShrinkerUnresolvedReference,ShrinkerUnresolvedReference
-keep class com.gigigo.baserecycleradapter.** { *; }
-keep class com.eurekup.lunegate.ui.home.viewholder.** { *; }
-keep class com.eurekup.lunegate.ui.chat.viewholder.** { *; }
-keep class com.eurekup.lunegate.ui.settings.viewholder.** { *; }
-keep class com.eurekup.lunegate.ui.themes.viewholder.** { *; }

-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
    public void set*(...);
}