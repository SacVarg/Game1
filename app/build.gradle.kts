plugins { id("com.android.application") }
android {
    namespace = "com.sacvarg.neonrush"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.sacvarg.neonrush"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            // Installable CI build; replace with a protected production keystore for store distribution.
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    testOptions { unitTests.isIncludeAndroidResources = false }
}
dependencies { testImplementation("junit:junit:4.13.2") }
