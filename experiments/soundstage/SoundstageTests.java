import java.util.Arrays;
import java.util.Random;
final class SoundstageTests {
    static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
    static double energy(float[] x,int a,int b,int channel){
        double v=0;for(int i=a;i<b;i++)v+=x[2*i+channel]*x[2*i+channel];return v;
    }
    static int peak(float[] x,int a,int b,int channel){
        int p=a;for(int i=a+1;i<b;i++)if(Math.abs(x[2*i+channel])>Math.abs(x[2*p+channel]))p=i;return p;
    }
    static SoundstageDsp make(int rate,float width,float depth,SoundstageDsp.Room room){
        SoundstageDsp s=new SoundstageDsp(rate,width,depth,room);s.setAmount(1);s.reset();return s;
    }
    static void validate(int rate){
        float[] in=new float[rate*4], out=new float[in.length], mirror=new float[in.length], outMirror=new float[in.length];
        in[0]=.6f;mirror[1]=.6f;
        SoundstageDsp s=make(rate,.75f,.7f,SoundstageDsp.Room.CONCERT_HALL);
        s.process(in,out,in.length/2);
        SoundstageDsp m=make(rate,.75f,.7f,SoundstageDsp.Room.CONCERT_HALL);
        m.process(mirror,outMirror,mirror.length/2);
        int n=rate/150;
        int near=peak(out,0,n,0), far=peak(out,0,n,1);
        check(near<far,"near ear must lead far ear");
        check(energy(out,0,n,0)>2*energy(out,0,n,1),"near ear stronger");
        for(int i=0;i<n;i++)check(Math.abs(out[2*i]-outMirror[2*i+1])<1e-6&&Math.abs(out[2*i+1]-outMirror[2*i])<1e-6,"mirrored direct path");
        check(energy(out,rate/50,rate/10,0)>1e-7,"early reflections present");
        check(energy(out,rate/10,rate/2,0)>1e-8,"late tail present");
        check(energy(out,rate,rate*2,0)<energy(out,rate/10,rate/2,0),"decaying tail");
        float[] shallow=new float[in.length], deep=new float[in.length];
        make(rate,.75f,0,SoundstageDsp.Room.CONCERT_HALL).process(in,shallow,in.length/2);
        make(rate,.75f,1,SoundstageDsp.Room.CONCERT_HALL).process(in,deep,in.length/2);
        check(energy(deep,rate/50,rate/2,0)>energy(shallow,rate/50,rate/2,0),"depth changes reflections");
        float[] studio=new float[in.length], cathedral=new float[in.length];
        make(rate,.75f,.7f,SoundstageDsp.Room.STUDIO).process(in,studio,in.length/2);
        make(rate,.75f,.7f,SoundstageDsp.Room.CATHEDRAL).process(in,cathedral,in.length/2);
        check(energy(cathedral,rate/2,rate,1)>energy(studio,rate/2,rate,1)*2,"cathedral decay longer");
        System.out.printf("%d Hz: direct peak %d vs %d samples, near/far energy %.2f, room tail %.6g%n",rate,near,far,energy(out,0,n,0)/energy(out,0,n,1),energy(out,rate/10,rate/2,0));
    }
    public static void main(String[] args){
        for(int rate:new int[]{32000,44100,48000,96000})validate(rate);
        int rate=48000;float[] in=new float[rate*4], full=new float[in.length], chunks=new float[in.length];
        Random rng=new Random(892);
        for(int i=0;i<in.length;i++)in[i]=rng.nextFloat()*2-1;
        SoundstageDsp bypass=new SoundstageDsp(rate,.75f,.7f,SoundstageDsp.Room.IMMERSIVE);
        bypass.process(in,full,in.length/2);check(Arrays.equals(in,full),"bit exact bypass");
        SoundstageDsp s=make(rate,.75f,.7f,SoundstageDsp.Room.IMMERSIVE);
        long time=System.nanoTime();s.process(in,full,in.length/2);double sec=(System.nanoTime()-time)/1e9;
        for(float x:full)check(Float.isFinite(x)&&Math.abs(x)<=1,"finite and bounded");
        check(!Arrays.equals(in,full),"effect changes the signal");
        SoundstageDsp t=make(rate,.75f,.7f,SoundstageDsp.Room.IMMERSIVE);
        for(int i=0;i<in.length;){
            int n=Math.min(514,in.length-i);float[] part=Arrays.copyOfRange(in,i,i+n);
            t.process(part,part,n/2);System.arraycopy(part,0,chunks,i,n);i+=n;
        }
        check(Arrays.equals(full,chunks),"chunk-invariant and in-place");
        s.reset();s.process(in,chunks,in.length/2);check(Arrays.equals(full,chunks),"deterministic reset");
        s.setAmount(0);s.process(in,chunks,in.length/2);
        for(int i=rate*2;i<in.length;i++)check(chunks[i]==in[i],"smooth return to exact bypass");
        System.out.printf("Stereo PCM 2 s processed in %.3f s on host; tests passed.%n",sec);
    }
}
