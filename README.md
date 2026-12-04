<div align="center">

<img src="androidApp/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="76" height="76" alt="实时公交 Logo" />

# 实时公交 · CzBus

<p align="center">
  <strong>Android 实时公交到站跟踪</strong>
</p>

<p align="center">
  <a href="https://github.com/chshch1/Csc-Bus/releases/latest">
    <img src="https://img.shields.io/github/v/release/chshch1/Csc-Bus?label=Release&color=006874&logo=github&style=flat" alt="Release" />
  </a>
  <a href="https://developer.android.com">
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?style=flat&logo=android&logoColor=white" alt="Android" />
  </a>
  <a href="https://kotlinlang.org">
    <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat&logo=kotlin&logoColor=white" alt="Kotlin" />
  </a>
  <a href="https://www.jetbrains.com/compose-multiplatform/">
    <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.12-4285F4?style=flat&logo=jetpackcompose&logoColor=white" alt="Compose Multiplatform" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-E91E63?style=flat" alt="License" />
  </a>
</p>

</div>

---

## 📖 项目简介

**实时公交（英文名 CzBus）** 是一款只面向 Android 的实时公交到站应用，由 [Trackr](https://github.com/Suxiami/Trackr) 改造而来：把「下一班还有几分钟」放在第一屏，围绕公交线路、站点和换乘组织信息，没有开屏广告，也没有信息流。

当前以沧州公交为主要使用场景，数据来自车来了、掌上公交等第三方公开接口，按城市自动选择可用通道。

与上游相比，这个分支做了几件事：

- **只保留 Android**：iOS 目标已整体移除，ABI 只打 `arm64-v8a`，产物只有一个包。
- **改名与重新签名**：中文名「实时公交」、英文名 `CzBus`、包名 `com.csc.czbus`，产物名 `CZBus_v*_release.apk`。
- **内置更新**：检查、下载、校验、安装都在 App 内完成，更新元数据放在本仓库的 `release/` 目录，不依赖应用商店。
- **首页与详情页统一布局**：附近站点和站点详情都改成「方向一行 + 运营时间一行，到站时间右对齐两行」。

Release 包只出 `arm64-v8a` 一个 APK，当前约 7 MiB；3D 地图原生库与地图资源已在打包阶段排除，路线规划页由 Compose Canvas 自绘线路示意，不打包地图渲染引擎。

---

## ✨ 功能

### 附近（首页）

- **附近站点**：按距离列出周边站点，展开后每条线路两行显示——第一行方向（如「→ 高铁西站」），第二行运营时间（如「06:30–19:10」），右侧到站大字与剩余站数。
- **跟踪卡片**：正在跟踪的线路显示下一班倒计时、剩余站数，可一键「结束」；切换页签不丢状态。
- **收藏**：线路、站点、换乘路线都能收藏，排在同一列表；按上车站展示到站时间，支持分组、排序与编辑。
- **城市切换**：首页标题点开城市列表，切换后收藏按城市分开显示。
- **乘车码**：悬浮按钮打开，跟随底部页签收起 / 展开移动。

### 线路与站点

- **线路详情**：横排或竖排走向条，标出站序、途经车辆与当前候车站；支持换向、时刻表、收藏、开始跟踪，也可以只追某一辆车到指定站做下车提醒。
- **站点详情**：多物理站台切换、地铁换乘标签、途经线路综合到站看板；同样采用「方向 + 运营时间」两行布局，带星标收藏。
- **一起等多条线路**：在站点详情勾选多条线路一起等，等车阶段只发一次站点请求；车到站后可确认「上了哪辆」。
- **到站提醒**：按时间创建定时提醒，到点自动开始跟踪，接近站点时发通知。

### 路线规划

- 输入起终点，用高德公交算路给出换乘方案，按「最快 / 少换乘 / 少走路」标注。
- 规划页用 Compose Canvas 自绘步行与公交折线；未配置 Android Key 时显示纯色背景，不影响搜索与算路。
- 方案可存成收藏路线，也可以直接开始跟踪其中一程。

### 搜索

- 拼音、汉字模糊匹配；线路按方向一行显示「始发 → 终点」，区分主线与区间车。

### 系统集成

- **通知**：常驻跟踪进度通知、到站提醒通知；小米设备适配焦点通知。
- **桌面微件**：Glance 实现，展示收藏站点到站信息，由 WorkManager 周期刷新。
- **长辈版**：单列大字号界面，无底部页签与路线规划；系统字体放到 2 倍文字也不被裁，按钮不小于 64 dp。
- **主题**：浅色 / 深色跟随系统或手动选择，可换配色风格与主题色；线路示意随主题切换配色。

### 内置更新

- 「我的 → 关于」里可手动检查更新。
- 更新元数据来自本仓库 `release/update.json`，三个地址互为备份。
- 下载后校验：域名白名单、文件完整性、`versionCode` 必须大于已装版本、签名与包名必须与已装应用一致，通过后才拉起系统安装器。

---

## 🏗️ 工程结构

```text
:androidApp          Android 壳：Activity、跟踪服务、通知、桌面微件、定位、更新下载与安装、高德 Key 存储
:composeApp          根 Composable：主题、底部页签、长辈版单栈、NavDisplay、Koin 模块装配
:core:designsystem   设计系统：颜色、字体、图标、通用文案
:core:model          领域模型（纯 Kotlin）
:core:domain         领域逻辑：到站规则、跟踪状态机、坐标换算
:core:network        Ktor 客户端、车来了 / 掌上公交 / 高德 Web 接口
:core:data           仓库实现、跟踪会话、收藏合并、高德 Key 各槽
:core:database       Room（trackr.db）
:core:datastore      DataStore：设置、高德 Key、跟踪会话
:core:navigation     Navigation 3 的页面键与返回栈
:core:ui             多个 feature 共用的组件（乘车码、到站样式、轮询协调）
:core:testing        各仓库的 Fake，供单元测试与截图测试使用
:feature:bus         附近（首页）
:feature:search      搜索
:feature:stop        站点详情、一起等
:feature:line        线路详情、时刻表
:feature:route       路线规划、路线详情、自绘线路示意
:feature:favorites   收藏编辑与分组排序
:feature:me          我的、定时提醒、高德 Key、主题设置、关于与更新
```

约定：

- UI 走单向数据流：`ViewModel` 暴露 `StateFlow<UiState>`，页面是无状态的 `Screen(state, onEvent)`。
- 功能模块只依赖 `:core:*`，模块之间不互相依赖；跨模块组件下沉到 `:core:ui`。
- Android 专有能力（定位、签名、乘车码、焦点通知、更新安装）放在 `:androidApp`；高德搜索 / 定位 / 算路 SDK 只出现在 `:feature:route` 的 `androidMain`，`commonMain` 只依赖接口。
- 不同功能的改动分开提交，提交信息沿用 `type(scope): 描述`。

---

## 🛠️ 技术栈

| 模块 | 方案 |
| :--- | :--- |
| 语言 | Kotlin 2.4、Coroutines、Flow |
| UI | Jetpack Compose、Compose Multiplatform 1.12、Material 3 Expressive |
| 导航 | AndroidX Navigation 3（类型安全页面键、每个页签独立返回栈） |
| 依赖注入 | Koin 4.2 |
| 网络 | Ktor 3.6（OkHttp 引擎）、Kotlinx Serialization |
| 本地存储 | Room 2.8（SQLite）、DataStore Preferences |
| 桌面微件 | Glance 1.2、WorkManager |
| 定位 / 搜索 / 算路 | 高德一体化包 `3dmap-location-search 11.3.100_loc11.3.101_sea9.8.1`（3D 地图引擎 so 与资源不打包），另有只走 Web 的算路通道 |
| 构建 | Gradle 9.8、AGP 9.5、Version Catalogs、约定插件、R8 全模式压缩 |
| 性能 | Baseline Profile、Macrobenchmark、Compose 稳定性配置 |
| 测试 | JUnit 4、Robolectric、Turbine、Ktor MockEngine、Jacoco |

---

## 🚀 构建与运行

### 环境要求

- JDK 21
- Android Studio 最新稳定版（支持 AGP 9.5）
- Android 8.0（API 26）及以上设备
- `compileSdk 37` / `targetSdk 36` / `minSdk 26`

### 常用命令

```bash
# 全量单元测试（验收标准，不需要真机）
./gradlew test

# 只跑某个模块 / 某个测试类
./gradlew :feature:bus:testAndroidHostTest --tests "com.trackr.feature.bus.home.BusHomeViewModelTest"

# 编译并安装 Debug
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug

# 覆盖率报告
./gradlew jacocoTestReport
```

### 发布 Release

```bash
./gradlew :androidApp:assembleRelease
```

只出 `arm64-v8a` 一个包，不合并 universal APK：

| 产物 | 大小 |
| :--- | :--- |
| `androidApp/build/outputs/apk/release/androidApp-arm64-v8a-release.apk` | 约 7 MiB（arm64-v8a） |

产物命名与版本号规则：

- 资产名 `CZBus_v<版本>_release.apk`，例如 `CZBus_v0.1.0_release.apk`（`<版本>` 就是 `versionName`）。
- 推 `vX.Y.Z` 这样的 tag 时，CI 会把 `versionName` 设为 `X.Y.Z`，`versionCode` 算成 `1000000 + X*10000 + Y*100 + Z`（`v0.1.0` → `1000100`）。
- 构建完用 `aapt2 dump badging` 读产物比对 `versionName` / `versionCode`，不一致直接失败。

本地构建默认 `versionName 0.1.13` / `versionCode 21`，可用 `-Ptrackr.versionName` / `-Ptrackr.versionCode` 覆盖。

### CI

| 工作流 | 触发 | 作用 |
| :--- | :--- | :--- |
| `build-apk.yml` | 推 `v*` tag、发布 Release、手动 `workflow_dispatch`（可选 release / debug / both） | 还原 keystore、构建、`apksigner verify` 校验签名、产物挂到 Release，并自动触发 `sync-update-metadata.yml` |
| `sync-update-metadata.yml` | Release 发布后自动、手动指定 `tag_name` | 把版本元数据写到 `release/update.json` |

签名材料来自仓库 Secrets：`KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`。缺少任一项时工作流直接失败，避免产出未签名包。

---

## 🔄 内置更新通道

更新检查不经过应用商店，元数据放在本仓库的 **`release/` 目录**（跟着 main 分支走，只存更新元数据 JSON）。

App 内依次尝试三个地址，任一成功即可：

```text
https://raw.githubusercontent.com/chshch1/Csc-Bus/main/release/update.json
https://fastly.jsdelivr.net/gh/chshch1/Csc-Bus@main/release/update.json
https://cdn.jsdelivr.net/gh/chshch1/Csc-Bus@main/release/update.json
```

`update.json` 字段：

```json
{
  "versionCode": 1000100,
  "versionName": "0.1.0",
  "minSupportedVersionCode": 1,
  "forceUpdate": false,
  "downloadUrls": {
    "arm64-v8a": "https://github.com/chshch1/Csc-Bus/releases/download/v0.1.0/CZBus_v0.1.0_release.apk"
  },
  "changelog": "取自 Release 正文本"
}
```

安装前会做四道校验，任一不通过就中止并提示：

1. 下载地址必须是 `https`，且域名在 `github.com`、`objects.githubusercontent.com`、`raw.githubusercontent.com`、`cdn.jsdelivr.net`、`fastly.jsdelivr.net` 白名单内。
2. 文件完整（可按 `Content-Length` 比对）。
3. 安装包 `versionCode` 必须大于当前已装版本。
4. 安装包签名摘要、包名必须与当前应用一致，防止被替换成第三方重签包。

> 旧版 `com.czbus` 与当前 `com.csc.czbus` 包名不同，系统视为两个独立应用，不能覆盖安装，App 内也不会提示升级；需要迁移的用户请从 Releases 手动下载当前 APK 安装，收藏与定时提醒需重新设置。

发版顺序固定为：推 tag → 等 `Build APK` 产出并挂 Release → `Sync Update Metadata` 写元数据 → 打开 App 检查更新应看到新版本。

---

## 🔑 高德 SDK 用法

地点联想、定位与公交算路依赖高德；线路示意由 Compose Canvas 自绘，不使用高德 3D 地图视图。这一节说明项目里怎么用，以及自己构建时怎么配 Key。

### 用到了哪些能力

| 能力 | 实现 | 使用哪个 Key |
| :--- | :--- | :--- |
| 线路示意：方案折线、起终点标记、定位蓝点（Compose Canvas 自绘，不打包 3D 地图引擎） | `RouteMap` | 不需要地图视图 Key |
| 地点输入提示（起点 / 终点联想） | `Inputtips`（search SDK） | Android 平台 Key |
| 公交算路（换乘方案、步行段、票价） | `RouteSearch`（search SDK） | Android 平台 Key |
| 算路兜底 | `restapi.amap.com` 的公交路径规划接口 | Web 服务 Key |
| 定位 | 系统 `LocationManager` | 不需要 |

依赖只有一个一体化包，定位、搜索与公交算路都在里面；3D 地图引擎的 `.so` 与地图资源在 `:androidApp` 打包阶段排除：

```kotlin
amap-search = { group = "com.amap.api", name = "3dmap-location-search", version = "11.3.100_loc11.3.101_sea9.8.1" }
```

它只出现在 `:feature:route` 的 `androidMain` 与 `:androidApp` 的构建配置中，`commonMain` 不引用高德类。选 `11.2.100` 以上是因为从该版本起保留的定位 / 搜索原生库按 16 KB 页对齐，低于它的版本在 16 KB 页大小的新设备上会加载失败。

### 两类 Key 严格分开

| Key 类型 | 用途 | 是否绑定包名 |
| :--- | :--- | :--- |
| Android 平台 Key | 定位、输入提示、公交算路 SDK | 是，绑定包名 + 签名 SHA-1 |
| Web 服务 Key | `restapi.amap.com` 算路兜底 | 否 |

两个槽位分别存储、互不回落（`AmapKeyRepository`），生效优先级相同：

```text
App 内「我的 → 高德 Key」填的  >  local.properties / 环境变量注入的  >  空
```

两个槽都没有时，底栏不显示「路线」页签；只有 Web 服务 Key 时页签显示、能搜索与算路，但不显示自绘线路示意区；只有 Android Key 时线路示意与算路 SDK 通道都可用。

### 配置 Key

**方式一：应用内填写（推荐给使用者）**

打开「我的 → 高德 Key」，分别填 Android 平台 Key 与 Web 服务 Key，保存后立即生效，不需要重新编译。首次使用会先弹高德隐私说明，同意后才初始化 SDK。

**方式二：构建时注入（推荐给自行打包）**

在 `local.properties`（已被 Git 忽略）里写：

```properties
# Android 平台 Key，绑定包名 + SHA-1
AMAP_ANDROID_KEY=你的 Android 平台 Key
# Web 服务 Key，只用于算路兜底，可选
AMAP_WEB_KEY=你的 Web 服务 Key
```

也可以用同名环境变量。查看注入状态：

```bash
./gradlew amapKeyStatus
```

> 本仓库分发的 APK 签名固定、包名 `com.csc.czbus`；自己从源码编译时签名不同，需要按自己的 SHA-1 另注册一个 Key。

### 初始化顺序与降级

初始化固定成这条链：`BuildConfig` 注入 Key → 用户同意隐私说明（`ServiceSettings` / `AMapLocationClient` 一起做合规声明）→ `ServiceSettings` 与 `AMapLocationClient` `setApiKey`。运行期换 Key 会重新注入 SDK Key，线路示意由 Compose 状态驱动重建。

| 情况 | 界面表现 |
| :--- | :--- |
| 两个 Key 都没有 | 底栏不显示「路线」页签，其他功能不受影响 |
| 只有 Web 服务 Key | 路线页可搜索与算路，显示纯色背景，不画线路示意 |
| Android Key 无效或未绑定当前签名 | SDK 通道鉴权失败后自动回落 Web 服务通道，算路不受影响 |
| 未同意隐私说明 | 高德 SDK 调用被拦截，需在 Key 页重新同意隐私说明 |
| x86 / x86_64 模拟器 | 本包只出 `arm64-v8a`，请用真机或 arm 模拟器 |

---

## 📌 与上游的差异一览

| 项 | 上游 Trackr | 本仓库 |
| :--- | :--- | :--- |
| 应用名 | 追客 / Trackr | 实时公交 / CzBus |
| 包名 | `com.github.u5151561.trackr` | `com.csc.czbus` |
| 平台 | Android + iOS | 仅 Android |
| ABI | 多 ABI | 仅 `arm64-v8a` |
| 产物名 | `trackr-v*` | `CZBus_v*_release.apk` |
| 更新通道 | 上游仓库 `update` 分支 | 本仓库 `release/` 目录（main 分支） |
| 首页与详情页 | ETA 与站数同排 | 方向一行 + 运营时间一行，到站右对齐 |
| 分支 | — | 仅 `main`（代码与更新元数据） |

代码里的 Kotlin 包名仍是 `com.trackr`，只改了 `applicationId` 与显示名，避免大规模重命名带来无谓风险。

---

## ⚠️ 免责声明

项目仅用于学习与技术交流。实时公交数据来自第三方公开接口，请遵守数据提供方的服务条款，不要用于商业用途或高频抓取。

---

## 🤝 致谢

- 上游项目 [Trackr](https://github.com/Suxiami/Trackr)：本项目的全部基础实现。
- [yulin-bus-activity](https://github.com/misakano7545/yulin-bus-activity)：双平台 API 参考。
- [chelaile-mcp](https://github.com/PeanutSplash/chelaile-mcp)：车来了数据协议与参数参考。
- [BusFleetTracker-GuiYang-Public-Transit](https://github.com/mage802/BusFleetTracker-GuiYang-Public-Transit)：公交数据分析与跟踪实现参考。

定位、地点搜索与公交算路由 [高德开放平台](https://lbs.amap.com/) 提供。

---

## 📄 许可证

本项目采用 [MIT License](LICENSE)。

---

## 🌐 友情链接

- [LINUX DO](https://linux.do/) —— 真诚分享、友好讨论的技术社区，本项目的交流与反馈也发布于此。
