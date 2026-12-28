plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "pl.okienkowe.lab6"
    compileSdk = 36

    defaultConfig {
        applicationId = "pl.okienkowe.lab6"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation(libs.junit)
}
