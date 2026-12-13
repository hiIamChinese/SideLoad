package com.dhizuku.installer;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;


public final class PermissionsActivity extends Activity {

    private String[] NAMES;
    private String[] DESCS;

    private ImageView[] stateIcons;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        NAMES = new String[]{
                Lang.s(this, "allFiles"),
                Lang.s(this, "unknownSources"),
                Lang.s(this, "dhizukuAuth")
        };
        DESCS = new String[]{
                Lang.s(this, "allFilesDesc"),
                Lang.s(this, "unknownSourcesDesc"),
                Lang.s(this, "dhizukuAuthDesc")
        };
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


        TextView title = new TextView(this);
        title.setText(Lang.s(this, "permissions"));
        title.setTextSize(26f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF1F2328);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.topMargin = Ui.dp(this, 24);
        tlp.bottomMargin = Ui.dp(this, 8);
        root.addView(title, tlp);

        stateIcons = new ImageView[NAMES.length];
        for (int i = 0; i < NAMES.length; i++) {
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) rlp.topMargin = Ui.dp(this, 4);
            root.addView(permRow(i), rlp);
        }

        setContentView(root);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }


    private LinearLayout permRow(final int idx) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(Ui.dp(this, 64));
        r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { jump(idx); }
        });

        ImageView st = new ImageView(this);
        st.setImageResource(resId("ic_state_bad", "drawable"));
        stateIcons[idx] = st;
        r.addView(st, new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24)));

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(this);
        name.setText(NAMES[idx]);
        name.setTextSize(16f);
        name.setTextColor(0xFF1F2328);
        box.addView(name, new LinearLayout.LayoutParams(-1, -2));

        TextView desc = new TextView(this);
        desc.setText(DESCS[idx]);
        desc.setTextSize(12f);
        desc.setTextColor(0xFF6B7280);
        box.addView(desc, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, -2, 1f);
        blp.leftMargin = Ui.dp(this, 16);
        r.addView(box, blp);

        ImageView ch = new ImageView(this);
        ch.setImageResource(resId("ic_chevron", "drawable"));
        ch.setColorFilter(0xFF9AA0A6);
        r.addView(ch, new LinearLayout.LayoutParams(Ui.dp(this, 20), Ui.dp(this, 20)));
        return r;
    }


    private void refresh() {
        boolean[] ok = { hasAllFiles(), canInstall(), dhizukuOk() };
        for (int i = 0; i < ok.length && i < stateIcons.length; i++) {
            if (stateIcons[i] == null) continue;
            stateIcons[i].setImageResource(resId(
                    ok[i] ? "ic_state_ok" : "ic_state_bad", "drawable"));
        }
    }

    private boolean hasAllFiles() {
        try {
            if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager();
            return checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) { return false; }
    }

    private boolean canInstall() {
        try {
            if (Build.VERSION.SDK_INT >= 26) return getPackageManager().canRequestPackageInstalls();
            return true;
        } catch (Throwable t) { return false; }
    }

    private boolean dhizukuOk() {
        try {
            return Zuku.connect(this) && Zuku.isGranted();
        } catch (Throwable t) { return false; }
    }


    private void jump(int idx) {
        try {
            if (idx == 0) {
                if (Build.VERSION.SDK_INT >= 30) {
                    startActivity(new android.content.Intent(
                            android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                            Uri.parse("package:" + getPackageName())));
                }
            } else if (idx == 1) {
                if (Build.VERSION.SDK_INT >= 26) {
                    startActivity(new android.content.Intent(
                            android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:" + getPackageName())));
                }
            } else {

                if (!Zuku.connect(this)) {
                    Toast.makeText(this, "Dhizuku 不可用", Toast.LENGTH_SHORT).show();
                } else if (Zuku.isGranted()) {
                    Toast.makeText(this, "已授权", Toast.LENGTH_SHORT).show();
                } else {
                    Zuku.requestPermission(this);
                }
            }
        } catch (Throwable t) {
            Toast.makeText(this, "打不开：" + t, Toast.LENGTH_LONG).show();
        }
    }

    private int resId(String name, String type) {
        return getResources().getIdentifier(name, type, getPackageName());
    }
}
