package com.dhizuku.installer;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;


final class ApkInfo {

    final String path;
    final String packageName;
    final String label;
    final String versionName;
    final long versionCode;
    final Drawable icon;

    private ApkInfo(String path, String pkg, String label, String ver, long code, Drawable icon) {
        this.path = path;
        this.packageName = pkg;
        this.label = label;
        this.versionName = ver;
        this.versionCode = code;
        this.icon = icon;
    }


    static ApkInfo read(Context c, String path) {
        PackageManager pm = c.getPackageManager();
        String pkg = null, label = null, ver = null;
        long code = 0;
        Drawable icon = null;
        try {
            PackageInfo pi = pm.getPackageArchiveInfo(path, 0);
            if (pi != null) {
                pkg = pi.packageName;
                ver = pi.versionName;
                code = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;

                pi.applicationInfo.sourceDir = path;
                pi.applicationInfo.publicSourceDir = path;
                try {
                    CharSequence lab = pm.getApplicationLabel(pi.applicationInfo);
                    if (lab != null) label = lab.toString();
                } catch (Throwable ignored) { }
                try {
                    icon = pm.getApplicationIcon(pi.applicationInfo);
                } catch (Throwable ignored) { }
            }
        } catch (Throwable ignored) { }
        if (label == null || label.isEmpty()) label = pkg != null ? pkg : "未知应用";
        return new ApkInfo(path, pkg, label, ver, code, icon);
    }


    Bitmap iconBitmap(int size) {
        if (icon == null) return null;
        try {
            if (icon instanceof BitmapDrawable) {
                Bitmap b = ((BitmapDrawable) icon).getBitmap();
                if (b != null) return b;
            }
            Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas cv = new android.graphics.Canvas(b);
            icon.setBounds(0, 0, size, size);
            icon.draw(cv);
            return b;
        } catch (Throwable t) {
            return null;
        }
    }




    static String explainStatus(int code) {
        switch (code) {
            case PackageInstaller.STATUS_SUCCESS:
                return "安装成功";
            case PackageInstaller.STATUS_FAILURE:
                return "通用失败（STATUS_FAILURE=1）：系统拒绝，常见于权限不足或被策略拦截";
            case PackageInstaller.STATUS_FAILURE_BLOCKED:
                return "被拦截（STATUS_FAILURE_BLOCKED=2）：安装了阻止安装器，或目标应用被设备策略禁止";
            case PackageInstaller.STATUS_FAILURE_ABORTED:
                return "已中止（STATUS_FAILURE_ABORTED=3）：会话被取消或超时";
            case PackageInstaller.STATUS_FAILURE_INVALID:
                return "APK 无效（STATUS_FAILURE_INVALID=4）：文件损坏、不是合法 apk，或 minSdk 高于本机";
            case PackageInstaller.STATUS_FAILURE_CONFLICT:
                return "冲突（STATUS_FAILURE_CONFLICT=5）：与已装版本签名/版本号冲突，需先卸载";
            case PackageInstaller.STATUS_FAILURE_STORAGE:
                return "存储不足（STATUS_FAILURE_STORAGE=6）：内部空间不够";
            case PackageInstaller.STATUS_FAILURE_INCOMPATIBLE:
                return "不兼容（STATUS_FAILURE_INCOMPATIBLE=7）：ABI 或 SDK 版本不匹配";
            case PackageInstaller.STATUS_PENDING_USER_ACTION:
                return "需用户确认（STATUS_PENDING_USER_ACTION=-1）：未走成静默，系统仍在拦";
            case Integer.MIN_VALUE:
                return "未收到状态码：广播没回来（Dhizuku 代理链路常见）";
            default:
                if (code < 0) return "未知状态码 " + code;
                return "未知状态码 " + code;
        }
    }


    static String explainMsg(String msg) {
        if (msg == null || msg.trim().isEmpty()) return "（系统未提供详细消息）";
        String m = msg.trim();
        String upper = m.toUpperCase();
        String hint = "";
        if (upper.contains("ALREADY_EXISTS")) {
            hint = "→ 同包名已存在。加 REPLACE_EXISTING 或先卸载";
        } else if (upper.contains("INVALID_APK")) {
            hint = "→ APK 结构损坏 / 签名块异常";
        } else if (upper.contains("INSUFFICIENT_STORAGE")) {
            hint = "→ 空间不足，清理后重试";
        } else if (upper.contains("VERSION_DOWNGRADE")) {
            hint = "→ 降级安装被拒，需加 -d 或卸载新版";
        } else if (upper.contains("SIGNATURE") || upper.contains("UPDATE_INCOMPATIBLE")) {
            hint = "→ 签名不一致，与已装版本不是同一签名，必须先卸载";
        } else if (upper.contains("OLDER_VERSION")) {
            hint = "→ 已装版本更新，拒绝降级";
        } else if (upper.contains("NO_CERTIFICATES")) {
            hint = "→ APK 未签名";
        } else if (upper.contains("CONFLICTING_PROVIDER")) {
            hint = "→ Provider authority 冲突";
        } else if (upper.contains("DUPLICATE_PERMISSION")) {
            hint = "→ 重复定义权限";
        } else if (upper.contains("MISSING_SHARED_LIBRARY")) {
            hint = "→ 依赖的共享库不存在";
        } else if (upper.contains("NOT_ENOUGH_SPACE")) {
            hint = "→ 空间不足";
        } else if (upper.contains("ABI") || upper.contains("NATIVE_LIB")) {
            hint = "→ native 库架构不匹配";
        } else if (upper.contains("PERMISSION") || upper.contains("SECURITY")) {
            hint = "→ 权限/安全策略拒绝，检查 Dhizuku 是否授权";
        } else if (upper.contains("USER_RESTRICTED") || upper.contains("POLICY")) {
            hint = "→ 被设备策略（DeviceOwner）限制";
        } else if (upper.contains("TEST_ONLY")) {
            hint = "→ 测试版 APK 但未开启未知来源测试";
        }
        return m + (hint.isEmpty() ? "" : "\n" + hint);
    }


    static String suggest(int code, String msg) {
        String m = msg == null ? "" : msg.toUpperCase();
        if (m.contains("SIGNATURE") || m.contains("UPDATE_INCOMPATIBLE") || code == 5) {
            return "建议：先「静默卸载」旧版本，再重新安装。签名不同的包无法覆盖安装。";
        }
        if (m.contains("OLDER_VERSION") || m.contains("VERSION_DOWNGRADE")) {
            return "建议：这是降级安装，需先卸载高版本，或改用允许降级的安装参数。";
        }
        if (code == 6 || m.contains("STORAGE") || m.contains("SPACE")) {
            return "建议：清理内部存储（至少留出 APK 两倍大小）后重试。";
        }
        if (code == 7 || m.contains("ABI") || m.contains("INCOMPATIBLE")) {
            return "建议：该 APK 的 CPU 架构或系统版本与本机不匹配，换对应版本。";
        }
        if (code == 4 || m.contains("INVALID")) {
            return "建议：确认文件完整（重新下载），并检查其 minSdk 是否高于本机。";
        }
        if (code == -1 || m.contains("USER_ACTION")) {
            return "建议：Dhizuku 未拿到 DeviceOwner 代发权限，先到主界面点「检测/申请 Dhizuku 授权」。";
        }
        if (code == Integer.MIN_VALUE) {
            return "建议：安装其实可能已成功（广播丢失）。到主界面点「查看已装版本」确认包是否存在。";
        }
        return "建议：查看下方完整日志定位；若为权限问题，确认 Dhizuku 已授权。";
    }
}