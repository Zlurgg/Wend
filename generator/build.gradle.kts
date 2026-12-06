/**
 * S139 — the host generator: `wend-gen`, a JVM application on `:shared` (plan `web-generator-kmp` §2).
 * `./gradlew :generator:installDist` puts it at `generator/build/install/wend-gen/bin/wend-gen`.
 */
plugins {
    alias(libs.plugins.kotlinJvm)
    application
}

application {
    applicationName = "wend-gen"
    mainClass = "uk.co.zlurgg.generator.MainKt"
}

dependencies {
    implementation(projects.shared)
    testImplementation(libs.kotlin.testJunit)
}
