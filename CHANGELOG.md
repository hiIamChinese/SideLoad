# SideLoad 更新日志

## v1.2beta — 2026-12-13

### 新增

- **调试页**（设置 → 调试）：顶部「读取应用日志」开关，开启后每 1.5 秒刷新本进程 logcat，底部深色区域实时滚动。开关状态由静态 `DebugLog` 维护，**退出页面后仍在后台读取**，再次进入可看到累积内容。
- **检查更新全程可观测**：整个过程写入 logcat（tag=`SideLoad`），在调试页可见 `checkUpdate start` / `exception` / `done` / `found new version` / `already latest`。
- **清单优先的更新检查**：先请求 `releases/latest/download/update.json`（走 CDN，不受 API 限流），失败才降级到 `api.github.com/repos/.../releases`。
- **标准 SemVer 版本比较**（新增 `Ver.java`）：v 前缀可省、缺 patch 按 `.0`、beta 视为低于正式版、预发布段按「数字段 < 字母段」逐段比较、解析失败返回「不可比」而非 0。
- **失败文案分类**：网络不通 / GitHub 限流 / 暂无发布 / 响应无法识别，四种情况分开提示。
- 「发现新版本」按钮优先打开清单里的 `page` 地址。

### 修复

- **检查更新误报新版本**：`num("2beta")` 解析失败返回 0，导致 `1.2beta` 被当成 `1.0`，误判 GitHub 上的 `1.1` 更新。现在 `num()` 只提取数字前缀，`2beta → 2`，比较结果正确。
- **仓库无 Release 时 404**：检查更新接口从 `/releases/latest` 改为 `/releases`，取列表中第一条，空仓库时不再直接失败。

### 变更

- 主界面按钮「检查 Dhizuku 授权」改名为「检查 Shizuku/Dhizuku 授权」。
- 版本号统一加 beta 后缀（`1.2beta`），`versionCode` 9。

### 移除

- **5 个内嵌测试包**（`assets/test/` 下 test_1.0 / 2.0 / 2.5 / 3.0 / 60.5），源码包同步不再包含 `assets/`。
  APK 体积 **133306 → 108259 字节**。
- 删除 `TestApps.java`（测试包解包逻辑已无用）。
- `ShareActivity` 中「删除测试应用」的兜底包名改为硬编码字符串。

### 已知问题

- **「Shizuku 安装」仅做环境检测**（确认 Shizuku 已安装），未接入实际安装流程。实际静默安装请使用 Dhizuku。
- `ShareActivity` 第 661 行兜底包名拼写为 `com.dhzuku.test`，疑似应为 `com.dhizuku.test`，待确认。

---

## v1.1 — 2026-12-13

### 新增

- 检查更新：请求 GitHub API 比对版本，有新版弹窗提示并可跳转下载。
- 语言设置：支持 8 种语言（简体中文 / English / 日本語 / 한국어 / Français / Deutsch / Español / Русский），另有「跟随系统」，切换后重启应用生效。
- 安装方式页：系统 / Shizuku / Dhizuku 三张卡片，可点选为当前方式，带按压动效、状态检查、底部总开关。
- 权限页：所有文件访问 / 安装未知应用 / Dhizuku 授权三项，绿勾表示已具备，点击跳转设置。
- 关于页：应用图标 + 版本号 + 检查更新 + 开源许可声明。

### 变更

- 签名升级为 RSA 4096 / SHA384withRSA / 30 年。
- 版本号 1.0 → 1.1（versionCode 1 → 2）。
- 新增 `INTERNET` 权限（检查更新需要）。

### 移除

- 开发者模式开关与 DevPanel 悬浮窗。
- 「设为默认安装器」功能（系统独占 APK 入口，无法抢占）。
- 降级安装按钮。

### 升级须知

**签名已更换，从 v1.0 升级必须先卸载旧版本。**

Dhizuku 授权按包名记录，换签名后实测仍有效；以下两个权限会重置：

```sh
appops set com.dhizuku.installer MANAGE_EXTERNAL_STORAGE allow
appops set com.dhizuku.installer REQUEST_INSTALL_PACKAGES allow
```

---

## v1.0 — 2026-12-13

首个正式版。

- 改名 SideLoad，包名 `com.dhizuku.installer`
- 多语言、安装方式页、权限页、关于页
- 强签名
