plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.sleeppet"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.sleeppet"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }

        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    val javaUnitTestClasses = layout.buildDirectory.dir(
        "intermediates/javac/debugUnitTest/compileDebugUnitTestJavaWithJavac/classes",
    )
    val kotlinUnitTestClasses = layout.buildDirectory.dir("tmp/kotlin-classes/debugUnitTest")

    doFirst {
        val asciiTestClasses = layout.buildDirectory.dir("tmp/sleep-pet-test-classes/$name").get().asFile.apply {
            deleteRecursively()
            mkdirs()
        }

        copy {
            from(javaUnitTestClasses)
            from(kotlinUnitTestClasses)
            into(asciiTestClasses)
        }

        testClassesDirs = files(asciiTestClasses)
        classpath = files(asciiTestClasses) + classpath
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.ui.tooling.preview)

    testImplementation(libs.junit)
}
