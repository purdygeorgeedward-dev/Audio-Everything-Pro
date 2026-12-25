package com.buddyapps.kokerqualizer;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

/** The existing Pro metal style applied only to the Advanced screen, not shared dialogs. */
final class AdvancedStyle {
    private AdvancedStyle() {}

    static MetalPanelDrawable panel(Context ctx, int radiusDp) {
        return new MetalPanelDrawable(ctx, MetalPanelDrawable.FRAME, radiusDp, ProTheme.accent(ctx));
    }

    static void tintPanel(View view, int accent) {
        if (view != null && view.getBackground() instanceof MetalPanelDrawable)
            ((MetalPanelDrawable) view.getBackground()).setAccent(accent);
    }

    static TextView makeButton(Context ctx, String label, boolean active, int accent) {
        TextView b = ProWidgets.metalButton(ctx, null, label, accent, 11.5f, 8);
        // Keep the legacy compact labels and padding so the existing rows fit without rearranging.
        b.setAllCaps(false);
        b.setLetterSpacing(0f);
        b.setPadding(ProTheme.dpi(ctx, 11), ProTheme.dpi(ctx, 6),
                ProTheme.dpi(ctx, 11), ProTheme.dpi(ctx, 6));
        styleButton(ctx, b, active, accent);
        return b;
    }

    static void styleButton(Context ctx, TextView b, boolean active, int accent) {
        if (!(b.getBackground() instanceof MetalPanelDrawable)) {
            b.setBackground(new MetalPanelDrawable(ctx, MetalPanelDrawable.RAISED, 8, accent).haloOnly(true));
        }
        b.setTextColor(active ? ProTheme.lighten(accent, 0.25f) : ProTheme.TEXT);
        b.setSelected(active);
        ProWidgets.tintButton(b, accent, active ? 0.75f : ProPlayerViews.REST_GLOW);
    }
}
