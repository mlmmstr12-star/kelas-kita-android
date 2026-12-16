plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.kelaskita.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kelaskita.app"
        minSdk = 29 // Android 10
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        buildConfigField("String", "BASE_URL", "\"https://elearning.smkwijaya.sch.id/api/\"")
        vectorDrawables { useSupportLibrary = true }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Untuk rilis resmi, ganti dengan signingConfig milik sekolah.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
}

/**
 * Ikon launcher: menyalin `logo_mentah.png` dari root workspace (../) atau dari root
 * folder android-app ke res/drawable-nodpi sebelum build. Jika file tidak ditemukan,
 * logo placeholder bawaan proyek tetap dipakai.
 */
val logoCandidates = listOf(rootProject.file("logo_mentah.png"), rootProject.file("../logo_mentah.png"))
val logoTarget = file("src/main/res/drawable-nodpi/logo_mentah.png")
val syncLauncherLogo by tasks.registering {
    description = "Menyalin logo_mentah.png menjadi ikon launcher Kelas Kita"
    doLast {
        val source = logoCandidates.firstOrNull { it.exists() }
        if (source != null) {
            source.copyTo(logoTarget, overwrite = true)
            println("Kelas Kita: ikon launcher diambil dari ${source.absolutePath}")
        } else {
            println("Kelas Kita: logo_mentah.png tidak ditemukan, memakai logo placeholder.")
        }
    }
}
tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(syncLauncherLogo) }

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Jaringan
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Penyimpanan sesi & gambar
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("androidx.exifinterface:exifinterface:1.3.7")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
