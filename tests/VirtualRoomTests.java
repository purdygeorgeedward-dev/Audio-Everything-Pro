package com.buddyapps.kokerqualizer;
import java.util.Arrays;
import java.util.Random;
/** Synthetic non-musical signals only: geometry, stability, live changes and exact bypass. */
public class VirtualRoomTests {
    static int checks;
    static void check(boolean b,String msg){checks++;if(!b)throw new AssertionError(msg);}
    static float[] stimulus(int frames){float[] a=new float[frames*2];Random r=new Random(2883);for(int i=0;i<a.length;i++)a[i]=(r.nextFloat()-.5f)*.4f;return a;}
    static double distance(float[] a,float[] b){double e=0;for(int i=0;i<a.length;i++){double d=a[i]-b[i];e+=d*d;}return e;}
    static float[] run(int rate,float[] src,VirtualRoom room){VirtualRoomDsp d=new VirtualRoomDsp(rate);float[] a=src.clone();d.process(a,a.length/2,room,true);return a;}
    static void test(int rate) {
        VirtualRoom base=VirtualRoom.preset(0);float[] source=stimulus(rate);
        float[] out=run(rate,source,base);
        check(distance(source,out)>1,"wet signal differs");
        check(Arrays.equals(source,run(rate,source,base.change(4,0))),"exact dry bypass");
        VirtualRoomDsp bypass=new VirtualRoomDsp(rate);float[] dry=source.clone();bypass.process(dry,dry.length/2,base,false);
        check(Arrays.equals(source,dry),"non-headphone exact bypass");
        for(int i=0;i<11;i++){
            float[] next={10,12,6,.8f,.3f,.25f,.8f,.33f,.4f,.65f,.4f};
            check(distance(out,run(rate,source,base.change(i,next[i])))>.001,"control affects audio "+i);
        }
        VirtualRoomDsp split=new VirtualRoomDsp(rate);float[] segmented=source.clone();
        for(int off=0;off<rate;off+=257){
            int n=Math.min(257,rate-off);float[] s=Arrays.copyOfRange(segmented,off*2,(off+n)*2);
            split.process(s,n,base,true);System.arraycopy(s,0,segmented,off*2,n*2);
        }
        check(Arrays.equals(out,segmented),"block invariance");
        // Changes use existing continuous history: no rebuild, all 11 controls swept at runtime.
        VirtualRoomDsp live=new VirtualRoomDsp(rate);VirtualRoom room=base;Random random=new Random(38);
        long start=System.nanoTime();
        for(int i=0;i<160;i++){
            float[] a=stimulus(512);
            if(i%3==0)room=VirtualRoom.preset(i%3).move(i%3,random.nextFloat(),random.nextFloat()).change(i%11,random.nextFloat()*30);
            live.process(a,512,room,true);
            for(float v:a)check(Float.isFinite(v)&&Math.abs(v)<=1,"bounded live output");
        }
        double secs=(System.nanoTime()-start)/1e9;
        System.out.printf("%d Hz: %.2f sec audio, %.3f sec wall clock%n",rate,160*512.0/rate,secs);
        // Exact bypass after smoothing from wet, not just initial zero mix.
        float[] a=stimulus(rate);live.process(a,rate,room.change(4,0),true);
        float[] b=stimulus(512),c=b.clone();live.process(b,512,room.change(4,0),true);
        check(Arrays.equals(b,c),"settled bypass");
        live.reset();float[] after=source.clone();live.process(after,rate,base,true);
        check(Arrays.equals(after,out),"deterministic reset");
        float[] impulse=new float[rate*4];impulse[0]=.8f;
        float[] hall=run(rate,impulse,VirtualRoom.preset(2));double early=0,late=0;
        for(int i=1;i<rate/2;i++)early+=hall[i]*hall[i];
        for(int i=rate*3;i<hall.length;i++)late+=hall[i]*hall[i];
        check(early>late&&early>0&&late>0,"room tail decays");
    }
    public static void main(String[] args){for(int rate:new int[]{32000,44100,48000,96000})test(rate);System.out.println(checks+" checks passed");}
}
