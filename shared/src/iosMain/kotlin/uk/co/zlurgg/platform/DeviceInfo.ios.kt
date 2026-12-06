package uk.co.zlurgg.platform

import platform.Foundation.NSProcessInfo
import platform.UIKit.UIDevice
import uk.co.zlurgg.harness.DeviceInfo

/**
 * S119 — **is this a simulator?** `UIDevice.currentDevice.name` returns the SIMULATED device's name,
 * so every Apple record in the corpus — all 552 of them — says `iPhone 17 Pro` and **not one of them
 * ran on a phone**: `tools/run_ios_arm.sh` drives `xcrun simctl` throughout.
 *
 * That is S110's rule one field over. *A UI label that names a model is a claim about the model* ⇒
 * **a record field that names a DEVICE is a claim about the hardware**, and this one was false while
 * being read as a cost and thermal baseline.
 *
 * `SIMULATOR_DEVICE_NAME` is set in the process environment by CoreSimulator and by nothing else, so
 * it answers at RUNTIME rather than at compile time — which is the right axis, because the failure
 * being fixed is a record written at runtime claiming hardware it never touched.
 */
internal fun isIosSimulator(): Boolean =
    NSProcessInfo.processInfo.environment["SIMULATOR_DEVICE_NAME"] != null

/**
 * `androidVersion` keeps its name — it is a SERIALISED KEY (`android_version`) that every tool in
 * `tools/` and every record since S13b reads. Renaming it to something honest would silently break
 * `read_ladder.py` and orphan the corpus; the value says what platform it is, which is the part a
 * reader needs. Track-B can rename the key once, deliberately, with the readers.
 */
actual fun currentDeviceInfo(): DeviceInfo = DeviceInfo(
    model = UIDevice.currentDevice.model,
    // S119 — the qualifier goes in `build`, the field that carried the false claim, rather than in a
    // NEW field: every existing reader already prints `build` and none would have been taught to
    // read an addition (S108, inverted). The value becomes honest; the schema does not move.
    build = UIDevice.currentDevice.name + if (isIosSimulator()) " (Simulator)" else "",
    abi = "arm64",
    androidVersion = "${UIDevice.currentDevice.systemName} ${UIDevice.currentDevice.systemVersion}",
)
