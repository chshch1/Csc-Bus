package com.trackr.data.remote.amap

import android.content.Context
import android.util.Log
import com.amap.api.location.AMapLocationClient
import com.amap.api.services.core.ServiceSettings

/**
 * 高德搜索与定位 SDK 管理器（1.0.10 起不再包含 3D 地图：`libAMapSDK_MAP` 32.9 MB 的 so 已移除，
 * 规划页地图由 `RouteMap` 自绘线路示意替代）。
 *
 * 高德开放平台的两类 Key **互不通用**，必须分开注入：
 * - **Android 平台 Key**：搜索 SDK、定位 SDK 使用，绑定「包名 + 签名 SHA-1」；
 * - **Web 服务 Key**：restapi.amap.com 的 HTTP 接口（公交算路、输入提示）使用，不绑定包名。
 *
 * 同时遵循零密钥泄漏规范：源码中不硬编码任何 Key，仅从
 * `local.properties` / 环境变量 / 用户运行期配置注入。
 */
object AmapSdkManager {
    private const val TAG = "AmapSdkManager"

    @Volatile
    private var isPrivacyInitialized = false

    /** 已成功注入 SDK 的 Key，用于判断运行期改 Key 后是否需要重新注入 */
    @Volatile
    private var appliedKey: String? = null

    @Volatile
    private var lastInitError: String? = null

    /** 构建时注入的 Key（原来直接读 `:androidApp` 的 `BuildConfig.AMAP_*`；第 17 步起由 `MapSdkInitializer` 在启动时传进来） */
    @Volatile
    private var builtInAndroidKey: String = ""

    @Volatile
    private var builtInWebKey: String = ""

    /** 记下构建时的两个 Key（应用启动时调一次；测试可直接设） */
    fun setBuiltInKeys(androidKey: String, webKey: String) {
        builtInAndroidKey = androidKey
        builtInWebKey = webKey
    }

    /**
     * 更新高德定位与搜索 SDK 隐私合规状态（符合工信部合规要求）。
     * 必须在任何 SDK 实例创建之前调用，否则 SDK 会拒绝初始化。
     */
    fun ensurePrivacyCompliance(context: Context) {
        if (!isPrivacyInitialized) {
            synchronized(this) {
                if (!isPrivacyInitialized) {
                    try {
                        ServiceSettings.updatePrivacyShow(context.applicationContext, true, true)
                        ServiceSettings.updatePrivacyAgree(context.applicationContext, true)
                        AMapLocationClient.updatePrivacyShow(context.applicationContext, true, true)
                        AMapLocationClient.updatePrivacyAgree(context.applicationContext, true)
                        isPrivacyInitialized = true
                        Log.d(TAG, "AMap privacy compliance initialized")
                    } catch (e: Throwable) {
                        lastInitError = "高德 SDK 隐私合规初始化失败: ${e.javaClass.simpleName}"
                        Log.e(TAG, "Failed to initialize AMap privacy compliance", e)
                    }
                }
            }
        }
    }

    /**
     * 应用启动时尽早完成「隐私合规 + Key 注入」，
     * 保证界面第一次发起换乘查询 / 定位时 Key 已生效。
     */
    fun initialize(context: Context, androidKey: String?) {
        ensurePrivacyCompliance(context)
        applyApiKey(context, androidKey)
    }

    /**
     * 获取当前生效的高德 **Android 平台** Key。
     * 优先级：运行期用户配置 > 构建时的 Key（BuildConfig.AMAP_ANDROID_KEY）> 空
     */
    fun getEffectiveApiKey(customKey: String?): String {
        val userKey = customKey?.trim().orEmpty()
        if (userKey.isNotEmpty()) {
            return userKey
        }
        return builtInAndroidKey.trim()
    }

    /**
     * 获取当前生效的高德 **Web 服务** Key。
     * 优先级：运行期用户配置 > 构建时的 Key（BuildConfig.AMAP_WEB_KEY）> 空
     */
    fun getEffectiveWebServiceKey(customKey: String?): String {
        val userKey = customKey?.trim().orEmpty()
        if (userKey.isNotEmpty()) {
            return userKey
        }
        return builtInWebKey.trim()
    }

    fun isAndroidKeyConfigured(customKey: String?): Boolean = getEffectiveApiKey(customKey).isNotEmpty()

    fun isWebServiceKeyConfigured(customKey: String?): Boolean =
        getEffectiveWebServiceKey(customKey).isNotEmpty()

    fun getLastInitError(): String? = lastInitError

    /**
     * 动态设置高德 SDK 的 API Key（仅 Android 平台 Key 有效）。
     * @param force 为 true 时即使 Key 未变化也重新注入（用户改 Key / 点重试时使用）
     * @return 是否成功注入有效 Key
     */
    fun applyApiKey(context: Context, customKey: String?, force: Boolean = false): Boolean {
        ensurePrivacyCompliance(context)
        val effectiveKey = getEffectiveApiKey(customKey)
        if (effectiveKey.isEmpty()) {
            // 空 Key 时不再调用 SDK，避免刷屏日志；页面会给出明确提示
            Log.w(TAG, "No valid AMap Android key available")
            return false
        }
        if (!force && effectiveKey == appliedKey) return true
        return try {
            ServiceSettings.getInstance().setApiKey(effectiveKey)
            AMapLocationClient.setApiKey(effectiveKey)
            appliedKey = effectiveKey
            lastInitError = null
            Log.d(TAG, "AMap apiKey applied to search/location SDK")
            true
        } catch (e: Throwable) {
            lastInitError = "高德 SDK Key 注入失败: ${e.javaClass.simpleName}"
            Log.e(TAG, "Failed to set AMap apiKey", e)
            false
        }
    }
}
