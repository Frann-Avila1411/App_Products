plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.app_products"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.app_products"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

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
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    // Retrofit para peticiones HTTP
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // Gson Converter para mapeo JSON
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    // Vistas: RecyclerView para la lista de productos
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    // Vistas: CardView para mejor apariencia de ítems
    implementation("androidx.cardview:cardview:1.0.0")
}