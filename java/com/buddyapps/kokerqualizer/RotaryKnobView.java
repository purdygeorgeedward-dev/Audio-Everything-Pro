package com.buddyapps.kokerqualizer;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.os.Bundle;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;

import java.util.Locale;

public class RotaryKnobView extends View {
    public interface Listener {
        void onValueChanging(float value);
        void onValueFinished(float value);
        void onLockedTouch();
    }

    public interface Formatter {
        String format(float value);
    }

    private String title = "KNOB";
    private float minVal = 0f;
    private float maxVal = 100f;
    private float defaultVal = 0f;
    private float value = 0f;
    private boolean bipolar = false; // true for Preamp / L-R Balance
    private boolean locked = false;
    private boolean enabledVisual = true;
    private int accentColor = EqStore.DEFAULT_UI_ACCENT;
    private Formatter formatter;
    private Listener listener;

    private float downX, downY, lastAngle, dragRawValue;
    private boolean dragging, angleValid, moved, resetTap;
    private boolean knobMutatedInDrag = false;
    private long lastTapMs = 0;
    private int lastTickBucket = Integer.MIN_VALUE;
    private ValueAnimator knobAnim;

    private final SteelDialFace face;
    private final Paint titlePaint;
    private final Paint valuePaint;
    private final float d, titleSize, valueSize;
    private final int touchSlop;

    public RotaryKnobView(Context context) {
        super(context);
        d = ProTheme.dp(context, 1f);
        face = new SteelDialFace(context);
        titlePaint = ProTheme.textPaint(context, 11.5f, ProTheme.TEXT_DIM, ProTheme.FACE_MEDIUM, 0.04f);
        valuePaint = ProTheme.textPaint(context, 12.5f, ProTheme.TEXT, ProTheme.FACE_MEDIUM, 0f);
        titlePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        titleSize = titlePaint.getTextSize();
        valueSize = valuePaint.getTextSize();
        touchSlop = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
        setClickable(true);

        // A canvas knob draws its own label, so without this TalkBack announces nothing
        // for the core control of an audio app (audit P3-1).
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        setFocusable(true);
        updateA11y();
    }

    /** TalkBack copy for the knob: control name, live value and lock state. */
    private void updateA11y() {
        String shown = formatter != null ? formatter.format(value) : String.format(Locale.US, "%+.1f dB", value);
        setContentDescription(title + ", " + shown + (locked ? ", locked" : ""));
    }

    public void configure(String title, float min, float max, float defVal,
                          boolean bipolar, Formatter fmt, Listener listener) {
        this.title = title;
        this.minVal = min;
        this.maxVal = max;
        this.defaultVal = defVal;
        this.bipolar = bipolar;
        this.formatter = fmt;
        this.listener = listener;
        updateA11y();
        invalidate();
    }

    public void setValue(float v) {
        setValue(v, false);
    }

    public void setValue(float v, boolean animate) {
        // The same behavior as Volume: a refresh must not move a knob being turned.
        if (dragging) return;
        float target = EqStore.clamp(v, minVal, maxVal);
        if (knobAnim != null) {
            knobAnim.cancel();
            knobAnim = null;
        }
        if (animate && Math.abs(target - value) > 0.25f) {
            float from = value;
            knobAnim = ValueAnimator.ofFloat(from, target);
            knobAnim.setDuration(220);
            knobAnim.setInterpolator(new DecelerateInterpolator(2.0f));
            knobAnim.addUpdateListener(a -> {
                value = (float) a.getAnimatedValue();
                updateA11y();
                invalidate();
            });
            knobAnim.start();
        } else {
            this.value = target;
            updateA11y();
            invalidate();
        }
    }

    public void setStyle(int accentColor, boolean enabledVisual, boolean locked) {
        this.accentColor = accentColor;
        this.enabledVisual = enabledVisual;
        boolean changedLock = this.locked != locked;
        this.locked = locked;
        if (changedLock) updateGestureExclusion();
        updateA11y();
        invalidate();
    }

    private float labelBand() {
        return Math.max(19f * d, Math.max(titleSize, valueSize) + 5f * d);
    }

    private float cx() { return getWidth() / 2f; }
    private float cy() { return getHeight() / 2f; }

    private float radius() {
        return Math.max(0f, Math.min(getWidth() / 2f - 5f * d,
                getHeight() / 2f - labelBand() - 2f * d));
    }

    private void fitLabel(Paint paint, String text, float normalSize) {
        paint.setTextSize(normalSize);
        float width = paint.measureText(text);
        float available = Math.max(1f, getWidth() - 6f * d);
        if (width > available) paint.setTextSize(normalSize * available / width);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        updateGestureExclusion();
    }

    private void updateGestureExclusion() {
        if (android.os.Build.VERSION.SDK_INT < 29) return;
        if (locked || radius() <= 0f) {
            setSystemGestureExclusionRects(java.util.Collections.emptyList());
            return;
        }
        int half = Math.round(radius() + 6f * d);
        int x = Math.round(cx()), y = Math.round(cy());
        setSystemGestureExclusionRects(java.util.Collections.singletonList(new android.graphics.Rect(
                Math.max(0, x - half), Math.max(0, y - half),
                Math.min(getWidth(), x + half), Math.min(getHeight(), y + half))));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float rad = radius();
        if (rad <= 0f) return;
        float scaledDp = Math.min(d, rad / 139f); // preserve Volume's original proportions at smaller sizes
        float norm = (value - minVal) / Math.max(0.0001f, maxVal - minVal);
        fitLabel(titlePaint, title, titleSize);
        canvas.drawText(title, cx(), labelBand() - 3f * d, titlePaint);
        face.draw(canvas, getContext(), cx(), cy(), rad, scaledDp, norm,
                accentColor, enabledVisual && !locked, bipolar, false);
        String shown = formatter != null ? formatter.format(value) : String.valueOf(Math.round(value));
        fitLabel(valuePaint, shown, valueSize);
        valuePaint.setColor(enabledVisual && !locked ? ProTheme.TEXT : ProTheme.TEXT_MUTED);
        canvas.drawText(shown, cx(), getHeight() - 4f * d, valuePaint);
    }

