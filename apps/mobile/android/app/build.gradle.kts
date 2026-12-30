plugins {
    id("com.android.application")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
}

// google-services.json is gitignored and supplied per Firebase project; without it the
// app still builds and USE_REAL_FCM falls back to no token.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

android {
    namespace = "com.cfrms.wrms"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        // TEMPORARY Android applicationId (Story 0.14 "Cần chốt" / M6).
        // Value: com.cfrms.wrms
        // Defined here only: android.defaultConfig.applicationId in this file
        // (apps/mobile/android/app/build.gradle.kts). Applies to every buildType
        // that does not override it — today both debug and release inherit it
        // (release below only changes signingConfig).
        // Replace together with Firebase package name + google-services.json.
        applicationId = "com.cfrms.wrms"
        minSdk = 24
        targetSdk = flutter.targetSdkVersion
        // Uses the version code from pubspec.yaml. When using split APKs, 1000 * ABI_VERSION
        // is added automatically by Flutter. (https://developer.android.com/studio/build/configure-apk-splits#configure-APK-versions)
        // You can force using the value of versionCode by specifying the `-P force-version-code-ignoring-abi=true`
        // flag during build.
        versionCode = flutter.versionCode
        versionName = flutter.versionName
    }

    buildTypes {
        // debug: inherits defaultConfig.applicationId = com.cfrms.wrms
        release {
            // release: same applicationId (not overridden); debug signing for now.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

flutter {
    source = "../.."
}
