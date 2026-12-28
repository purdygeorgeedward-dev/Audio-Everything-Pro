package com.buddyapps.kokerqualizer;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.IdentityHashMap;

/**
 * List tool buttons stack icon over label in portrait and use inline labels in landscape.
 * Non-tool rows retain their existing width-based behavior. Wrap when measured minimum
 * widths cannot fit; never hide an action.
 */
final class MeasuredActionRow extends LinearLayout {
    private final IdentityHashMap<TextView, Drawable> icons = new IdentityHashMap<>();
    private final ArrayList<View> visible = new ArrayList<>();
    private final ArrayList<Integer> rowEnds = new ArrayList<>();
    private final ArrayList<Integer> rowHeights = new ArrayList<>();

    MeasuredActionRow(Context context) {
        super(context);
        setOrientation(HORIZONTAL);
    }

    void rememberIcon(TextView button) {
        icons.put(button, button.getCompoundDrawablesRelative()[0]);
    }

    private int minimum(View child, boolean inline) {
        if (child instanceof ProPlayerViews.ToolButton)
            return ((ProPlayerViews.ToolButton) child).minimumActionWidth(inline);
        TextView label = (TextView) child;
        Paint paint = new Paint(label.getPaint());
        paint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 10.5f,
                getResources().getDisplayMetrics()));
        float text = paint.measureText(label.getText().toString());
        Drawable icon = icons.get(label);
        int iconSpace = inline && icon != null ? icon.getBounds().width() + ProTheme.dpi(getContext(), 2) : 0;
        return Math.max(ProTheme.dpi(getContext(), 44), (int) Math.ceil(text)
                + label.getPaddingLeft() + label.getPaddingRight() + iconSpace + ProTheme.dpi(getContext(), 2));
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int available = Math.max(1, width - getPaddingLeft() - getPaddingRight());
        visible.clear();
        rowEnds.clear();
        rowHeights.clear();
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() != GONE) visible.add(child);
        }
        int[] widths = new int[visible.size()];
        for (int i = 0; i < widths.length; i++) widths[i] = minimum(visible.get(i), true);
        boolean toolRow = !visible.isEmpty() && visible.get(0) instanceof ProPlayerViews.ToolButton;
        boolean portrait = getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE;
        boolean inline = ActionRowWidths.useInline(toolRow, portrait, widths, available);
        for (int i = 0; i < widths.length; i++) {
            View child = visible.get(i);
            if (!inline) widths[i] = minimum(child, false);
            if (child instanceof ProPlayerViews.ToolButton) {
                ((ProPlayerViews.ToolButton) child).useRowInline(inline);
            } else {
                TextView label = (TextView) child;
                Drawable expected = inline ? icons.get(label) : null;
                if (label.getCompoundDrawablesRelative()[0] != expected)
                    label.setCompoundDrawablesRelative(expected, null, null, null);
            }
        }
        int height = getPaddingTop() + getPaddingBottom();
        for (int start = 0; start < widths.length;) {
            int end = ActionRowWidths.rowEnd(widths, start, available);
            int[] allocated = ActionRowWidths.allocate(widths, start, end, available);
            int rowHeight = 0;
            for (int i = start; i < end; i++) {
                View child = visible.get(i);
                child.measure(MeasureSpec.makeMeasureSpec(allocated[i - start], MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                rowHeight = Math.max(rowHeight, child.getMeasuredHeight());
            }
            for (int i = start; i < end; i++) {
                View child = visible.get(i);
                child.measure(MeasureSpec.makeMeasureSpec(allocated[i - start], MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(rowHeight, MeasureSpec.EXACTLY));
            }
            rowEnds.add(end);
            rowHeights.add(rowHeight);
            height += rowHeight;
            start = end;
        }
        setMeasuredDimension(resolveSize(width, widthSpec), resolveSize(height, heightSpec));
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int y = getPaddingTop(), start = 0;
        for (int row = 0; row < rowEnds.size(); row++) {
            int end = rowEnds.get(row);
            int height = rowHeights.get(row), x = getPaddingLeft();
            for (int i = start; i < end; i++) {
                View child = visible.get(i);
                int width = child.getMeasuredWidth();
                child.layout(x, y, x + width, y + height);
                x += width;
            }
            y += height;
            start = end;
        }
    }
}
