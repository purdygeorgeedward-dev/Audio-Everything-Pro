package com.buddyapps.kokerqualizer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Bounded transfer and retry rules. Decoded image and disk-cache limits remain separate. */
final class RadioLogoPolicy {
    private RadioLogoPolicy() {}

    // Owner approved doubling 512 KiB to 1 MiB: the official Indie Pop Rocks PNG is 544,991 bytes.
    static final int MAX_LOGO_BYTES = 1024 * 1024;

    static byte[] readImage(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[16 * 1024];
        int n;
        while ((n = in.read(buffer)) != -1) {
            if (n > MAX_LOGO_BYTES - out.size()) throw new IOException("Radio logo too large");
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }

    /** After attempt zero and one, back off. No more than three selected-station attempts. */
    static long retryDelayMs(int attempt) {
        if (attempt == 0) return 2_000L;
        if (attempt == 1) return 10_000L;
        return -1L;
    }
}
