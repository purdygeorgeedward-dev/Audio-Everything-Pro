package com.buddyapps.kokerqualizer;

/** Pure Java regression for the shared relative dial math. */
public final class KnobRotationTests {
    private static int count;
    private static void expect(float actual, float expected) {
        if (Math.abs(actual - expected) > 0.0001f)
            throw new AssertionError(actual + " != " + expected);
        count++;
    }

    public static void main(String[] args) {
        expect(KnobRotation.angle(1, 0, 0, 0), 0f);
        expect(KnobRotation.angle(0, 1, 0, 0), 90f);
        expect(KnobRotation.angle(0, -1, 0, 0), -90f);
        expect(KnobRotation.delta(170, -170), 20f);
        expect(KnobRotation.delta(-170, 170), -20f);
        expect(KnobRotation.delta(42, 42), 0f);
        expect(KnobRotation.adjust(.5f, 0, 1, 0), .5f);
        expect(KnobRotation.adjust(.25f, 0, 1, 67.5f), .5f);
        expect(KnobRotation.adjust(.75f, 0, 1, -67.5f), .5f);
        expect(KnobRotation.adjust(50, 0, 100, 27), 60);
        expect(KnobRotation.adjust(0, -12, 12, 67.5f), 6);
        expect(KnobRotation.adjust(0, -100, 100, -67.5f), -50);
        expect(KnobRotation.adjust(99, 0, 100, 27), 100);
        expect(KnobRotation.adjust(100, 0, 100, -27), 90);
        expect(KnobRotation.adjust(-98, -100, 100, -27), -100);
        expect(KnobRotation.adjust(-100, -100, 100, 27), -80);
        float turn = 0;
        for (int i = 0; i < 6; i++) turn = KnobRotation.adjust(turn, 0, 100, 45);
        expect(turn, 100);
        System.out.println("Knob rotation: " + count + " cases passed");
    }
}
