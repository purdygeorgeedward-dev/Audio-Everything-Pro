package com.buddyapps.kokerqualizer;

public final class CreditsTextTests {
    public static void main(String[] args) throws Exception {
        String raw = "Title\nCopyright 2026 Owner\n\nThis is a\nwrapped paragraph.\n\nHeading\n-------\nAnother\nparagraph.\n";
        String expected = "Title\nCopyright 2026 Owner\n\nThis is a wrapped paragraph.\n\nHeading\n-------\nAnother paragraph.\n";
        if (!CreditsText.reflow(raw).equals(expected)) throw new AssertionError("paragraph formatting");
        if (!CreditsText.reflow(raw.replace("\n", "\r\n")).equals(expected)) throw new AssertionError("CRLF wrapping");
        String notice = java.nio.file.Files.readString(java.nio.file.Path.of(args[0]));
        String reflowed = CreditsText.reflow(notice);
        if (!notice.replaceAll("\\s+", " ").equals(reflowed.replaceAll("\\s+", " "))) throw new AssertionError("notice wording changed");
        if (!reflowed.contains("Kokerqualizer\nCopyright 2026 StallionNz")) throw new AssertionError("attribution formatting");
        if (!reflowed.contains("Third-party names\n-----------------\nDevice names")) throw new AssertionError("heading formatting");
        if (!reflowed.contains("MIT License\n\nCopyright (c) 2013-2018 Jordan Berg")) throw new AssertionError("license formatting");
        System.out.println("6 credits text checks passed");
    }
}
