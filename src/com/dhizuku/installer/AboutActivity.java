package com.dhizuku.installer;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;


public final class AboutActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFFFFF);
        int p = Ui.dp(this, 20);
        root.setPadding(p, Ui.dp(this, 8), p, p);


        ImageView back = new ImageView(this);
        back.setImageResource(resId("ic_arrow_back", "drawable"));
        back.setColorFilter(0xFF1F2328);
        back.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        back.setContentDescription("返回");
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        root.addView(back, new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));


        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setGravity(Gravity.CENTER_HORIZONTAL);

        ImageView icon = new ImageView(this);
        icon.setImageResource(resId("ic_launcher", "mipmap"));
        int sz = Ui.dp(this, 96);
        head.addView(icon, new LinearLayout.LayoutParams(sz, sz));

        TextView ver = new TextView(this);
        ver.setText("SideLoad v" + versionName());
        ver.setTextSize(12.5f);
        ver.setTextColor(0xFF6B7280);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(-2, -2);
        vlp.topMargin = Ui.dp(this, 12);
        head.addView(ver, vlp);

        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
        hlp.topMargin = Ui.dp(this, 40);
        root.addView(head, hlp);


        Button upd = Ui.button(this, Lang.s(this, "checkUpdate"));
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        ulp.topMargin = Ui.dp(this, 32);
        upd.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { checkUpdate(); }
        });
        root.addView(upd, ulp);


        Button lic = Ui.button(this, Lang.s(this, "licenses"));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        llp.topMargin = Ui.dp(this, 10);
        lic.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showLicense(); }
        });
        root.addView(lic, llp);

        setContentView(root);
    }


    private static final String[][] LIBS = {
            {
                    "Dhizuku",
                    "DeviceOwner 代理 PackageInstaller，用于静默安装 / 卸载应用",
                    "Apache-2.0",
                    "https://github.com/iamr0s/Dhizuku"
            }
    };


    private void showLicense() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.cardBg(this));
        int p = Ui.dp(this, 16);
        card.setPadding(p, Ui.dp(this, 70), p, Ui.dp(this, 14));

        TextView t = new TextView(this);
        t.setText(Lang.s(this, "licenses"));
        t.setTextSize(18f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Ui.TXT_MAIN);
        t.setGravity(Gravity.CENTER);
        card.addView(t, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < LIBS.length; i++) {
            LinearLayout row = licenseRow(LIBS[i]);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) rlp.topMargin = Ui.dp(this, 8);
            list.addView(row, rlp);
        }

        ScrollView sv = new ScrollView(this);
        sv.addView(list);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 340));
        slp.topMargin = Ui.dp(this, 12);
        card.addView(sv, slp);

        Button ok = Ui.button(this, "确定");
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 46));
        clp.topMargin = Ui.dp(this, 12);
        card.addView(ok, clp);

        final Dialog d = Ui.centerDialog(this, card);
        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { d.dismiss(); }
        });
        d.show();
        Ui.slideUpIn(card);
    }


    private LinearLayout licenseRow(final String[] lib) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setBackground(Ui.round(this, 0xFFF7F8FA, 12f));
        int p = Ui.dp(this, 14);
        r.setPadding(p, p, p, p);
        r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openUrl(lib[3]); }
        });

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = new TextView(this);
        name.setText(lib[0]);
        name.setTextSize(16f);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setTextColor(Ui.TXT_MAIN);
        top.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageView ext = new ImageView(this);
        ext.setImageResource(resId("ic_open_new", "drawable"));
        ext.setColorFilter(0xFF6B7280);
        top.addView(ext, new LinearLayout.LayoutParams(Ui.dp(this, 20), Ui.dp(this, 20)));

        r.addView(top, new LinearLayout.LayoutParams(-1, -2));

        TextView desc = new TextView(this);
        desc.setText(lib[1]);
        desc.setTextSize(12.5f);
        desc.setTextColor(Ui.TXT_SUB);
        desc.setLineSpacing(Ui.dp(this, 3), 1f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, -2);
        dlp.topMargin = Ui.dp(this, 6);
        r.addView(desc, dlp);

        TextView lic = new TextView(this);
        lic.setText("许可：" + lib[2]);
        lic.setTextSize(12f);
        lic.setTextColor(Ui.TXT_SUB);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, -2);
        llp.topMargin = Ui.dp(this, 4);
        r.addView(lic, llp);
        return r;
    }


    private void openUrl(String url) {
        if (url == null || url.length() == 0) {
            Toast.makeText(this, "链接待填写", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable t) {
            Toast.makeText(this, "打不开链接：" + t, Toast.LENGTH_SHORT).show();
        }
    }


    private static final String PROJECT_URL = "https://github.com/hiIamChinese/SideLoad";


    private void checkUpdate() {
        final String cur = versionName();
        Toast.makeText(this, "正在检查更新…", Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            public void run() {
                String tag = null;
                String err = null;
                try {
                    java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(
                            "https://api.github.com/repos/hiIamChinese/SideLoad/releases/latest")
                            .openConnection();
                    c.setConnectTimeout(5000);
                    c.setReadTimeout(5000);
                    c.setRequestProperty("User-Agent", "SideLoad");
                    c.setRequestProperty("Accept", "application/vnd.github+json");
                    int code = c.getResponseCode();
                    if (code == 200) {
                        java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                        java.io.InputStream in = c.getInputStream();
                        byte[] buf = new byte[4096];
                        int n;
                        while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
                        in.close();
                        c.disconnect();
                        String json = new String(bo.toByteArray(), "UTF-8");
                        int ki = json.indexOf("tag_name");
                        if (ki > 0) {
                            int q1 = json.indexOf(34, ki + 10);
                            int q2 = q1 > 0 ? json.indexOf(34, q1 + 1) : -1;
                            if (q2 > q1) tag = json.substring(q1 + 1, q2);
                        }
                    } else if (code == 404) {
                        tag = "";
                    } else {
                        err = "HTTP " + code;
                    }
                } catch (Throwable t) {
                    err = t.getClass().getSimpleName();
                }
                final String fTag = tag;
                final String fErr = err;
                runOnUiThread(new Runnable() {
                    public void run() { onCheckResult(cur, fTag, fErr); }
                });
            }
        }).start();
    }

    private void onCheckResult(final String cur, String tag, String err) {
        if (err != null) {
            Toast.makeText(this, "检查失败（" + err + "），已打开项目页", Toast.LENGTH_LONG).show();
            openProject();
            return;
        }
        if (tag == null || tag.length() == 0) {
            Toast.makeText(this, "GitHub 暂无发布版本", Toast.LENGTH_SHORT).show();
            openProject();
            return;
        }
        String t = tag;
        if (t.startsWith("v") || t.startsWith("V")) t = t.substring(1);
        if (cmpVersion(t, cur) > 0) {
            showUpdateSheet(cur, tag);
        } else {
            Toast.makeText(this, "已是最新版本（v" + cur + "）", Toast.LENGTH_SHORT).show();
        }
    }

    private int cmpVersion(String a, String b) {
        String[] x = a.split("\\.");
        String[] y = b.split("\\.");
        int n = Math.max(x.length, y.length);
        for (int i = 0; i < n; i++) {
            int vx = i < x.length ? num(x[i]) : 0;
            int vy = i < y.length ? num(y[i]) : 0;
            if (vx != vy) return vx > vy ? 1 : -1;
        }
        return 0;
    }

    private int num(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Throwable t) {
            return 0;
        }
    }

    private void showUpdateSheet(final String cur, final String tag) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.cardBg(this));
        int p = Ui.dp(this, 20);
        card.setPadding(p, p, p, Ui.dp(this, 16));

        TextView t = new TextView(this);
        t.setText("发现新版本");
        t.setTextSize(17f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Ui.TXT_MAIN);
        card.addView(t, new LinearLayout.LayoutParams(-1, -2));

        TextView body = new TextView(this);
        body.setText("当前版本：v" + cur + "\nGitHub 最新：" + tag);
        body.setTextSize(13.5f);
        body.setTextColor(Ui.TXT_SUB);
        body.setLineSpacing(Ui.dp(this, 4), 1f);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = Ui.dp(this, 10);
        card.addView(body, blp);

        Button go = Ui.button(this, "打开下载页");
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        glp.topMargin = Ui.dp(this, 16);
        card.addView(go, glp);

        Button cancel = Ui.button(this, "取消");
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        clp.topMargin = Ui.dp(this, 8);
        card.addView(cancel, clp);

        final Dialog d = Ui.centerDialog(this, card);
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { d.dismiss(); openReleases(); }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { d.dismiss(); }
        });
        d.show();
        Ui.slideUpIn(card);
    }

    private void openReleases() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(PROJECT_URL + "/releases")));
        } catch (Throwable t) {
            Toast.makeText(this, "打不开链接：" + t, Toast.LENGTH_SHORT).show();
        }
    }

    private void openProject() {
        if (PROJECT_URL == null || PROJECT_URL.length() == 0) {
            Toast.makeText(this, "项目地址待填写", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(PROJECT_URL)));
        } catch (Throwable t) {
            Toast.makeText(this, "打不开链接：" + t, Toast.LENGTH_SHORT).show();
        }
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Throwable t) {
            return "?";
        }
    }

    private int resId(String name, String type) {
        return getResources().getIdentifier(name, type, getPackageName());
    }
}
