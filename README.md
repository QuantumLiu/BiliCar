<img src="docs/images/bilicar.svg" width="76" alt="BiliCar" />

# BiliCar · 车机版哔哩哔哩

[下载 Android 车机版 APK](https://github.com/QuantumLiu/BiliCar/releases) · [提交问题](https://github.com/QuantumLiu/BiliCar/issues) · [English](README_EN.md)

**面向宽屏 Android 车机的第三方哔哩哔哩客户端**，基于 [BiliPai](https://github.com/jay3-yy/BiliPai) 开发。当前适配重点是坦克 400 的 Coffee OS 2 横屏中控，参考设备运行 Android 9，分辨率为 2880 × 1080。驾驶人仅可在合法、安全的地点停稳并完成驻车后使用。乘客使用时不得影响驾驶安全。

项目现独立维护于 [QuantumLiu/BiliCar](https://github.com/QuantumLiu/BiliCar)。部分功能使用哔哩哔哩网页版接口。本项目与哔哩哔哩官方及车厂无隶属关系。

[版本更新说明](CHANGELOG.md) · [车机验收清单](docs/TK400-VALIDATION.md) · [V0.9 设计评审稿](output/pdf/TK400-UI-v09.html)

## BiliCar V0.9.2

开屏图标增加留白，避免圆形遮罩裁掉车标。在「设置 → 显示」中可分别开启「全屏居中播放」和「全屏隐藏 Dock 栏（实验）」。两项默认关闭。收起详情和评论后生效，展开后恢复原来的布局。车机系统可能保留 Dock 栏。

### 从 V0.9 及更早版本升级

**升级后请在安全驻车时阅读并确认新版协议。** 协议开头新增车机安全提示与免责声明，说明驾驶人和乘客的使用要求。等红灯、堵车临停或使用辅助驾驶时，驾驶人仍不得观看视频或操作本应用。此次更新沿用原有确认流程，未增加车速检测或播放限制。

从 V0.8 升级的用户还会获得 V0.9 的改进。返回列表时，播放条可直接沿用封面，列表保持原有宽度。首页快速滑动时暂停额外的封面预载，日夜开屏统一使用深色背景。

## 宽屏布局

- 浏览时将 16∶9 内容区靠左或靠右放置，超宽屏另一侧保留黑色区域。可在设置中切换位置和 150%、180%、200% 三档缩放，默认 180%。
- 推荐、热门、动态、收藏共用顶部导航。热门分类固定在导航下方，动态关注列表横排。视频详情可以收起，展开入口随播放控件显示。
- 首次使用时可滚动阅读协议。当前车机调试包未配置 Firebase 项目，已关闭上游应用更新检查。登录、推荐和播放等功能仍需访问哔哩哔哩相关服务。

## 获取与构建

从 [Releases](https://github.com/QuantumLiu/BiliCar/releases) 下载文件名以 `arm64-release.apk` 结尾的安装包，适用于 Android 8.0 及以上的 arm64-v8a 设备。可用同名 `.sha256` 文件校验下载内容。不同车型的安装权限和系统栏行为可能不同。

应用版本为 `0.15.1-tk400.9.2`，版本码为 `700`。V0.9.2 沿用 V0.9.1 的正式签名，可直接覆盖安装正式签名版。调试包与正式包签名不同，无法相互覆盖。

已有旧仓库的本地副本可执行 `git remote set-url origin https://github.com/QuantumLiu/BiliCar.git` 更新远程地址。

准备 Android SDK 和 JDK 21 工具链后，在仓库根目录运行 `./gradlew :app:assembleDebug`，Windows 使用 `gradlew.bat :app:assembleDebug`。arm64-v8a 调试包位于 `app/build/outputs/apk/debug/`。

本分支沿用上游的 GPLv3 许可，感谢原作者和贡献者。下文保留上游项目介绍，其中下载、更新、支持渠道和截图均属于原版 BiliPai，车机版以本节和验收清单为准。

<details>
<summary>展开上游 BiliPai 说明</summary>

基于 Kotlin 与 Jetpack Compose 打造，支持视频、番剧、直播、动态、消息与离线缓存，适配手机、平板与折叠屏。

## 主要功能

| 功能 | 说明 |
| --- | --- |
| 视频播放 | DASH、高清画质、弹幕、手势、倍速、播放记忆、后台播放与画中画 |
| 听视频 | 沉浸式与黑胶模式、歌词、队列、定时关闭、系统媒体控制与 Android Auto |
| 桌面小组件 | 当前标题、播放控制、音频续播，以及稍后再看与搜索快捷入口 |
| 字幕与笔记 | 本地字幕导入导出、样式与时间调整；私有笔记、时间点与 AI 总结草稿 |
| 番剧与直播 | 追番、自适应选集、大屏分栏与横屏布局；直播分区与实时弹幕 |
| 动态与消息 | 关注动态、评论回复、图片预览与私信 |
| 搜索与缓存 | 视频、UP 主与番剧搜索；离线下载、断点续传与本地播放 |
| 外观与布局 | Google Material 3、Miuix、可选液态玻璃与弹性动效、动态取色、首页规则网格与大屏布局 |
| 扩展能力 | 插件、DLNA / Google Cast 投屏、WebDAV 设置备份 |

部分画质需要登录或相应账号权限。外观、播放、弹幕与后台行为可在设置中调整。桌面小组件与车载入口见[系统媒体使用说明](docs/wiki/SYSTEM_MEDIA.md)。

## 界面预览

<div align="center">

**液态玻璃设计，贯穿全局**

截图仅展示部分界面下的液态玻璃效果。

<img src="docs/images/screenshot-glass-1.png" height="400" alt="BiliPai 首页" />
<img src="docs/images/screenshot-glass-2.png" height="400" alt="BiliPai 外观设置" />
<img src="docs/images/screenshot-glass-3.png" height="400" alt="BiliPai 视频详情" />
<img src="docs/images/screenshot-glass-4.png" height="400" alt="BiliPai 搜索" />

</div>

界面随版本、主题和设备尺寸有所不同。

截图之外，应用还提供弹幕轻触快捷操作、竖屏上滑全屏与动态环境光、听视频、AI 总结笔记、字幕导入导出、插件扩展、DLNA / Google Cast 投屏与 WebDAV 设置备份等；部分功能与 Android 版本相关。

## 下载与安装

从 [Telegram 频道](https://t.me/bilipai666) 获取安装包与发布说明，交流反馈可加入 [Telegram 群组](https://t.me/bilipai888/1)。

- 系统要求：Android 8.0+
- 登录方式：TV 扫码、密码、短信验证码或 Cookie 导入
- 安装 APK 时需允许对应来源安装应用

## 插件

内置空降助手、去广告、Anime4K、弹幕增强、夜间护眼、推荐与投屏等插件，并提供多种扩展方式：

- JSON / `.bp` 规则：通过 URL 导入，用于内容过滤与弹幕处理等。
- `.bpx.js` / `.bpx.json` 外部扩展（BPX v2）：运行于独立进程 QuickJS 隔离沙盒（无登录 Cookie、精确域名白名单、连续异常自动熔断），支持视频详情伴侣、快捷菜单、播放器章节/字幕/弹幕轨道、首页透镜、评论净化、评论输入扩展键盘/表情包、内容管线与光学主题八大挂载槽；支持签名订阅源、本地文件、本地 `.zip` 表情包与粘贴源码/预览链接导入。
- `.bilipai.js` 插件：在 QuickJS 沙盒中扩展内容源，支持直播源、影视目录与网页抓取。
- `.bpskin` 皮肤包：导入背景、颜色与部分动效资源，不执行代码。

在插件中心启用“去广告增强”，可在“视频标签屏蔽词”中添加、删除关键词，按视频实际标签过滤首页推荐、搜索结果和详情相关推荐。修改规则后刷新对应列表生效；未配置标签词时不增加标签请求。标签查询会合并同视频请求并限制并发，遇到失败或限流时退避；查询完成后会自动回填当前首页和相关推荐列表，失败或超时时保留未确认命中的视频。

导入第三方扩展前，请审查源码与权限声明。官方插件市场与开发者文档已独立托管于 [BiliPai-Plugins](https://github.com/jay3-yy/BiliPai-Plugins)（默认已验签订阅源：`https://jay3-yy.github.io/BiliPai-Plugins/registry.json`）。仓库内说明见 [外部扩展开发指南](docs-site/reference/spec.md)、[官方扩展食谱](plugins/bpx-cookbook/)、[独立社区源模板](plugins/community-registry/README.md) 与 [传统 JS 插件脚手架](plugins/tools/create-plugin.js)。

## 最近更新

- 去广告增强支持视频标签屏蔽词；推荐卡片按播放尺寸显示「竖屏」标识；动态页可关闭顶部 UP 主头像栏。
- 平板嵌入与全屏播放器共用横屏弹幕样式；播放器新增独立的加载与缓冲提示。
- 短视频返回首页后重新进入时续接未浏览内容；未真实播放不再写入观看历史，返回详情不再停留在封面。
- 评论翻译识别中文回复前缀与中外文混排，中文为主的评论不再出现翻译入口；楼中楼保持滚动位置，点赞状态不再回退。
- 搜索输入单向同步查询，修复光标、选区与输入法组合文字被异步回写重置。
- 全屏切小窗回首页释放方向锁；稍后再看卡片补齐移除操作，Miuix 悬浮底栏磨砂覆盖两种材质。

完整记录见 [CHANGELOG.md](CHANGELOG.md)。

## 构建

构建需要 JDK 21，以及 Android SDK Platform 37.0 和 37.2。

```bash
git clone https://github.com/jay3-yy/BiliPai.git
cd BiliPai
./gradlew :app:assembleDev
```

Miuix 依赖从 GitHub Packages 获取，需在本机 `~/.gradle/gradle.properties` 配置 `gpr.user`、`gpr.key`（或设置 `GITHUB_ACTOR`、`GITHUB_TOKEN`）。APK 输出至 `app/build/outputs/bilipai/dev/`。`app/google-services.json` 为可选配置，缺失时跳过 Firebase。

## 参与贡献

欢迎通过 [Issue](https://github.com/jay3-yy/BiliPai/issues/new/choose) 反馈问题、提出建议，也欢迎提交 [Pull Request](https://github.com/jay3-yy/BiliPai/pulls)，一起完善功能和翻译。

## 致谢

- [Kotlin](https://kotlinlang.org/) — 开发语言与协程
- [Jetpack Compose](https://developer.android.com/jetpack/compose) — 声明式 UI 框架
- [AndroidX Media3](https://github.com/androidx/media) — Media3 / ExoPlayer 播放引擎
- [FFmpeg](https://ffmpeg.org/) — 音频解码
- [Room](https://developer.android.com/training/data-storage/room) / [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) — 本地数据与偏好存储
- [Retrofit](https://github.com/square/retrofit) / [OkHttp](https://github.com/square/okhttp) — 网络请求
- [Coil](https://github.com/coil-kt/coil) — 图片加载
- [Lottie](https://github.com/airbnb/lottie-android) — 矢量动画
- [MaterialKolor](https://github.com/jordond/MaterialKolor) — 动态主题配色
- [Compose Rich Editor](https://github.com/MohamedRejeb/Compose-Rich-Editor) — 富文本编辑
- [DanmakuRenderEngine](https://github.com/bytedance/DanmakuRenderEngine) — 弹幕渲染引擎
- [BiliBili-API-collect](https://github.com/SocialSisterYi/bilibili-API-collect) — B 站 API 文档
- [大肥鱼消除计划](https://github.com/liyupi/dafeiyu-cleaner) — 评论区 AI 挂机账号识别规则
- [BiliFlashDrop](https://github.com/BilibiliSponsorBlock/plugin) — 空降助手社区数据与 API，延续自 [原版 BiliBiliSponsorBlock](https://github.com/hanydd/BilibiliSponsorBlock)
- [Miuix](https://github.com/compose-miuix-ui/miuix) — 界面组件库
- [Haze](https://github.com/chrisbanes/haze) — 毛玻璃效果
- [PiliPlus](https://github.com/bggRGjQaUbCoE/PiliPlus) — 全局应用交互参考
- [Bili Pilot](https://github.com/siwei-yuan/bili-pilot) — CDN 选线参考
- [金标联盟（ITGSA）SharedViewKit](https://gitee.com/itgsa_sharedviewkit/SharedViewDemo) — 视频卡片系统级转场 SDK 与接入参考
- 小米澎湃 OS 系统动效 — 卡片运动参数参考

其余依赖与来源见 [第三方声明](THIRD_PARTY_NOTICES.md)。

## 许可证与声明

本项目采用 [GPLv3](LICENSE)。分发时请遵守许可证，提供对应源代码并保留版权声明。

本项目为非官方客户端，与 BiliBili 无隶属关系。内容版权归对应权利方所有，使用时请遵守相关法律法规与平台规则。登录信息保存在本地；使用统计可在设置中管理。

<div align="center">

<sub>源码版本 0.15.1（693） · 更新于 2026-12-23 · Made by [YangY](https://x.com/YangY_0x00)</sub>

</div>

</details>
