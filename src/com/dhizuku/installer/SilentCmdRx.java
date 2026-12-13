package com.dhizuku.installer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;


public final class SilentCmdRx extends BroadcastReceiver {

    public static final String ACTION = "com.dhizuku.installer.SILENT_INSTALL";
    public static final String EXTRA_PATH = "path";
    public static final String OUT = "/sdcard/Download/dhizuku_installer/install_out.txt";

    public void onReceive(final Context c, Intent i) {
        if (i == null) return;
        final String action = i.getAction();
        if (!ACTION.equals(action)) return;
        final String path = i.getStringExtra(EXTRA_PATH);
        if (path == null || path.length() == 0) {
            write("ERR 未提供 path");
            Log.e("SilentCmdRx", "missing path");
            return;
        }
        Log.e("SilentCmdRx", "收到静默安装请求: " + path);
        write("RUN " + path);
        new Thread(new Runnable() {
            public void run() {
                try {
                    Zuku.init(c);
                    Zuku.resetResult();
                    String r = Zuku.installApk(c, path, 0x00000002);
                    int code = Zuku.lastCode();
                    String msg = Zuku.lastMsg();
                    boolean ok = (code == android.content.pm.PackageInstaller.STATUS_SUCCESS)
                            || (r != null && r.startsWith("成功"));
                    write((ok ? "OK " : "FAIL ") + r + "  code=" + code
                            + (msg == null ? "" : "  msg=" + msg));
                    Log.e("SilentCmdRx", "结果: " + r + " code=" + code);
                } catch (Throwable t) {
                    write("EXC " + t);
                    Log.e("SilentCmdRx", "异常: " + t);
                }
            }
        }).start();
    }

    private void write(String s) {
        try {
            java.io.File d = new java.io.File("/sdcard/Download/dhizuku_installer");
            if (!d.exists()) d.mkdirs();
            java.io.FileOutputStream f = new java.io.FileOutputStream(OUT, false);
            f.write((s + "\n").getBytes("UTF-8"));
            f.flush();
            f.close();
        } catch (Throwable ignored) { }
    }
}
