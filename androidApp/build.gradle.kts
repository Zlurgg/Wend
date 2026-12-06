import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(projects.shared)

    implementation(libs.androidx.activity.compose)

    implementation(libs.compose.foundation)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)


    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.contentNegotiation)
    implementation(libs.ktor.serialization.kotlinxJson)

    // Session 46 (itinerary spike) — the postcard image on the opener screen. Coil 3 for Compose
    // Multiplatform; coil-network-okhttp is auto-detected by the default loader for network URLs.
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // S59 — map-pin + Haversine guess mechanic (see GuessScoring.kt / the map guess surface).
    implementation(libs.maplibre.compose)
    // S104 — the render backend, which 0.15.0 made a separate artifact. `runtimeOnly` because nothing
    // references it from Kotlin: it exists to put libmaplibre-native-c.so in the APK. That is exactly
    // why S103's compile-verified port passed and then crashed — no call site to fail to resolve.
    runtimeOnly(libs.maplibre.runtime.opengl)

    // S110 — the platform-model arm. Gemini Nano via AICore, behind the same PlaceNarrator seam
    // S75 built for exactly this. Bonsai stays in the build: it is the baseline this is measured
    // against, so this is a second implementation, never a replacement.
    implementation(libs.mlkit.genai.prompt)

    testImplementation(libs.kotlin.testJunit)
    testImplementation(libs.junit)
    // S94 — `runTest` + virtual time. The ladder batch launches into `appScope` and delays between
    // guesses; without a test dispatcher a GameSession-level test either sleeps for real or races.
    testImplementation(libs.kotlinx.coroutines.test)
}

android {
    namespace = "uk.co.zlurgg"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    // S73 on-device Bonsai spike — build mainline llama.cpp (CPU, arm64-v8a) from a sibling clone.
    ndkVersion = "28.2.13676358"

    defaultConfig {
        applicationId = "uk.co.zlurgg"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"

        // S73 — arm64-only CPU llama.cpp build. LLAMA_DIR = the sibling ggml-org/llama.cpp clone.
        ndk { abiFilters += "arm64-v8a" }
        externalNativeBuild {
            cmake {
                arguments += "-DLLAMA_DIR=${rootProject.projectDir.parentFile.resolve("llama.cpp").absolutePath}"
                arguments += "-DANDROID_STL=c++_shared"
                arguments += "-DCMAKE_BUILD_TYPE=Release"

                // S74 — Adreno OpenCL GPU tier. OPT IN with -PwendOpencl (default build is pure-CPU,
                // so IDE sync + CPU-only builds need no OpenCL deps). The ICD loader + headers are
                // NDK-cross-compiled to a sibling prefix by androidApp/opencl-setup.sh. Passing
                // OpenCL_INCLUDE_DIR + OpenCL_LIBRARY as cache vars bypasses find_package's search
                // (the NDK toolchain scopes CMAKE_FIND_ROOT_PATH to the sysroot). We FAIL LOUDLY if the
                // flag is set but the prefix is missing — never a silent CPU-only downgrade of a
                // build that asked for GPU.
                if (project.hasProperty("wendOpencl")) {
                    val openclLib = rootProject.projectDir.parentFile
                        .resolve("opencl-android/opencl/lib/libOpenCL.so")
                    if (!openclLib.exists()) error(
                        "-PwendOpencl set but the OpenCL prefix is missing at $openclLib — " +
                            "run androidApp/opencl-setup.sh first (cross-compiles libOpenCL.so for arm64).",
                    )
                    arguments += "-DWEND_OPENCL=ON"
                    arguments += "-DOpenCL_INCLUDE_DIR=${openclLib.parentFile.parentFile.resolve("include").absolutePath}"
                    arguments += "-DOpenCL_LIBRARY=${openclLib.absolutePath}"
                }
            }
        }
    }

    // S73 — the CMake that vendors llama.cpp + the thin JNI wrapper (throwaway spike).
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.31.6"
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        // S73 — extract native libs to disk so ggml_backend_load_all_from_path (GGML_BACKEND_DL)
        // can dlopen the runtime-selected libggml-cpu-*.so variants by path. With the AGP default
        // (extractNativeLibs=false) the .so's live inside the APK, the dir scan finds nothing, and
        // llama model load fails with "no backends are loaded".
        jniLibs {
            useLegacyPackaging = true
            // S74 GPU tier — the Adreno OpenCL driver is a vendor PUBLIC library (libOpenCL.so in
            // /vendor/etc/public.libraries.txt), loaded via the manifest's <uses-native-library>, and
            // libggml-opencl.so's NEEDED libOpenCL.so has to resolve to IT. The exclude existed
            // because LiteRT shipped an 80 KB libOpenCL.so (a Khronos ICD loader) that shadowed the
            // vendor driver in the app lib dir and enumerated zero platforms on a device with no
            // /vendor/etc/OpenCL/vendors manifest.
            //
            // S80 removed LiteRT from the build, so nothing ships a shadowing copy any more and this
            // is now belt-and-braces against a transitive dependency reintroducing one. Kept because
            // the failure it guards is SILENT (a CPU fallback at ~1/3 the speed), not loud.
            if (project.hasProperty("wendOpencl")) {
                excludes += "**/libOpenCL.so"
            }
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // S88 — let `android.util.Log` no-op on the JVM instead of throwing "not mocked".
    //
    // Needed by `NearPinPortCheck`, which runs the REAL fetcher against live Wikidata + Wikipedia to
    // confirm the Kotlin returns the same pins as `near_pin.py`. That check has to exercise the
    // shipped class rather than a re-implementation, and the shipped class logs — which is the whole
    // reason a port-check is worth anything ([[feedback-verify-the-control-is-held]]).
    //
    // The trade is that any other android.* call in a unit test now returns a default rather than
    // failing loudly. Acceptable here: this module's tests are pure functions plus this one
    // integration check, and the bar is set by lifespan ([[feedback-engineering-bar]]).
    testOptions {
        unitTests.isReturnDefaultValues = true
        // `-DwendPortCheck=1` lands on Gradle's JVM, not the test JVM, so forward it explicitly or
        // the check silently skips and reports BUILD SUCCESSFUL — the same shape of quiet pass this
        // whole session has been finding.
        unitTests.all { test ->
            System.getProperty("wendPortCheck")?.let { test.systemProperty("wendPortCheck", it) }
            test.testLogging { showStandardStreams = true }
        }
    }
}