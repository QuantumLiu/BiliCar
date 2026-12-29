# <img src="docs/images/bilicar.svg" width="40" alt="" /> BiliCar · Bilibili for Android head units

**[Download the V0.9.2 APK (pre-release)](https://github.com/QuantumLiu/BiliCar/releases/tag/v0.9.2)** · [All releases](https://github.com/QuantumLiu/BiliCar/releases) · [Changelog (Chinese)](CHANGELOG.md) · [Report an issue](https://github.com/QuantumLiu/BiliCar/issues) · [中文说明](README.md)

BiliCar is an unofficial Bilibili client for widescreen Android head units. Move the navigation and video list together to either side of the screen. During playback, you can center the video when the comments panel is closed.

The primary target is the **Tank 400 running Coffee OS 2** (Android 9, 2880 × 1080). Installation permissions and system bars vary by vehicle.

> **Drivers may use BiliCar only when safely and legally parked.** Do not watch videos or operate the app while waiting at lights, stopped in traffic or using driver assistance. Passengers must avoid distracting the driver.

## Download and install

1. Check that the head unit runs **Android 8.0 or later** and supports `arm64-v8a`.
2. Under [V0.9.2 release assets](https://github.com/QuantumLiu/BiliCar/releases/tag/v0.9.2), download `BiliCar-TK400-v0.9.2-arm64-release.apk`. Use the matching `.apk.sha256` file to verify the download before installing the APK.
3. On first launch or after upgrading from V0.9 or earlier, review and accept the terms while parked. The updated terms did not introduce speed detection or playback restrictions.

V0.9.2 (`0.15.1-tk400.9.2`, build `700`) uses the same signing certificate as V0.9.1. You can install it over the signed V0.9.1 release. Debug and release builds cannot replace each other.

## Widescreen settings

Open **Settings → Display** (设置 → 显示) to adjust the layout.

| Option | Behavior |
| --- | --- |
| Content position | Align the 16:9 browsing pane to the left or right. The unused area stays black. |
| Interface scale | Choose 150%, 180% (default) or 200%. |
| Center fullscreen video | Collapse details and comments to center the video at its original aspect ratio. Expand the panel to restore the side alignment. |
| Hide the Dock in fullscreen (experimental) | Ask the system to hide its navigation bar. Some head units keep it visible. |

Both fullscreen options default to off and work independently. See the [vehicle checklist](docs/TK400-VALIDATION.md) and [V0.9 design preview](output/pdf/TK400-UI-v09.html) in Chinese.

## Development and credits

BiliCar is maintained independently at <https://github.com/QuantumLiu/BiliCar>. With JDK 21 and the Android SDK installed, run `./gradlew :app:assembleDebug` from the repository root (`gradlew.bat :app:assembleDebug` on Windows). The debug APK is in `app/build/outputs/apk/debug/`.

BiliCar is based on [BiliPai](https://github.com/jay3-yy/BiliPai), uses Kotlin and Jetpack Compose, and retains the [GPL-3.0](LICENSE) license. Thanks to YangY and all upstream contributors. Preserve copyright notices and provide the corresponding source code when distributing the app. See the [original BiliPai 0.15.1 documentation and credits](https://github.com/QuantumLiu/BiliCar/blob/2112c06f171851e42af3eef86e564d0c077c859a/README_EN.md) and [third-party notices](THIRD_PARTY_NOTICES.md).

Some features use Bilibili web APIs. BiliCar is independent of Bilibili and vehicle manufacturers. Content belongs to its respective rights holders.
