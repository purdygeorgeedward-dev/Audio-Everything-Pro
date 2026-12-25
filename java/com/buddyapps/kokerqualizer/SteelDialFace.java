package com.buddyapps.kokerqualizer;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

/** Shared existing volume-knob face; compact Advanced dials use the same approved steel artwork. */
final class SteelDialFace {
    private static final float START = KnobRotation.START;
    private static final float SWEEP = KnobRotation.SWEEP;
    private final Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint well = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointer = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointerGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint endLabel;
    private final RectF oval = new RectF();

    SteelDialFace(Context ctx) {
        tick.setStrokeCap(Paint.Cap.ROUND);
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeCap(Paint.Cap.ROUND);
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeCap(Paint.Cap.ROUND);
        arcGlow.setStyle(Paint.Style.STROKE);
        arcGlow.setStrokeCap(Paint.Cap.ROUND);
        pointer.setStrokeCap(Paint.Cap.ROUND);
        pointerGlow.setStrokeCap(Paint.Cap.ROUND);
        endLabel = ProTheme.textPaint(ctx, 13f, ProTheme.TEXT_DIM, ProTheme.FACE, 0.05f);
        endLabel.setTextAlign(Paint.Align.CENTER);
    }

    void draw(Canvas c, Context ctx, float cx, float cy, float R, float d, float value,
              int accent, boolean enabledLook, boolean bipolar, boolean labels) {
        float tickOut = R, tickIn = R - 9 * d, tickInMajor = R - 14 * d;
        float arcR = R - 24 * d;
        float wellR = arcR - 10 * d;
        float knobR = wellR - 10 * d;
        // 2026-12-11: a view too small for the knob would give a zero or negative radius, and
        // RadialGradient throws on that. Draw nothing until the view has room.
        if (knobR <= 0f) return;

        // dark recessed disc behind everything
        well.setShader(new RadialGradient(cx, cy, R, new int[]{0xFF141210, 0xFF0B0A09, 0x00000000},
                new float[]{0f, 0.92f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, R, well);

        // ticks
        int n = 40;
        for (int i = 0; i <= n; i++) {
            float a = (float) Math.toRadians(START + SWEEP * i / n);
            boolean major = i % 5 == 0;
            float fraction = i / (float) n;
            boolean lit = enabledLook && (bipolar
                    ? fraction >= Math.min(0.5f, value) - 0.0001f && fraction <= Math.max(0.5f, value) + 0.0001f
                    : fraction <= value + 0.0001f);
            tick.setColor(lit ? ProTheme.lighten(accent, 0.55f) : (major ? 0xFFD8D2CC : 0xFF8A837D));
            tick.setStrokeWidth((major ? 2.2f : 1.4f) * d);
            float ri = major ? tickInMajor : tickIn;
            c.drawLine(cx + (float) Math.cos(a) * ri, cy + (float) Math.sin(a) * ri,
                    cx + (float) Math.cos(a) * tickOut, cy + (float) Math.sin(a) * tickOut, tick);
        }

        // arc track and value
        oval.set(cx - arcR, cy - arcR, cx + arcR, cy + arcR);
        track.setStrokeWidth(9 * d);
        track.setColor(0xFF2A2725);
        c.drawArc(oval, START, SWEEP, false, track);
        track.setStrokeWidth(1 * d);
        track.setColor(0xFF000000);
        float arcStart = bipolar ? START + SWEEP * 0.5f : START;
        float sweep = SWEEP * (bipolar ? value - 0.5f : value);
        if (Math.abs(sweep) > 0.5f) {
            int col = enabledLook ? accent : 0xFF6E6863;
            // if (enabledLook) {
            //     arcGlow.setColor(ProTheme.alpha(col, 150));
            //     arcGlow.setStrokeWidth(14 * d);
            //     arcGlow.setMaskFilter(new BlurMaskFilter(10 * d, BlurMaskFilter.Blur.NORMAL));
            //     c.drawArc(oval, arcStart, sweep, false, arcGlow);
            // }
            // 2026-12-13: way more glow (owner): a wide soft pass, then a bright tight pass.
            if (enabledLook) {
                // 2026-12-13: toned down a step ("Make it less on the knob and line around the knob").
                arcGlow.setColor(ProTheme.alpha(col, 95));
                arcGlow.setStrokeWidth(22 * d);
                arcGlow.setMaskFilter(new BlurMaskFilter(16 * d, BlurMaskFilter.Blur.NORMAL));
                c.drawArc(oval, arcStart, sweep, false, arcGlow);
                arcGlow.setColor(ProTheme.alpha(col, 180));
                arcGlow.setStrokeWidth(14 * d);
                arcGlow.setMaskFilter(new BlurMaskFilter(9 * d, BlurMaskFilter.Blur.NORMAL));
                c.drawArc(oval, arcStart, sweep, false, arcGlow);
            }
            arc.setStrokeWidth(8 * d);
            arc.setColor(col);
            c.drawArc(oval, arcStart, sweep, false, arc);
            arc.setStrokeWidth(3 * d);
            arc.setColor(ProTheme.lighten(col, 0.45f));
            c.drawArc(oval, arcStart, sweep, false, arc);
        }

        // well ring between arc and knob
        well.setShader(new RadialGradient(cx, cy, wellR, new int[]{0xFF000000, 0xFF1D1B19, 0xFF050404},
                new float[]{0.86f, 0.96f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, wellR, well);

        ProTheme.drawSteel(c, ctx, cx, cy, knobR, true);

        // pointer
        double pa = Math.toRadians(START + SWEEP * value);
        float p0 = knobR * 0.55f, p1 = knobR * 0.84f;
        float x0 = cx + (float) Math.cos(pa) * p0, y0 = cy + (float) Math.sin(pa) * p0;
        float x1 = cx + (float) Math.cos(pa) * p1, y1 = cy + (float) Math.sin(pa) * p1;
        int pc = enabledLook ? accent : 0xFF9A938D;
        // pointerGlow.setColor(ProTheme.alpha(pc, 170));
        // pointerGlow.setStrokeWidth(10 * d);
        // pointerGlow.setMaskFilter(new BlurMaskFilter(6 * d, BlurMaskFilter.Blur.NORMAL));
        // c.drawLine(x0, y0, x1, y1, pointerGlow);
        // 2026-12-13: way more glow on the pointer too.
        // 2026-12-13: toned down a step; one pass.
        pointerGlow.setColor(ProTheme.alpha(pc, 220));
        pointerGlow.setStrokeWidth(13 * d);
        pointerGlow.setMaskFilter(new BlurMaskFilter(9 * d, BlurMaskFilter.Blur.NORMAL));
        c.drawLine(x0, y0, x1, y1, pointerGlow);
        pointer.setColor(ProTheme.lighten(pc, 0.4f));
        pointer.setStrokeWidth(5 * d);
        c.drawLine(x0, y0, x1, y1, pointer);

        // The large volume knob retains its endpoint labels. Advanced knobs have named values.
        if (labels) {
            double a0 = Math.toRadians(START), a1 = Math.toRadians(START + SWEEP);
            float lr = arcR + 2 * d;
            c.drawText("0%", cx + (float) Math.cos(a0) * lr + 10 * d, cy + (float) Math.sin(a0) * lr + 26 * d, endLabel);
            c.drawText("100%", cx + (float) Math.cos(a1) * lr - 14 * d, cy + (float) Math.sin(a1) * lr + 26 * d, endLabel);
        }
    }
}
