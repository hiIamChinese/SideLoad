package com.dhizuku.installer;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;


public final class InstallModeActivity extends Activity {

    static final String SP = "dhi_mode";
    static final String KEY_MODE = "cur_mode";
    static final String KEY_USE = "use_mode";

    private static final int N = 3;
    private final TextView[] stText = new TextView[N];
    private final ImageView[] stIcon = new ImageView[N];
    private final TextView[] groupTitle = new TextView[N];
    private final LinearLayout[] cardList = new LinearLayout[N];
    private Switch useSwitch;
    private TextView curHint;

    private int curMode = 2;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences sp = getSharedPreferences(SP, MODE_PRIVATE);
        curMode = sp.getInt(KEY_MODE, 2);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFFFFF);
        int p = Ui.dp(this, 20);
        root.setPadding(p, Ui.dp(this, 8), p, p);
        root.setClipChildren(false);
        root.setClipToPadding(false);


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
        title.setText(Lang.s(this, "installMode"));
        title.setTextSize(26f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF1F2328);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.topMargin = Ui.dp(this, 24);
        tlp.bottomMargin = Ui.dp(this, 4);
        root.addView(title, tlp);

        addSection(root, 0, Lang.s(this, "systemInstall"), Lang.s(this, "checkSystem"));
        addSection(root, 1, Lang.s(this, "shizukuInstall"), "检查 Shizuku");
        addSection(root, 2, Lang.s(this, "dhizukuInstall"), "检查 Dhizuku");


        LinearLayout swRow = new LinearLayout(this);
        swRow.setOrientation(LinearLayout.HORIZONTAL);
        swRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams swlp = new LinearLayout.LayoutParams(-1, -2);
        swlp.topMargin = Ui.dp(this, 28);

        TextView swLabel = new TextView(this);
        swLabel.setText(Lang.s(this, "useCurrentMode"));
        swLabel.setTextSize(16f);
        swLabel.setTextColor(0xFF1F2328);
        swRow.addView(swLabel, new LinearLayout.LayoutParams(0, -2, 1f));

        useSwitch = new Switch(this);
        useSwitch.setChecked(sp.getBoolean(KEY_USE, true));
        useSwitch.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton v, boolean checked) {
                getSharedPreferences(SP, MODE_PRIVATE).edit()
                        .putBoolean(KEY_USE, checked).apply();
                refreshHint();
            }
        });
        swRow.addView(useSwitch, new LinearLayout.LayoutParams(-2, -2));
        root.addView(swRow, swlp);

        curHint = new TextView(this);
        curHint.setTextSize(12f);
        curHint.setTextColor(0xFF6B7280);
        curHint.setLineSpacing(Ui.dp(this, 3), 1f);
        LinearLayout.LayoutParams chlp = new LinearLayout.LayoutParams(-1, -2);
        chlp.topMargin = Ui.dp(this, 8);
        root.addView(curHint, chlp);

        setContentView(root);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }


    private void addSection(LinearLayout root, final int idx, String group, String btnText) {

        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(cardBg(idx == 0 ? 1 : 1, false));
        int cp = Ui.dp(this, 14);
        card.setPadding(cp, cp, cp, cp);
        cardList[idx] = card;

        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.topMargin = Ui.dp(this, 14);
        root.addView(card, clp);


        card.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                int a = e.getAction();
                if (a == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(1.015f).scaleY(1.015f).setDuration(90).start();
                    v.setBackground(cardBg(2, idx == curMode));
                } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(160).start();
                    v.setBackground(cardBg(1, idx == curMode));
                }
                return false;
            }
        });
        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickMode(idx); }
        });

        final TextView g = new TextView(this);
        g.setText(group);
        g.setTextSize(13f);
        g.setTypeface(Typeface.DEFAULT_BOLD);
        g.setTextColor(0xFF6B7280);
        groupTitle[idx] = g;
        card.addView(g, new LinearLayout.LayoutParams(-1, -2));

        Button btn = Ui.button(this, btnText);
        btn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { refresh(); }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        blp.topMargin = Ui.dp(this, 10);
        card.addView(btn, blp);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = Ui.dp(this, 10);

        TextView t = new TextView(this);
        t.setTextSize(15f);
        t.setTextColor(0xFF6B7280);
        stText[idx] = t;
        row.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageView ic = new ImageView(this);
        ic.setVisibility(View.GONE);
        stIcon[idx] = ic;
        row.addView(ic, new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24)));

        card.addView(row, rlp);


        TextView note = new TextView(this);
        note.setTextSize(11.5f);
        note.setLineSpacing(Ui.dp(this, 2), 1f);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, -2);
        nlp.topMargin = Ui.dp(this, 6);
        card.addView(note, nlp);
        if (idx == 0) {

            note.setVisibility(View.GONE);
        } else {
            note.setTag("note" + idx);
            noteMap[idx] = note;
        }
    }


    private android.graphics.drawable.Drawable cardBg(int strokeDp, boolean selected) {
        android.graphics.drawable.GradientDrawable g =
                new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        g.setColor(0xFFFFFFFF);
        g.setCornerRadius(Ui.dp(this, 14));
        g.setStroke(Ui.dp(this, strokeDp), selected ? 0xFF1A6FE0 : 0xFFE2E4E8);
        return g;
    }

    private final TextView[] noteMap = new TextView[N];

    private void pickMode(int idx) {
        curMode = idx;
        getSharedPreferences(SP, MODE_PRIVATE).edit()
                .putInt(KEY_MODE, idx).apply();
        refresh();
    }

    private void refresh() {
        boolean[] ok = { systemOk(), shizukuOk(), dhizukuOk() };
        setState(0, ok[0], systemReason());
        setState(1, ok[1], shizukuReason());
        setState(2, ok[2], dhizukuReason());


        TextView sn = noteMap[1];
        if (sn != null) {
            if (ok[1]) {
                sn.setVisibility(View.GONE);
            } else {
                sn.setVisibility(View.VISIBLE);
                sn.setText("（Shizuku 不可用，无法用此方式安装）");
                sn.setTextColor(0xFFD93025);
            }
        }


        String[] names = { Lang.s(this, "systemInstall"), Lang.s(this, "shizukuInstall"), Lang.s(this, "dhizukuInstall") };
        for (int i = 0; i < N; i++) {
            if (groupTitle[i] == null) continue;
            groupTitle[i].setText(i == curMode ? names[i] + "   · 当前" : names[i]);
            groupTitle[i].setTextColor(i == curMode ? 0xFF1A6FE0 : 0xFF6B7280);
            if (cardList[i] != null) cardList[i].setBackground(cardBg(1, i == curMode));
        }
        refreshHint();
    }

    private void refreshHint() {
        if (curHint == null) return;
        String[] names = { Lang.s(this, "systemInstall"), Lang.s(this, "shizukuInstall"), Lang.s(this, "dhizukuInstall") };
        boolean use = useSwitch != null && useSwitch.isChecked();
        boolean silentOk = (curMode == 2) && dhizukuOk();
        StringBuilder sb = new StringBuilder();
        sb.append(Lang.s(this, "currentMode")).append(names[curMode])
          .append(use ? "（已启用）" : "（已停用）");
        if (use && !silentOk) {
            sb.append("\n注意：该方式无法静默安装，点「静默安装 APK」仍会弹系统界面或失败");
        }
        curHint.setText(sb.toString());
        curHint.setTextColor(use && !silentOk ? 0xFFB26A00 : 0xFF6B7280);
    }

    private void setState(int idx, boolean ok, String reason) {
        TextView t = stText[idx];
        ImageView ic = stIcon[idx];
        if (t == null || ic == null) return;
        if (ok) {
            t.setText(Lang.s(this, "statusOk"));
            t.setTextColor(0xFF188038);
            ic.setImageResource(resId("ic_state_ok", "drawable"));
        } else {
            t.setText(Lang.s(this, "statusBad") + (reason == null ? "" : "（" + reason + "）"));
            t.setTextColor(0xFFD93025);
            ic.setImageResource(resId("ic_state_bad", "drawable"));
        }
        ic.setVisibility(View.VISIBLE);
    }



    private boolean systemOk() {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(Uri.parse("file:///sdcard/tmp_probe.apk"),
                    "application/vnd.android.package-archive");
            boolean has = getPackageManager().resolveActivity(i,
                    PackageManager.MATCH_DEFAULT_ONLY) != null;
            boolean allow = Build.VERSION.SDK_INT < 26
                    || getPackageManager().canRequestPackageInstalls();
            return has && allow;
        } catch (Throwable t) { return false; }
    }

    private String systemReason() {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(Uri.parse("file:///sdcard/tmp_probe.apk"),
                    "application/vnd.android.package-archive");
            if (getPackageManager().resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY) == null)
                return "无安装程序";
            if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls())
                return "未允许安装未知应用";
        } catch (Throwable ignored) { }
        return null;
    }

    private boolean shizukuOk() {
        String[] pkgs = { "com.hamondev.shevery", "moe.shizuku.manager", "moe.shizuku.privileged.api" };
        for (String pk : pkgs) {
            try {
                getPackageManager().getPackageInfo(pk, 0);
                return true;
            } catch (Throwable ignored) { }
        }
        return false;
    }

    private String shizukuReason() {
        return shizukuOk() ? null : "未安装 Shizuku";
    }

    private boolean dhizukuOk() {
        try {
            return Zuku.connect(this) && Zuku.isGranted();
        } catch (Throwable t) { return false; }
    }

    private String dhizukuReason() {
        try {
            if (!Zuku.connect(this)) return "Dhizuku 不可用";
            if (!Zuku.isGranted()) return "未授权";
        } catch (Throwable t) { return "检测异常"; }
        return null;
    }

    private int resId(String name, String type) {
        return getResources().getIdentifier(name, type, getPackageName());
    }
}
