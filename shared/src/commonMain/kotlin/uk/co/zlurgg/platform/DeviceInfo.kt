package uk.co.zlurgg.platform

import uk.co.zlurgg.harness.DeviceInfo

/**
 * S111 — abstraction #4 of the four the S110 audit named, and one of only two that were GENUINELY
 * per-platform rather than per-stdlib.
 *
 * It goes in the record, so a batch can be read back against the hardware it ran on — the reason
 * S110's cost figure had to be re-measured at all.
 */
expect fun currentDeviceInfo(): DeviceInfo
