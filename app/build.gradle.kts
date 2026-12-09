import java.util.Properties

plugins {
    alias(libs.plugins.krawist.android.application)
    alias(libs.plugins.krawist.android.compose)
    alias(libs.plugins.krawist.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

// Release signing: read from keystore.properties (not versioned). See README.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "com.tiop"

    defaultConfig {
        applicationId = "com.tiop"
        versionCode = 1
        versionName = "0.1.0"
    }

    // French is the default language (unqualified resources), English the only translation.
    androidResources {
        localeFilters += listOf("fr", "en")
        generateLocaleConfig = true
    }

    signingConfigs {
        if (keystoreProperties.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
        // The release build signed with the debug key and installed in place of the debug app: it shows how fast the
        // app really is, on the same data.
        create("optimized") {
            initWith(getByName("release"))
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-optimized"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(projects.core.design)
    implementation(projects.core.data)
    implementation(projects.feature.onboarding)
    implementation(projects.feature.today)
    implementation(projects.feature.recipes)
    implementation(projects.feature.places)
    implementation(projects.feature.history)
    implementation(projects.feature.nutrition)
    implementation(projects.feature.settings)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    // The application gives Coil the image loader of :core:design.
    implementation(libs.coil.compose)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(testFixtures(projects.core.data))
}
