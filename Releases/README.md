# TwinDesk 发布与构建

此目录记录本地化 fork 的构建方式。GitHub **Releases** 页面用于交付经核验的安装包；不要把上游未修改的二进制冒充本 fork 成果，也不要提交 `node_modules`、签名密钥或构建缓存。

## 构建本次修改

| 平台 | 原生构建环境 | 对应工作流 | 产物 |
|---|---|---|---|
| Windows | Windows 10/11 或 Windows Server 构建机 | [Release Windows](../.github/workflows/release-windows.yml) | x64、ARM64 的安装程序与便携程序 |
| macOS | macOS、Xcode 命令行工具 | [Build macOS](../.github/workflows/build-mac.yml) | Apple 芯片和 Intel 的 DMG |
| Linux | Ubuntu，支持对应的 x64 或 ARM64 | [Build Linux](../.github/workflows/build-linux.yml) | AppImage、DEB |
| Android / TV | JDK 21、与项目匹配的 Android SDK 和 Gradle | [Build Android](../.github/workflows/build-android.yml) | Standard、Full、TV 的 APK |
| iPhone / iPad | macOS、Xcode 及 XcodeGen | [Build iOS](../.github/workflows/build-ios.yml) | 供侧载的 IPA |
| Web | 与桌面发行版打包，或从源码部署 | `web/` 由桌面端提供 | 无独立桌面安装包 |

在 fork 的 GitHub Actions 中启用对应工作流。先选择包含此次修改的 `ref`，并把 `tag` 留空，运行后从 Actions 下载构建结果。检查平台、架构、签名、启动及语言切换，再把各包与源码归档附到同一个新发布草稿。已有上游同名版本不应覆盖。无官方证书的 Windows/macOS 包不要标为官方签名包；无兼容签名的 Android APK 不能覆盖官方 APK。iOS 的 IPA 在安装时仍需要签名。

本地 Android 验证指令：

```sh
(cd android && ./gradlew assembleStandardRelease assembleFullRelease)
(cd android-tv && ./gradlew testReleaseUnitTest assembleRelease)
```

TV 的切换检查：首次启动按系统语言显示；从「常规 → 语言」改为另一种语言，确认侧栏、当前页面及重新打开的播放窗口刷新；退出重开确认保留设置；再切回「跟随系统」。同时确认已配对设备的名称、文件名、路径和配对信息没有被翻译。
