<div align="center">

<img src="androidApp/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="76" height="76" alt="实时公交 Logo" />

# 实时公交 · CzBus

<p align="center">
  <strong>Android 实时公交到站跟踪应用</strong>
</p>

<p align="center">
  <a href="https://github.com/chshch1/Csc-Bus/releases/latest">
    <img src="https://img.shields.io/github/v/release/chshch1/Csc-Bus?label=Release&color=006874&logo=github&style=flat" alt="Release" />
  </a>
  <a href="https://developer.android.com">
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?style=flat&logo=android&logoColor=white" alt="Android" />
  </a>
  <a href="https://kotlinlang.org">
    <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat&logo=kotlin&logoColor=white" alt="Kotlin" />
  </a>
  <a href="https://www.jetbrains.com/compose-multiplatform/">
    <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.12.2-4285F4?style=flat&logo=jetpackcompose&logoColor=white" alt="Compose Multiplatform" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-E91E63?style=flat" alt="License" />
  </a>
</p>

</div>

---

## 📖 项目简介

**实时公交（英文名 CzBus，包名 `com.csc.czbus`）** 是由 [Trackr](https://github.com/Suxiami/Trackr) 改造而来的 Android 公交到站应用。首页直接呈现下一班车的剩余时间和站数，围绕线路、站点、收藏和换乘组织信息，没有开屏广告和信息流。

项目以沧州公交为主要使用场景；实时数据来自车来了、掌上公交等第三方公开接口，按城市选择可用通道。

与上游相比，本仓库的主要调整：

- **只保留 Android**：iOS 目标已移除，ABI 仅构建 `arm64-v8a`，产物只有一个包。
- **改名并重新打包**：中文名「实时公交」，英文名 `CzBus`，包名 `com.csc.czbus`，产物名 `CscBus_v*_release.apk`。
- **内置更新**：检查、下载、校验和安装都在 App 内完成；更新元数据放在本仓库 `release/` 目录，不依赖应用商店。
- **统一首页与详情布局**：附近站点和站点详情采用「方向一行 + 运营时间一行，到站时间右对齐」。

Release 包只出 `arm64-v8a` 一个 APK，约 7 MiB。3D 地图原生库与地图资源在打包阶段排除；路线规划页使用 Compose Canvas 自绘线路示意，不打包地图渲染引擎。

---

## ✨ 功能

### 附近站点与跟踪

- **附近站点**：按距离列出周边站点；每条线路显示方向、运营时间、到站时间和剩余站数。
- **跟踪卡片**：跟踪中的线路显示下一班倒计时和剩余站数，可一键结束；切换页签不丢失跟踪状态。
- **收藏**：线路、站点和换乘路线进入同一收藏列表；可分组、排序和编辑，按上车站展示到站时间。
- **城市切换**：首页标题打开城市列表；切换后收藏按城市分开显示。
- **乘车码**：悬浮按钮打开，随底部页签收起或展开。

### 线路、站点与提醒

- **线路详情**：横排或竖排走向条，标出站序、途经车辆和当前候车站；支持换向、时刻表、收藏、开始跟踪，也可只跟随指定车辆到指定站做下车提醒。
- **站点详情**：多站台切换、地铁换乘标签和途经线路综合到站看板；支持星标收藏。
- **多条线路一起等**：站点详情勾选多条线路后统一轮询；车到站后可确认上了哪辆车。
- **到站提醒**：按时间创建定时提醒，到点自动开始跟踪，接近站点时发送通知。

### 路线规划与搜索

- 输入起点和终点，通过高德公交算路给出换乘方案，并标注最快、少换乘或少走路。
- 规划页用 Compose Canvas 自绘步行与公交折线；未配置 Android Key 时显示纯色背景，不影响搜索与算路。
- 方案可保存为收藏路线，也可以直接跟踪其中一程。
- 搜索支持拼音和汉字模糊匹配；线路按方向显示「始发 → 终点」，区分主线与区间车。

### 系统集成

- **通知**：跟踪进度通知和到站提醒通知；已适配小米设备焦点通知。
- **桌面微件**：Glance 实现，展示收藏站点到站信息，由 WorkManager 周期刷新。
- **长辈版**：单列大字号界面，无底部页签和路线规划；系统字体放大到 2 倍文字时不裁切，按钮不小于 64 dp。
- **主题**：浅色 / 深色跟随系统或手动选择，可切换配色风格与主题色；线路示意随主题切换配色。

### 内置更新

- 在「我的 → 关于」中手动检查更新。
- 更新元数据来自本仓库 `release/update.json`，三个地址互为备份。
- 下载后校验域名白名单、文件完整性、版本代码和签名 / 包名；通过后才拉起系统安装器。

---

## 🏗️ 模块结构

```text
:androidApp          Android 壳：Activity、跟踪服务、通知、桌面微件、定位、更新下载安装、高德 Key 存储
:composeApp          根 Composable：主题、底部页签、长辈版单栈、NavDisplay、Koin 模块装配
:core:designsystem   设计系统：颜色、字体、图标、通用文案
:core:model          纯 Kotlin 领域模型
:core:domain         领域逻辑：到站规则、跟踪状态机、坐标换算
:core:network        Ktor 客户端、车来了 / 掌上公交 / 高德 Web 接口
:core:data           仓库实现、跟踪会话、收藏合并、高德 Key 存储
:core:database       Room（trackr.db）
:core:datastore      DataStore：设置、高德 Key、跟踪会话
:core:navigation     Navigation 3 页面键与返回栈
:core:ui             多个 feature 共用的组件与轮询协调能力
:core:testing        仓库接口 Fake 与测试工具
:feature:bus         附近（首页）
:feature:search      搜索
:feature:stop        站点详情、一起等
:feature:line        线路详情、时刻表
:feature:route       路线规划、路线详情、自绘线路示意
:feature:favorites   收藏编辑、分组与排序
:feature:me          我的、定时提醒、高德 Key、主题设置、关于与更新
:baselineprofile     Baseline Profile 生成器 + Macrobenchmark（连真机测量）
```

架构约定：

- UI 采用单向数据流：ViewModel 暴露 `StateFlow<UiState>`，页面为无状态的 `Screen(state, onEvent)`。
- feature 模块只依赖 `:core:*`，模块之间不互相依赖；跨模块公共组件下沉到 `:core:ui`。
- Android 专有能力（定位、签名、乘车码、焦点通知、更新安装）放在 `:androidApp`。
- 高德 SDK 只出现在 `:feature:route` 的 `androidMain`；`commonMain` 只依赖接口。

---

## 🛠️ 技术栈

| 模块 | 方案 |
| :--- | :--- |
| 语言 | Kotlin 2.4.21、Coroutines、Flow |
| UI | Jetpack Compose、Compose Multiplatform 1.12.2、Material 3 Expressive |
| 导航 | Navigation 3 1.2.0，类型安全页面键，每个页签独立返回栈 |
| 依赖注入 | Koin 4.2.2 |
| 网络 | Ktor 3.6.1（OkHttp 引擎）、Kotlinx Serialization |
| 本地存储 | Room 2.8.5、DataStore Preferences 1.2.1 |
| 桌面微件 | Glance 1.2.0、WorkManager 2.12.0 |
| 定位 / 搜索 / 算路 | 高德一体化包 `3dmap-location-search 11.3.100_loc11.3.101_sea9.8.1`；3D 地图 `.so` 与资源不打包；另有 Web 算路兜底通道 |
| 构建 | Gradle 9.8.2、AGP 9.5.0、Version Catalogs、约定插件、R8 压缩 |
| 性能 | Baseline Profile、Macrobenchmark、Compose 稳定性配置 |
| 测试 | JUnit 4、Robolectric、Turbine、Ktor MockEngine、Jacoco |

---

## 🚀 构建与运行

### 环境要求

- JDK 21；
- Android Studio 最新稳定版；
- Android 8.0（API 26）及以上设备；
- `compileSdk 37` / `targetSdk 36` / `minSdk 26`。

### 常用命令

```bash
# 全量单元测试（不需要真机）
./gradlew test

# 只跑某个模块或测试类
./gradlew :feature:bus:testAndroidHostTest --tests "com.trackr.feature.bus.home.BusHomeViewModelTest"

# 编译并安装 Debug
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug

# 覆盖率报告
./gradlew jacocoTestReport

# 构建 Release
./gradlew :androidApp:assembleRelease
```

### Release 产物

只输出 `arm64-v8a`，不合并 universal APK：

```text
androidApp/build/outputs/apk/release/androidApp-arm64-v8a-release.apk
```

CI 将产物复制为：

```text
CscBus_v<versionName>_release.apk
```

版本规则：

- 本地直接构建默认 `versionName 0.1.13`、`versionCode 21`，可用 `-Ptrackr.versionName` 和 `-Ptrackr.versionCode` 覆盖。
- 推送 `vX.Y.Z` tag 时，CI 将 `versionName` 设为 `X.Y.Z`，`versionCode` 按 `1000000 + X * 10000 + Y * 100 + Z` 计算；例如 `v0.1.0` 对应 `1000100`。
- 构建完成后用 `aapt2 dump badging` 校验产物的 `versionName` / `versionCode`，不一致直接失败。

### CI 工作流

| 工作流 | 触发条件 | 作用 |
| :--- | :--- | :--- |
| `build-apk.yml` | `v*` tag、Release 发布、手动 `workflow_dispatch`；手动可选 release / debug / both | 还原签名材料、构建、`apksigner verify` 校验签名、产物挂到 Release，并触发元数据同步。 |
| `sync-update-metadata.yml` | Release 发布后自动触发，或手动指定 `tag_name` | 将版本元数据写入 `release/update.json`。 |

Release 签名 Secrets：`KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`。缺少任一项时 Release 构建失败，避免产出未签名 APK。

---

## 🔄 内置更新通道

更新检查不经过应用商店。元数据保存在本仓库 `release/` 目录并跟随 `main` 分支，App 依次尝试：

```text
https://raw.githubusercontent.com/chshch1/Csc-Bus/main/release/update.json
https://fastly.jsdelivr.net/gh/chshch1/Csc-Bus@main/release/update.json
https://cdn.jsdelivr.net/gh/chshch1/Csc-Bus@main/release/update.json
```

`update.json` 主要字段：

```json
{
  "versionCode": 1000100,
  "versionName": "0.1.0",
  "minSupportedVersionCode": 1,
  "forceUpdate": false,
  "downloadUrls": {
    "arm64-v8a": "https://github.com/chshch1/Csc-Bus/releases/download/v0.1.0/CscBus_v0.1.0_release.apk"
  },
  "changelog": "取自 Release 正文"
}
```

安装前执行四道校验，任一不通过即中止并提示：

1. 下载地址必须为 HTTPS，且域名属于 `github.com`、`objects.githubusercontent.com`、`raw.githubusercontent.com`、`cdn.jsdelivr.net`、`fastly.jsdelivr.net` 白名单；
2. 文件完整，可按 `Content-Length` 比对；
3. 安装包 `versionCode` 必须大于当前已装版本；
4. 安装包签名摘要和包名必须与当前应用一致，防止被替换为第三方重签包。

> 旧包名 `com.czbus` 与当前 `com.csc.czbus` 包名不同，系统视为两个独立应用，不能覆盖安装，App 内也不会提示升级。需要迁移的用户应从 Releases 手动下载当前 APK；收藏和定时提醒需要重新设置。

发版顺序：推 tag → 等待 `Build APK` 完成并挂载 Release → `Sync Update Metadata` 写入元数据 → 在 App 内检查更新。

---

## 🔑 高德 SDK 与 Key

地点联想、定位和公交算路依赖高德；线路示意由 Compose Canvas 自绘，不使用高德 3D 地图视图。

| 能力 | 实现 | 使用 Key |
| :--- | :--- | :--- |
| 地点输入提示 | Search SDK `Inputtips` | Android 平台 Key |
| 公交算路 | Search SDK `RouteSearch` | Android 平台 Key |
| 算路兜底 | `restapi.amap.com` 公交路径规划接口 | Web 服务 Key |
| 定位 | 系统 `LocationManager` | 不需要 |
| 线路示意 | Compose Canvas 自绘折线、标记和定位点 | 不需要地图视图 Key |

依赖只有一个高德一体化包；3D 地图引擎的 `.so` 和地图资源在 `:androidApp` 打包阶段排除。选择 `11.2.100` 以上版本，是因为该版本起保留的定位 / 搜索原生库按 16 KB 页对齐。

### 两类 Key 严格分开

| Key 类型 | 用途 | 绑定方式 |
| :--- | :--- | :--- |
| Android 平台 Key | 定位、输入提示、公交算路 SDK | 绑定包名 + 签名 SHA-1 |
| Web 服务 Key | `restapi.amap.com` 算路兜底 | 不绑定包名 |

两个槽位分别存储、互不回落。生效优先级：

```text
App 内「我的 → 高德 Key」填写  >  local.properties / 环境变量注入  >  空
```

- 两个 Key 都没有：底栏不显示「路线」页签，其他功能不受影响。
- 只有 Web 服务 Key：路线页可搜索和算路，但显示纯色背景，不画线路示意。
- Android Key 无效或未绑定当前签名：SDK 通道鉴权失败后回落 Web 服务通道，算路不受影响。

### 配置方式

**应用内填写（面向使用者）**：打开「我的 → 高德 Key」，分别填写 Android 平台 Key 和 Web 服务 Key，保存后立即生效，不需要重新编译。首次使用先同意高德隐私说明，之后才初始化 SDK。

**构建时注入（面向自行打包）**：在已被 Git 忽略的 `local.properties` 中填写：

```properties
# Android 平台 Key，绑定包名 + SHA-1
AMAP_ANDROID_KEY=你的 Android 平台 Key
# Web 服务 Key，只用于算路兜底，可选
AMAP_WEB_KEY=你的 Web 服务 Key
```

也可使用同名环境变量。查看注入状态：

```bash
./gradlew amapKeyStatus
```

> 分发版 APK 签名固定、包名为 `com.csc.czbus`；从源码自行编译时签名不同，需要按自己的 SHA-1 另注册 Android Key。Debug 包名带 `.debug` 后缀，需单独配置匹配 Debug 包名和签名 SHA-1 的 Key。

---

## 📌 与上游 Trackr 的差异

| 项目 | 上游 Trackr | 本仓库 |
| :--- | :--- | :--- |
| 应用名 | 追客 / Trackr | 实时公交 / CzBus |
| 包名 | `com.github.u5151561.trackr` | `com.csc.czbus` |
| 平台 | Android + iOS | 仅 Android |
| ABI | 多 ABI | 仅 `arm64-v8a` |
| 产物名 | `trackr-v*` | `CscBus_v*_release.apk` |
| 更新通道 | 上游仓库 `update` 分支 | 本仓库 `release/` 目录（main 分支） |
| 首页与详情页 | ETA 与站数同排 | 方向一行 + 运营时间一行，到站右对齐 |
| 分支 | — | 仅 `main`（代码与更新元数据） |

代码中的 Kotlin 包名仍保留 `com.trackr`，只修改 `applicationId` 与显示名，避免大规模重命名带来额外风险。

---

## ⚠️ 免责声明

项目仅用于学习与技术交流。实时公交数据来自第三方公开接口，请遵守数据提供方服务条款，不要用于商业用途或高频抓取。

## 🤝 致谢

- 上游项目 [Trackr](https://github.com/Suxiami/Trackr)：本项目的基础实现。
- [yulin-bus-activity](https://github.com/misakano7545/yulin-bus-activity)：双平台 API 参考。
- [chelaile-mcp](https://github.com/PeanutSplash/chelaile-mcp)：车来了数据协议与参数参考。
- [BusFleetTracker-GuiYang-Public-Transit](https://github.com/mage802/BusFleetTracker-GuiYang-Public-Transit)：公交数据分析与跟踪实现参考。

定位、地点搜索和公交算路由 [高德开放平台](https://lbs.amap.com/) 提供。

## 📄 许可证

本项目采用 [MIT License](LICENSE)。

## 🌐 友情链接

- [TV-Store](https://github.com/chshch1/TV-Store)：同作者的 Android TV 侧载工具。
- [TV-Launcher](https://github.com/chshch1/TV-Launcher)：同作者的 Android TV 桌面。
- [Csc-TV](https://github.com/chshch1/Csc-TV)：IPTV 播放列表、EPG 节目单与频道台标仓库。
- [LINUX DO](https://linux.do/)：技术交流社区。
