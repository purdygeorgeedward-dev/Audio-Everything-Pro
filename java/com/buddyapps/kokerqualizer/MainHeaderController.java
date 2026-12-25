package com.buddyapps.kokerqualizer;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Owns the top header (audit P5-7): the drawer button, the wordmark, the orb pill, the DSP status
 * pill and the shutdown pill.
 *
 * <p>The status pill doubles as the app's passive error surface, so it is the one part of this region
 * that is updated from every state broadcast; the activity just hands it text, an active flag and the
 * active preset's accent.
 */
class MainHeaderController {
    interface Host {
        void openDrawer();

        void toggleBubble();

        void openHealthPanel();

        void shutdownApp();

        /** Mirrors {@code BubbleOverlayManager.canDraw(activity)} for the orb pill's on/off state. */
        boolean canShowBubble();
    }

    private final Context ctx;
    private final Host host;

    private LinearLayout header;
    private TextView titleTv;
    private TextView menuBtn;
    private TextView bubblePill;
    private TextView statusPill;

    MainHeaderController(Context ctx, Host host) {
        this.ctx = ctx;
        this.host = host;
    }

    View build() {
        header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackground(AdvancedStyle.panel(ctx, 8));
        header.setPadding(UiStyle.dp(ctx, 12), UiStyle.dp(ctx, 10),
                UiStyle.dp(ctx, 14), UiStyle.dp(ctx, 10));

        menuBtn = AdvancedStyle.makeButton(ctx, "≡", false, ProTheme.accent(ctx));
        menuBtn.setTextColor(ProTheme.TEXT);
        menuBtn.setTextSize(26f);
        menuBtn.setGravity(Gravity.CENTER);
        menuBtn.setPadding(UiStyle.dp(ctx, 8), UiStyle.dp(ctx, 2),
                UiStyle.dp(ctx, 12), UiStyle.dp(ctx, 2));
        menuBtn.setOnClickListener(v -> {
            UiStyle.hapticTick(v, ctx);
            host.openDrawer();
        });
        header.addView(menuBtn);

        titleTv = new TextView(ctx);
        // 2026-12-08 renamed; old: titleTv.setText("KOKERQUALIZER");
        // 2026-12-14 renamed to Audio Everything Pro; old: titleTv.setText("AUDIO EQUALIZER PRO");
        titleTv.setText("AUDIO EVERYTHING PRO");
        titleTv.setTextColor(ProTheme.TEXT);
        titleTv.setTextSize(14.5f);
        titleTv.setTypeface(ProTheme.FACE_MEDIUM);
        titleTv.setLetterSpacing(0.05f);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(titleTv, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        bubblePill = AdvancedStyle.makeButton(ctx, "🫧", false, UiStyle.ACCENT_GREEN);
        bubblePill.setTextSize(12f);
        bubblePill.setPadding(UiStyle.dp(ctx, 8), UiStyle.dp(ctx, 4),
                UiStyle.dp(ctx, 8), UiStyle.dp(ctx, 4));
        bubblePill.setOnClickListener(v -> {
            UiStyle.hapticTick(v, ctx);
            host.toggleBubble();
        });
        LinearLayout.LayoutParams bpLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bpLp.rightMargin = UiStyle.dp(ctx, 5);
        header.addView(bubblePill, bpLp);
        // 2026-12-08: the floating orb is off (SYSTEM_ALERT_WINDOW removed); hide its pill.
        if (!Features.FLOATING_ORB) bubblePill.setVisibility(android.view.View.GONE);

        statusPill = new TextView(ctx);
        statusPill.setText("● DSP+MBC");
        statusPill.setTextSize(10f);
        statusPill.setTypeface(ProTheme.FACE_MEDIUM);
        statusPill.setSingleLine(true);
        statusPill.setPadding(UiStyle.dp(ctx, 8), UiStyle.dp(ctx, 5),
                UiStyle.dp(ctx, 8), UiStyle.dp(ctx, 5));
        statusPill.setOnClickListener(v -> {
            UiStyle.hapticTick(v, ctx);
            host.openHealthPanel();
        });
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        spLp.rightMargin = UiStyle.dp(ctx, 5);
        header.addView(statusPill, spLp);

        TextView shutdownPill = AdvancedStyle.makeButton(ctx, "⏻", true, 0xFFFF5252);
        shutdownPill.setTextSize(13f);
        shutdownPill.setTypeface(ProTheme.FACE_MEDIUM);
        shutdownPill.setPadding(UiStyle.dp(ctx, 8), UiStyle.dp(ctx, 4),
                UiStyle.dp(ctx, 8), UiStyle.dp(ctx, 4));
        shutdownPill.setOnClickListener(v -> {
            UiStyle.hapticTick(v, ctx);
            host.shutdownApp();
        });
        header.addView(shutdownPill);

        return header;
    }

    View getView() {
        return header;
    }

    /** Tint the wordmark with the active preset's accent. */
    void setAccent(int accent) {
        AdvancedStyle.tintPanel(header, accent);
        AdvancedStyle.styleButton(ctx, menuBtn, false, accent);
        titleTv.setTextColor(ProTheme.TEXT);
    }

    void setBubble(boolean enabled) {
        boolean on = enabled && host.canShowBubble();
        bubblePill.setText(on ? "🫧 ON" : "🫧");
        AdvancedStyle.styleButton(ctx, bubblePill, on, EqStore.DEFAULT_ACCENT);
    }

    void setStatus(String text, boolean isActive, int accent) {
        int col = isActive ? accent : 0xFF94A3B8;
        statusPill.setText((isActive ? "● " : "○ ") + text);
        AdvancedStyle.styleButton(ctx, statusPill, isActive, col);
    }
}
