import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport

plugins {
    id("jacoco")
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val backendUrl = providers.gradleProperty("backendBaseUrl").orElse("http://127.0.0.1:8080/")

val cuentasUrl = providers.gradleProperty("cuentasBaseUrl").orElse("http://127.0.0.1:8081/")

val releaseStore = providers.environmentVariable("TIOTEC_KEYSTORE")
val releaseStorePassword = providers.environmentVariable("TIOTEC_STORE_PASSWORD")
val releaseKeyAlias = providers.environmentVariable("TIOTEC_KEY_ALIAS")
val releaseKeyPassword = providers.environmentVariable("TIOTEC_KEY_PASSWORD")
val releaseSigningReady = listOf(
    releaseStore, releaseStorePassword, releaseKeyAlias, releaseKeyPassword
).all { !it.orNull.isNullOrBlank() }

android {
    namespace = "com.example.tiotecpreventivo"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        val url = backendUrl.get().trimEnd('/') + "/"
        buildConfigField("String", "BACKEND_BASE_URL", "\"$url\"")
        val cuentas = cuentasUrl.get().trimEnd('/') + "/"
        buildConfigField("String", "CUENTAS_BASE_URL", "\"$cuentas\"")
        manifestPlaceholders["backendCleartext"] =
            (url.startsWith("http://") || cuentas.startsWith("http://")).toString()

        applicationId = "com.example.tiotecpreventivo"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "1.1"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseSigningReady) {
            create("publication") {
                storeFile = rootProject.file(releaseStore.get())
                storePassword = releaseStorePassword.get()
                keyAlias = releaseKeyAlias.get()
                keyPassword = releaseKeyPassword.get()
            }
        }
    }

    buildTypes {
        release {
            if (releaseSigningReady) signingConfig = signingConfigs.getByName("publication")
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

dependencies {
    implementation("androidx.work:work-runtime-ktx:2.12.0")

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")

    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.10.2")

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation("io.coil-kt:coil-compose:2.6.0")

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    testImplementation(libs.junit)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test-jvm:1.9.0")

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

jacoco {
    toolVersion = "0.8.14"
}

val clasesLogicas = layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")
    .map { directorio ->
        directorio.asFileTree.matching {
            include("**/viewmodel/**", "**/data/**/*Repository*.class", "**/data/**/Rol*.class",
                "**/data/**/SesionActiva*.class")
            exclude("**/*UiState*.class", "**/editor/**")
        }
    }
val datosCobertura = layout.buildDirectory.file("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")

tasks.register<JacocoReport>("coberturaLogica") {
    dependsOn("testDebugUnitTest")
    executionData(datosCobertura)
    classDirectories.from(clasesLogicas)
    sourceDirectories.from("src/main/java")
    reports {
        xml.required = true
        html.required = true
    }
}

tasks.register<JacocoCoverageVerification>("verificarCoberturaLogica") {
    dependsOn("coberturaLogica")
    executionData(datosCobertura)
    classDirectories.from(clasesLogicas)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
