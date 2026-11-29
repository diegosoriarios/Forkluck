package app.forkluck.platform

actual fun currentEpochDayUtc(): Long = System.currentTimeMillis() / 86_400_000L
