package com.buddyapps.kokerqualizer;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class PodcastGridPolicyTests {
    private static int checks;
    private static void check(boolean ok) { if (!ok) throw new AssertionError("Podcast grid profile regression"); checks++; }
    private static String read(String name) throws Exception {
        return new String(Files.readAllBytes(Paths.get("java/com/buddyapps/kokerqualizer/" + name)), StandardCharsets.UTF_8);
    }
    private static int get(Map<String,Integer> prefs, boolean ep, boolean land, boolean full) {
        return PodcastGridPolicy.clamp(prefs.getOrDefault(PodcastGridPolicy.key(ep,land,full), PodcastGridPolicy.defaultColumns(land,full)));
    }
    public static void main(String[] args) throws Exception {
        Map<String,Integer> prefs = new HashMap<>();
        Set<String> keys = new HashSet<>();
        for (boolean ep : new boolean[]{false,true}) {
            String portrait = ep ? "podcastEpisodeGridColumns" : "podcastGridColumns";
            check(PodcastGridPolicy.key(ep,false,false).equals(portrait));
            check(PodcastGridPolicy.key(ep,false,true).equals(portrait));
            check(keys.add(portrait));
            check(keys.add(PodcastGridPolicy.key(ep,true,false)));
            check(keys.add(PodcastGridPolicy.key(ep,true,true)));
            check(get(prefs,ep,false,false)==3 && get(prefs,ep,false,true)==3);
            check(get(prefs,ep,true,false)==3);
            check(get(prefs,ep,true,true)==6);
            prefs.put(portrait,5);
            check(get(prefs,ep,false,true)==5 && get(prefs,ep,true,false)==3 && get(prefs,ep,true,true)==6);
            prefs.put(PodcastGridPolicy.key(ep,true,false),4);
            check(get(prefs,ep,true,false)==4 && get(prefs,ep,true,true)==6 && get(prefs,ep,false,false)==5);
            prefs.put(PodcastGridPolicy.key(ep,true,true),2);
            check(get(prefs,ep,true,true)==2 && get(prefs,ep,true,false)==4 && get(prefs,ep,false,false)==5);
        }
        check(keys.size()==6);
        for(int i=-20;i<=20;i++) check(PodcastGridPolicy.clamp(i)==Math.max(2,Math.min(6,i)));
        String page = read("PodcastsPage.java"), store=read("PlayerStore.java");
        check(page.contains("store.podcastColumns(selectedFeed != null, landscapeGrid(), fullScreen)"));
        check(page.contains("store.savePodcastColumns(selectedFeed != null, landscapeGrid(), fullScreen, next)"));
        check(page.contains("setNumColumns(columns());\n            super.onMeasure(widthMeasureSpec, heightMeasureSpec);"));
        check(page.contains("fullScreen = expanded;\n        chartGrid.setNumColumns(columns());"));
        check(page.contains("if (show) chartGrid.setNumColumns(columns())"));
        check(store.contains("prefs.getInt(PodcastGridPolicy.key(episode, landscape, expanded),"));
        check(store.contains("prefs.edit().putInt(PodcastGridPolicy.key(episode, landscape, expanded),"));
        System.out.println(checks + " podcast grid profile checks passed");
    }
}
