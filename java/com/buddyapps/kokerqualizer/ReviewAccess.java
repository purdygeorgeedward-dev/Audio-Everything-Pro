package com.buddyapps.kokerqualizer;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/** Offline review access, not a billing product. Only its SHA-256 verifier is distributed. */
final class ReviewAccess {
    private static final String EXPECTED = "c6e23a22fa621937b3c70aa021164af6a198129985630c2a26e23fbadd42a008";

    private ReviewAccess() {}

    static boolean accepts(String input) {
        return matches(input, EXPECTED);
    }

    /** Separate verifier parameter permits tests without publishing the actual access code. */
    static boolean matches(String input, String expected) {
        if (input == null || expected == null || expected.length() != 64) return false;
        String candidate = input.trim();
        if (candidate.length() != 32 || !candidate.matches("[0-9a-f]{32}")) return false;
        byte[] digest;
        try {
            digest = MessageDigest.getInstance("SHA-256").digest(candidate.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            return false;
        }
        byte[] verifier = new byte[32];
        for (int i = 0; i < verifier.length; i++) {
            int h = Character.digit(expected.charAt(i * 2), 16);
            int l = Character.digit(expected.charAt(i * 2 + 1), 16);
            if (h < 0 || l < 0) return false;
            verifier[i] = (byte) ((h << 4) | l);
        }
        return MessageDigest.isEqual(digest, verifier);
    }
}
