package com.dhizuku.installer;

import android.app.Activity;
import android.app.LocaleManager;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.LocaleList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public final class LanguageActivity extends Activity {

    private final TextView[] nameViews = new TextView[Lang.CODES.length + 1];
    private final ImageView[] checkIcons = new ImageView[Lang.CODES.length + 1];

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

        TextView title = new TextView(this);
        title.setText(Lang.s(this, "language"));
        title.setTextSize(26f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF1F2328);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.topMargin = Ui.dp(this, 24);
        tlp.bottomMargin = Ui.dp(this, 8);
        root.addView(title, tlp);

        root.addView(row(0, Lang.s(this, "followSystem"), ""), new LinearLayout.LayoutParams(-1, -2));

        for (int i = 0; i < Lang.CODES.length; i++) {
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            rlp.topMargin = Ui.dp(this, 2);
            root.addView(row(i + 1, Lang.NAMES[i], Lang.CODES[i]), rlp);
        }

        setContentView(root);
        refresh();
    }

    private LinearLayout row(final int pos, String name, final String code) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(Ui.dp(this, 56));
        r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pick(code); }
        });

        TextView t = new TextView(this);
        t.setText(name);
        t.setTextSize(16f);
        t.setTextColor(0xFF1F2328);
        nameViews[pos] = t;
        r.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageView ic = new ImageView(this);
        ic.setImageResource(resId("ic_state_ok", "drawable"));
        ic.setVisibility(View.INVISIBLE);
        checkIcons[pos] = ic;
        r.addView(ic, new LinearLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22)));
        return r;
    }

    private void refresh() {
        String cur = Lang.code(this);
        int pos = 0;
        for (int i = 0; i < Lang.CODES.length; i++) {
            if (Lang.CODES[i].equals(cur)) { pos = i + 1; break; }
        }
        for (int i = 0; i < checkIcons.length; i++) {
            if (checkIcons[i] == null) continue;
            checkIcons[i].setVisibility(i == pos ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private void pick(String code) {
        Lang.set(this, code == null ? "" : code);
        applySystemLocale(code);
        refresh();
        Intent i = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (i != null) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        }
        finish();
    }

    private void applySystemLocale(String code) {
        if (Build.VERSION.SDK_INT < 33) return;
        try {
            LocaleManager lm = getSystemService(LocaleManager.class);
            if (lm == null) return;
            if (code == null || code.length() == 0) {
                lm.setApplicationLocales(LocaleList.getEmptyLocaleList());
            } else {
                lm.setApplicationLocales(new LocaleList(Locale.forLanguageTag(code)));
            }
        } catch (Throwable ignored) { }
    }

    private int resId(String name, String type) {
        return getResources().getIdentifier(name, type, getPackageName());
    }
}
