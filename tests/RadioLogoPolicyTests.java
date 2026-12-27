package com.buddyapps.kokerqualizer;

import java.io.ByteArrayInputStream;
import java.io.IOException;

public final class RadioLogoPolicyTests {
    public static void main(String[] args) throws Exception {
        int[] accepted = {1, 512 * 1024, 544991, 1024 * 1024};
        for (int n : accepted) {
            byte[] original = new byte[n];
            original[n - 1] = 7;
            byte[] received = RadioLogoPolicy.readImage(new ByteArrayInputStream(original));
            if (!java.util.Arrays.equals(original, received))
                throw new AssertionError("Image transfer changed or rejected: " + n);
        }
        for (int n : new int[]{1024 * 1024 + 1, 2 * 1024 * 1024}) {
            try {
                RadioLogoPolicy.readImage(new ByteArrayInputStream(new byte[n]));
                throw new AssertionError("Oversized image accepted: " + n);
            } catch (IOException expected) { }
        }
        if (RadioLogoPolicy.retryDelayMs(0) != 2000
                || RadioLogoPolicy.retryDelayMs(1) != 10000
                || RadioLogoPolicy.retryDelayMs(2) != -1
                || RadioLogoPolicy.retryDelayMs(3) != -1)
            throw new AssertionError("Retries must be bounded and backed off");
        if (args.length == 1) {
            java.io.File file = new java.io.File(args[0]);
            byte[] expected = java.nio.file.Files.readAllBytes(file.toPath());
            try (java.io.InputStream in = new java.io.FileInputStream(file)) {
                if (!java.util.Arrays.equals(expected, RadioLogoPolicy.readImage(in)))
                    throw new AssertionError("Actual publisher image was not preserved");
            }
            System.out.println("Verified actual publisher image: " + expected.length + " bytes");
        }
        System.out.println("Radio logo transfer boundary, Indie Pop Rocks size, and retry tests passed");
    }
}
