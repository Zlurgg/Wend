package uk.co.zlurgg.platform

import android.os.Build
import uk.co.zlurgg.harness.DeviceInfo

actual fun currentDeviceInfo(): DeviceInfo = DeviceInfo(
    model = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
    build = Build.DEVICE ?: "unknown",
    abi = Build.SUPPORTED_ABIS?.firstOrNull() ?: "unknown",
    androidVersion = Build.VERSION.RELEASE ?: "unknown",
)
