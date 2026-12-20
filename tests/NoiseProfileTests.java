package com.buddyapps.kokerqualizer;
import java.util.Random;
public final class NoiseProfileTests {
    private static void check(boolean ok,String what) { if(!ok) throw new AssertionError(what); }
    private static short[] tone(double hz) {
        return tone(hz,6);
    }
    private static short[] tone(double hz,int seconds) {
        short[] a=new short[48000*seconds];
        Random r=new Random(42);
        for(int i=0;i<a.length;i++) {
            double theta=2*Math.PI*hz*i/48000;
            a[i]=(short)Math.round(4000*Math.sin(theta+.4)+1000*Math.sin(2*theta-.3)+r.nextGaussian()*100+100);
        }
        return a;
    }
    private static void captureWaveform() {
        NoiseCaptureWaveform w=new NoiseCaptureWaveform(8,4);
        check(w.snapshot()==null,"No frames is not digital silence");
        short[] clip={0,0,17,21,-30,-7,Short.MIN_VALUE,Short.MAX_VALUE};
        w.add(clip,0,2);
        NoiseCaptureWaveform.Snapshot silence=w.snapshot();
        check(silence.size()==1 && silence.peak==0 && silence.peakDbfs()==Double.NEGATIVE_INFINITY,
                "Captured digital silence");
        w.add(clip,2,3);
        NoiseCaptureWaveform.Snapshot partial=w.snapshot();
        check(partial.size()==3 && partial.totalBins==4 && partial.low(1)==17 && partial.high(1)==21,
                "Positive-only bucket and partial capture");
        w.add(clip,5,3);
        NoiseCaptureWaveform.Snapshot full=w.snapshot();
        check(full.size()==4 && full.low(2)==-30 && full.high(2)==-7,"Negative-only bucket across reads");
        check(full.peak==32768 && full.peakDbfs()==0 && full.low(3)==Short.MIN_VALUE
                && full.high(3)==Short.MAX_VALUE,"Signed full scale");
        check(partial.high(2)==-30 && silence.peak==0,"Published snapshots do not mutate");
        NoiseCaptureWaveform quiet=new NoiseCaptureWaveform(5,3);
        quiet.add(new short[]{1,0,-1,0,0},0,5);
        check(quiet.snapshot().size()==3 && quiet.snapshot().peakDbfs() < -90,"Quiet capture and uneven buckets");
    }
    public static void main(String[] args) {
        captureWaveform();
        for(double hz:new double[]{50,60,73.4,120,249,400}) {
            NoiseProfile p=NoiseProfile.analyze(tone(hz),48000);
            check(p!=null,"Rejected steady "+hz);
            check(Math.abs(p.frequency()-hz)<.2,"Frequency "+hz+" got "+p.frequency());
            for(int i=-100;i<100;i++) {
                check(Math.abs(p.at(i)-p.at(i+p.period))<1e-4,"Repeat continuity");
                check(Math.abs(p.at(i))<=1.00001,"Bounded output");
            }
            check(Math.abs(p.wrap(p.period+7)-7)<1e-6,"Wrap");
        }
        for (int seconds : new int[]{3,6,10,15,20}) {
            NoiseProfile profile=NoiseProfile.analyze(tone(60,seconds),48000);
            check(profile!=null && Math.abs(profile.frequency()-60)<.2,"Capture duration "+seconds);
        }
        short[] white=new short[48000*10]; Random r=new Random(123);
        for(int i=0;i<white.length;i++) white[i]=(short)(r.nextInt(16000)-8000);
        check(NoiseProfile.analyze(white,48000)==null,"Rejected white noise");
        NoiseCaptureWaveform broadband=new NoiseCaptureWaveform(white.length,480);
        broadband.add(white,0,white.length);
        check(broadband.snapshot().size()==480 && broadband.snapshot().peak>0,
                "Broadband sound is visible even when it has no hum profile");
        check(NoiseProfile.analyze(new short[48000*10],48000)==null,"Rejected silence");
        check(NoiseProfile.analyze(tone(20),48000)==null,"Rejected below range");
        NoiseProfile p=NoiseProfile.analyze(tone(60),48000);
        double aligned=0, halfCycle=0;
        for(int i=0;i<800;i++) {
            double a=p.at(i), inverse=-p.at(i);
            aligned+=Math.pow(a+inverse,2);
            halfCycle+=Math.pow(a-p.at(i-p.period/2),2);
        }
        check(aligned<1e-8 && halfCycle>1,"Digital interference and phase nudging");
        System.out.println("Noise profile tests passed (five durations, six frequencies, wrap, bounds, rejection, inverse)");
    }
}
