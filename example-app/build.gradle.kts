plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias (libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.jet.admob.example"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.jet.admob.example"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }

    // Display and copy the very same Kotlin files that the example compiles.
    sourceSets.named("main") {
        assets.srcDir("src/main/kotlin/com/jet/admob/example/recipes")
    }
}

dependencies {

    implementation(project(":jet-admob"))

    /** Default dependencies for Jetpack Compose project */
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)


    /** Google AdMob Ads SDK */
    implementation(libs.ads.mobile.sdk)

    /** Navigation 3 */
    implementation( libs.navigation3.adaptive)
    implementation(libs.navigation3.ui)
    implementation(libs.navigation3.runtime)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
