package com.treasure.xuper

import android.app.Application
import com.treasure.basic.AppBridge
import com.treasure.basic.AppConfig
import com.treasure.basic.AppEnvironment
import com.treasure.basic.AppInitializer
import com.treasure.basic.EnvManager

class XuperApplication : Application(), AppConfig {

    override fun onCreate() {
        super.onCreate()
        EnvManager.init(this, AppEnvProvider(this, AppEnvironment.PROD))
        AppInitializer.init(this)
        AppConfig.VERSION_NAME = BuildConfig.VERSION_NAME
        AppConfig.isDebug = BuildConfig.DEBUG
        AppConfig.userSourceType = 1
        AppBridge.config = this
    }

    override fun processBusinessInit() {
        // 当前保持最小初始化；后续隐私合规或业务初始化在这里补充。
    }
}
