/**
 * S140 — the web page's entry point: js(IR) on `:game-rules` and nothing else (plan `web-generator-kmp` §3b).
 *
 * An executable, because dead-code elimination runs on one, so `tools/check_web_bundle.py` reads what a
 * browser downloads. `WebRules.kt` holds the only `@JsExport`s.
 */
plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

kotlin {
    js {
        browser {
            // A map embeds the Kotlin sources, comments included, and the public repo gets none of that.
            commonWebpackConfig { sourceMaps = false }
        }
        binaries.executable()
    }

    sourceSets {
        jsMain.dependencies {
            implementation(projects.gameRules)
        }
    }
}
