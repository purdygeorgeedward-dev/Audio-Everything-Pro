package com.buddyapps.kokerqualizer;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

public final class ExternalAudioOpenPolicyTests {
    private static int checks;
    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }

    private static String read(String path) throws Exception {
        return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        String[] audio = {"audio/mpeg", "audio/mp3", "audio/flac", "audio/x-flac", "audio/aac",
                "audio/ogg", "audio/wav", "audio/mp4", "audio/*", "application/ogg", "application/x-flac"};
        for (String type : audio) {
            check(ExternalAudioOpenPolicy.acceptsRequest("content", "file.manager", type, true), "readable " + type);
            check(ExternalAudioOpenPolicy.acceptsResolvedType(type, type), "provider type " + type);
            check(ExternalAudioOpenPolicy.acceptsResolvedType(null, type), "implicit resolver type " + type);
            check(ExternalAudioOpenPolicy.acceptsResolvedType(type, null), "provider omits type " + type);
            check(ExternalAudioOpenPolicy.acceptsResolvedType(type, "application/octet-stream"), "generic provider " + type);
            check(!ExternalAudioOpenPolicy.acceptsRequest("content", "file.manager", type, false), "missing read grant " + type);
            check(!ExternalAudioOpenPolicy.acceptsResolvedType(type, "image/jpeg"), "non-audio provider " + type);
        }
        for (String scheme : new String[]{"file", "http", "https", "ftp", "android.resource", ""})
            check(!ExternalAudioOpenPolicy.acceptsRequest(scheme, "file.manager", "audio/mpeg", true), "reject " + scheme);
        check(!ExternalAudioOpenPolicy.acceptsRequest("content", "", "audio/mpeg", true), "authority required");
        check(ExternalAudioOpenPolicy.acceptsRequest("content", "picker", null, true), "MIME may be inferred by resolver");
        check(!ExternalAudioOpenPolicy.acceptsResolvedType(null, null), "unknown file can't autoplay");
        check(!ExternalAudioOpenPolicy.acceptsRequest("content", "picker", "application/octet-stream", true), "no generic handler");
        check(!ExternalAudioOpenPolicy.acceptsRequest("content", "picker", "video/mp4", true), "no video handler");
        check(ExternalAudioOpenPolicy.isMediaStoreAudio("content", "media", Arrays.asList("external", "audio", "media", "123")), "library row");
        check(ExternalAudioOpenPolicy.isMediaStoreAudio("content", "media", Arrays.asList("ABCD-EF01", "audio", "media", "567")), "SD library row");
        check(!ExternalAudioOpenPolicy.isMediaStoreAudio("content", "media", Arrays.asList("external", "file", "123")), "general file row rejected");
        check(!ExternalAudioOpenPolicy.isMediaStoreAudio("content", "media", Arrays.asList("external", "audio", "media", "not-a-number")), "row ID required");
        check(!ExternalAudioOpenPolicy.isMediaStoreAudio("content", "untrusted", Arrays.asList("external", "audio", "media", "123")), "untrusted authority");
        check(!ExternalAudioOpenPolicy.isMediaStoreAudio("content", "media", Arrays.asList("external", "audio", "media")), "no collection access");

        String root = "java/com/buddyapps/kokerqualizer/";
        String activity = read(root + "MainActivity.java"), controller = read(root + "ProUiController.java"),
                page = read(root + "ProPlayerPage.java");
        javax.xml.parsers.DocumentBuilderFactory factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        org.w3c.dom.Document document = factory.newDocumentBuilder().parse("AndroidManifest.xml");
        org.w3c.dom.NodeList filters = document.getElementsByTagName("intent-filter");
        String android = "http://schemas.android.com/apk/res/android";
        boolean registered = false;
        for (int i = 0; i < filters.getLength(); i++) {
            org.w3c.dom.Element filter = (org.w3c.dom.Element) filters.item(i);
            if (!(filter.getParentNode() instanceof org.w3c.dom.Element)) continue;
            org.w3c.dom.Element parent = (org.w3c.dom.Element) filter.getParentNode();
            if (!".MainActivity".equals(parent.getAttributeNS(android, "name"))) continue;
            boolean view = false, defaultCategory = false, audioType = false, contentScheme = false;
            for (org.w3c.dom.Node n = filter.getFirstChild(); n != null; n = n.getNextSibling()) {
                if (!(n instanceof org.w3c.dom.Element)) continue;
                org.w3c.dom.Element el = (org.w3c.dom.Element) n;
                String name = el.getAttributeNS(android, "name");
                view |= "action".equals(el.getTagName()) && "android.intent.action.VIEW".equals(name);
                defaultCategory |= "category".equals(el.getTagName()) && "android.intent.category.DEFAULT".equals(name);
                audioType |= "data".equals(el.getTagName()) && "audio/*".equals(el.getAttributeNS(android, "mimeType"));
                contentScheme |= "data".equals(el.getTagName()) && "content".equals(el.getAttributeNS(android, "scheme"));
            }
            if (view && defaultCategory && audioType && contentScheme) registered = true;
        }
        check(registered, "Android resolver exposes AEPro to MP3/FLAC content intents");
        check(activity.contains("handlePlayerIntent(launch)") && activity.contains("handlePlayerIntent(intent)"), "cold and warm entry points");
        check(activity.contains("savedInstanceState == null || !Intent.ACTION_VIEW.equals"), "no restored-intent autoplay");
        check(activity.contains("checkUriPermission(uri") && activity.contains("ExternalAudioOpenPolicy.acceptsRequest"), "grant checked before dispatch");
        check(activity.contains("paywall == null || !ProSubscription.get(this).hasAccess()")
                && activity.contains("audioOpenResumed = true;\n        dispatchPendingAudioOpen();"), "normal paywall and foreground lifecycle");
        check(activity.contains("removeListener(audioOpenAccessListener)"), "remove listener on destroy");
        check(controller.contains("playerPage.onExternalAudioOpened(uri, mime)"), "forward selected file");
        check(page.contains("openAssetFileDescriptor(uri, \"r\")") && page.contains("PlayerLibrary.fromDocument(ctx, uri)"), "real provider read");
        check(page.contains("generation != externalAudioOpenGeneration")
                && page.contains("!ProSubscription.get(ctx).hasAccess()"), "stale worker/gate guard");
        check(page.contains("engine.playFolder(java.util.Collections.singletonList(track), 0)")
                && page.contains("if (ps.subTab != PlayerStore.SUB_FOLDERS) selectSub(PlayerStore.SUB_FOLDERS);"), "existing local transport, no playlist overwrite");
        System.out.println("ExternalAudioOpenPolicy: " + checks + " checks passed");
    }
}
