![FinBar 摸鱼条，轻轻一划，小鱼出海](docs/cover.png)

<div align="center">

# 摸鱼条 · FinBar

**给 HyperOS 的手势线一点弹性。按住会收缩，松开会回弹，读到下一段时它已悄悄隐去。**

[![Release](https://img.shields.io/github/v/release/Zenith-Angle/FinBar?style=flat-square&color=2856df)](https://github.com/Zenith-Angle/FinBar/releases/latest)
![Android 16](https://img.shields.io/badge/Android-16-00786A?style=flat-square)
![HyperOS 3](https://img.shields.io/badge/HyperOS-3-2856df?style=flat-square)
[![MIT](https://img.shields.io/badge/license-MIT-162860?style=flat-square)](LICENSE)

[**下载签名 APK**](https://github.com/Zenith-Angle/FinBar/releases/latest)　·　[安装与恢复](#安装与恢复)　·　[反馈问题](https://github.com/Zenith-Angle/FinBar/issues)　·　[English](docs/English.md)

</div>

## 机型与兼容性

**小米 14 国行已通过真机实测** · HyperOS 3（`OS3.0.305.0.WNCCNXM`）· Android 16 · LSPosed

在这台手机上，我们验证了四套预设、宽度和厚度实时调节、底边唤醒、深浅配色切换和拖动回弹。使用「浪花」预设时，拖动会让手势线从 336 像素收缩到 290 像素，松手后恢复原宽。

| 设备 | 适配情况 |
| --- | --- |
| 小米 14（`houji`）· Android 16 | v1.1.0 开放系统手势线定制，实测版本见上 |
| 其他搭载 HyperOS 3 / Android 16 的小米、Redmi 手机 | 若沿用相同的手势线绘制和触控接口，预计可移植。v1.1.0 仅可体验应用内预览 |

想了解自己的机型能否适配？欢迎在 [Issues](https://github.com/Zenith-Angle/FinBar/issues) 留下机型、设备代号和完整系统版本。当前版本会[检查设备代号和 Android 版本](https://github.com/Zenith-Angle/FinBar/blob/v1.1.0/src/LineFit.java#L33-L43)，其他机型暂时无需勾选 LSPosed 作用域。

## 从一条线开始

打开摸鱼条，按住海面往右拉，再松手。换到「浪花」，重复一次。喜欢第二次的弹性，却觉得蓝色太显眼？保留手感，到「配色」换回自动，再把它存成自己的方案。

![Android 16 模拟器实拍，三张面板分别展示外观、夜间手感和配色](docs/panel.png)

*图为 Android 16 模拟器上的面板。海面上的横条供预览，系统效果请在「进入全屏试色」中看屏幕最底边。*

| 预设 | 宽 × 厚 | 松手之后 | 适合 |
| --- | --- | --- | --- |
| **经典** | 134 × 5 dp | 1.75 秒后淡出 | 从这里开始 |
| **灵动** | 134 × 5 dp | 底边唤醒，轻柔回弹 | 喜欢 iPhone 式低存在感 |
| **浪花** | 112 × 6 dp | 远距离跟随，闲时留 15% | 喜欢有弹性的小动作 |
| **极简** | 96 × 3.5 dp | 0.9 秒后淡出，关闭位移 | 安静阅读 |

### 15 个调节项，5 个本地方案位

- **外观**　宽度、厚度、底部距离、圆角、不透明度。实际绘制会根据系统导航区域收窄，避免切掉两端。
- **手感**　左右跟随、上滑高度、按压收缩、回弹力度。切换应用与返回桌面的手势判定仍交给系统。
- **显隐**　触屏或仅底边唤醒、停留时间、淡出时长、静置可见度、显现时长。把静置可见度调到 100% 可常显。
- **配色**　自动、海盐、落日、鸢尾、薄荷、纯黑、纯白。前五组按背景亮度切换，最后两组固定。
- **保存与恢复**　当前参数自动保存。可以给五个方案分别命名，点「撤销」切回上一步，点「经典」恢复默认参数。

## 安装与恢复

1. 在 [Releases](https://github.com/Zenith-Angle/FinBar/releases/latest) 下载 APK。调整系统界面前，请先确认自己有可用的模块停用或恢复方式。
2. 安装后在 LSPosed 中启用「摸鱼条」，作用域仅选主用户的 **系统界面**（`com.android.systemui`）。
3. 打开全面屏手势，保留手势提示线。关闭其他强制隐藏、重绘或改色手势线的选项。首次安装或升级后重启手机。
4. 打开摸鱼条，选择一套预设。看到「系统已同步」说明 SystemUI 已接收参数。正常调节无需重启。

<details>
<summary><b>只有预览、横条消失或效果不符合预期？</b></summary>

先确认设备代号、Android 版本、作用域和系统提示线开关。用「经典」配合全屏试色页，轻触切换深浅背景。若使用「灵动」或「极简」，请从屏幕底边触摸唤醒。纯黑和纯白在同色背景上可能看不清。

FinBar 沿用系统导航区域，不修改应用底部占位。全面屏视频主动隐藏导航视图时，横条也会隐藏。预览区与真实导航区域的可移动范围可能不同。

如需恢复，停用模块后重启。若系统界面异常且已有可用的 ADB 授权，可在已选定目标设备后卸载模块，再重启。

```sh
adb -s SERIAL shell pm uninstall --user 0 local.ui.linefit
```

</details>

## 实现和隐私

[面板](src/Panel.java) 把参数保存在本机。[系统端](src/LineFit.java) 从已有触控回调计算位移，在原有手势线视图内绘制。自动配色使用系统合成器提供的区域亮度值。模块不存储屏幕画面、触摸轨迹或应用内容。

APK 无联网权限。模块加载后在高权限系统进程内运行，请在启用前审阅源码。[配置接口](src/Palette.java) 限定系统 UID 读取当前参数和确认同步，不提供外部修改配置的接口。

## 自行构建

Windows · PowerShell 7.3+ · JDK 21 · Android SDK Platform 36 · Build Tools 36.1.0。将 `java`、`javac` 和 `keytool` 加入 PATH，设置 `ANDROID_HOME` 或使用 Android Studio 默认 SDK 路径。

```powershell
pwsh -File ./build.ps1
```

脚本优先复用本机 Gradle 缓存，否则下载并核对 Xposed API 82 的 SHA-256。API 与 `compileOnly` 中的框架声明仅供编译。输出位于 `build/FinBar-1.1.0.apk`。首次构建时生成本地签名，私钥与受 Windows DPAPI 保护的口令位于用户目录下的 `.android`。自行构建的 APK 与公开发行包签名不同。

欢迎在 [Issues](https://github.com/Zenith-Angle/FinBar/issues) 中附上设备代号、系统版本、预设和最短复现步骤。截图请裁掉账号和通知。移植时请先核对系统类名和回调，再调整机型限制。

[MIT License](LICENSE) · Zenith-Angle
