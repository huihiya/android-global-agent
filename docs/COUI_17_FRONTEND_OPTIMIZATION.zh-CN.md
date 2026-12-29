# Agent Lite ColorOS 17 (COUI 17) 前端优化说明

> 项目：`agent-lite`（镜像 `agent-unified/client` 已同步）· 2026-12-24 · 单测 `tests/CouiSpecsTest.java` · 门禁 `tests/elder_ui_guard.py`

## 1. 目标与架构约束

将计然（`IGNGserver/jiran-monitor`）中基于 `COUI-Demo` 规范与 ColorOS 17 真机实采沉淀的 **COUI 17 设计体系**，完整迁移并融合到 `agent-lite` 手机端界面，同时严守本仓库全部工程与无障碍约束：

1. **纯 Java 零第三方依赖**：沿用 `aapt2 → javac --release 11 → d8 → zipalign → apksigner` 命令行工具链，不引入 Gradle、Kotlin、Jetpack Compose 或任何外部 AAR。
2. **严格对齐 COUI-Demo 正常手机比例**：全面移除此前的老年机放大尺寸（18–32sp / 64–96dp），严格采用 `com.itos.coui` 原生字阶（GroupTitle `12sp`、Summary `13sp`、Segmented `14sp`、Body `15sp`、ItemTitle/Button `16sp`、TopBar `18sp`、Title `28sp`）与控件尺寸（按钮 `44dp`、列表行 `48–52dp`、输入框 `48dp`、开关 `44×24dp`、顶栏 `44dp` 圆形悬浮球、弹窗/底抽屉 `40–45dp` 超椭圆、4×2 色板卡片），不写死高度、全部控件 ID 零缺失。
3. **手表形态零改动**：手表布局与 `WatchSettingsActivity` 保持原深色紧凑风格，不引用手机端 COUI/适老化令牌。
4. **悬浮层安全红线零退化**：`OverlayController` 窗口类型（`TYPE_ACCESSIBILITY_OVERLAY`）、防吃点击触摸标志与 `taskActive` 定时器守卫保持不变。
5. **零 root 底线**：不新增或改动任何 root 路径。

## 2. 纯 Java COUI 17 核心引擎（`com.dsh.agentlite.coui`）

| 文件 | 职责 |
|---|---|
| `CouiSpecs.java` | 纯 Java（零 `android.*` 依赖）Token、8 套 WCAG AA 标定 ColorOS 17 精选配色、Oplus G2 `Lp` 超椭圆半角采样算法、`COUISwitch` 1.30x 拉伸曲线与 `CouiPressMotion` 面积/宽高比自适应缩放公式 |
| `CouiSquircleDrawable.java` | 原生 `Canvas` + `Path` 绘制真实 G2 连续超椭圆（卡片 `24dp / w=3.0`、内嵌瓷砖/输入框 `16dp / w=2.5`、弹窗与底抽屉 `36–42dp / w=3.0`、全圆角胶囊 `CouiCapsuleShape`）及 API 30+ `Outline.setPath` 硬件裁切 |
| `CouiPressFeedback.java` | 移植 `CouiPressMotion`：按控件面积与宽高比自适应计算按压缩放（`0.85x–0.97x`）与松手弹性回弹，遵循系统 `ANIMATOR_DURATION_SCALE == 0` 减动效设置 |
| `CouiIndicatorDrawable.java` | 移植计然 `CouiIndicatorIcons`：无底框双色半透明渐变指示图标（设置齿轮、时钟记录、安全锁、隐私盾、记忆星芒、钱包卡片、保活盾牌、三色液滴色板、用量柱状条、显示太阳、互联轨道、快捷瓷砖图标等）与右侧细箭头、4 色叠点预览 |
| `CouiSwitchStyler.java` | 原生 `<Switch>` 套用 ColorOS 17 胶囊轨道 + 柔和阴影纯白滑块，零水波纹且完全兼容 `ui_widget_guard.py` |
| `CouiThemeEngine.java` | 统一管理浅色 / OLED 纯黑深色 / 跟随系统与 8 套精选主题色、悬浮毛玻璃容器、顶部状态栏渐进柔隐层与视图树递归着色 |
| `CouiBottomDock.java` | 1:1 复刻 `COUI-Demo` 底部三段式悬浮胶囊导航栏（左 `52dp` 深浅色一键切换球 + 中 `56dp` 悬浮毛玻璃 3 Tab 胶囊 + 右 `52dp` 主题色语音 FAB 球，键盘弹出自动避让） |

## 3. 逐页改造亮点

