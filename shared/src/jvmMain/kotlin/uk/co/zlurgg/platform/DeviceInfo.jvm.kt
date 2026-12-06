package uk.co.zlurgg.platform

import uk.co.zlurgg.harness.DeviceInfo

/**
 * S137 — the HOST, named as the host. *A record field that names hardware is a claim about it*
 * (S110 → S119): this one says the generator ran on a Mac's JVM, because it did. `androidVersion`
 * keeps its serialised key for the reason the iOS actual gives; its value is the host OS.
 */
actual fun currentDeviceInfo(): DeviceInfo = DeviceInfo(
    model = "host JVM",
    build = System.getProperty("java.vendor.version") ?: System.getProperty("java.version") ?: "unknown",
    abi = System.getProperty("os.arch") ?: "unknown",
    androidVersion = "${System.getProperty("os.name")} ${System.getProperty("os.version")}",
)
