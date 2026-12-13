# SideLoad

[![Release](https://img.shields.io/github/v/release/hiIamChinese/SideLoad)](https://github.com/hiIamChinese/SideLoad/releases/latest)
[![Download](https://img.shields.io/badge/download-APK-2ea44f)](https://github.com/hiIamChinese/SideLoad/releases/download/v1.0/SideLoad_1.0.apk)

**English** | [简体中文](README.zh-CN.md)

**Download:** [SideLoad_1.0.apk](https://github.com/hiIamChinese/SideLoad/releases/download/v1.0/SideLoad_1.0.apk) (125 KB)

A silent APK installer built on [Dhizuku](https://github.com/iamr0s/Dhizuku). No root required.

## Features

- **Silent install / uninstall** — via Dhizuku DeviceOwner channel
- **Three install modes** — System / Shizuku / Dhizuku, switchable
- **8 languages** — 中文, English, 日本語, 한국어, Français, Deutsch, Español, Русский
- **Broadcast trigger** — install from command line, no tapping
- **Bundled test APKs** — 5 test packages included

## Install Modes

| Mode | Requirement | Silent |
|---|---|---|
| System | None | ❌ Manual confirm |
| Shizuku | [Shizuku](https://github.com/RikkaApps/Shizuku) running | ✅ |
| Dhizuku | [Dhizuku](https://github.com/iamr0s/Dhizuku) activated + set as DeviceOwner | ✅ |

## Build

### Requirements

- JDK 17
- Android SDK: `platforms/android-35`, `build-tools/35.0.0`

### Steps

```sh
# 1. Prepare signing config
cp keystore.properties.example keystore.properties
# Edit it with your keystore path and password

# 2. Generate a keystore (if you don't have one)
keytool -genkeypair -v -keystore keystore.jks -alias mykey \
  -keyalg RSA -keysize 2048 -validity 10000

# 3. Point to your Android SDK
export ANDROID_SDK=/path/to/android-sdk

# 4. Build
sh build.sh
```

Output: `out/sideload.apk`

## Command Line Usage

```sh
# Launch the app once first (initialization)
am start -n com.dhizuku.installer/.MainActivity

# Trigger install via broadcast
am broadcast -n com.dhizuku.installer/.SilentCmdRx \
   -a com.dhizuku.installer.SILENT_INSTALL \
   --es path /sdcard/Download/xxx.apk

# Read the result
cat /sdcard/Download/dhizuku_installer/install_out.txt
```

## Permissions

- `REQUEST_INSTALL_PACKAGES` — install APKs
- `REQUEST_DELETE_PACKAGES` — uninstall APKs
- `BIND_DEVICE_ADMIN` — DeviceOwner management
- `BIND_ACCESSIBILITY_SERVICE` — accessibility (optional)

## Related Projects

- [**Dhizuku**](https://github.com/iamr0s/Dhizuku) — DeviceOwner privilege delegation framework (Apache-2.0)
- [**Shizuku**](https://github.com/RikkaApps/Shizuku) — ADB privilege delegation framework

SideLoad talks to Dhizuku through its public content provider and AIDL interface. It does not bundle or modify either project.

## Project Structure

```
src/com/dhizuku/installer/
  MainActivity.java        Main screen
  ShareActivity.java       Install dialog when receiving an APK
  SettingsActivity.java    Settings
  InstallModeActivity.java Install mode (3 cards + master switch)
  LanguageActivity.java    Language picker (8 languages)
  PermissionsActivity.java Permissions
  AboutActivity.java       About
  Lang.java                Translation tables
  Zuku.java                Dhizuku DeviceOwner channel
  SilentCmdRx.java         Broadcast entry point
  InstallRx.java           Result callback
  ApkInfo.java             APK info reader
  TestApps.java            Bundled test packages
  Ui.java                  Shared UI styles
  WaveSpinner.java         Loading animation

res/                       Resources
assets/test/               Bundled test APKs
```

## Known Limitation

This app cannot become the system default installer — that entry point is reserved by the system.

## Feedback / Bug Reports

Found a bug or have a suggestion?

- **Email:** [19701859792@qq.com](mailto:19701859792@qq.com)
- **Issues:** [github.com/hiIamChinese/SideLoad/issues](https://github.com/hiIamChinese/SideLoad/issues)

When reporting a bug, please include: Android version, device model, install mode used, and the relevant log or error message.

## Signing

**This project does not include a signing key.** Generate your own keystore before your first build.

Keep your keystore safe — if you lose it, you cannot ship updates to an already-published APK.

## License

MIT
