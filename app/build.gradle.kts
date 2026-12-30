plugins {
    alias(libs.plugins.android.application)
}

val releaseStoreFile = providers.environmentVariable("RELEASE_STORE_FILE").orNull
val releaseStorePassword = providers.environmentVariable("RELEASE_STORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("RELEASE_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("RELEASE_KEY_PASSWORD").orNull
val hasReleaseSigning = listOf(
    releaseStoreFile,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword
).all { !it.isNullOrBlank() }

val buildName = providers.environmentVariable("APP_VERSION_NAME").orNull
val buildCode = providers.environmentVariable("APP_VERSION_CODE").orNull
require((buildName == null) == (buildCode == null)) {
    "Set APP_VERSION_NAME and APP_VERSION_CODE together"
}
require(buildName == null || buildName.matches(Regex("""(0|[1-9]\d*)(\.(0|[1-9]\d*)){2}(-[a-z][a-z0-9-]*(\.\d+)+)?"""))) {
    "Expected X.Y.Z or X.Y.Z-channel.N"
}
require(buildCode == null || (buildCode.toIntOrNull() in 1..2100000000 && buildCode.toInt().toString() == buildCode)) {
    "Expected a positive Android version code up to 2100000000"
}

android {
    namespace = "dev.feuscel.lifeisshort"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "dev.feuscel.lifeisshort"
        minSdk = 24
        targetSdk = 37
        versionCode = buildCode?.toInt() ?: 1
        versionName = buildName ?: "0.0.0-local.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // F-Droid rejects the opaque dependency block in signed APKs.
    // Keep dependency information in bundles for Google Play.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = true
    }

    signingConfigs {
        create("release") {
            if (hasReleaseSigning) {
                storeFile = file(checkNotNull(releaseStoreFile))
                storePassword = checkNotNull(releaseStorePassword)
                keyAlias = checkNotNull(releaseKeyAlias)
                keyPassword = checkNotNull(releaseKeyPassword)
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    constraints {
        implementation(libs.androidx.constraintlayout) {
            because("Keep the ConstraintLayout patch update while Material depends on it")
        }
    }
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}

// Lint resolves its own copies outside the plugin and app classpaths.
dependencies.constraints {
    add("androidLintTool", libs.tools.guava)
    add("androidLintTool", libs.tools.commons)
    add("androidLintTool", libs.tools.bcpkix)
    add("androidLintTool", libs.tools.bcprov)
    add("androidLintTool", libs.tools.bcutil)
    add("androidLintTool", "org.apache.httpcomponents:httpclient:4.5.14")
}
