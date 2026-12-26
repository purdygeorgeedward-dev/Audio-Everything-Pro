package com.buddyapps.kokerqualizer;

public final class PlayerStepPolicyTests {
    public static void main(String[] args) {
        check(PlayerStepPolicy.usesTimeStep(true, true));
        check(PlayerStepPolicy.usesTimeStep(false, true));
        check(PlayerStepPolicy.usesTimeStep(true, false));
        check(!PlayerStepPolicy.usesTimeStep(false, false));
        check(PlayerStepPolicy.canTimeStep(true, false, 10877000));
        check(!PlayerStepPolicy.canTimeStep(false, false, 10877000));
        check(!PlayerStepPolicy.canTimeStep(true, true, 10877000));
        check(!PlayerStepPolicy.canTimeStep(true, false, 0));
        check(PlayerStepPolicy.target(78000, 10877000, false) == 63000);
        check(PlayerStepPolicy.target(78000, 10877000, true) == 108000);
        check(PlayerStepPolicy.target(5000, 10877000, false) == 0);
        check(PlayerStepPolicy.target(10870000, 10877000, true) == 10877000);
        check(PlayerStepPolicy.target(0, 10877000, false) == 0);
        check(PlayerStepPolicy.target(10877000, 10877000, true) == 10877000);
        check(PlayerStepPolicy.target(Long.MAX_VALUE - 10, Long.MAX_VALUE, true) == Long.MAX_VALUE);
        check(PlayerStepPolicy.target(78000, 0, false) == 0);
        System.out.println("16 transport policy checks passed");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Player step policy mismatch");
    }
}