    /**
     * Exposes the knob as an adjustable control so TalkBack can change it (audit P3-1), not just
     * read it: class SeekBar plus a float range, which is what accessibility services look for.
     */
    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.SeekBar");
        info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT, minVal, maxVal, value));
        if (!locked) {
            info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
            info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
        }
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle args) {
        if (!locked && (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                || action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) {
            // One twentieth of the travel per swipe: fine enough for a preamp, fast enough to reach
            // either end in a reasonable number of gestures.
            float step = Math.max((maxVal - minVal) / 20f, 0.1f);
            float next = EqStore.clamp(
                    value + (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? step : -step),
                    minVal, maxVal);
            setValue(next);
            if (listener != null) {
                listener.onValueChanging(next);
                listener.onValueFinished(next);
            }
            updateA11y();
            announceForAccessibility(getContentDescription() != null
                    ? getContentDescription().toString()
                    : title);
            return true;
        }
        return super.performAccessibilityAction(action, args);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (knobAnim != null) { knobAnim.cancel(); knobAnim = null; }
        if (dragging || resetTap) releaseTouch();
        resetTap = false;
        knobMutatedInDrag = false;
        super.onDetachedFromWindow();
    }

    private float distance(float x, float y) {
        return (float) Math.hypot(x - cx(), y - cy());
    }

    private void releaseTouch() {
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
        dragging = false;
        angleValid = false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        // Locked controls still let the surrounding Advanced page scroll.
        if (locked) {
            if (dragging) {
                releaseTouch();
                if (knobMutatedInDrag && listener != null) listener.onValueFinished(value);
                knobMutatedInDrag = false;
            }
            resetTap = false;
            return false;
        }
        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                resetTap = false;
                float rad = radius();
                if (rad <= 0f || distance(e.getX(), e.getY()) > rad + 8f * d) return false;
                if (knobAnim != null) { knobAnim.cancel(); knobAnim = null; }
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                long now = System.currentTimeMillis();
                if (lastTapMs != 0 && now - lastTapMs < 320) {
                    value = defaultVal;
                    lastTapMs = 0;
                    resetTap = true;
                    UiStyle.hapticTick(this, getContext());
                    if (listener != null) {
                        listener.onValueChanging(value);
                        listener.onValueFinished(value);
                    }
                    updateA11y();
                    invalidate();
                    return true;
                }
                lastTapMs = 0;
                dragging = true;
                moved = false;
                downX = e.getX();
                downY = e.getY();
                lastAngle = KnobRotation.angle(downX, downY, cx(), cy());
                angleValid = distance(downX, downY) >= rad * 0.12f;
                dragRawValue = value;
                knobMutatedInDrag = false;
                float range = Math.max(0.0001f, maxVal - minVal);
                lastTickBucket = Math.round((value - minVal) / range * 18f);
                return true;
            }
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_POINTER_UP:
                angleValid = false;
                moved = true;
                return dragging || resetTap;
            case MotionEvent.ACTION_MOVE: {
                if (resetTap) return true;
                if (!dragging) return false;
                float x = e.getX(), y = e.getY();
                if (Math.hypot(x - downX, y - downY) > touchSlop) moved = true;
                // Inside the dial centre, angle is unstable. Re-anchor when leaving it.
                if (distance(x, y) < radius() * 0.12f) {
                    angleValid = false;
                    return true;
                }
                float angle = KnobRotation.angle(x, y, cx(), cy());
                if (!angleValid) {
                    lastAngle = angle;
                    angleValid = true;
                    return true;
                }
                float delta = KnobRotation.delta(lastAngle, angle);
                lastAngle = angle;
                dragRawValue = KnobRotation.adjust(dragRawValue, minVal, maxVal, delta);
                float range = Math.max(0.0001f, maxVal - minVal);
                // Keep the existing bipolar centre detent without discarding accumulated rotation.
                float next = bipolar && Math.abs(dragRawValue - defaultVal) < range * 0.025f
                        ? defaultVal : dragRawValue;
                if (Math.abs(next - value) > 0.01f) {
                    knobMutatedInDrag = true;
                    value = next;
                    int bucket = Math.round(((value - minVal) / range) * 18f);
                    if (bucket != lastTickBucket) {
                        lastTickBucket = bucket;
                        UiStyle.hapticTick(this, getContext());
                    }
                    if (listener != null) listener.onValueChanging(value);
                    updateA11y();
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                if (resetTap) {
                    resetTap = false;
                    releaseTouch();
                    return true;
                }
                if (!dragging) return false;
                boolean tapped = action == MotionEvent.ACTION_UP && !moved && !knobMutatedInDrag;
                releaseTouch();
                if (knobMutatedInDrag && listener != null) listener.onValueFinished(value);
                knobMutatedInDrag = false;
                if (tapped) {
                    lastTapMs = System.currentTimeMillis();
                    performClick();
                }
                return true;
            }
            default:
                return dragging || resetTap;
        }
    }

    @Override public boolean performClick() { return super.performClick(); }
}
