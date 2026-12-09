plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.apkintellij"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.apkintellij"
        minSdk = 26
        targetSdk = 35
        versionCode = (System.getenv("GITHUB_RUN_NUMBER") ?: "3").toInt() + 100
        versionName = "0.2.1"
        ndk {
            // proot and the Debian rootfs are arm64 only; every DeX-capable Samsung phone is arm64.
            abiFilters += "arm64-v8a"
        }
    }

    // Two apps from one code base. They install side by side and share nothing on the phone.
    flavorDimensions += "payload"
    productFlavors {
        create("intellij") {
            dimension = "payload"
            // Keeps the original application id, so existing installs update in place.
            resValue("string", "app_name", "IntelliJ for DeX")
            buildConfigField("String", "PAYLOAD", "\"intellij\"")
            buildConfigField("String", "PAYLOAD_NAME", "\"IntelliJ\"")
            buildConfigField("String", "PAYLOAD_DIR", "\"opt/idea\"")
            buildConfigField("String", "PAYLOAD_CHECK", "\"bin/idea.sh\"")
            buildConfigField("String", "IMAGE_CHECK", "\"usr/bin/Xvnc\"")
            buildConfigField("String", "IMAGE_PATTERN", "\"apkintellij-linux-.*\\\\.tar(\\\\.xz|\\\\.gz)?\"")
            buildConfigField("String", "PAYLOAD_PATTERN", "\"(idea|ideaIC|ideaIU|apkintellij-ide)[-.].*(aarch64|arm64).*\\\\.tar\\\\.gz\"")
        }
        create("holycart") {
            dimension = "payload"
            // The Holy Cart OS (Android) in a QEMU virtual machine. See Payload.kt.
            applicationId = "dev.apkintellij.holycart"
            resValue("string", "app_name", "Holy Cart OS")
            buildConfigField("String", "PAYLOAD", "\"holycart\"")
            buildConfigField("String", "PAYLOAD_NAME", "\"Holy Cart OS\"")
            buildConfigField("String", "PAYLOAD_DIR", "\"opt/holycart\"")
            buildConfigField("String", "PAYLOAD_CHECK", "\"qemu.args\"")
            buildConfigField("String", "IMAGE_CHECK", "\"usr/bin/qemu-system-aarch64\"")
            buildConfigField("String", "IMAGE_PATTERN", "\"holycart-linux-.*\\\\.tar(\\\\.xz|\\\\.gz)?\"")
            buildConfigField("String", "PAYLOAD_PATTERN", "\"holycart-vm-.*\\\\.tar(\\\\.xz|\\\\.gz)?\"")
        }
    }

    // One fixed key, committed in the repo root. Before this, every CI run signed with a
    // freshly generated key, so each new APK refused to install over the previous one.
    signingConfigs {
        create("fixed") {
            storeFile = rootProject.file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("fixed")
        }
        debug {
            signingConfig = signingConfigs.getByName("fixed")
        }
    }

    packaging {
        // proot is executed from nativeLibraryDir, so the .so files must be extracted on install.
        jniLibs.useLegacyPackaging = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        buildConfig = true
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("org.apache.commons:commons-compress:1.27.1")
    implementation("org.tukaani:xz:1.10")
    // Galaxy Z Fold: hinge position and posture (flex mode).
    implementation("androidx.window:window:1.3.0")
    implementation("androidx.window:window-java:1.3.0")
    implementation("androidx.core:core:1.13.1")
}
