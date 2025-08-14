import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    // Add the Google services Gradle plugin
    id("com.google.gms.google-services")

    // hilt
    id("kotlin-kapt")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.anik.chatnow"
    compileSdk = 35

    packagingOptions {
        resources {
            excludes += "META-INF/versions/9/previous-compilation-data.bin"
        }
    }

    defaultConfig {
        applicationId = "com.anik.chatnow"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val secretProperties = Properties()
    val secretPropertyFile = File(rootDir, "secret.properties")
    if (secretPropertyFile.exists() && secretPropertyFile.isFile) {
        secretPropertyFile.inputStream().use {
            secretProperties.load(it)
        }

    }

    // Build Config
    android.buildFeatures.buildConfig = true

    buildTypes {
        debug {
            buildConfigField("String", "supabase_url", secretProperties.getProperty("SUPABASE_URL"))
            buildConfigField(
                "String",
                "supabase_anon_key",
                secretProperties.getProperty("SUPABASE_ANON_KEY")
            )
        }

        release {

            buildConfigField("String", "supabase_url", secretProperties.getProperty("SUPABASE_URL"))
            buildConfigField(
                "String",
                "supabase_anon_key",
                secretProperties.getProperty("SUPABASE_ANON_KEY")
            )

            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    // Import the Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:33.12.0"))

    // When using the BoM, don't specify versions in Firebase dependencies
    implementation("com.google.firebase:firebase-analytics")

    // firebase-auth
    implementation("com.google.firebase:firebase-auth")
    // firestore
    implementation("com.google.firebase:firebase-firestore")
    // Firebase Realtime DB
    implementation("com.google.firebase:firebase-database-ktx")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.51.1")
    kapt("com.google.dagger:hilt-compiler:2.51.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // compose navigation
    implementation("androidx.navigation:navigation-compose:2.8.9")

    // CCP
    implementation("com.hbb20:ccp:2.7.3")

    // Coil
    implementation("io.coil-kt:coil-compose:2.5.0")

    // splash
    implementation("androidx.core:core-splashscreen:1.0.1")

    // Icons
    implementation("androidx.compose.material:material-icons-extended:1.7.8")

    // paging
    implementation("androidx.paging:paging-runtime-ktx:3.3.6")
    implementation("androidx.paging:paging-compose:3.3.6")

    // Room
    implementation("androidx.room:room-runtime:2.7.0")
    kapt("androidx.room:room-compiler:2.7.0")
    implementation("androidx.room:room-ktx:2.7.0")
    implementation("androidx.room:room-paging:2.7.0")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

// Allow references to generated code
kapt {
    correctErrorTypes = true
}