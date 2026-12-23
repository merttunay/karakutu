plugins {
    id("com.android.application")
}

android {
    namespace = "com.merttunay.gece"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.merttunay.gece"
        minSdk = 26
        targetSdk = 37
        versionCode = 20
        versionName = "0.19.0"
    }

    buildTypes {
        release {
            // Mağazaya yüklenmiyor. Aynı anahtar, kurulu deneme sürümünün üstüne güncellenebilmesini sağlıyor.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240205")
}
