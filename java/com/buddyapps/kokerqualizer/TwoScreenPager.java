package com.buddyapps.kokerqualizer;

import android.content.Context;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.OverScroller;

/**
 * The Player is one freely scrolling page. Now Playing fills one viewport. Its single source
 * mode row sits at the bottom of its existing controls; at the selector endpoint the page has
 * scrolled that same row to the top, with the shorter selector content filling the rest.
 * A vertical drag can stop anywhere; nested lists keep their own scrolling.
 *
 * 2026-12-29: mode buttons change picker content without moving the current viewport. The
 * original row scrolls with the page; explicit Full screen/Done and Now Playing retain their anchors.
 */
final class TwoScreenPager extends ViewGroup {
    interface Listener { void onScreenChanged(int screen); }

    private final OverScroller scroller;
    private final int touchSlop, minFling, maxFling;
    private VelocityTracker velocity;
    private float downX, downY, lastY;
    private boolean dragging;
    private int screen;
    private boolean pinSelector;  // re-anchor after header/fullscreen/rotation height changes
    private boolean programmaticScroll;
    private int selectorOffset; // explicit mode selection: top of the shared row
    private int maxOffset;     // free scrolling can continue to the list's own top in landscape
    private boolean compactLandscape;
    private boolean pinFullSelector;
    private int lastLayoutOffset = -1;
    private int lastLayoutMax = -1;
    private View sharedModeRow;
    private Listener listener;

    TwoScreenPager(Context ctx) {
        super(ctx);
        scroller = new OverScroller(ctx);
        ViewConfiguration vc = ViewConfiguration.get(ctx);
        touchSlop = vc.getScaledTouchSlop();
        minFling = vc.getScaledMinimumFlingVelocity();
        maxFling = vc.getScaledMaximumFlingVelocity();
        setClipChildren(true);
    }

    void setListener(Listener l) { listener = l; }

    int screen() { return screen; }

    void setCompactLandscape(boolean compact) {
        if (compactLandscape == compact) return;
        compactLandscape = compact;
        requestLayout();
    }

    private int pinnedOffset() {
        return pinFullSelector ? maxOffset : selectorOffset;
    }

    /**
     * The shared mode row must be the final child of Now Playing's bottom controls. Keep that
     * existing frame and row; the selector starts after the frame rather than owning another row.
     */
    void setSharedModeRow(View row) {
        sharedModeRow = row;
        requestLayout();
    }

