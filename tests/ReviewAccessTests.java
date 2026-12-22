package com.buddyapps.kokerqualizer;

public final class ReviewAccessTests {
    public static void main(String[] args) {
        String fixture = "00000000000000000000000000000000";
        String digest = "84e0c0eafaa95a34c293f278ac52e45ce537bab5e752a00e6959a13ae103b65a";
        check(ReviewAccess.matches(fixture, digest));
        check(ReviewAccess.matches(" " + fixture + " ", digest));
        check(!ReviewAccess.matches("1" + fixture.substring(1), digest));
        check(!ReviewAccess.matches(null, digest));
        check(!ReviewAccess.matches("", digest));
        check(!ReviewAccess.matches("a", digest));
        check(!ReviewAccess.matches(fixture, "z".repeat(64)));
        check(!ReviewAccess.accepts(fixture)); // synthetic fixture cannot unlock the actual app
        System.out.println("8 review access verifier checks passed");
    }
    static void check(boolean ok) {
        if (!ok) throw new AssertionError("review access check failed");
    }
}