- **全局色彩与层次**：浅色默认采用 COUI 17 清爽灰画布 `#F0F1F2` + 纯白无边框 `24dp` G2 超椭圆卡片 `#FFFFFF`；深色采用 ColorOS 17 增强暗色纯黑 OLED `#000000` + `#1A1A1A` 卡片（附细微轮廓高光）+ `#1E1E1E` 浮层表面。全部 8 套主题色经脚本与 JVM 单测校验在浅色与 OLED 深色下均满足 WCAG AA（≥ 4.5:1）。
- **主页（`activity_main.xml` + `MainActivity`）**：
  - 顶部大标题 + 右侧悬浮胶囊「设置」键（配紫色双色渐变齿轮图标）；
  - 状态卡配纯圆形实时状态点 + 无厚框柔和语义胶囊；
  - 语音/打字整合进统一 `24dp` 主操作卡，内置 2×2 ColorOS 17 软灰快捷示例瓷砖与全圆角胶囊「我要说话」「开始/停止」；
  - 「更多功能」4 项收口进单一 `24dp` 分组卡片，配卡片外 `GroupTitle`、无底框双色渐变图标、标题/副文两级字阶、与标题左缘对齐的缩进细分隔线及右侧 `>` 指示。
- **设置页（`activity_settings.xml` + `SettingsActivity`）**：
  - 全页改为外部 `GroupTitle` + `24dp` 分组卡片 + 双色分组头图标 + COUI 胶囊开关；
  - 新增 **ColorOS 17 外观与配色** 卡片：内嵌 COUI 分段选择栏（浅色 / 深色 / 跟随系统）+ 8 套「个性化 → 颜色」四色叠点超椭圆主题色卡片，即时持久化至 `Prefs` 并跨页联动生效。
- **登录页 / 充值页 / 语音召唤底抽屉 / 弹窗与悬浮卡**：
  - 登录页在不新增任何控件 ID 的前提下完整接入 COUI 17 分组卡片与深浅色联动；
  - 充值页动态档位卡升级为 `16dp` G2 内嵌软灰瓷砖与 COUI 次胶囊按钮；
  - 语音召唤页（`AssistActivity`）重构为标准 ColorOS 17 BottomSheet（顶部 `42dp` G2 超椭圆、`36×4dp` 顶部拖把条、`CubicBezier(0.3, 0, 0.1, 1)` 250ms 滑入动画、API 31+ 背景模糊）；
  - `ElderUi` 对话框与 `OverlayController` 手机端介入卡片升级为 `32–36dp` G2 超椭圆表面、COUI 胶囊按钮与按压弹性。

## 4. 直连复用真实 `com.itos.coui` 模块（Gradle + Jetpack Compose，2026-12-26）

为使手机端拥有与 `COUI-Demo` 100% 同源的滚动大标题缩小折叠、AGSL 渐进模糊顶栏、液态玻璃悬浮底栏与 RK4 回弹滚动物理，本分支进一步将真实 `com.itos.coui` 模块直接接入 `agent-lite/`（零 root 基线不变、手表 XML 布局不变、60+ 纯 Java 业务/引擎/无障碍/同步类零改写）：

- **构建配置**：`agent-lite/settings.gradle.kts`、`build.gradle.kts`、`app/build.gradle.kts`、`gradle/libs.versions.toml`（Gradle 9.4.1 / AGP 9.2.1 / Kotlin 2.3.0 / Compose BOM 2026.09.00），`generateAgentLiteConfig` 生成 `DevConfig.java`（强制 `API_KEY = ""`）与 `PinnedCa.java`，`./gradlew :app:assembleDebug` 一键产出 APK。
- **Compose 页面层**（`agent-lite/app/src/main/kotlin/com/dsh/agentlite/`）：
  - `ui/AgentCouiTheme.kt`：首页（Tab 0 `Agent Lite`）使用 `CollapsingTopAppBar` + 常驻 `SearchBar`，上滑时大标题完全淡出消失（对齐 `COUI-Demo` 与 ColorOS 17 系统设置首页），仅保留顶部悬浮毛玻璃搜索栏与 AGSL `useCouiBlur = true` 渐进模糊；二级页使用 `LargeTopAppBar` + `TopAppBarButton` 返回圆球实现 `40sp → 18sp` 弧线折叠；外层包裹 `ProvideCouiMenuBackdrop` 为全应用底部 `45dp` COUI 弹窗提供 Fast Kawase 毛玻璃材质；同步使用 `WindowCompat.getInsetsController` 保障 Android 17 首帧状态栏图标明暗对比。
  - `ui/AgentMainScreen.kt`：3 Tab（`助手` / `功能` / `设置`）`HorizontalPager` + 真实悬浮玻璃 `NavigationBar`（`showSelectionIndicator = false` 无灰块、拖拽跨项触感、左侧深浅色即时切换圆球、右侧主题色/红色焦散语音 FAB、IME/搜索展开自动隐藏）；首页采用适老友好的无术语文案（`我要说话`/`开始帮忙`/`立即停止`）、操作缺项置顶引导、点例句自动回顶提示与纯 `Group`/`Item`/`ItemValue` 卡片语法。
  - `ui/AgentSettingsBody.kt` & `AgentSettingsController.kt`：统一驱动主页设置 Tab 与独立二级 `SettingsActivity`，直接使用 `SegmentedControl`、4×2 四色叠点主题网格、`Switch`（1.3x 拖拽拉伸 + 302 振感）与无边框 `TextField`。
  - `ui/AgentSecondaryScreens.kt` & `ui/AgentCouiHost.kt`：`SettingsActivity`、`LoginActivity`、`PurchaseActivity`、`AssistActivity`（真实 `45dp` `BottomSheet`）与 Java `ComponentActivity` 桥接。
