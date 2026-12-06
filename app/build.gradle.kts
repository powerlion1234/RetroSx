import com.google.protobuf.gradle.*

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.protobuf")
}

android {
    // Namespace = PPSSPP-Paket, damit dessen Java-Code die R-Klasse findet.
    namespace = "org.ppsspp.ppsspp"
    compileSdk = 36
    ndkVersion = "29.0.14206865"

    signingConfigs {
        // Test-Schlüssel, damit die Release-APK installierbar ist. Für Veröffentlichung eigenen Key nutzen.
        create("retrosx") {
            storeFile = rootProject.file("ppsspp/android/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    defaultConfig {
        applicationId = "dev.retrosx.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 6
        versionName = "0.7.0"
    }

    flavorDimensions += "variant"
    productFlavors {
        create("normal") {
            dimension = "variant"
            externalNativeBuild {
                cmake {
                    arguments += listOf(
                        "-DANDROID=true",
                        "-DANDROID_PLATFORM=android-21",
                        "-DANDROID_TOOLCHAIN=clang",
                        "-DANDROID_CPP_FEATURES=",
                        "-DANDROID_STL=c++_shared",
                        "-DCMAKE_BUILD_TYPE=Release"
                    )
                }
            }
            ndk { abiFilters += listOf("arm64-v8a") }
        }
    }

    externalNativeBuild {
        cmake { path = file("../ppsspp/CMakeLists.txt") }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("retrosx")
        }
        getByName("debug") {
            signingConfig = signingConfigs.getByName("retrosx")
        }
    }

    sourceSets {
        getByName("main") { res.srcDir("src/retrosx_res") }
    }

    packaging { jniLibs.useLegacyPackaging = true }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

protobuf {
    protoc { artifact = "com.google.protobuf:protoc:3.25.3" }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins { register("java") { option("lite") } }
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.documentfile:documentfile:1.1.0")
    // Für die PPSSPP-Engine:
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.protobuf:protobuf-javalite:4.33.5")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
