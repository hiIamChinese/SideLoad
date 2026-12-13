package com.dhizuku.installer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;


public final class InstallRx extends BroadcastReceiver {

    public void onReceive(Context c, Intent i) {
        if (i == null) return;
        int code = i.getIntExtra(PackageInstaller.EXTRA_STATUS, Integer.MIN_VALUE);


        if (code == Integer.MIN_VALUE) return;
        String msg = i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
        String pkg = i.getStringExtra(PackageInstaller.EXTRA_PACKAGE_NAME);
        String r;
        if (code == PackageInstaller.STATUS_SUCCESS) {
            r = "成功" + (pkg != null ? ("  " + pkg) : "");
        } else if (code == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            r = "需要用户确认（没走成静默，系统仍在拦）";
        } else if (code == PackageInstaller.STATUS_FAILURE_ABORTED) {
            r = "被中止 status=" + code + " msg=" + msg;
        } else {
            r = "失败 status=" + code + " msg=" + msg;
        }

        Zuku.deliverResult(r, code, msg);
    }
}