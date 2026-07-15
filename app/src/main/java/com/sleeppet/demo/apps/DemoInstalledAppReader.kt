package com.sleeppet.demo.apps

import com.sleeppet.domain.model.SelectableApp
import com.sleeppet.domain.platform.InstalledAppReader

class DemoInstalledAppReader(
    private val apps: List<SelectableApp> = defaultDemoApps,
) : InstalledAppReader {
    override suspend fun loadSelectableApps(): List<SelectableApp> = apps

    private companion object {
        val defaultDemoApps = listOf(
            SelectableApp("douyin", "抖音", "video", false),
            SelectableApp("xiaohongshu", "小红书", "social", false),
            SelectableApp("bilibili", "哔哩哔哩", "video", false),
            SelectableApp("youtube", "YouTube", "video", false),
            SelectableApp("instagram", "Instagram", "social", false),
            SelectableApp("game", "游戏", "game", false),
        )
    }
}
