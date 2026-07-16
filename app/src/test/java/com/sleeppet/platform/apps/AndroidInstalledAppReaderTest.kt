package com.sleeppet.platform.apps

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidInstalledAppReaderTest {

    @Test
    fun mapsLauncherApps_deduplicatesAndExcludesSleepPet() = runBlocking {
        val reader = AndroidInstalledAppReader(
            ownPackageName = "com.sleeppet",
            loadCandidates = {
                listOf(
                    LauncherAppCandidate("com.zeta", "Zeta"),
                    LauncherAppCandidate("com.sleeppet", "Sleep Pet"),
                    LauncherAppCandidate("com.alpha", "Alpha"),
                    LauncherAppCandidate("com.zeta", "Zeta duplicate"),
                )
            },
        )

        val apps = reader.loadSelectableApps()

        assertEquals(listOf("com.alpha", "com.zeta"), apps.map { it.id })
        assertEquals(listOf("Alpha", "Zeta"), apps.map { it.displayName })
        assertEquals(listOf("com.alpha", "com.zeta"), apps.map { it.iconKey })
        assertTrue(apps.none { it.id == "com.sleeppet" })
    }

    @Test
    fun mapsLauncherApps_usesPackageNameForBlankLabel() = runBlocking {
        val reader = AndroidInstalledAppReader(
            ownPackageName = "com.sleeppet",
            loadCandidates = { listOf(LauncherAppCandidate("com.example", "  ")) },
        )

        val app = reader.loadSelectableApps().single()

        assertEquals("com.example", app.displayName)
    }

    @Test
    fun loadFailure_returnsEmptyList() = runBlocking {
        val reader = AndroidInstalledAppReader(
            ownPackageName = "com.sleeppet",
            loadCandidates = { error("package visibility unavailable") },
        )

        assertTrue(reader.loadSelectableApps().isEmpty())
    }
}
