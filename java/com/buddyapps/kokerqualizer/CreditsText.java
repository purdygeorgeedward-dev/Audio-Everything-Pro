package com.buddyapps.kokerqualizer;

/** Reflow only the on-screen notice, leaving the bundled license and notices intact. */
final class CreditsText {
    private CreditsText() {}

    static String reflow(String raw) {
        String[] lines = raw.split("\\r?\\n", -1);
        StringBuilder out = new StringBuilder(raw.length());
        boolean previousProse = false;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String next = i + 1 < lines.length ? lines[i + 1] : "";
            boolean structural = line.trim().isEmpty()
                || line.matches("-{3,}") || next.matches("-{3,}")
                || line.startsWith("Copyright ") || next.startsWith("Copyright ")
                || line.equals("MIT License");
            if (i > 0) out.append(previousProse && !structural ? ' ' : '\n');
            out.append(line);
            previousProse = !structural;
        }
        return out.toString();
    }
}
