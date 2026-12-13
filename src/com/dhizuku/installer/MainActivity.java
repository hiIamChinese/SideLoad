package com.dhizuku.installer;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.method.ScrollingMovementMethod;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;


public final class MainActivity extends Activity {

    private final Handler ui = new Handler(Looper.getMainLooper());
    private TextView statusView;
    private TextView logView;
    private Button grantBtn;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Zuku.init(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF2F3F5);
        int pad = Ui.dp(this, 16);
        root.setPadding(pad, Ui.dp(this, 22), pad, pad);



        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("SideLoad");
        title.setTextSize(22f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Ui.TXT_MAIN);
        header.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        android.widget.ImageView gear = new android.widget.ImageView(this);

        gear.setImageResource(getResources().getIdentifier(
                "ic_gear", "drawable", getPackageName()));
        gear.setColorFilter(Ui.TXT_MAIN);
        gear.setContentDescription("设置");
        gear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                } catch (Throwable t) {
                    Toast.makeText(MainActivity.this, "设置页打不开：" + t, Toast.LENGTH_SHORT).show();
                }
            }
        });
        int gs = Ui.dp(this, 26);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(gs, gs);
        glp.leftMargin = Ui.dp(this, 10);
        header.addView(gear, glp);
        root.addView(header, wrap());


        View gap = new View(this);
        gap.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 14)));
        root.addView(gap);


        statusView = new TextView(this);
        statusView.setTextSize(13f);
        statusView.setTextColor(Ui.TXT_MAIN);
        statusView.setBackground(Ui.panelBg(this));
        statusView.setPadding(Ui.dp(this, 14), Ui.dp(this, 14),
                Ui.dp(this, 14), Ui.dp(this, 14));
        statusView.setLineSpacing(Ui.dp(this, 3), 1f);
        root.addView(statusView, wrap());


        ScrollView sv = new ScrollView(this);
        sv.setBackground(Ui.panelBg(this));
        sv.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        logView = new TextView(this);
        logView.setTextSize(11.5f);
        logView.setTextColor(0xFF2A2E35);
        logView.setTypeface(Typeface.MONOSPACE);
        logView.setLineSpacing(Ui.dp(this, 4), 1f);
        logView.setHorizontallyScrolling(false);
        logView.setMovementMethod(new ScrollingMovementMethod());
        logView.setText("");
        sv.addView(logView, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sv.setFillViewport(true);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = Ui.dp(this, 12);
        root.addView(sv, slp);


        grantBtn = wideBtn(Lang.s(this, "checkAuth"), new View.OnClickListener() {
            public void onClick(View v) { doGrant(); }
        });
        root.addView(grantBtn);

        root.addView(wideBtn(Lang.s(this, "installApk"), new View.OnClickListener() {
            public void onClick(View v) { askInstall(); }
        }));
        root.addView(wideBtn(Lang.s(this, "uninstallApp"), new View.OnClickListener() {
            public void onClick(View v) { askUninstall(); }
        }));
        root.addView(wideBtn(Lang.s(this, "viewVersion"), new View.OnClickListener() {
            public void onClick(View v) { showSelfInfo(); }
        }));

        setContentView(root);
        refreshStatus();
        showPlaceholderIfEmpty();


        playSplash(root);
    }



    private void playSplash(android.view.ViewGroup content) {
        final FrameLayout layer = new FrameLayout(this);
        layer.setBackgroundColor(0xFFF2F3F5);
        layer.setClickable(true);

        final LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        boxLp.gravity = Gravity.CENTER;
        layer.addView(box, boxLp);


        int iconPx = Ui.dp(this, 96);
        ImageView iv = new ImageView(this);
        try {
            iv.setImageResource(getApplicationInfo().icon);
        } catch (Throwable ignored) { }
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        box.addView(iv, new LinearLayout.LayoutParams(iconPx, iconPx));


        final TextView name = new TextView(this);
        name.setText("SideLoad");
        name.setTextSize(20f);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setTextColor(Ui.TXT_MAIN);
        name.setAlpha(0f);
        name.setTranslationY(Ui.dp(this, 12));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 18);
        box.addView(name, nlp);

        addContentView(layer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));


        iv.setAlpha(0f);
        iv.setScaleX(0.82f);
        iv.setScaleY(0.82f);
        iv.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(700)
                .setInterpolator(new DecelerateInterpolator())
                .start();


        name.postDelayed(new Runnable() {
            public void run() {
                name.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(600)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }
        }, 700);


        layer.postDelayed(new Runnable() {
            public void run() {
                layer.animate()
                        .alpha(0f)
                        .setDuration(280)
                        .withEndAction(new Runnable() {
                            public void run() {
                                try {
                                    ((ViewGroup) layer.getParent()).removeView(layer);
                                } catch (Throwable ignored) { }
                            }
                        })
                        .start();
            }
        }, 700 + 600 + 500);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
        showPlaceholderIfEmpty();

        ui.postDelayed(new Runnable() {
            public void run() { showPendingGrantResult(); }
        }, 400);
    }



    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }


    private Button wideBtn(String text, View.OnClickListener l) {
        Button b = Ui.wideButton(this, text);
        b.setOnClickListener(l);
        b.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = Ui.dp(this, 10);
        b.setLayoutParams(p);
        return b;
    }


    private void showPlaceholderIfEmpty() {
        if (logView == null) return;
        if (logView.getText() == null || logView.getText().toString().trim().isEmpty()) {
            logView.setText("SideLoad");
        }
    }

    private void log(String s) {
        String line = "[" + new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US)
                .format(new java.util.Date()) + "] " + s + "\n";
        logView.append(line);
        ui.postDelayed(new Runnable() {
            public void run() {
                View parent = (View) logView.getParent();
                if (parent instanceof ScrollView) {
                    ((ScrollView) parent).fullScroll(View.FOCUS_DOWN);
                }
            }
        }, 60);
    }

    private void refreshStatus() {
        String d = Zuku.describe(this);
        statusView.setText(d);

    }


    private void askInput(String title, String hint, String prefill,
                          String okText, final OnText ok) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.cardBg(this));
        int p = Ui.dp(this, 20);
        card.setPadding(p, Ui.dp(this, 20), p, Ui.dp(this, 16));

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(17f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Ui.TXT_MAIN);
        card.addView(t, wrap());

        TextView h = new TextView(this);
        h.setText(hint);
        h.setTextSize(12f);
        h.setTextColor(Ui.TXT_SUB);
        h.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 12));
        card.addView(h, wrap());

        final EditText et = new EditText(this);
        et.setText(prefill == null ? "" : prefill);
        et.setTextSize(13f);
        et.setSingleLine(true);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        et.setTextColor(Ui.TXT_MAIN);

        et.setBackground(Ui.round(this, 0x1F000000, 12f));
        if (title != null && title.contains("APK")) {
            et.setHint("/sdcard/Download/test.apk");
            et.setHintTextColor(0x66000000);
        }
        et.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        card.addView(et, wrap());

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setPadding(0, Ui.dp(this, 16), 0, 0);
        Button cancel = Ui.button(this, "取消");
        Button okBtn = Ui.button(this, okText);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bp.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
        btns.addView(cancel, bp);
        LinearLayout.LayoutParams bp2 = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bp2.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
        btns.addView(okBtn, bp2);
        card.addView(btns, wrap());

        final Dialog d = Ui.centerDialog(this, card);
        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { d.dismiss(); }
        });
        okBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String s = et.getText().toString().trim();
                d.dismiss();
                ok.on(s);
            }
        });
        d.show();
        Ui.slideUpIn(card);
    }

    private interface OnText { void on(String s); }




    private void doGrant() {
        boolean exists = false;
        boolean granted = false;
        boolean req = false;
        try {
            exists = Zuku.connect(this);
            log("provider 连接：" + (exists ? "OK" : "失败（Dhizuku 未安装 / 未激活）"));
            if (exists) {
                granted = Zuku.isGranted();
                log("授权状态：" + granted);
            }
            if (granted) {
                log(Zuku.selftest(this).trim());
            } else if (exists) {

                req = Zuku.requestPermission(this);
                log("拉起授权页：" + (req ? "成功" : "失败（版本不支持该 action）"));
            } else {
                log("Dhizuku 不存在，无法申请");
            }
        } catch (Throwable t) {
            log("检查异常：" + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
        refreshStatus();



        boolean viaPage = (!granted && exists && req);
        if (viaPage) {
            saveGrantResult(granted, exists, req);
        } else {
            clearGrantPending();
            showGrantDialog(granted, exists, req);
        }
    }


    private void clearGrantPending() {
        try {
            getSharedPreferences(SP_GRANT, MODE_PRIVATE).edit()
                    .putBoolean("pending", false).apply();
        } catch (Throwable ignored) { }
    }

    private static final String SP_GRANT = "dzi_grant";


    private void saveGrantResult(boolean granted, boolean exists, boolean req) {
        try {
            getSharedPreferences(SP_GRANT, MODE_PRIVATE).edit()
                    .putBoolean("pending", true)
                    .putBoolean("g", granted)
                    .putBoolean("e", exists)
                    .putBoolean("r", req)
                    .apply();
        } catch (Throwable ignored) { }
    }


    private void showPendingGrantResult() {
        try {
            android.content.SharedPreferences sp = getSharedPreferences(SP_GRANT, MODE_PRIVATE);
            if (!sp.getBoolean("pending", false)) return;
            boolean r0 = sp.getBoolean("r", false);
            sp.edit().putBoolean("pending", false).apply();


            boolean e = false;
            boolean g = false;
            try {
                e = Zuku.connect(this);
                if (e) g = Zuku.isGranted();
            } catch (Throwable ignored) { }
            refreshStatus();
            showGrantDialog(g, e, r0);
        } catch (Throwable ignored) { }
    }


    private void showGrantDialog(boolean granted, boolean exists, boolean req) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.cardBg(this));
        int p = Ui.dp(this, 20);
        card.setPadding(p, p, p, Ui.dp(this, 16));

        TextView title = new TextView(this);
        title.setTextSize(17);
        title.setTypeface(Typeface.DEFAULT_BOLD);

        if (granted) {
            title.setText("Dhizuku 已授权");
            title.setTextColor(Ui.GREEN);
            card.addView(title, new LinearLayout.LayoutParams(-1, -2));
        } else {
            title.setText("Dhizuku 未授权");
            title.setTextColor(Ui.RED);
            card.addView(title, new LinearLayout.LayoutParams(-1, -2));

            TextView l1 = new TextView(this);
            l1.setText("Dhizuku：" + (exists ? "存在" : "不存在"));
            l1.setTextSize(14);
            l1.setTextColor(Ui.YELLOW);
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-1, -2);
            lp1.topMargin = Ui.dp(this, 10);
            card.addView(l1, lp1);

            TextView l2 = new TextView(this);
            l2.setText("申请权限：" + (req ? "成功" : "失败"));
            l2.setTextSize(14);
            l2.setTextColor(Ui.YELLOW);
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, -2);
            lp2.topMargin = Ui.dp(this, 6);
            card.addView(l2, lp2);



            String reason = exists ? "拒绝授予权限" : "其他";
            TextView l3 = new TextView(this);
            l3.setText("原因：" + reason);
            l3.setTextSize(14);
            l3.setTextColor(Ui.YELLOW);
            LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(-1, -2);
            lp3.topMargin = Ui.dp(this, 6);
            card.addView(l3, lp3);
        }

        Button close = Ui.wideButton(this, "关闭");
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.topMargin = Ui.dp(this, 16);
        card.addView(close, clp);

        final Dialog d = Ui.centerDialog(this, card);
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { d.dismiss(); }
        });
        d.show();
        Ui.slideUpIn(card);
    }


    private void askInstall() {

        showFilePicker(new FilePick() {
            public void onPick(String apk) { startInstall(apk); }
        });
    }


    private void startInstall(final String apk) {
        log("开始安装：" + apk);

        new Thread(new Runnable() {
            public void run() {
                final String r = Zuku.installApk(MainActivity.this, apk);
                ui.post(new Runnable() {
                    public void run() { log("结果 → " + r); }
                });
            }
        }).start();
    }

    private void askUninstall() {
        askInput(Lang.s(MainActivity.this, "uninstallApp"), "填要卸载的包名", "", "开始卸载", new OnText() {
            public void on(String p) {
                if (p.isEmpty()) { log("包名为空，已取消"); return; }
                final String pk = p;
                log("开始卸载：" + pk);
                new Thread(new Runnable() {
                    public void run() {
                        final String r = Zuku.uninstallPkg(MainActivity.this, pk);
                        ui.post(new Runnable() {
                            public void run() { log("结果 → " + r); }
                        });
                    }
                }).start();
            }
        });
    }

    private void showSelfInfo() {
        try {
            android.content.pm.PackageInfo pi = getPackageManager()
                    .getPackageInfo(getPackageName(), 0);
            long ver = android.os.Build.VERSION.SDK_INT >= 28
                    ? pi.getLongVersionCode() : pi.versionCode;
            log("自身：" + pi.packageName + "  ver=" + pi.versionName + " (" + ver + ")");
            log("uid=" + android.os.Process.myUid());
            if (Zuku.connect(this)) {
                log("Dhizuku 授权：" + Zuku.isGranted());
            } else {
                log("Dhizuku 未连接");
            }
        } catch (Throwable t) {
            log("读取失败：" + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }


    interface FilePick { void onPick(String path); }


    private void showFilePicker(final FilePick cb) {
        final Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(Ui.panelBg(this));
        int p = Ui.dp(this, 16);
        box.setPadding(p, p, p, Ui.dp(this, 14));

        TextView title = new TextView(this);
        title.setText("选择 APK");
        title.setTextSize(17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Ui.TXT_MAIN);
        box.addView(title, new LinearLayout.LayoutParams(-1, -2));


        final TextView pathV = new TextView(this);
        pathV.setTextSize(11.5f);
        pathV.setTextColor(Ui.TXT_SUB);
        pathV.setSingleLine(true);
        pathV.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
        plp.topMargin = Ui.dp(this, 4);
        box.addView(pathV, plp);

        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView sv = new ScrollView(this);
        sv.addView(list);
        LinearLayout.LayoutParams svlp = new LinearLayout.LayoutParams(-1,
                (int) (getResources().getDisplayMetrics().heightPixels * 0.52f));
        svlp.topMargin = Ui.dp(this, 10);
        box.addView(sv, svlp);


        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = Ui.dp(this, 12);

        final Button up = Ui.button(this, "上一级");
        bar.addView(up, new LinearLayout.LayoutParams(0, Ui.dp(this, 46), 1f));

        final Button manual = Ui.button(this, "手动输入");
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, Ui.dp(this, 46), 1f);
        mlp.leftMargin = Ui.dp(this, 8);
        bar.addView(manual, mlp);

        final Button cancel = Ui.button(this, "取消");
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, Ui.dp(this, 46), 1f);
        clp.leftMargin = Ui.dp(this, 8);
        bar.addView(cancel, clp);

        box.addView(bar, blp);

        final Dialog dlg = Ui.centerDialog(this, box);
        final String[] cur = { defaultDir() };

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = new Runnable() {
            public void run() {
                pathV.setText(cur[0]);
                list.removeAllViews();
                java.io.File dir = new java.io.File(cur[0]);
                java.io.File[] fs = dir.listFiles();
                if (fs == null) {
                    list.addView(hintRow("（此目录无法读取）"));
                    return;
                }


                java.util.Arrays.sort(fs, new java.util.Comparator<java.io.File>() {
                    private boolean apk(java.io.File f) {
                        return f.isFile() && f.getName().toLowerCase().endsWith(".apk");
                    }
                    public int compare(java.io.File a, java.io.File b) {
                        boolean aa = apk(a), ba = apk(b);
                        if (aa != ba) return aa ? -1 : 1;
                        if (a.isDirectory() != b.isDirectory()) return a.isDirectory() ? -1 : 1;
                        return a.getName().compareToIgnoreCase(b.getName());
                    }
                });
                int n = 0;
                for (final java.io.File f : fs) {

                    if (f.getName().startsWith(".")) continue;
                    if (f.isDirectory()) {
                        list.addView(row(f.getName(), "目录", true, new View.OnClickListener() {
                            public void onClick(View v) {
                                cur[0] = f.getAbsolutePath();
                                renderRef[0].run();
                            }
                        }));
                        n++;
                    } else if (f.getName().toLowerCase().endsWith(".apk")) {
                        list.addView(row(f.getName(), sizeOf(f), false, new View.OnClickListener() {
                            public void onClick(View v) {
                                dlg.dismiss();
                                cb.onPick(f.getAbsolutePath());
                            }
                        }));
                        n++;
                    }
                }
                if (n == 0) list.addView(hintRow("（此目录没有子文件夹或 APK）"));
            }
        };
        renderRef[0].run();

        up.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                java.io.File f = new java.io.File(cur[0]);
                java.io.File parent = f.getParentFile();
                if (parent != null && parent.canRead()) {
                    cur[0] = parent.getAbsolutePath();
                    renderRef[0].run();
                }
            }
        });
        manual.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dlg.dismiss();
                askInput(Lang.s(MainActivity.this, "installApk"), "填 apk 的完整路径", "", "开始安装", new OnText() {
                    public void on(String p) {
                        if (p.isEmpty()) { log("路径为空，已取消"); return; }
                        cb.onPick(p);
                    }
                });
            }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dlg.dismiss(); }
        });

        dlg.show();
        Ui.slideUpIn(box);
    }


    private String defaultDir() {
        java.io.File dl = new java.io.File("/sdcard/Download");
        if (dl.isDirectory() && dl.canRead()) return dl.getAbsolutePath();
        return "/sdcard";
    }


    private LinearLayout row(String name, String tag, boolean isDir, View.OnClickListener l) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
        r.setMinimumHeight(Ui.dp(this, 48));
        r.setOnClickListener(l);

        TextView t = new TextView(this);
        t.setText(name);
        t.setTextSize(14);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        t.setTextColor(isDir ? Ui.BLUE : Ui.TXT_MAIN);
        if (isDir) t.setTypeface(Typeface.DEFAULT_BOLD);
        r.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView g = new TextView(this);
        g.setText(tag);
        g.setTextSize(11.5f);
        g.setTextColor(Ui.TXT_SUB);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-2, -2);
        glp.leftMargin = Ui.dp(this, 8);
        r.addView(g, glp);
        return r;
    }

    private TextView hintRow(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(13);
        t.setTextColor(Ui.TXT_SUB);
        t.setPadding(Ui.dp(this, 4), Ui.dp(this, 18), Ui.dp(this, 4), Ui.dp(this, 18));
        return t;
    }


    private String sizeOf(java.io.File f) {
        long b = f.length();
        if (b >= 1024L * 1024L) return String.format("%.1f MB", b / 1048576.0);
        if (b >= 1024L) return (b / 1024L) + " KB";
        return b + " B";
    }


    private String defaultApk() {
        try {
            java.io.File dir = new java.io.File("/sdcard/Download");
            java.io.File best = null;
            java.io.File[] fs = dir.listFiles();
            if (fs != null) {
                for (java.io.File f : fs) {
                    if (!f.isFile() || !f.getName().toLowerCase().endsWith(".apk")) continue;
                    if (best == null || f.lastModified() > best.lastModified()) best = f;
                }
            }
            if (best != null) return best.getAbsolutePath();
        } catch (Throwable ignored) { }
        return "/sdcard/Download/";
    }
}
