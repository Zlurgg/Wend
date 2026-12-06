import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/**
 * S140 — what the web page may call: scoring, rungs, units, the rung copy (plan `web-generator-kmp` §3a).
 *
 * No ktor, no prompts, no pipeline, so none of them can reach a browser: that is the module boundary's
 * job, and `tools/check_web_bundle.py` reads the bundle to confirm it. `shared` declares `api` on this.
 */
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    iosArm64()
    iosSimulatorArm64()

    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }

    js {
        browser()
    }

    androidLibrary {
        namespace = "uk.co.zlurgg.gamerules"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        withHostTest {
            isReturnDefaultValues = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            // `Landmark` is @Serializable and `GameRecord` serialises it.
            api(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.testJunit)
        }
    }
}

tasks.withType<Test>().configureEach {
    testLogging { showStandardStreams = true }
}
