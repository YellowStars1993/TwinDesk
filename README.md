<p align="center"><img src=".github/assets/icon.png" width="112" alt="TwinDesk 图标"></p>

<h1 align="center">TwinDesk</h1>

<p align="center"><b>让 Mac、Windows、Linux、Android、iPhone 和 iPad 像在同一张桌面上工作。</b></p>
<p align="center">简体中文 · <a href="README.en.md">English</a> · <a href="docs/guide/README.md">上游使用手册</a> · <a href="CHANGELOG.md">更新日志</a></p>

TwinDesk 是免费的开源跨设备工具。用一套键鼠操控多台电脑，在设备之间共享屏幕与声音、剪贴板、文件和摄像头，也可以连接手机进行通知和媒体操作。通常无需注册账号或将内容上传到云端。可用功能取决于平台、系统版本、权限以及对端版本。

## 下载与安装

本 fork 的构建见 [发布页](https://github.com/YellowStars1993/TwinDesk/releases)；没有对应平台或版本时，另见 [上游官方发布](https://github.com/InukaAsith/TwinDesk/releases)，它不包含本 fork 的改动。请核对安装包平台、架构和签名。

| 平台 | 系统要求与安装包 |
| --- | --- |
| Windows | Windows 10 / 11，x64 或 ARM64；下载对应的 `Setup.exe`。便携版（Portable）不需要安装。 |
| macOS | macOS 13 Ventura 或更新版本；Apple 芯片选 arm64，Intel 芯片选 x64。下载 DMG 并拖入「应用程序」。 |
| Linux | 支持 X11 和 Wayland。Debian/Ubuntu 可用 DEB；其他支持的发行版可用 AppImage。选择 x86_64 或 ARM64。 |
| Android | Android 10 或更新版本。一般选标准 APK；完整版含需要单独授权的通知、短信和无障碍功能。 |
| Android TV / Google TV | 使用独立的 TV APK，支持 Android 7.0 或更新版本；屏幕及声音功能需要足够新的 Android System WebView。 |
| iPhone / iPad | 原生客户端要求 iOS / iPadOS 16 或更新版本，侧载 IPA 需要在设备端签名；也可以使用 TwinDesk Web。 |
| 网页 | 在电脑端打开 TwinDesk Web 页面，用浏览器访问它提供的本地地址或扫描二维码。无需安装移动客户端。 |

Mac 上游 Homebrew、Linux APT、Arch 和 NixOS 的安装方式见[英文文档的下载章节](README.en.md#download)。签名不匹配的 APK 无法覆盖同包名的已安装版本；更换版本前请先备份所需数据。不要为不可信的安装包关闭系统保护。

## 切换简体中文与英文

- **Windows、macOS、Linux、Android、iPhone / iPad**：打开「常规（General）」→「语言（Language）」，选择「简体中文」或「English」。
- **TwinDesk Web**：在网页的「常规（General）」→「语言（Language）」切换；浏览器会记住选择。
- **Android TV / Google TV**：用遥控器打开「常规（General）」→「语言（Language）」，选择「简体中文」「English」或「跟随系统」。这是电视端的本地设置，不会同步到电脑。

请重新打开已打开的独立窗口以加载对应语言。系统权限对话框、设备或文件名称、远端传来的诊断内容及更新日志保留原语言。部分系统专用工具和第三方界面不受应用内语言选项控制。

## 快速开始

1. 在要连接的设备上打开 TwinDesk。首次探索时建议先使用同一个可信网络。
2. 打开「连接」查找另一台设备，根据提示发起配对，并核对两边显示的验证码。若发现设备遇到问题，先检查应用是否正在运行，以及系统本地网络权限。
3. 在电脑间共享键鼠时，在屏幕布局中拖动设备，调整屏幕相对位置。鼠标移过边缘即可切换；退出方式和快捷键见电脑端指引。
4. 从对应功能页发起屏幕、文件、剪贴板或声音共享。需要操作另一台设备时，先在对端确认请求并授予该功能所需权限。可以在「连接」中断开或忘记设备。

## 主要功能

- **电脑互联**：键鼠跨屏、窗口迁移、应用窗口、扩展屏和远程屏幕，以及文件、剪贴板、摄像头、声音、麦克风和媒体控制。多设备使用 [Mesh](docs/mesh.md) 管理连接和共享关系。
- **Android**：查看手机屏幕及应用、传输照片和文件、控制远程电脑。在系统及设备允许时可操作短信、来电、通知或摄像头。可用能力因标准版、完整版与系统授权而异；详见 [Android 对端说明](docs/android-peer.md)。
- **iPhone / iPad**：原生应用和 TwinDesk Web 提供不同能力；也可在电脑端使用 AirPlay 接收功能来显示支持的设备屏幕。详细对照见 [iPhone 与 iPad 章节](README.en.md#iphone)。
- **电视**：在电视上播放电脑画面和声音、收发文件，并可在明确开启无障碍服务后让已配对电脑的键鼠控制电视。支持用已配对手机的触控板操控电视。
- **ReZume**：保存工作状态，以便在支持的平台上接着使用；详见 [ReZume](docs/rezume.md)。
- **版本差异**：常规、便携及 Professional（Full KVM）之间的功能与权限不同。按实际需要选择；详见 [Full KVM](docs/full-kvm.md) 和 [功能说明](docs/capabilities.md)。

## 隐私与安全

仅和信任的设备配对。开启屏幕、声音、剪贴板、辅助功能等能力前，确认它们的作用以及对端身份。更多信息见 [隐私说明](PRIVACY.md)、[报告安全问题](SECURITY.md) 和 [连接协议](docs/protocol.md)。

## 构建、发布与贡献

构建步骤与平台限制见 [发布与构建说明](Releases/README.md)。上游安装、工作原理和开发说明保存在 [README.en.md](README.en.md)。有兴趣完善翻译，请查看 [翻译指南](TRANSLATIONS.md)；提交代码前请阅读 [贡献指南](CONTRIBUTING.md)。

本项目遵循 [GPL-3.0](LICENSE)。上游作者及贡献者名单见[英文文档](README.en.md#thanks)，第三方许可见 [THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES)。
