package com.buddyapps.kokerqualizer;

import android.content.Context;
import android.content.SharedPreferences;

/** Separate settings so existing EQ presets and player settings are never rewritten. */
final class SoundstageSettings {
    private static SoundstageSettings instance;
    static synchronized SoundstageSettings get(Context c){if(instance==null)instance=new SoundstageSettings(c.getApplicationContext());return instance;}
    private final SharedPreferences prefs;
    volatile VirtualRoom room;
    volatile boolean enabled;
    private SoundstageSettings(Context c){
        prefs=c.getSharedPreferences("virtual_soundstage",Context.MODE_PRIVATE);
        enabled=prefs.getBoolean("enabled",false);
        float[] a=VirtualRoom.preset(0).values();
        for(int i=0;i<a.length;i++)a[i]=prefs.getFloat("p"+i,a[i]);
        room=new VirtualRoom(a[0],a[1],a[2],a[3],a[4],a[5],a[6],a[7],a[8],a[9],a[10]);
    }
    void setEnabled(boolean e){enabled=e;prefs.edit().putBoolean("enabled",e).apply();}
    void setRoom(VirtualRoom r){room=r;}
    void save(){SharedPreferences.Editor e=prefs.edit();float[] a=room.values();for(int i=0;i<a.length;i++)e.putFloat("p"+i,a[i]);e.apply();}
}