    private int modeRowTailHeight() {
        if (sharedModeRow == null || sharedModeRow.getVisibility() == GONE) return 0;
        // The row is the final child in a WRAP_CONTENT controls column, itself the final child
        // of Now Playing. The distance from its top to the end of Now Playing is its measured
        // height plus the column's existing bottom padding and its own bottom margin.
        int height = sharedModeRow.getMeasuredHeight();
        if (sharedModeRow.getParent() instanceof View) {
            height += ((View) sharedModeRow.getParent()).getPaddingBottom();
        }
        ViewGroup.LayoutParams lp = sharedModeRow.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) height += ((ViewGroup.MarginLayoutParams) lp).bottomMargin;
        return height;
    }

    /** A source tap changes content, not scroll. Stop any old animation and unpin the current offset. */
    void preserveCurrentOffset() {
        scroller.forceFinished(true);
        programmaticScroll = false;
        pinSelector = false;
        pinFullSelector = false;
    }

    /** Position the full page at Now Playing (0) or the top of the original mode row (1). */
    void setScreen(int which, boolean animate) {
        which = which <= 0 ? 0 : 1;
        pinSelector = which == 1;
        pinFullSelector = false;
        int target = which == 1 ? selectorOffset : 0;
        boolean changed = which != screen;
        screen = which;
        programmaticScroll = animate && getHeight() > 0 && getScrollY() != target;
        if (!programmaticScroll) {
            scroller.forceFinished(true);
            scrollTo(0, target);
        } else {
            scroller.startScroll(0, getScrollY(), 0, target - getScrollY(), 360);
            postInvalidateOnAnimation();
        }
        if (changed && listener != null) listener.onScreenChanged(screen);
    }

    @Override protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec), h = MeasureSpec.getSize(hSpec);
        int cw = MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY);
        // A short landscape viewport must not squeeze the last control (the six-mode row)
        // into an empty strip. Ask the single Now Playing layout for its natural minimum first,
        // then allow that surface to scroll beyond one viewport only when its controls require it.
        int nowHeight = h;
        if (getChildCount() > 0) {
            View now = getChildAt(0);
            now.measure(cw, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            nowHeight = PlayerPageGeometry.playerHeight(h, now.getMeasuredHeight());
            if (compactLandscape) nowHeight = PlayerPageGeometry.compactPlayerHeight(now.getMeasuredHeight());
            now.measure(cw, MeasureSpec.makeMeasureSpec(nowHeight, MeasureSpec.EXACTLY));
        }
        int tail = modeRowTailHeight();
        selectorOffset = PlayerPageGeometry.selectorOffset(nowHeight, tail);
        maxOffset = PlayerPageGeometry.maxScroll(nowHeight, tail, compactLandscape);
        // Manual scroll or explicit Done can reveal the shared row; the compact right deck
        // also permits a further swipe to reveal the full-height picker with that row above view.
        int selectorHeight = PlayerPageGeometry.pickerHeight(h, tail, compactLandscape);
        if (getChildCount() > 1) getChildAt(1).measure(cw,
                MeasureSpec.makeMeasureSpec(selectorHeight, MeasureSpec.EXACTLY));
        setMeasuredDimension(w, h);
    }

    /** The shared page is a scrolling viewport, not an unclipped halo container. */
    @Override protected void dispatchDraw(android.graphics.Canvas canvas) {
        int save = canvas.save();
        try {
            canvas.clipRect(getScrollX(), getScrollY(), getScrollX() + getWidth(), getScrollY() + getHeight());
            super.dispatchDraw(canvas);
        } finally {
            canvas.restoreToCount(save);
        }
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int w = r - l, y = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            c.layout(0, y, w, y + c.getMeasuredHeight());
            y += c.getMeasuredHeight();
        }
        if ((lastLayoutOffset != selectorOffset || lastLayoutMax != maxOffset) && programmaticScroll) {
            // If a header or rotation changed the height during an explicit page transition,
            // finish at the newly measured intended endpoint, not the obsolete pixel offset.
            scroller.forceFinished(true);
            programmaticScroll = false;
            scrollTo(0, pinSelector ? pinnedOffset() : 0);
        } else if (scroller.isFinished() && !dragging) {
            scrollTo(0, pinSelector ? pinnedOffset() : PlayerPageGeometry.clampOffset(getScrollY(), maxOffset));
        } else {
            scrollTo(0, PlayerPageGeometry.clampOffset(getScrollY(), maxOffset));
        }
        lastLayoutOffset = selectorOffset;
        lastLayoutMax = maxOffset;
    }

    @Override public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            scrollTo(0, PlayerPageGeometry.clampOffset(scroller.getCurrY(), maxOffset));
            postInvalidateOnAnimation();
            if (scroller.isFinished()) settle();
        }
    }

    /** Works out which surface most of the view shows, once the freely scrolling page has stopped. */
    private void settle() {
        programmaticScroll = false;
        int now = PlayerPageGeometry.screenAt(getScrollY(), selectorOffset, screen);
        pinFullSelector = compactLandscape && maxOffset > selectorOffset && getScrollY() >= maxOffset - 1;
        pinSelector = pinFullSelector || (selectorOffset > 0 && Math.abs(getScrollY() - selectorOffset) <= 1);
        if (now != screen) {
            screen = now;
            if (listener != null) listener.onScreenChanged(screen);
        }
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = e.getX();
                downY = lastY = e.getY();
                dragging = !scroller.isFinished();
                if (dragging) {
                    scroller.forceFinished(true);
                    programmaticScroll = false;
                    pinSelector = false;
                    pinFullSelector = false;
                }
                trackStart(e);
                return dragging;
            case MotionEvent.ACTION_MOVE: {
                float dx = e.getX() - downX, dy = e.getY() - downY;
                if (Math.abs(dy) < touchSlop || Math.abs(dy) < Math.abs(dx) * 1.5f) return false;
                int dir = dy < 0 ? 1 : -1;  // the scroll direction the drag asks for
                if (dir < 0 && getScrollY() <= 0) return false;
                if (dir > 0 && getScrollY() >= maxOffset) return false;
                // In the split right pane, scroll the mode row out before giving upward swipes
                // to the inner list. Downward swipes keep the list's normal scrolling priority.
                if ((!compactLandscape || dir < 0)
                        && innerCanScroll(this, (int) downX, (int) downY + getScrollY(), dir)) return false;
                dragging = true;
                programmaticScroll = false;
                pinSelector = false;
                pinFullSelector = false;
                lastY = e.getY();
                getParent().requestDisallowInterceptTouchEvent(true);
                if (velocity != null) velocity.addMovement(e);
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                recycle();
                return false;
        }
        return false;
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (velocity == null) trackStart(e);
        velocity.addMovement(e);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                return true;
            case MotionEvent.ACTION_MOVE: {
                if (!dragging) {
                    float dy = e.getY() - downY;
                    if (Math.abs(dy) < touchSlop) return true;
                    dragging = true;
                    programmaticScroll = false;
                    pinSelector = false;
                    pinFullSelector = false;
                    lastY = e.getY();
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                int y = Math.round(getScrollY() - (e.getY() - lastY));
                y = PlayerPageGeometry.clampOffset(y, maxOffset);
                scrollTo(0, y);
                lastY = e.getY();
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                if (dragging) {
                    velocity.computeCurrentVelocity(1000, maxFling);
                    float vy = velocity.getYVelocity();
                    dragging = false;
                    if (Math.abs(vy) > minFling) {
                        scroller.fling(0, getScrollY(), 0, Math.round(-vy), 0, 0, 0, maxOffset);
                        postInvalidateOnAnimation();
                    } else {
                        settle();
                    }
                }
                recycle();
                return true;
            }
        }
        return true;
    }

    private void trackStart(MotionEvent e) {
        if (velocity == null) velocity = VelocityTracker.obtain();
        else velocity.clear();
        velocity.addMovement(e);
    }

    private void recycle() {
        if (velocity != null) { velocity.recycle(); velocity = null; }
    }

    /** True when a visible view under (x, y) in {@code group}'s content coordinates can still scroll {@code dir}. */
    private static boolean innerCanScroll(ViewGroup group, int x, int y, int dir) {
        Rect r = new Rect();
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View c = group.getChildAt(i);
            if (c.getVisibility() != VISIBLE) continue;
            r.set(c.getLeft(), c.getTop(), c.getRight(), c.getBottom());
            if (!r.contains(x, y)) continue;
            if (c.canScrollVertically(dir)) return true;
            if (c instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) c;
                int cx = x - c.getLeft() + g.getScrollX(), cy = y - c.getTop() + g.getScrollY();
                if (innerCanScroll(g, cx, cy, dir)) return true;
            }
        }
        return false;
    }
}

