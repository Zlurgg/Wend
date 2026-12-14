import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/**
 * S111 — `:shared` stopped being the Compose-Multiplatform template and became THE ENGINE.
 *
 * The template's Compose plugins, deps, `App.kt` and `MainViewController.kt` are gone. Two reasons,
 * and neither is tidiness: Track-B's stated shape is NATIVE front-ends (user, S78-close), so a
 * Compose-Multiplatform iOS screen is the bench's architecture and not the product's; and shipping
 * Skiko inside a static framework a SwiftUI app links is dead weight nothing here would ever call.
 *
 * Nothing referenced this module before today — `androidApp` declared `implementation(projects.shared)`
 * and imported not one symbol from it — so stripping it cost nothing to verify.
 */
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
            // Swift reaches the rules through this framework; without it they arrive under a module prefix or not at all.
            export(projects.gameRules)
        }
    }

    // S137 — F1: the host generator's target. The JVM already runs this module in `androidHostTest`;
    // `jvm()` makes that a real compilation rather than an Android stand-in (plan `web-generator-kmp`).
    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }

    androidLibrary {
        namespace = "uk.co.zlurgg.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        withHostTest {
            // Mirrors androidApp's `unitTests.isReturnDefaultValues = true` (S88). The engine logs,
            // and `Log`'s Android actual is `android.util.Log`, which THROWS "not mocked" on a host
            // JVM. Without this every moved test fails on its first log line rather than its assert.
            isReturnDefaultValues = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            // Explicit, not transitive. On `androidApp` these arrived through ktor's JVM artifacts;
            // a Kotlin/Native target does not reproduce that, and the failure is an unresolved
            // reference in 8,000 lines rather than a dependency error.
            api(projects.gameRules)
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.contentNegotiation)
            implementation(libs.ktor.serialization.kotlinxJson)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        jvmMain.dependencies {
            // S137 — OkHttp, the same engine Android uses, so the generator's fetches go through the
            // app's HTTP stack rather than a second one (matched on one axis is not matched, S112).
            implementation(libs.ktor.client.okhttp)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.testJunit)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            // `runBlocking` is not common. The three moved tests that used it run under `runTest`,
            // which is — and which the tests moving here get to run on iOS as well as the JVM.
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// S111 — `NearPinPortCheck` moved here with the code it checks, and its ENABLING FLAG did not.
// `androidApp` forwards `-DwendPortCheck=1` from Gradle's JVM to the test JVM (S88); without the
// same forwarding the check reads its own gate as absent, prints "skipped", and reports BUILD
// SUCCESSFUL — the silent pass this repo has burned sessions on. Ported verbatim.
tasks.withType<Test>().configureEach {
    System.getProperty("wendPortCheck")?.let { systemProperty("wendPortCheck", it) }
    // S125 — the same forwarding for `LoopTrimCorpusRead`, and for the same reason: without it the
    // read prints "skipped" and the build goes green, which is the failure the paragraph above
    // exists to describe.
    System.getProperty("wendLoopTrimRead")?.let { systemProperty("wendLoopTrimRead", it) }
    // S133 — `WinDiscsRead`: the strong arm's win discs, from the real `landmarksNamedIn`.
    System.getProperty("wendWinDiscs")?.let { systemProperty("wendWinDiscs", it) }
    // The value is a directory, so a changed directory must re-run the read rather than up-to-date it.
    inputs.property("wendWinDiscs", System.getProperty("wendWinDiscs") ?: "")
    // S133 — `TownRedealRead`: the strong arm's town clues re-dealt against its own opener.
    System.getProperty("wendRedeal")?.let { systemProperty("wendRedeal", it) }
    System.getProperty("wendRedealContext")?.let { systemProperty("wendRedealContext", it) }
    inputs.property("wendRedeal", System.getProperty("wendRedeal") ?: "")
    // S133 — `EmphasisStripRead`: the strong arm's texts as the app would display them.
    System.getProperty("wendStripRead")?.let { systemProperty("wendStripRead", it) }
    inputs.property("wendStripRead", System.getProperty("wendStripRead") ?: "")
    // S137 — `HeadlessGameRead` (F4): one captured game through the real wiring, fake writer.
    System.getProperty("wendHeadless")?.let { systemProperty("wendHeadless", it) }
    inputs.property("wendHeadless", System.getProperty("wendHeadless") ?: "")
    // S190 — `ListDayReplay`: a recorded MapKit game's own calls and plan, replayed through today's list arm.
    System.getProperty("wendListReplay")?.let { systemProperty("wendListReplay", it) }
    inputs.property("wendListReplay", System.getProperty("wendListReplay") ?: "")
    // S154 — `MaskWordsCorpusRead`: the word mask over every Apple mask-arm record.
    System.getProperty("wendMaskWords")?.let { systemProperty("wendMaskWords", it) }
    inputs.property("wendMaskWords", System.getProperty("wendMaskWords") ?: "")
    // S157 — `StopCapCorpusRead`: the real `capStopDescription` over every recorded raw description.
    System.getProperty("wendStopCap")?.let { systemProperty("wendStopCap", it) }
    inputs.property("wendStopCap", System.getProperty("wendStopCap") ?: "")
    // S157 — `UpperSplitCorpusRead`: the upper-rung window start and weld over every served unit.
    System.getProperty("wendUpperSplit")?.let { systemProperty("wendUpperSplit", it) }
    inputs.property("wendUpperSplit", System.getProperty("wendUpperSplit") ?: "")
    testLogging { showStandardStreams = true }
}
