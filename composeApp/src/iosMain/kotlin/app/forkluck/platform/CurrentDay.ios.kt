package app.forkluck.platform

import platform.Foundation.NSDate

actual fun currentEpochDayUtc(): Long =
    (NSDate().timeIntervalSince1970 / 86_400.0).toLong()