// 2026-12-15: the snapping version, one screen per child (beta.37). Old:
// final class TwoScreenPager extends ViewGroup {
//     interface Listener { void onScreenChanged(int screen); }
//
//     private final OverScroller scroller;
//     private final int touchSlop, minFling;
//     private VelocityTracker velocity;
//     private float downX, downY, lastY;
//     private boolean dragging;
//     private int screen;
//     private Listener listener;
//
//     TwoScreenPager(Context ctx) {
//         super(ctx);
//         scroller = new OverScroller(ctx);
//         ViewConfiguration vc = ViewConfiguration.get(ctx);
//         touchSlop = vc.getScaledTouchSlop();
//         minFling = vc.getScaledMinimumFlingVelocity() * 4;
//         setClipChildren(true);
//     }
//
//     void setListener(Listener l) { listener = l; }
//
//     int screen() { return screen; }
//
//     /** Shows screen 0 (Now Playing) or 1 (the selector), sliding there when {@code animate}. */
//     void setScreen(int which, boolean animate) {
//         which = which <= 0 ? 0 : 1;
//         int target = which * getHeight();
//         boolean changed = which != screen;
//         screen = which;
//         if (!animate || getHeight() <= 0) {
//             scroller.forceFinished(true);
//             scrollTo(0, target);
//         } else {
//             scroller.startScroll(0, getScrollY(), 0, target - getScrollY(), 320);
//             postInvalidateOnAnimation();
//         }
//         if (changed && listener != null) listener.onScreenChanged(screen);
//     }
//
//     @Override protected void onMeasure(int wSpec, int hSpec) {
//         int w = MeasureSpec.getSize(wSpec), h = MeasureSpec.getSize(hSpec);
//         int cw = MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY), ch = MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY);
//         for (int i = 0; i < getChildCount(); i++) getChildAt(i).measure(cw, ch);
//         setMeasuredDimension(w, h);
//     }
//
//     @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
//         int h = b - t, w = r - l;
//         for (int i = 0; i < getChildCount(); i++) getChildAt(i).layout(0, i * h, w, (i + 1) * h);
//         if (scroller.isFinished() && !dragging) scrollTo(0, screen * h);
//     }
//
//     @Override public void computeScroll() {
//         if (scroller.computeScrollOffset()) {
//             scrollTo(0, scroller.getCurrY());
//             postInvalidateOnAnimation();
//         }
//     }
//
//     @Override public boolean onInterceptTouchEvent(MotionEvent e) {
//         switch (e.getActionMasked()) {
//             case MotionEvent.ACTION_DOWN:
//                 downX = e.getX();
//                 downY = lastY = e.getY();
//                 dragging = !scroller.isFinished();
//                 if (dragging) scroller.forceFinished(true);
//                 trackStart(e);
//                 return dragging;
//             case MotionEvent.ACTION_MOVE: {
//                 float dx = e.getX() - downX, dy = e.getY() - downY;
//                 if (Math.abs(dy) < touchSlop || Math.abs(dy) < Math.abs(dx) * 1.5f) return false;
//                 // Screen 0 only moves down to the selector (finger up); screen 1 only moves up (finger down).
//                 if (screen == 0 && dy > 0) return false;
//                 if (screen == 1 && dy < 0) return false;
//                 int dir = dy < 0 ? 1 : -1;  // the scroll direction an inner list would take
//                 if (innerCanScroll(this, (int) downX, (int) downY + getScrollY(), dir)) return false;
//                 dragging = true;
//                 lastY = e.getY();
//                 getParent().requestDisallowInterceptTouchEvent(true);
//                 velocity.addMovement(e);
//                 return true;
//             }
//             case MotionEvent.ACTION_UP:
//             case MotionEvent.ACTION_CANCEL:
//                 dragging = false;
//                 recycle();
//                 return false;
//         }
//         return false;
//     }
//
//     @Override public boolean onTouchEvent(MotionEvent e) {
//         if (velocity == null) trackStart(e);
//         velocity.addMovement(e);
//         switch (e.getActionMasked()) {
//             case MotionEvent.ACTION_DOWN:
//                 return true;
//             case MotionEvent.ACTION_MOVE: {
//                 if (!dragging) return true;
//                 int y = Math.round(getScrollY() - (e.getY() - lastY));
//                 y = Math.max(0, Math.min(getHeight(), y));
//                 scrollTo(0, y);
//                 lastY = e.getY();
//                 return true;
//             }
//             case MotionEvent.ACTION_UP:
//             case MotionEvent.ACTION_CANCEL: {
//                 if (dragging) {
//                     velocity.computeCurrentVelocity(1000);
//                     float vy = velocity.getYVelocity();
//                     int target;
//                     if (vy < -minFling) target = 1;
//                     else if (vy > minFling) target = 0;
//                     else target = getScrollY() > getHeight() / 2 ? 1 : 0;
//                     dragging = false;
//                     setScreenFrom(screen, target);
//                 }
//                 recycle();
//                 return true;
//             }
//         }
//         return true;
//     }
//
//     private void setScreenFrom(int was, int target) {
//         screen = target;
//         scroller.startScroll(0, getScrollY(), 0, target * getHeight() - getScrollY(), 260);
//         postInvalidateOnAnimation();
//         if (was != target && listener != null) listener.onScreenChanged(target);
//     }
//
//     private void trackStart(MotionEvent e) {
//         if (velocity == null) velocity = VelocityTracker.obtain();
//         else velocity.clear();
//         velocity.addMovement(e);
//     }
//
//     private void recycle() {
//         if (velocity != null) { velocity.recycle(); velocity = null; }
//     }
//
//     /** True when a visible view under (x, y) in {@code group}'s content coordinates can still scroll {@code dir}. */
//     private static boolean innerCanScroll(ViewGroup group, int x, int y, int dir) {
//         Rect r = new Rect();
//         for (int i = group.getChildCount() - 1; i >= 0; i--) {
//             View c = group.getChildAt(i);
//             if (c.getVisibility() != VISIBLE) continue;
//             r.set(c.getLeft(), c.getTop(), c.getRight(), c.getBottom());
//             if (!r.contains(x, y)) continue;
//             if (c.canScrollVertically(dir)) return true;
//             if (c instanceof ViewGroup) {
//                 ViewGroup g = (ViewGroup) c;
//                 int cx = x - c.getLeft() + g.getScrollX(), cy = y - c.getTop() + g.getScrollY();
//                 if (innerCanScroll(g, cx, cy, dir)) return true;
//             }
//         }
//         return false;
//     }
// }
