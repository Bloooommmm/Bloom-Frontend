import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
}

val localProperties = Properties().apply {
    val propertiesFile = rootProject.file("local.properties")

    if (propertiesFile.exists()) {
        propertiesFile.inputStream().use { load(it) }
    }
}

val useLocalBackend = localProperties
    .getProperty("USE_LOCAL_BACKEND")
    .toBoolean()


val baseUrl: String = localProperties.getProperty("BASE_URL")
    ?: System.getenv("BASE_URL")
    ?: ""

val webClientId: String = localProperties.getProperty("WEB_CLIENT_ID") ?: ""

android {
    namespace = "id.ac.binus.bloommts"
    compileSdk = 36

    defaultConfig {
        applicationId = "id.ac.binus.bloomapp"
        minSdk = 27
        targetSdk = 36
        versionCode = 1
        versionName = "1.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "BLOOM_API_BASE_URL", "\"https://bloom-be.yanzz.dev\"")
        buildConfigField("String", "WEB_CLIENT_ID", "\"${webClientId.replace("\"", "\\\"")}\"")
        buildConfigField("String", "BASE_URL", "\"${baseUrl.replace("\"", "\\\"")}\"")
    }

    flavorDimensions += "environment"
    productFlavors {
        create("mock") {
            dimension = "environment"
            applicationIdSuffix = ".mock"
            versionNameSuffix = "-mock"
        }
        create("remote") {
            dimension = "environment"
        }
    }

    buildTypes {
        debug {
            val isE2E = providers.gradleProperty("bloomE2E")
                .orNull
                .toBoolean()

            if (useLocalBackend || isE2E) {
                buildConfigField(
                    "String",
                    "BLOOM_API_BASE_URL",
                    "\"http://127.0.0.1:3000\""
                )
            }

            val debugKey = System.getenv("BLOOM_CI_DEBUG_KEY")
            if (!debugKey.isNullOrBlank()) {
                signingConfig = signingConfigs.create("ciDebug") {
                    storeFile = file(debugKey)
                    keyAlias = "bloom-ci-debug"
                    storePassword = System.getenv("CI_DEBUG_PASSWORD")
                    keyPassword = storePassword
                }
            }
        }
        release {
            val ciKeystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
            val ciStorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
            val ciKeyAlias = System.getenv("ANDROID_KEY_ALIAS")
            val ciKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")

            if (!ciKeystorePath.isNullOrBlank() && !ciStorePassword.isNullOrBlank() && !ciKeyAlias.isNullOrBlank() && !ciKeyPassword.isNullOrBlank()) {
                signingConfig = signingConfigs.create("ciRelease") {
                    storeFile = file(ciKeystorePath)
                    storePassword = ciStorePassword
                    keyAlias = ciKeyAlias
                    keyPassword = ciKeyPassword
                }
            }

            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

androidComponents {
    beforeVariants(selector().withBuildType("release")) { variant ->
        if (("environment" to "mock") in variant.productFlavors) {
            variant.enable = false
        }
    }
}

tasks.matching { it.name == "processMockDebugGoogleServices" }.configureEach {
    enabled = false
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.navigation.compose)
    add("remoteImplementation", platform("com.google.firebase:firebase-bom:34.6.0"))
    add("remoteImplementation", "com.google.firebase:firebase-auth")
    add("remoteImplementation", "com.google.android.gms:play-services-auth:21.4.0")
    add("remoteImplementation", "org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    testImplementation("org.json:json:20180813")
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation("com.android.volley:volley:1.2.1")
    add("remoteImplementation", "androidx.credentials:credentials:1.3.0")
    add("remoteImplementation", "androidx.credentials:credentials-play-services-auth:1.3.0")
    add("remoteImplementation", "com.google.android.libraries.identity.googleid:googleid:1.1.1")
}