package com.sleeppet.demo.apps

import com.sleeppet.domain.platform.ForegroundAppReader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DemoForegroundAppReader : ForegroundAppReader {
    private val foregroundAppIdState = MutableStateFlow<String?>(null)

    val foregroundAppId = foregroundAppIdState.asStateFlow()

    override suspend fun currentForegroundAppId(): String? = foregroundAppIdState.value

    fun setForegroundAppId(appId: String?) {
        foregroundAppIdState.value = appId
    }
}
