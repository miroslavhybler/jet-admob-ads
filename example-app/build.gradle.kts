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
        versionName = "2.0.0-beta01"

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
}

abstract class SyncRecipeAssets : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val recipes: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @get:Inject
    abstract val files: FileSystemOperations

    @TaskAction
    fun sync() {
        files.sync {
            from(recipes)
            // Android Studio indexes .kt files in generated asset roots as Kotlin declarations.
            rename { name -> "$name.txt" }
            into(outputDirectory)
        }
    }
}

androidComponents.onVariants { variant ->
    // Keep the Kotlin package out of Android Studio's asset roots while bundling the same code.
    val taskName = variant.computeTaskName("sync", "recipeAssets")
    val syncRecipes = tasks.register<SyncRecipeAssets>(taskName) {
        recipes.from(fileTree("src/main/kotlin/com/jet/admob/example/recipes") {
            include("*NativeAd.kt")
        })
    }
    variant.sources.assets?.addGeneratedSourceDirectory(syncRecipes, SyncRecipeAssets::outputDirectory)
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
