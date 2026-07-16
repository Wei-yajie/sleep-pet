package com.sleeppet.platform.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.sleeppet.domain.model.SelectableApp
import com.sleeppet.domain.platform.InstalledAppReader

/**
 * Reads launcher-visible applications without requesting QUERY_ALL_PACKAGES.
 *
 * The package name is kept as the stable id and icon key. It is safe to persist
 * and allows a future icon renderer to resolve the current icon on demand;
 * long-lived icon URIs are intentionally not stored.
 */
class AndroidInstalledAppReader(
    private val ownPackageName: String,
    private val loadCandidates: () -> List<LauncherAppCandidate>,
) : InstalledAppReader {

    constructor(context: Context) : this(
        ownPackageName = context.packageName,
        loadCandidates = {
            context.packageManager.queryLauncherAppCandidates()
        },
    )

    override suspend fun loadSelectableApps(): List<SelectableApp> = runCatching {
        mapLauncherAppCandidates(
            candidates = loadCandidates(),
            ownPackageName = ownPackageName,
        )
    }.getOrDefault(emptyList())
}

data class LauncherAppCandidate(
    val packageName: String,
    val displayName: String,
)

internal fun mapLauncherAppCandidates(
    candidates: List<LauncherAppCandidate>,
    ownPackageName: String,
): List<SelectableApp> = candidates
    .asSequence()
    .map { candidate ->
        val packageName = candidate.packageName.trim()
        val displayName = candidate.displayName.trim().ifEmpty { packageName }
        LauncherAppCandidate(packageName = packageName, displayName = displayName)
    }
    .filter { it.packageName.isNotEmpty() && it.packageName != ownPackageName }
    .distinctBy(LauncherAppCandidate::packageName)
    .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.displayName })
    .map { candidate ->
        SelectableApp(
            id = candidate.packageName,
            displayName = candidate.displayName,
            iconKey = candidate.packageName,
            isSelected = false,
        )
    }
    .toList()

@Suppress("DEPRECATION")
private fun PackageManager.queryLauncherAppCandidates(): List<LauncherAppCandidate> {
    val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }

    return queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL).mapNotNull { resolveInfo ->
        val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
        val packageName = activityInfo.packageName ?: return@mapNotNull null
        val displayName = runCatching {
            resolveInfo.loadLabel(this).toString()
        }.getOrDefault(packageName)
        LauncherAppCandidate(packageName = packageName, displayName = displayName)
    }
}
