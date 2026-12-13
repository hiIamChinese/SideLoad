# SideLoad

[![Release](https://img.shields.io/github/v/release/hiIamChinese/SideLoad)](https://github.com/hiIamChinese/SideLoad/releases/latest)
[![Download](https://img.shields.io/badge/download-APK-2ea44f)](https://github.com/hiIamChinese/SideLoad/releases/download/v1.1/SideLoad_1.1.apk)

[English](README.md) | **简体中文**

**直接下载：** [SideLoad_1.1.apk](https://github.com/hiIamChinese/SideLoad/releases/download/v1.1/SideLoad_1.1.apk)（126 KB）

基于 [Dhizuku](https://github.com/iamr0s/Dhizuku) 的静默 APK 安装器。无需 Root。

## 功能

- **静默安装 / 卸载** — 通过 Dhizuku DeviceOwner 通道
- **三种安装方式** — 系统 / Shizuku / Dhizuku，可切换
- **8 种语言** — 中文、English、日本語、한국어、Français、Deutsch、Español、Русский
- **广播调用** — 命令行触发，无需点按
- **内嵌测试包** — 自带 5 个测试 APK

## 三种安装方式

| 方式 | 前提 | 静默 |
|---|---|---|
| 系统安装 | 无 | ❌ 需手动确认 |
| Shizuku 安装 | 已启动 [Shizuku](https://github.com/RikkaApps/Shizuku) | ✅ |
| Dhizuku 安装 | 已激活 [Dhizuku](https://github.com/iamr0s/Dhizuku) 并设为 DeviceOwner | ✅ |

## 构建

### 环境要求

- JDK 17
- Android SDK：`platforms/android-35`、`build-tools/35.0.0`

### 步骤

```sh
# 1. 准备签名配置
cp keystore.properties.example keystore.properties
# 编辑填入你的 keystore 路径和密码

# 2. 生成 keystore（如果没有）
keytool -genkeypair -v -keystore keystore.jks -alias mykey \
  -keyalg RSA -keysize 2048 -validity 10000

# 3. 设置 SDK 路径
export ANDROID_SDK=/path/to/android-sdk

# 4. 构建
sh build.sh
```

产物：`out/sideload.apk`

## 命令行调用

```sh
# 先启动应用一次（初始化）
am start -n com.dhizuku.installer/.MainActivity

# 广播触发安装
am broadcast -n com.dhizuku.installer/.SilentCmdRx \
   -a com.dhizuku.installer.SILENT_INSTALL \
   --es path /sdcard/Download/xxx.apk

# 读取结果
cat /sdcard/Download/dhizuku_installer/install_out.txt
```

## 权限说明

- `REQUEST_INSTALL_PACKAGES` — 安装 APK
- `REQUEST_DELETE_PACKAGES` — 卸载 APK
- `BIND_DEVICE_ADMIN` — DeviceOwner 管理
- `BIND_ACCESSIBILITY_SERVICE` — 辅助功能（可选）

## 相关项目

- [**Dhizuku**](https://github.com/iamr0s/Dhizuku) — DeviceOwner 权限代理框架（Apache-2.0）
- [**Shizuku**](https://github.com/RikkaApps/Shizuku) — ADB 权限代理框架

SideLoad 通过 Dhizuku 公开的 content provider 与 AIDL 接口调用，不内嵌、不修改上述项目。

## 目录结构

```
src/com/dhizuku/installer/
  MainActivity.java        主界面
  ShareActivity.java       收到 APK 时的安装弹窗
  SettingsActivity.java    设置页
  InstallModeActivity.java 安装方式（三卡片 + 总开关）
  LanguageActivity.java    语言选择（8 种）
  PermissionsActivity.java 权限页
  AboutActivity.java       关于
  Lang.java                多语言表
  Zuku.java                Dhizuku DeviceOwner 通道
  SilentCmdRx.java         广播入口
  InstallRx.java           结果回执
  ApkInfo.java             APK 信息读取
  TestApps.java            内嵌测试包
  Ui.java                  UI 样式
  WaveSpinner.java         加载动画
```

## 已知限制

本应用不能成为系统默认安装器（该入口被系统独占）。

## 反馈与 Bug 报告

遇到问题或有建议？

- **邮箱：** [19701859792@qq.com](mailto:19701859792@qq.com)
- **Issues：** [github.com/hiIamChinese/SideLoad/issues](https://github.com/hiIamChinese/SideLoad/issues)

反馈 Bug 时请附上：Android 版本、机型、使用的安装方式、相关日志或报错信息。

## 签名说明

**本项目不包含签名文件。** 首次构建前请自行生成 keystore。

请妥善保管 keystore — 丢失后无法为已发布的 APK 提供更新。

## License

MIT
