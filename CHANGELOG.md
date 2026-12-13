SideLoad 更新日志
================================================================

v1.1  2026-12-13
----------------------------------------------------------------
【新增】
1. 检查更新：请求 GitHub API（hiIamChinese/SideLoad）的 latest release，
   与当前版本比较；有新版弹窗提示并可打开下载页。
   当前版本固定式比较，tag 一致时提示「已是最新版本」。
2. 语言设置：设置页新增「语言」入口，支持 8 种语言
   简体中文 / English / 日本語 / 한국어 / Français / Deutsch / Español / Русский
   另有「跟随系统」。切换后立即生效（重启应用），存入 SharedPreferences。
3. 安装方式页：系统安装 / Shizuku 安装 / Dhizuku 安装 三张卡片
   - 每张卡片可点选为当前方式（蓝色边框 + 标题「· 当前」）
   - 按压动效：整体放大 1.015、边框 1dp → 2dp
   - 每张卡片有检查按钮与状态（绿勾可用 / 红叉异常+原因）
   - Shizuku 不可用时显示红字提示
   - 底部总开关「使用当前安装方式」
4. 权限页：所有文件访问 / 安装未知应用 / Dhizuku 授权 三项，
   绿勾表示已具备、红叉表示未具备，点击行跳对应设置页。
5. 关于页：应用图标 + 版本号 + 检查更新 + 开源许可声明（列表式，带外链图标）。

【变更】
1. 应用名：Dhzuku Installer → SideLoad
2. 包名：com.smsrelay.installer → com.dhizuku.installer
3. 数据目录：/sdcard/Download/smsctl → /sdcard/Download/dhizuku_installer
4. 安装结果文件改为 install_out.txt（广播安装用）
5. 签名：换为强密钥（RSA 4096 / SHA384withRSA / 30 年），
   alias=sideload，旧弱密钥已废弃删除。
6. 版本号：1.0 → 1.1（versionCode 1 → 2）

【移除】
1. 开发者模式开关与 DevPanel 悬浮窗（整体删除）
2. 「设为默认安装器」功能（实测 Android 系统独占 APK 入口，无法抢占）
3. 降级安装按钮
4. 全部源码注释

【注意】
1. 因签名更换，从旧版本升级必须先卸载旧应用。
2. Dhizuku 授权按包名记录，换签名后实测仍有效；两个 appops 权限会重置：
   appops set com.dhizuku.installer MANAGE_EXTERNAL_STORAGE allow
   appops set com.dhizuku.installer REQUEST_INSTALL_PACKAGES allow
3. 本源码包不含签名密钥，自行编译需自备 keystore 并修改 build.sh 顶部变量。

【已知问题】
1. 检查更新受版本号固定影响：若 GitHub 上的 tag 与当前版本号相同则提示已最新，
   请确保发布 Release 时 tag 与 versionName 一致。
2. 部分机型的系统安装器会拦截 APK 打开动作，第三方应用无法设为默认安装器。

================================================================
历史版本
----------------------------------------------------------------
v1.0  2026-12-13  首个正式版本（改名 SideLoad、包名 com.dhizuku.installer、
                  多语言、安装方式页、权限页、关于页、强签名）
