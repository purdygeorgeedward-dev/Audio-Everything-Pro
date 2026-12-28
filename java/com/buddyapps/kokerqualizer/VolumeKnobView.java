package com.buddyapps.kokerqualizer;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * The big steel volume knob: a 270 degree tick ring, an accent arc from 0 to the current value,
 * the steel face (the user's knob art) and an accent pointer. Dragging rotates it relative to
 * where the finger went down, so touching the knob never makes the volume jump.
 */
class VolumeKnobView extends View {
    interface Listener {
        void onKnobChanging(float value);
        void onKnobChanged(float value);
    }

    private float value;            // 0..1
    private int accent = EqStore.DEFAULT_UI_ACCENT;
    private Listener listener;
    private boolean dragging;
    private float lastAngle;
    private float dragValue;
    private float accessibilityStep = 1f / 15f;
    private boolean enabledLook = true;

    private final float d;
    private final SteelDialFace face;

    VolumeKnobView(Context ctx) {
        super(ctx);
        d = ProTheme.dp(ctx, 1f);
        face = new SteelDialFace(ctx);
        setClickable(true);
        setFocusable(true);
        setContentDescription("Volume");
    }

    void setListener(Listener l) { listener = l; }

    void setAccent(int c) {
        if (accent != c) { accent = c; invalidate(); }
    }

    /** Dim the arc when the EQ is off; the knob still sets the phone volume. */
    void setLit(boolean lit) {
        if (enabledLook != lit) { enabledLook = lit; invalidate(); }
    }

    boolean isDragging() { return dragging; }

    float getValue() { return value; }

    /** Set from outside (system volume changed). Ignored while the user is turning it. */
    void setValue(float v) {
        if (dragging) return;
        setReadbackValue(v);
    }

    void setAccessibilityStep(int min, int max) {
        accessibilityStep = max > min ? 1f / (max - min) : 1f;
    }

    /** Set the retained system/compensated value after the gesture. */
    void setReadbackValue(float v) {
        v = Math.max(0f, Math.min(1f, v));
        if (Math.abs(v - value) < 0.0005f) return;
        value = v;
        invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        int max = Math.round(290 * d);
        int size = Math.min(w, max);
        setMeasuredDimension(w, resolveSize(size, hSpec));
    }

    // 2026-12-13: the knob's ring reaches the screen's side edges, where Android's back swipe
    // starts. A drag that began there went to the system instead: the knob did not turn, and on
    // release Back moved the app to the previous tab. Tell the system to leave the knob's band to
    // the knob (Android 10+; the system honors at most 200 dp per edge).
    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (android.os.Build.VERSION.SDK_INT < 29) return;
        int h = getHeight();
        int band = Math.min(h, Math.round(200 * d));
        int t = Math.round(cy() - band / 2f);
        setSystemGestureExclusionRects(java.util.Collections.singletonList(
                new android.graphics.Rect(0, Math.max(0, t), getWidth(), Math.min(h, t + band))));
    }

    private float cx() { return getWidth() / 2f; }
    private float cy() { return getHeight() / 2f; }
    private float outerR() { return Math.min(getWidth(), getHeight()) / 2f - 6 * d; }

    @Override
    protected void onDraw(Canvas c) {
        face.draw(c, getContext(), cx(), cy(), outerR(), d, value, accent, enabledLook, false, true);
    }

    private float angleOf(float x, float y) {
        return KnobRotation.angle(x, y, cx(), cy());
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (!isEnabled()) return false;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                float dx = e.getX() - cx(), dy = e.getY() - cy();
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist > outerR() + 12 * d) return false;
                dragging = true;
                dragValue = value;
                lastAngle = angleOf(e.getX(), e.getY());
                getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (!dragging) return false;
                float a = angleOf(e.getX(), e.getY());
                float delta = KnobRotation.delta(lastAngle, a);
                lastAngle = a;
                float nv = KnobRotation.adjust(dragValue, 0f, 1f, delta);
                if (nv != dragValue) {
                    dragValue = nv;
                    value = nv;
                    invalidate();
                    if (listener != null) listener.onKnobChanging(dragValue);
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dragging) {
                    dragging = false;
                    getParent().requestDisallowInterceptTouchEvent(false);
                    if (listener != null) listener.onKnobChanged(dragValue);
                    if (e.getActionMasked() == MotionEvent.ACTION_UP) performClick();
                }
                return true;
            default:
                return super.onTouchEvent(e);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    // Accessibility: expose as a slider with scroll actions
    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.SeekBar");
        info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_PERCENT, 0f, 100f, value * 100f));
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle args) {
        if (!isEnabled()) return super.performAccessibilityAction(action, args);
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD || action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
            float step = action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? accessibilityStep : -accessibilityStep;
            float target = Math.max(0f, Math.min(1f, value + step));
            if (listener != null) listener.onKnobChanged(target);
            return true;
        }
        return super.performAccessibilityAction(action, args);
    }
}