- **真机实测（PLK110 · Android 17 / API 37）**：`adb install -r` 直装通过、崩溃日志为 0，实机截屏验证首页/二级设置页上下滑大标题缩小与 AGSL 渐进模糊、`HorizontalPager` 切页、无灰块悬浮玻璃底栏、即时浅色/OLED 深色切换与底部 45dp Kawase 弹窗全部生效。

## 5. 165Hz 高刷适配、低端设备分层与后端/渲染重构（2026-12-29）

针对一加 15（`PLK110` · `1272×2772` · `165Hz`，单帧预算 `6.06ms`）出现的滚动掉帧与低配设备内存/GPU 压力，完成端到端渲染与后端重构（保持零 root 底线）：

1. **165Hz 物理与刷新率协商**：
   - `CouiScrollPhysics.kt` 最小帧步长从 `8ms`（最高 125Hz）放开至 `3.5ms`（支持 165/240Hz），消除 165Hz 下的阻尼速度抖动；`CouiScrollFlingBehavior.kt` / `CouiOverscrollEffect.kt` 增加空安全刷新率回退。
   - 新增 `DevicePerfProfile.kt`（纯 Android API、零 root），按屏幕峰值刷新率、总内存、CPU 核数与省电模式分为 `HIGH_REFRESH` / `BALANCED` / `LOW_END` 三档，旗舰高刷自动协商 `preferredDisplayModeId` + `preferredRefreshRate`（实测 `PLK110` 窗口锁定 `modeId=5 / 165.0Hz`），设置页新增「性能与刷新率」分段切换（`自动` / `旗舰高刷` / `低配流畅`）。
2. **UI 渲染管线与低端机零着色器降级**：
   - `CouiBackdrop.kt` + `CouiMenuBackdrop.kt` + `Scaffold.kt`：引入显式 `skipRecordWhenIdle` 与跨窗口消费者跟踪，消除无弹窗时的整屏重复离屏录制与 165Hz `onPreDraw` 快照脏写，同时确保 `TopAppBarSurface` 模糊层始终完整录制供 `SearchBar` 采样（对齐官方 ColorOS 17 设置的奶油毛玻璃效果，零文字穿透/反射伪影）。
   - `CouiGradientBlur.kt` 复用未变尺寸/色彩时的 `RenderEffect`（消除 165Hz 每帧重建两次原生 Shader 快照）；`CouiFloatingSurfaces.kt` 缓存静态浮层阴影录制。
   - `AgentCouiIcons.kt` 与 `AgentPaletteGrid` 全面改用 `drawWithCache` 缓存 `Path`/`Brush`/`Stroke`，实现滚动期零逐帧分配；`AgentMainScreen.kt` 将 `SearchBar` 的 `shadowProgress` 拆进独立 `HomeSearchBarSlot` + 5% 量化 `derivedStateOf`，避免滚动逐像素重组父作用域。
   - 新增 `LocalCouiLiveBlurEnabled`：`LOW_END` 档关闭顶栏 AGSL 模糊、搜索栏双胶囊着色器、液态玻璃底栏与 Kawase 弹窗，改用 56dp 轻描边纯色胶囊底栏与纯渐变顶栏，实现零离屏采样、零 AGSL 着色器开销。
