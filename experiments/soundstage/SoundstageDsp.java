/**
 * Experimental stereo-to-binaural acoustic-room renderer. No Android dependency,
 * no allocations in the audio callback. Headphone output only; this does not
 * infer stems or decode any multichannel object format.
 */
final class SoundstageDsp {
    enum Room {
        STUDIO(.34f, .45f, 8, 14, 21, 29),
        CONCERT_HALL(.52f, 1.55f, 13, 23, 38, 52),
        CATHEDRAL(.63f, 2.8f, 20, 34, 52, 72),
        IMMERSIVE(.56f, 1.1f, 11, 19, 31, 45);
        final float reflect, rt60;
        final int[] ms;
        Room(float reflect, float rt60, int... ms) {
            this.reflect=reflect; this.rt60=rt60; this.ms=ms;
        }
    }
    private final float depth;
    private final Room room;
    private final SpeakerPair direct, side, back;
    private final float[][] delay, tail;
    private final int[] tap, tailPos, tailLen;
    private final float[] feedback, damp=new float[4], q=new float[4];
    private int delayPos;
    private float currentAmount, targetAmount;
    private final float smoothing;

    SoundstageDsp(int sampleRate, float width, float depth, Room room) {
        if (sampleRate<32000 || sampleRate>96000 || room==null)
            throw new IllegalArgumentException("Supported rate is 32–96 kHz");
        this.depth=unit(depth); this.room=room;
        final int rate=sampleRate;
        int widthAngle=15+(int)(60*unit(width)+.5f);
        direct=new SpeakerPair(widthAngle,rate);side=new SpeakerPair(90,rate);back=new SpeakerPair(150,rate);
        tap=new int[4];
        for(int i=0;i<4;i++)tap[i]=Math.max(1,Math.round(rate*room.ms[i]/1000f));
        delay=new float[2][tap[3]+1];
        tailLen=new int[4];tailPos=new int[4];feedback=new float[4];tail=new float[4][];
        int[] base={29,37,41,53};
        for(int i=0;i<4;i++){
            int n=Math.max(1,Math.round(rate*base[i]/1000f*(room==Room.CATHEDRAL?1.43f:1f)));
            tailLen[i]=n|1;tail[i]=new float[tailLen[i]];
            feedback[i]=(float)Math.pow(10,-3.0*tailLen[i]/rate/room.rt60);
        }
        smoothing=(float)(1-Math.exp(-1.0/(.018*rate)));
    }
    private static float unit(float x){return !Float.isFinite(x)?0:Math.max(0,Math.min(1,x));}
    /** Call on audio thread (or synchronize parameter exchange outside this core). */
    void setAmount(float value){targetAmount=unit(value);}
    void reset() {
        direct.reset();side.reset();back.reset();
        for(float[] a:delay)java.util.Arrays.fill(a,0);
        for(float[] a:tail)java.util.Arrays.fill(a,0);
        java.util.Arrays.fill(tailPos,0);java.util.Arrays.fill(damp,0);delayPos=0;
        currentAmount=targetAmount;
    }
    /** Interleaved float stereo, normalized PCM. Safe to process in place. */
    void process(float[] in,float[] out,int frames) {
        if(frames<0||frames>in.length/2||frames>out.length/2)throw new IllegalArgumentException("frames");
        float roomGain=room.reflect*(.30f+.70f*depth);
        float directGain=.83f-.26f*depth;
        float damping=.32f;
        for(int i=0;i<2*frames;i+=2){
            float l=finite(in[i]),r=finite(in[i+1]);
            currentAmount+=(targetAmount-currentAmount)*smoothing;
            if(Math.abs(currentAmount-targetAmount)<1e-5f)currentAmount=targetAmount;
            // Original samples enter even in bypass, so enabling has continuous spatial history.
            delay[0][delayPos]=l;delay[1][delayPos]=r;
            direct.push(l,r);
            // Opposite wall, near wall, then a later rear reflection. Distinct measured
            // receiver directions and delay times yield binaural room cues, not duplicated echo.
            float sl=.53f*read(0,tap[0])+.31f*read(1,tap[1]);
            float sr=.53f*read(1,tap[0])+.31f*read(0,tap[1]);
            side.push(sl,sr);
            back.push(.27f*read(1,tap[2])+.18f*read(0,tap[3]),
                      .27f*read(0,tap[2])+.18f*read(1,tap[3]));
            if(++delayPos==delay[0].length)delayPos=0;
            // Four damped delay lines with an orthogonal feedback matrix: diffuse decay.
            for(int j=0;j<4;j++){
                float x=tail[j][tailPos[j]];
                damp[j]+=damping*(x-damp[j]);
                q[j]=damp[j];
            }
            float a=q[0],b=q[1],c=q[2],d=q[3];
            writeTail(0,.13f*l+.04f*r, (a+b+c+d)*.5f);
            writeTail(1,.13f*r+.04f*l, (a-b+c-d)*.5f);
            writeTail(2,.09f*l-.03f*r, (a+b-c-d)*.5f);
            writeTail(3,.09f*r-.03f*l, (a-b-c+d)*.5f);
            float wl=directGain*direct.left+roomGain*(side.left+back.left+.48f*(a+b-c+d));
            float wr=directGain*direct.right+roomGain*(side.right+back.right+.48f*(a-b+c+d));
            // Smoothly crossfade dry/wet; no user EQ/volume setting is modified.
            if(currentAmount==0){out[i]=l;out[i+1]=r;}
            else{
                out[i]=soft(l+(wl-l)*currentAmount);
                out[i+1]=soft(r+(wr-r)*currentAmount);
            }
        }
    }
    private static float finite(float x){return Float.isFinite(x)?Math.max(-1f,Math.min(1f,x)):0f;}
    private float read(int ch,int n){int p=delayPos-n;if(p<0)p+=delay[ch].length;return delay[ch][p];}
    private void writeTail(int i,float v,float mix){
        tail[i][tailPos[i]]=v+feedback[i]*mix;
        if(++tailPos[i]==tailLen[i])tailPos[i]=0;
    }
    // Transparent under -0.9FS; smooth asymptote to full scale for unexpected summation peaks.
    private static float soft(float x){
        float a=Math.abs(x);
        if(a<=.90f)return x;
        return Math.copySign(.90f+.10f*(float)Math.tanh((a-.90f)*10),x);
    }
    private static final class SpeakerPair{
        final float[] near,far,l,r;
        int pos;
        float left,right;
        SpeakerPair(int angle,int rate){
            int k=0;while(k+1<KemarHrir.ANGLES.length && KemarHrir.ANGLES[k]<angle)k++;
            if(k>0&&Math.abs(KemarHrir.ANGLES[k-1]-angle)<Math.abs(KemarHrir.ANGLES[k]-angle))k--;
            short[] pcm=KemarHrir.SAMPLES[k];int len=(int)Math.ceil(128.0*rate/KemarHrir.RATE);
            near=new float[len];far=new float[len];l=new float[len];r=new float[len];
            double energy=0;
            for(int j=0;j<len;j++){
                double t=j*(double)KemarHrir.RATE/rate;
                double cutoff=Math.min(1.0, rate/(double)KemarHrir.RATE);
                near[j]=resample(pcm,1,t,cutoff);far[j]=resample(pcm,0,t,cutoff);
                energy+=near[j]*near[j]+far[j]*far[j];
            }
            // Common pair normalization preserves near/far level ratio and arrival timing.
            float scale=(float)(1/Math.sqrt(Math.max(1e-8,energy)));
            for(int j=0;j<len;j++){near[j]*=scale;far[j]*=scale;}
        }
        private static float resample(short[] pcm,int ear,double t,double cutoff){
            // Windowed sinc interpolation: preserves interaural time differences at other rates.
            int center=(int)Math.floor(t);double sum=0;
            for(int k=center-10;k<=center+10;k++){
                if(k<0||k>=128)continue;double x=t-k;if(Math.abs(x)>10)continue;
                double s=Math.abs(x)<1e-9?cutoff:Math.sin(Math.PI*x*cutoff)/(Math.PI*x);
                double window=.5+.5*Math.cos(Math.PI*x/10);
                sum+=pcm[2*k+ear]*s*window/32768.0;
            }
            return(float)sum;
        }
        void push(float x,float y){
            l[pos]=x;r[pos]=y;float a=0,b=0;int p=pos;
            for(int i=0;i<near.length;i++){
                a+=near[i]*l[p]+far[i]*r[p];b+=far[i]*l[p]+near[i]*r[p];
                if(--p<0)p=l.length-1;
            }
            left=a;right=b;if(++pos==l.length)pos=0;
        }
        void reset(){java.util.Arrays.fill(l,0);java.util.Arrays.fill(r,0);pos=0;left=right=0;}
    }
}
