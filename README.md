# <img src="docs/images/bilicar.svg" width="40" alt="" /> BiliCar · Android 车机版哔哩哔哩

**[下载 V0.9.2 车机版 APK（预发布）](https://github.com/QuantumLiu/BiliCar/releases/tag/v0.9.2)** · [全部版本](https://github.com/QuantumLiu/BiliCar/releases) · [更新记录](CHANGELOG.md) · [反馈问题](https://github.com/QuantumLiu/BiliCar/issues) · [English](README_EN.md)

BiliCar 是面向宽屏 Android 车机的第三方哔哩哔哩（Bilibili）客户端。浏览 B 站视频时，可以把导航和列表一起移到屏幕左侧或右侧，播放时可以收起评论，让画面居中。

目前重点适配**坦克 400 的 Coffee OS 2 横屏中控**（Android 9，2880 × 1080）。其他车型的安装权限和系统栏行为可能不同。

> **驾驶人请在合法、安全的地点停稳并完成驻车后使用。** 等红灯、堵车临停或使用辅助驾驶时，驾驶人仍不得观看视频或操作应用。乘客使用时请勿影响驾驶安全。

## 下载与安装

1. 确认车机运行 **Android 8.0 或更高版本**，并支持 `arm64-v8a`。
2. 打开 [V0.9.2 发布页](https://github.com/QuantumLiu/BiliCar/releases/tag/v0.9.2)，在 **Assets** 中下载 `BiliCar-TK400-v0.9.2-arm64-release.apk`。可用同名的 `.apk.sha256` 文件校验，确认无误后在车机上安装 APK。
3. 首次使用或从 V0.9 及更早版本升级时，请在驻车后阅读并确认使用协议。本次协议更新未增加车速检测或播放限制。

V0.9.2 的应用版本为 `0.15.1-tk400.9.2`（版本码 `700`）。签名与 V0.9.1 一致，可直接覆盖安装 V0.9.1 正式签名版。调试包与正式包不能相互覆盖。

## 宽屏怎么设置

打开「设置 → 显示」，按座位和屏幕大小调整布局。

| 选项 | 效果 |
| --- | --- |
| 内容位置 | 将 16∶9 浏览区靠左或靠右放置，另一侧保留黑色区域。 |
| 界面大小 | 可选 150%、180%（默认）或 200%。 |
| 全屏居中播放 | 收起详情和评论后，视频按原比例居中。展开后恢复靠左或靠右。 |
| 全屏隐藏 Dock 栏（实验） | 全屏时请求隐藏系统导航栏，部分车机仍会保留 Dock。 |

两个全屏选项默认关闭，可分别开启。

[车机验收清单](docs/TK400-VALIDATION.md) · [V0.9 界面设计稿](output/pdf/TK400-UI-v09.html)

## 开发与项目来源

车机版独立维护于 <https://github.com/QuantumLiu/BiliCar>。准备好 JDK 21 和 Android SDK 后，在仓库根目录运行 `./gradlew :app:assembleDebug`（Windows 使用 `gradlew.bat :app:assembleDebug`）。调试包输出到 `app/build/outputs/apk/debug/`。

BiliCar 基于 [BiliPai](https://github.com/jay3-yy/BiliPai) 开发，使用 Kotlin 和 Jetpack Compose，沿用 [GPL-3.0](LICENSE) 许可。感谢 YangY 和所有上游贡献者。分发时请保留版权声明并提供对应源代码。参见 [BiliPai 0.15.1 原版说明与致谢](https://github.com/QuantumLiu/BiliCar/blob/2112c06f171851e42af3eef86e564d0c077c859a/README.md)及[第三方声明](THIRD_PARTY_NOTICES.md)。

部分功能使用哔哩哔哩网页版接口。本项目与哔哩哔哩官方及车厂无隶属关系。内容版权归相应权利方所有。
