import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room3)
}

// Source unique de la version : fichier VERSION à la racine (ex. 0.1.0).
val appVersionName: String = providers
    .fileContents(rootProject.layout.projectDirectory.file("VERSION"))
    .asText.get().trim()

// versionCode : numéro de run GitHub Actions (toujours croissant), 1 en local.
val appVersionCode: Int = providers.environmentVariable("GITHUB_RUN_NUMBER")
    .orNull?.toIntOrNull() ?: 1

// Signature release depuis l'environnement ; absente => APK release non signé.
val envKeystoreFile: String? = providers.environmentVariable("KEYSTORE_FILE").orNull
val envKeystorePassword: String? = providers.environmentVariable("KEYSTORE_PASSWORD").orNull
val envKeyAlias: String? = providers.environmentVariable("KEY_ALIAS").orNull
val envKeyPassword: String? = providers.environmentVariable("KEY_PASSWORD").orNull
val hasReleaseSigning = listOf(envKeystoreFile, envKeystorePassword, envKeyAlias, envKeyPassword)
    .all { !it.isNullOrBlank() }

android {
    namespace = "com.karelisio.kalisto"
    // compileSdk 37.2 : exigé par les dernières AndroidX stables (Compose 1.13 demande
    // au moins 37.1 ; core 1.19, lifecycle 2.11, navigation 2.10 demandent 37).
    // Le comportement à l'exécution reste piloté par targetSdk = 36.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.karelisio.kalisto"
        minSdk = 26
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(envKeystoreFile!!)
                storePassword = envKeystorePassword
                keyAlias = envKeyAlias
                keyPassword = envKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = if (hasReleaseSigning) signingConfigs.getByName("release") else null
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Appli uniquement en français : on ne garde pas les traductions des bibliothèques.
    androidResources {
        localeFilters += listOf("fr")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Distribution hors Play Store : pas de bloc de dépendances chiffré par Google.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    testOptions {
        // Robolectric : ressources, manifeste et assets fusionnés disponibles dans les tests JVM.
        unitTests.isIncludeAndroidResources = true
        unitTests.all { test ->
            // Régénère les goldens écrits par Kotlin : -Pkalisto.updateGolden=true
            test.systemProperty(
                "kalisto.updateGolden",
                providers.gradleProperty("kalisto.updateGolden").getOrElse("false"),
            )
        }
    }
}

/**
 * CHANGELOG.md du dépôt embarqué en asset (feuille « ✨ Nouveautés ») : copié dans un dossier
 * généré, ajouté aux assets de chaque variante (pas de copie à maintenir à la main).
 */
abstract class CopyChangelogAsset : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val changelog: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        val dir = outputDir.get().asFile
        dir.mkdirs()
        changelog.get().asFile.copyTo(dir.resolve("CHANGELOG.md"), overwrite = true)
    }
}

val copyChangelogAsset = tasks.register<CopyChangelogAsset>("copyChangelogAsset") {
    changelog.set(rootProject.layout.projectDirectory.file("CHANGELOG.md"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(copyChangelogAsset, CopyChangelogAsset::outputDir)
    }
}

// Schémas Room exportés (commités) : base des futures migrations testées.
room3 {
    schemaDirectory("$projectDir/schemas")
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.core)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.room3.runtime)
    ksp(libs.androidx.room3.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.reorderable)
    implementation(libs.vico.compose.m3)
    implementation(libs.androidx.health.connect.client)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    implementation(libs.androidx.work.runtime)

    debugImplementation(libs.androidx.compose.ui.tooling)
    // Activité hôte des tests Compose (manifeste de debug seulement).
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(composeBom)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
}
