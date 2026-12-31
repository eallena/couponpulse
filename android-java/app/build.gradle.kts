import java.util.Properties

plugins {
    id("com.android.application")
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use(localProperties::load)
}

val apiUrl = localProperties.getProperty(
    "COUPONPULSE_API_URL",
    providers.gradleProperty("COUPONPULSE_API_URL").orElse("http://10.0.2.2:5000").get()
)
val development = localProperties.getProperty(
    "COUPONPULSE_DEBUG",
    providers.gradleProperty("COUPONPULSE_DEBUG").orElse("false").get()
).toBoolean()

android {
    namespace = "com.couponpulse"
    compileSdk = 35

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.couponpulse"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "API_BASE_URL", "\"$apiUrl\"")
        buildConfigField("boolean", "DEVELOPMENT", development.toString())
    }

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("COUPONPULSE_KEYSTORE_PATH")
            val keystorePassword = System.getenv("COUPONPULSE_KEYSTORE_PASSWORD")
            val keyAlias = System.getenv("COUPONPULSE_KEY_ALIAS")
            val keyPassword = System.getenv("COUPONPULSE_KEY_PASSWORD")
            if (!keystorePath.isNullOrBlank()) {
                storeFile = file(keystorePath)
                storePassword = keystorePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
}
