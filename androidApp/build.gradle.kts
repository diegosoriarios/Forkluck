import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// Secrets are read from local.properties or the environment at build time and never committed.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.isFile) {
        file.inputStream().use { load(it) }
    }
}

fun secret(propertyKey: String, environmentKey: String): String =
    localProperties.getProperty(propertyKey)
        ?: System.getenv(environmentKey)
        ?: ""

fun kotlinString(value: String): String = buildString {
    append('"')
    for (character in value) {
        when (character) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            else -> append(character)
        }
    }
    append('"')
}

val useRemoteRecipes = (
    localProperties.getProperty("forkluck.remoteRecipes")
        ?: System.getenv("FORKLUCK_REMOTE_RECIPES")
        ?: "false"
    ).toBooleanStrictOrNull() ?: false

// Release workflows stamp these; local builds keep the defaults.
val forkLuckVersionName = providers.gradleProperty("forkluck.versionName").orNull
    ?: System.getenv("FORKLUCK_VERSION_NAME")
    ?: "0.1.0"

val forkLuckVersionCode = (
    providers.gradleProperty("forkluck.versionCode").orNull
        ?: System.getenv("FORKLUCK_VERSION_CODE")
    )?.toIntOrNull() ?: 1

android {
    namespace = "app.forkluck.android"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "app.forkluck"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = forkLuckVersionCode
        versionName = forkLuckVersionName

        buildConfigField(
            "String",
            "SUPABASE_URL",
            kotlinString(secret("supabase.url", "SUPABASE_URL")),
        )
        buildConfigField(
            "String",
            "SUPABASE_ANON_KEY",
            kotlinString(secret("supabase.anonKey", "SUPABASE_ANON_KEY")),
        )
        buildConfigField("boolean", "USE_REMOTE_RECIPES", useRemoteRecipes.toString())
        buildConfigField(
            "String",
            "REVENUECAT_API_KEY",
            kotlinString(secret("revenuecat.apiKey", "REVENUECAT_API_KEY")),
        )
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

tasks.withType<Test>().configureEach {
    systemProperty("roborazzi.test.record", "true")
}

dependencies {
    implementation(project(":composeApp"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(libs.androidx.activity.compose)

    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
}

// The signing script is ignored on purpose; apply it only when it exists locally.
val releaseSigningScript = file("release-signing.gradle.kts")
if (releaseSigningScript.isFile) {
    apply(from = releaseSigningScript)
}
