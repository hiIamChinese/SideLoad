package com.dhizuku.installer;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;


public final class SettingsActivity extends Activity {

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
        title.setText(Lang.s(this, "settings"));
        title.setTextSize(26f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF1F2328);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.topMargin = Ui.dp(this, 24);
        tlp.bottomMargin = Ui.dp(this, 12);
        root.addView(title, tlp);


        root.addView(itemRow(Lang.s(this, "installMode"), "ic_install_mode", new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(SettingsActivity.this, InstallModeActivity.class));
                } catch (Throwable t) {
                    android.widget.Toast.makeText(SettingsActivity.this,
                            "打不开：" + t, android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        }), new LinearLayout.LayoutParams(-1, -2));


        root.addView(itemRow(Lang.s(this, "language"), "ic_language", new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(SettingsActivity.this, LanguageActivity.class));
                } catch (Throwable t) {
                    android.widget.Toast.makeText(SettingsActivity.this,
                            "打不开：" + t, android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        }), new LinearLayout.LayoutParams(-1, -2));

        root.addView(itemRow(Lang.s(this, "permissions"), "ic_lock", new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(SettingsActivity.this, PermissionsActivity.class));
                } catch (Throwable t) {
                    android.widget.Toast.makeText(SettingsActivity.this,
                            "打不开：" + t, android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        }), new LinearLayout.LayoutParams(-1, -2));


        root.addView(itemRow(Lang.s(this, "about"), "ic_info", new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(SettingsActivity.this, AboutActivity.class));
                } catch (Throwable t) {
                    android.widget.Toast.makeText(SettingsActivity.this,
                            "打不开：" + t, android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        }), new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
    }


    private LinearLayout itemRow(String text, String iconName, View.OnClickListener l) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(Ui.dp(this, 64));
        r.setOnClickListener(l);

        ImageView ic = new ImageView(this);
        ic.setImageResource(resId(iconName, "drawable"));
        ic.setColorFilter(0xFF1F2328);
        r.addView(ic, new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24)));

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(17f);
        tv.setTextColor(0xFF1F2328);
        LinearLayout.LayoutParams tvlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tvlp.leftMargin = Ui.dp(this, 22);
        r.addView(tv, tvlp);

        ImageView ch = new ImageView(this);
        ch.setImageResource(resId("ic_chevron", "drawable"));
        ch.setColorFilter(0xFF9AA0A6);
        r.addView(ch, new LinearLayout.LayoutParams(Ui.dp(this, 20), Ui.dp(this, 20)));
        return r;
    }

    private int resId(String name, String type) {
        return getResources().getIdentifier(name, type, getPackageName());
    }
}
