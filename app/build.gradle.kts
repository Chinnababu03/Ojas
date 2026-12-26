import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
}

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val supabaseUrl = (localProps.getProperty("OJAS_SUPABASE_URL") ?: "").trim()
val supabaseKey = (localProps.getProperty("OJAS_SUPABASE_PUBLISHABLE_KEY") ?: "").trim()

val releaseStoreFile = (localProps.getProperty("OJAS_RELEASE_STORE_FILE") ?: System.getenv("OJAS_RELEASE_STORE_FILE") ?: "").trim()
val releaseStorePassword = (localProps.getProperty("OJAS_RELEASE_STORE_PASSWORD") ?: System.getenv("OJAS_RELEASE_STORE_PASSWORD") ?: "").trim()
val releaseKeyAlias = (localProps.getProperty("OJAS_RELEASE_KEY_ALIAS") ?: System.getenv("OJAS_RELEASE_KEY_ALIAS") ?: "").trim()
val releaseKeyPassword = (localProps.getProperty("OJAS_RELEASE_KEY_PASSWORD") ?: System.getenv("OJAS_RELEASE_KEY_PASSWORD") ?: "").trim()
val hasReleaseSigning = releaseStoreFile.isNotEmpty() &&
    rootProject.file(releaseStoreFile).exists() &&
    releaseStorePassword.isNotEmpty() &&
    releaseKeyAlias.isNotEmpty() &&
    releaseKeyPassword.isNotEmpty()

android {
    namespace = "app.ojas.planner"
    compileSdk = 35

    defaultConfig {
        applicationId = "app.ojas.planner"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        buildConfigField("String", "OJAS_SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "OJAS_SUPABASE_PUBLISHABLE_KEY", "\"$supabaseKey\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = rootProject.file(releaseStoreFile)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.animation:animation")

    // Offline-first Room SQLite database (structured records)
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // Preferences DataStore (themes, quiet hours, targets)
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Android Keystore AES-256-GCM EncryptedSharedPreferences for Auth JWT sessions
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Reliable background daily notifications
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    // Local & remote photo rendering
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Kotlinx Serialization for Supabase Auth, ojas cloud sync & backup export
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // Unit testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
