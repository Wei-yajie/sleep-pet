package com.sleeppet.domain.setup

fun formatSleepGuardTime(minutesFromMidnight: Int): String {
    val normalized = minutesFromMidnight.coerceIn(0, 23 * 60 + 59)
    return "%02d:%02d".format(normalized / 60, normalized % 60)
}
