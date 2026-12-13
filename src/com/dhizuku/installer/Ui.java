package com.dhizuku.installer;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;


final class Ui {


    static final int TXT_MAIN = 0xFF1F2328;
    static final int TXT_SUB  = 0xFF6B7280;

    static final int BLUE     = 0xFF1A6FE0;
    static final int RED      = 0xFFD93025;
    static final int GREEN    = 0xFF188038;

    static final int YELLOW   = 0xFFB26A00;


    static final int CARD_BG  = 0xF8FFFFFF;

    static final int BTN_BG   = 0xFFE8F1FE;
    static final int BTN_DOWN = 0xFFD3E3FD;

    private Ui() { }

    static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }


    static Drawable round(Context c, int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }


    static Drawable cardBg(Context c) {
        return round(c, CARD_BG, 22f);
    }


    static Drawable panelBg(Context c) {
        return round(c, 0xFFFFFFFF, 16f);
    }


    static Button button(Context c, String text) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14f);
        b.setTextColor(BLUE);
        b.setLongClickable(false);
        b.setSoundEffectsEnabled(false);
        b.setStateListAnimator(null);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        StateListDrawable sl = new StateListDrawable();
        sl.addState(new int[]{ android.R.attr.state_pressed }, round(c, BTN_DOWN, 14f));
        sl.addState(new int[]{ }, round(c, BTN_BG, 14f));
        b.setBackground(sl);
        b.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        return b;
    }


    static Button wideButton(Context c, String text) {
        Button b = button(c, text);
        b.setTextSize(14.5f);
        return b;
    }


    static Dialog centerDialog(Activity a, View content) {
        Dialog d = new Dialog(a, android.R.style.Theme_Translucent_NoTitleBar);
        FrameLayout wrap = new FrameLayout(a);
        wrap.setPadding(dp(a, 22), 0, dp(a, 22), 0);
        wrap.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        d.setContentView(wrap);

        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.dimAmount = 0.40f;
            lp.gravity = Gravity.CENTER;
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            w.setAttributes(lp);
        }
        return d;
    }


    static void slideUpIn(View card) {
        final float from = dp(card.getContext(), 60);
        card.setTranslationY(from);
        card.setAlpha(0f);
        card.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(300)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }
}
