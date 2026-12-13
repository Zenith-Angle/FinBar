![FinBar](cover.png)

# FinBar · 摸鱼条

A springy, fading gesture indicator for HyperOS. Drag on the illustrated sea to try a preset, tune motion and contrast, then save up to five profiles. The panel is in Simplified Chinese.

[Download the signed APK](https://github.com/Zenith-Angle/FinBar/releases/latest) · [中文](../README.md) · [MIT](../LICENSE)

## Compatibility

**Tested on Xiaomi 14 (China)** · HyperOS 3 (`OS3.0.305.0.WNCCNXM`) · Android 16 · LSPosed

We verified all four presets, live width and thickness changes, edge-only wake, light and dark backgrounds, and spring motion on the phone. With the 浪花 preset, the system indicator shrank from 336 to 290 pixels during a drag and returned to its original width on release.

**v1.1.0** enables system integration on [Xiaomi 14 (`houji`) running Android 16](https://github.com/Zenith-Angle/FinBar/blob/v1.1.0/src/LineFit.java#L33-L43). Other Xiaomi and Redmi phones running HyperOS 3 on Android 16 are potential porting targets if they share the same SystemUI drawing and touch callbacks. On those phones, v1.1.0 offers the in-app preview only. You can skip LSPosed setup and [request support](https://github.com/Zenith-Angle/FinBar/issues) with your model, codename and full firmware version.

![Panel on the Android 16 emulator](panel.png)

1. Make sure you can disable modules if SystemUI fails. Install the APK and enable FinBar in LSPosed for System UI (`com.android.systemui`) only.
2. Keep gesture navigation and the stock indicator enabled. Turn off other modules that redraw or suppress it. Reboot after installation or upgrades.
3. Open 摸鱼条. 系统已同步 means SystemUI acknowledged your settings. 仅本机预览 means local preview only. Choose 经典 for defaults or 灵动 for subtle edge-only wake. Use 浪花 for more bounce and 极简 for reading.
4. To restore the stock indicator, disable the module and reboot.

FinBar preserves native gesture recognition and layout insets. The APK requests no network permission. Code runs inside SystemUI, so review the source before enabling. Screen images and touch traces are not stored.

Build with PowerShell 7.3+ on Windows, JDK 21 and Android SDK 36 with Build Tools 36.1.0. Run `pwsh -File ./build.ps1`. Your build is signed with a local key.