3. **后端线程解耦、缓存与低内存保护**：
   - 新增 `AppExecutors.java` 共享低优先级 IO 线程池；`MainActivity`（`refreshA11y` 的 `RootShell` 探测、`A11yGuard.check`、`refreshManageCounts`）、`AgentSettingsController.refreshDynamic`、`A11yGuard`（周期自检降至 15s）全部迁出主线程，彻底消除 500ms–1000ms 主线程卡死。
   - `KeepAliveGuide.guardProcessAlive` 改用 `ActivityManager.getRunningAppProcesses()` + 3s TTL 缓存，替代主线程遍历 `/proc`；`TaskHistory`、`MemoryStore`、`FlowMemory` 统一加 `mtime + length` 内存缓存。
   - 低内存设备（≤4.4GB RAM 或 `低配流畅` 档）跳过冷启动 180MB Whisper 离线模型预加载（改为点语音按需加载）；`AgentEngine.bmpToDataUrl` 与 `afterShot` 立即回收中间 `Bitmap` 并在低内存设备收紧截图上限至 `864px`。
4. **Release R8 压缩与 ART Profile**：
   - `app/build.gradle.kts` 的 `release` 开启 `isMinifyEnabled = true`、`isShrinkResources = true` 与 `app/proguard-rules.pro`（保留 `WhisperAsr` JNI 签名与配置类），APK 体积压缩至 **2.87 MB**。

### 一加 15（PLK110 · 165Hz）真机 `dumpsys gfxinfo` 对比

| 指标 | 优化前（Debug） | 旗舰高刷（165Hz Release） | 低配流畅（零着色器 Release） |
|---|---:|---:|---:|
| 冷启动耗时 | — | **228ms** | **217ms** |
| Janky frames | 5.59%（88/1574） | **1.37%**（19/1382，-75%） | **0.40%**（5/1254，-93%） |
| Janky frames (legacy) | 55.15% | **14.98%**（-73%） | **1.83%**（-97%） |
| 50th / 90th / 95th / 99th | 9 / 16 / 20 / 38 ms | **8 / 10 / 11 / 17 ms** | **5 / 7 / 8 / 10 ms** |
| Slow UI thread | 72 | **7**（-90%） | **2**（-97%） |
| 500ms / 1000ms 主线程停顿 | 1 + 1 | **0 + 0** | **0 + 0** |
| GPU 50th / 90th / 99th | 4 / 6 / 24+ ms | **4 / 5 / 8 ms** | **3 / 4 / 8 ms** |

## 6. 横屏与宽屏响应式适配（2026-12-29）

针对横屏手机（如 `PLK110` 横屏 `2772×1272 / 792dp×363dp`）与宽屏设备完成全链路响应式适配：

- **挖孔全屏无黑边**：`CouiThemeEngine.applySystemBars` 开启 `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS`（API 28–29 回退 `SHORT_EDGES`），画布无缝铺满左侧摄像头挖孔区，内容由 `CouiScaffold` 的 `displayCutout` insets 自动安全避让。
- **无缝原地旋转**：5 个手机 Activity 在 `AndroidManifest.xml` 声明 `configChanges="orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden"`，`AgentCouiTheme` 监听 `LocalConfiguration.current`，横竖屏切换零重建、不丢已输文字/Tab/弹窗、不重编着色器。
- **横屏紧凑顶栏与底栏**：`CollapsingTopAppBar`、`LargeTopAppBar`、`NavigationBar` 与低配纯色底栏在 `screenHeightDp < 480` 时自动收紧展开标题高度与上下边距，显著增加横屏正文可视区；`AgentCouiDialog` 横屏改为居中浮层弹窗（`CouiDialogPlacement.Center`）；`AssistActivity` 底抽屉输入区紧凑化。
- **全 5 页逐行等高对称双栏网格**：在 `CouiPageComponents` 新增 `LocalCouiGroupHorizontalMargin` 与 `LocalCouiGroupFillHeight`，通过 `AgentSymmetricRow`（`IntrinsicSize.Max` + 等高卡片拉伸）确保横屏同一行左右卡片顶边/底边像素级齐平，严格保持 `16dp` 外边距与 `16dp` 栏间距：
  - 首页：第 1 行左「告诉我要做什么」对右「试试点一句（2×2 软灰快捷磁贴）」等高且首屏不遮挡按钮；第 2 行左「助手状态（2 项）」对右「安全放心用（2 项）」完全等高；搜索结果页同步等高双栏；
  - 功能页：第 1 行「任务与记忆（2 项）」对「授权与限制（2 项）」，第 2 行「账号与额度（2 项）」对「检查与帮助（2 项）」，底部通栏「完整设置」；
  - 设置页：第 1 行「外观与主题」对「我的账号」等高，第 2 行「性能与刷新率」对「让助手稳定工作」等高，第 3 行通栏「高级设置」；
  - 登录页 / 充值页：左右主卡片等高齐平，充值状态条通栏置底。



