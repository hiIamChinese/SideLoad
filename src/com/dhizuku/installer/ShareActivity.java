package com.dhizuku.installer;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.text.method.ScrollingMovementMethod;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;


public final class ShareActivity extends Activity {


    static final String ACTION_UNINSTALL = "com.dhizuku.installer.ACTION_UNINSTALL";
    static final String EXTRA_PKG = "pkg";

    private final Handler ui = new Handler(Looper.getMainLooper());
    private Dialog dlg;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Zuku.init(this);


        Intent it0 = getIntent();
        if (it0 != null && ACTION_UNINSTALL.equals(it0.getAction())) {
            showUninstallDialog(it0.getStringExtra(EXTRA_PKG));
            return;
        }

        String path = resolvePath(getIntent());
        if (path == null) {
            toast("没有收到 APK 文件");
            finish();
            return;
        }
        showInfoDialog(ApkInfo.read(this, path));
    }

    @Override
    protected void onDestroy() {
        dismiss();
        super.onDestroy();
    }

    private void dismiss() {
        if (dlg != null) {
            try { dlg.dismiss(); } catch (Throwable ignored) { }
            dlg = null;
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }




    private String resolvePath(Intent it) {
        if (it == null) return null;
        Uri u = null;
        try {
            Object o = it.getParcelableExtra(Intent.EXTRA_STREAM);
            if (o instanceof Uri) u = (Uri) o;
        } catch (Throwable ignored) { }
        if (u == null) u = it.getData();
        if (u == null) {
            String s = it.getStringExtra(Intent.EXTRA_STREAM);
            if (s != null && s.length() > 0) u = Uri.parse(s);
        }
        if (u == null) return null;

        String scheme = u.getScheme() == null ? "" : u.getScheme();
        if (scheme.equalsIgnoreCase("content")) return copyToCache(u);
        String p = u.getPath();
        if (p != null && new File(p).exists()) return p;
        return null;
    }

    private String copyToCache(Uri u) {
        File dir = new File(getCacheDir(), "share");
        if (!dir.exists()) dir.mkdirs();
        String name = queryName(u);
        if (name == null || name.length() == 0) name = "shared.apk";
        name = name.replaceAll("[^A-Za-z0-9._\\-\\u4e00-\\u9fa5]", "_");
        if (!name.toLowerCase().endsWith(".apk")) name = name + ".apk";
        File out = new File(dir, name);
        try {
            if (out.exists()) out.delete();
            InputStream in = getContentResolver().openInputStream(u);
            if (in == null) return null;
            FileOutputStream fo = new FileOutputStream(out);
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) fo.write(buf, 0, n);
            fo.flush(); fo.close(); in.close();
            return out.getAbsolutePath();
        } catch (Throwable t) {
            android.util.Log.e("InstallerShare", "copyToCache 失败: " + t);
            return null;
        }
    }

    private String queryName(Uri u) {
        Cursor c = null;
        try {
            c = getContentResolver().query(u, null, null, null, null);
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0) return c.getString(i);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) { }
        }
        return u.getLastPathSegment();
    }



    private void showInfoDialog(final ApkInfo info) {
        LinearLayout card = card();

        TextView title = new TextView(this);
        title.setText("Dhizuku安装器");
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Ui.TXT_MAIN);
        card.addView(title, lp(-1, -2));


        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, Ui.dp(this, 14), 0, 0);
        Bitmap bmp = info.iconBitmap(Ui.dp(this, 52));
        if (bmp != null) {
            ImageView iv = new ImageView(this);
            iv.setImageBitmap(bmp);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            head.addView(iv, new LinearLayout.LayoutParams(
                    Ui.dp(this, 52), Ui.dp(this, 52)));
        }
        LinearLayout nameBox = new LinearLayout(this);
        nameBox.setOrientation(LinearLayout.VERTICAL);
        if (bmp != null) nameBox.setPadding(Ui.dp(this, 14), 0, 0, 0);
        TextView lab = new TextView(this);
        lab.setText("目标应用");
        lab.setTextSize(11.5f);
        lab.setTextColor(Ui.TXT_SUB);
        nameBox.addView(lab, lp(-1, -2));
        TextView nm = new TextView(this);
        nm.setText(info.label == null ? "未知" : info.label);
        nm.setTextSize(16f);
        nm.setTypeface(Typeface.DEFAULT_BOLD);
        nm.setTextColor(Ui.TXT_MAIN);
        nm.setPadding(0, Ui.dp(this, 3), 0, 0);
        nameBox.addView(nm, lp(-1, -2));
        head.addView(nameBox, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(head, lp(-1, -2));

        String pkgText = info.packageName == null ? "无法读取（可能不是合法 APK）" : info.packageName;
        card.addView(row("包名", pkgText));





        long installedCode = installedVersionCode(this, info.packageName);
        String installedName = installedVersionName(this, info.packageName);
        boolean installedExists = installedCode >= 0;
        card.addView(versionRow(installedExists, installedName, installedCode, info), lp(-1, -2));
        card.addView(row("路径", info.path));


        Button silent = Ui.button(this, "静默安装");
        Button normal = Ui.button(this, "安装");



        boolean needReplace = installedExists
                && compareVersion(info.versionCode, info.versionName, installedCode, installedName) < 0;
        Button replace = needReplace ? Ui.button(this, "删除高版本并安装") : null;
        Button cancel = Ui.button(this, "取消安装");
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setPadding(0, Ui.dp(this, 18), 0, 0);
        row1.addView(silent, wlp());
        row1.addView(normal, wlp());
        card.addView(row1, lp(-1, -2));
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setPadding(0, Ui.dp(this, 8), 0, 0);
        if (replace != null) row2.addView(replace, wlp());
        row2.addView(cancel, wlp());
        card.addView(row2, lp(-1, -2));


        if (installedExists
                && compareVersion(info.versionCode, info.versionName, installedCode, installedName) == 0) {
            TextView same = new TextView(this);
            same.setText("版本号一致");
            same.setTextSize(11f);
            same.setTextColor(Ui.RED);
            same.setGravity(Gravity.CENTER);
            same.setPadding(0, Ui.dp(this, 12), 0, 0);
            card.addView(same, lp(-1, -2));
        }

        final Context app = getApplicationContext();

        silent.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {

                dismiss();
                new Thread(new Runnable() {
                    public void run() {
                        Zuku.resetResult();
                        String r = Zuku.installApk(app, info.path);
                        android.util.Log.i("InstallerShare", "静默安装结果: " + r);
                    }
                }).start();
                finish();
            }
        });

        normal.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showProgressDialog(info, app, 0x00000002);
            }
        });

        if (replace != null) {
            replace.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    showReplaceDialog(info, app, installedName);
                }
            });
        }
        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dismiss();
                finish();
            }
        });

        show(card);
    }



    private void showProgressDialog(final ApkInfo info, final Context app, final int flags) {
        dismiss();

        LinearLayout card = card();
        card.setGravity(Gravity.CENTER_HORIZONTAL);

        WaveSpinner sp = new WaveSpinner(this);

        Bitmap spinIcon = info.iconBitmap(Ui.dp(this, 44));
        if (spinIcon != null) sp.setIcon(spinIcon);
        card.addView(sp, new LinearLayout.LayoutParams(Ui.dp(this, 76), Ui.dp(this, 76)));

        TextView t = new TextView(this);
        t.setText("正在安装…");
        t.setTextSize(16f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Ui.TXT_MAIN);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, Ui.dp(this, 18), 0, Ui.dp(this, 6));
        card.addView(t, lp(-1, -2));

        TextView sub = new TextView(this);
        sub.setText(info.label + "\n" + (info.packageName == null ? "" : info.packageName));
        sub.setTextSize(12.5f);
        sub.setTextColor(Ui.TXT_SUB);
        sub.setGravity(Gravity.CENTER);
        sub.setLineSpacing(Ui.dp(this, 2), 1f);
        card.addView(sub, lp(-1, -2));

        show(card);

        new Thread(new Runnable() {
            public void run() {
                Zuku.resetResult();
                final String r = Zuku.installApk(app, info.path, flags);
                final int code = Zuku.lastCode();
                final String msg = Zuku.lastMsg();
                ui.post(new Runnable() {
                    public void run() {
                        boolean ok = (code == PackageInstaller.STATUS_SUCCESS)
                                || (r != null && r.startsWith("成功"));
                        if (ok) showDoneDialog(info);
                        else showFailDialog(info, r, code, msg);
                    }
                });
            }
        }).start();
    }




    private void showReplaceDialog(final ApkInfo info, final Context app, String oldVer) {
        dismiss();
        final String pkg = info.packageName;
        if (pkg == null || pkg.length() == 0) {
            showFailDialog(info, "无法读取包名，不能卸载旧版本", -1, "包名缺失");
            return;
        }
        LinearLayout card = card();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        WaveSpinner sp = new WaveSpinner(this);
        Bitmap spinIcon = info.iconBitmap(Ui.dp(this, 44));
        if (spinIcon != null) sp.setIcon(spinIcon);
        card.addView(sp, new LinearLayout.LayoutParams(Ui.dp(this, 76), Ui.dp(this, 76)));

        final TextView t = new TextView(this);
        t.setText("正在删除旧版本…");
        t.setTextSize(16f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Ui.TXT_MAIN);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, Ui.dp(this, 18), 0, Ui.dp(this, 6));
        card.addView(t, lp(-1, -2));

        TextView sub = new TextView(this);
        sub.setText(info.label + "\n旧版本 " + (oldVer == null ? "?" : oldVer)
                + "  →  新版本 " + (info.versionName == null ? "?" : info.versionName));
        sub.setTextSize(12.5f);
        sub.setTextColor(Ui.TXT_SUB);
        sub.setGravity(Gravity.CENTER);
        sub.setLineSpacing(Ui.dp(this, 2), 1f);
        card.addView(sub, lp(-1, -2));
        show(card);

        new Thread(new Runnable() {
            public void run() {

                Zuku.resetResult();
                final String ur = Zuku.uninstallPkg(app, pkg);
                boolean gone = true;
                try {
                    app.getPackageManager().getPackageInfo(pkg, 0);
                    gone = false;
                } catch (Throwable ignored) {
                    gone = true;
                }
                if (!gone) {
                    final String reason = "旧版本卸载失败：" + ur;
                    ui.post(new Runnable() {
                        public void run() {
                            showFailDialog(info, reason, Zuku.lastCode(), Zuku.lastMsg());
                        }
                    });
                    return;
                }

                ui.post(new Runnable() {
                    public void run() {
                        t.setText("旧版本已删除，正在安装…");
                    }
                });
                Zuku.resetResult();
                final String ir = Zuku.installApk(app, info.path, 0x00000002);
                final int code = Zuku.lastCode();
                final String msg = Zuku.lastMsg();
                ui.post(new Runnable() {
                    public void run() {
                        boolean ok = (code == PackageInstaller.STATUS_SUCCESS)
                                || (ir != null && ir.startsWith("成功"));
                        if (ok) showDoneDialog(info);
                        else showFailDialog(info, ir, code, msg);
                    }
                });
            }
        }).start();
    }



    private void showDoneDialog(final ApkInfo info) {
        dismiss();

        LinearLayout card = card();

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        Bitmap bmp = info.iconBitmap(Ui.dp(this, 44));
        if (bmp != null) {
            ImageView iv = new ImageView(this);
            iv.setImageBitmap(bmp);
            head.addView(iv, new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));
        }
        TextView t = new TextView(this);
        t.setText(info.label + " 安装完成");
        t.setTextSize(17f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Ui.TXT_MAIN);
        t.setPadding(bmp != null ? Ui.dp(this, 10) : 0, 0, 0, 0);
        head.addView(t, lp(-2, -2));
        card.addView(head, lp(-1, -2));

        TextView sub = new TextView(this);
        sub.setText(info.packageName == null ? "" : info.packageName);
        sub.setTextSize(12.5f);
        sub.setTextColor(Ui.TXT_SUB);
        sub.setPadding(0, Ui.dp(this, 8), 0, 0);
        card.addView(sub, lp(-1, -2));

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setPadding(0, Ui.dp(this, 18), 0, 0);
        Button open = Ui.button(this, "打开");
        Button close = Ui.button(this, "关闭");
        btns.addView(open, wlp());
        btns.addView(close, wlp());
        card.addView(btns, lp(-1, -2));

        open.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dismiss();
                boolean launched = false;
                if (info.packageName != null) {
                    try {
                        Intent li = getPackageManager().getLaunchIntentForPackage(info.packageName);
                        if (li != null) {
                            li.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(li);
                            launched = true;
                        }
                    } catch (Throwable ignored) { }
                }
                if (!launched) toast("该应用没有可启动的界面");
                finish();
            }
        });
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dismiss();
                finish();
            }
        });

        show(card);
    }



    private void showFailDialog(final ApkInfo info, final String r, int code, String msg) {
        dismiss();

        StringBuilder sb = new StringBuilder();
        sb.append("—— 文件 ——\n");
        sb.append("路径：").append(info.path).append('\n');
        sb.append("包名：").append(info.packageName == null ? "未知" : info.packageName).append('\n');
        sb.append("版本：").append(info.versionName == null ? "未知" : info.versionName)
          .append("（code=").append(info.versionCode).append("）\n\n");
        sb.append("—— 安装返回 ——\n")
          .append(r == null ? "（空）" : r).append("\n\n");
        sb.append("—— 状态码 ——\n").append(code).append('\n')
          .append(ApkInfo.explainStatus(code)).append("\n\n");
        sb.append("—— 系统消息 ——\n")
          .append(ApkInfo.explainMsg(msg)).append("\n\n");
        sb.append("—— 失败原因解析 / 建议 ——\n")
          .append(ApkInfo.suggest(code, msg));
        final String log = sb.toString();


        android.util.Log.e("InstallerShare", "安装失败全量日志:\n" + log);

        LinearLayout card = card();

        TextView title = new TextView(this);
        title.setText("安装失败");
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Ui.RED);
        card.addView(title, lp(-1, -2));

        TextView tv = new TextView(this);
        tv.setText(log);
        tv.setTextSize(11.5f);
        tv.setTextColor(0xFF3C4043);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setMovementMethod(new ScrollingMovementMethod());
        tv.setTextIsSelectable(true);
        tv.setLineSpacing(Ui.dp(this, 2), 1f);

        ScrollView sv = new ScrollView(this);
        sv.setPadding(0, Ui.dp(this, 12), 0, 0);
        sv.setBackground(Ui.round(this, 0xFFF6F7F9, 14f));
        sv.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        sv.addView(tv, lp(-1, -2));
        card.addView(sv, new LinearLayout.LayoutParams(-1, Ui.dp(this, 300)));

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setPadding(0, Ui.dp(this, 16), 0, 0);
        Button close = Ui.button(this, "关闭");
        btns.addView(close, wlp());
        card.addView(btns, lp(-1, -2));

        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dismiss();
                finish();
            }
        });

        show(card);
    }




    private static long installedVersionCode(Context c, String pkg) {
        if (c == null || pkg == null) return -1;
        try {
            android.content.pm.PackageInfo pi = c.getPackageManager().getPackageInfo(pkg, 0);
            return android.os.Build.VERSION.SDK_INT >= 28
                    ? pi.getLongVersionCode() : pi.versionCode;
        } catch (Throwable t) {
            return -1;
        }
    }


    private static String installedVersionName(Context c, String pkg) {
        if (c == null || pkg == null) return null;
        try {
            return c.getPackageManager().getPackageInfo(pkg, 0).versionName;
        } catch (Throwable t) {
            return null;
        }
    }


    private static int compareVersion(long newCode, String newName,
                                      long oldCode, String oldName) {
        if (newCode != oldCode) return newCode > oldCode ? 1 : -1;
        return compareVersionName(newName, oldName);
    }


    private static int compareVersionName(String a, String b) {
        if (a == null && b == null) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        String[] pa = a.split("[._-]"), pb = b.split("[._-]");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            long x = i < pa.length ? parseNum(pa[i]) : 0;
            long y = i < pb.length ? parseNum(pb[i]) : 0;
            if (x != y) return x > y ? 1 : -1;
        }
        return 0;
    }

    private static long parseNum(String s) {
        try {
            String d = s.replaceAll("[^0-9]", "");
            return d.length() == 0 ? 0 : Long.parseLong(d);
        } catch (Throwable t) {
            return 0;
        }
    }


    private View versionRow(boolean installed, String oldName, long oldCode, ApkInfo info) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, Ui.dp(this, 12), 0, 0);

        TextView lab = new TextView(this);
        lab.setText("版本");
        lab.setTextSize(11.5f);
        lab.setTextColor(Ui.TXT_SUB);
        box.addView(lab, lp(-1, -2));

        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(0, Ui.dp(this, 3), 0, 0);

        int oldColor = Ui.TXT_MAIN;
        int newColor = Ui.TXT_MAIN;
        if (installed) {
            int cmp = compareVersion(info.versionCode, info.versionName, oldCode, oldName);
            if (cmp < 0) {
                oldColor = Ui.GREEN;
                newColor = Ui.RED;
            } else if (cmp > 0) {
                newColor = Ui.GREEN;
            }
        } else {
            newColor = Ui.GREEN;
        }

        if (installed) {
            TextView o = new TextView(this);
            o.setText(shownVersion(oldName, oldCode));
            o.setTextSize(13.5f);
            o.setTextColor(oldColor);
            line.addView(o, lp(-2, -2));
            TextView arrow = new TextView(this);
            arrow.setText("  →  ");
            arrow.setTextSize(13.5f);
            arrow.setTextColor(Ui.TXT_SUB);
            line.addView(arrow, lp(-2, -2));
        }
        TextView n = new TextView(this);
        n.setText(shownVersion(info.versionName, info.versionCode));
        n.setTextSize(13.5f);
        n.setTextColor(newColor);
        line.addView(n, lp(-2, -2));
        box.addView(line, lp(-1, -2));

        return box;
    }

    private static String shownVersion(String name, long code) {
        if (name == null) return "未知";
        return name;
    }


    private String versionText(ApkInfo info) {
        if (info == null || info.versionName == null) return "未知";
        return info.versionName + "（code=" + info.versionCode + "）";
    }


    private void showUninstallDialog(final String pkg) {
        dismiss();
        final String p = (pkg == null || pkg.length() == 0) ? TestApps.PKG : pkg;
        LinearLayout c = card();
        TextView title = new TextView(this);
        title.setText("删除测试应用");
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Ui.TXT_MAIN);
        c.addView(title, lp(-1, -2));
        c.addView(row("包名", p));
        c.addView(row("说明", "将从设备上卸载这个测试应用"));
        final TextView status = new TextView(this);
        status.setTextSize(12.5f);
        status.setTextColor(Ui.TXT_SUB);
        status.setPadding(0, Ui.dp(this, 12), 0, 0);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setPadding(0, Ui.dp(this, 18), 0, 0);
        final Button go = Ui.button(this, "删除");
        Button cancel = Ui.button(this, "取消");
        btns.addView(go, wlp());
        btns.addView(cancel, wlp());
        c.addView(btns, lp(-1, -2));
        c.addView(status, lp(-1, -2));
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                go.setText("删除中…");
                go.setEnabled(false);
                status.setText("正在调用 Dhizuku 卸载…");
                new Thread(new Runnable() {
                    public void run() {
                        Zuku.resetResult();
                        final String r = Zuku.uninstallPkg(app(), p);
                        final int code = Zuku.lastCode();
                        final String msg = Zuku.lastMsg();
                        ui.post(new Runnable() {
                            public void run() {
                                boolean ok = (code == PackageInstaller.STATUS_SUCCESS)
                                        || (r != null && r.startsWith("成功"));
                                if (ok) {
                                    status.setTextColor(Ui.GREEN);
                                    status.setText("已删除 " + p);
                                } else {
                                    status.setTextColor(Ui.RED);
                                    status.setText("删除失败（code=" + code + "）：" + r
                                            + "\n" + ApkInfo.explainMsg(msg));
                                }
                            }
                        });
                    }
                }).start();
            }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dismiss();
                finish();
            }
        });
        show(c);
    }

    private Context app() { return getApplicationContext(); }




    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(Ui.cardBg(this));
        int p = Ui.dp(this, 20);
        c.setPadding(p, Ui.dp(this, 20), p, Ui.dp(this, 16));
        return c;
    }

    private void show(View card) {
        dlg = Ui.centerDialog(this, card);
        dlg.setCancelable(false);
        dlg.show();
        Ui.slideUpIn(card);
    }

    private View row(String label, String value) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(0, Ui.dp(this, 12), 0, 0);

        TextView l = new TextView(this);
        l.setText(label);
        l.setTextSize(11.5f);
        l.setTextColor(Ui.TXT_SUB);
        r.addView(l, lp(-1, -2));

        TextView v = new TextView(this);
        v.setText(value == null ? "" : value);
        v.setTextSize(13.5f);
        v.setTextColor(Ui.TXT_MAIN);
        v.setPadding(0, Ui.dp(this, 3), 0, 0);
        r.addView(v, lp(-1, -2));
        return r;
    }

    private LinearLayout.LayoutParams wlp() {
        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
        return p;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }
}
