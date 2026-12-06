package uk.co.zlurgg.platform

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S119 — **the record must be able to say it is a simulator.**
 *
 * `UIDevice.currentDevice.name` returns the SIMULATED device's name, so all 552 Apple-backend games
 * in the corpus carry `iPhone 17 Pro` and not one ran on a phone — `tools/run_ios_arm.sh` drives
 * `xcrun simctl` throughout. Apple states that *"simulators use the host Mac's model and ML stack for
 * inference"* (WWDC25), so those runs measured the HOST macOS asset on Mac silicon while the record
 * claimed a phone. That made every cost figure in the arc read as a device figure.
 *
 * **This test is only meaningful because of where it runs.** `iosSimulatorArm64Test` executes on a
 * simulator by definition, so the detector must return true here — a test that can be written no
 * other way, and one that fails loudly if the environment variable ever stops being the signal.
 */
class DeviceInfoIOSTest {

    @Test
    fun `the simulator is detected - because this test IS one`() {
        assertTrue(
            isIosSimulator(),
            "iosSimulatorArm64Test runs on a simulator — if this is false the detector is broken " +
                "and the record is free to claim a phone again",
        )
    }

    @Test
    fun `the recorded build says so - in the field that carried the false claim`() {
        val info = currentDeviceInfo()
        assertTrue(
            info.build.endsWith("(Simulator)"),
            "every existing reader prints `build`; a new field would have been ignored by all of " +
                "them (S108, inverted). Got: ${info.build}",
        )
        // The qualifier must not swallow the device name — a reader still needs to know WHICH
        // simulated device, because the simulated device is what the run was configured as.
        assertTrue(info.build.length > "(Simulator)".length, "the device name must survive")
    }

    @Test
    fun `the platform version is left alone`() {
        // `android_version` is a SERIALISED KEY every tool reads (see the actual's own note). The
        // device claim was the false one; the OS string was already true of the runtime, and moving
        // two fields at once would leave neither attributable.
        val v = currentDeviceInfo().androidVersion
        assertTrue(v.startsWith("iOS"), "got: $v")
        assertFalse(v.contains("Simulator"), "the simulator qualifier belongs on `build`, once")
    }
}
