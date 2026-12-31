plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.a3.cobrosporvoz"
    compileSdk = 35

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        applicationId = "com.a3.cobrosporvoz.test"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "0.2"
    }

    // Release signing is configured only from GitHub Actions secrets.
    // Never store keystore files or passwords in the repository.
    val keystorePath = System.getenv("A3_KEYSTORE_PATH")
    val keystorePassword = System.getenv("A3_KEYSTORE_PASSWORD")
    val keyAliasValue = System.getenv("A3_KEY_ALIAS")
    val keyPasswordValue = System.getenv("A3_KEY_PASSWORD")

    if (!keystorePath.isNullOrBlank() &&
        !keystorePassword.isNullOrBlank() &&
        !keyAliasValue.isNullOrBlank() &&
        !keyPasswordValue.isNullOrBlank()
    ) {
        signingConfigs {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = keystorePassword
                keyAlias = keyAliasValue
                keyPassword = keyPasswordValue
            }
        }
        buildTypes {
            getByName("release") {
                signingConfig = signingConfigs.getByName("release")
                isMinifyEnabled = false
            }
        }
    }
}
