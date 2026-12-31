package com.buddyapps.kokerqualizer;

import java.util.Arrays;

/** Real-time stereo headphone room simulation. Direct measured azimuth filters; six first-order
 * image-source reflections per speaker, and a bounded diffuse feedback network.
 * Geometry targets change at block boundaries; delay/gain/filter transitions ramp sample by sample.
 * No per-sample or per-block allocation in process(). All state is owned by the audio thread. */
final class VirtualRoomDsp {
    private final int rate, taps, ringSize;
    private final float[][] history, tail=new float[4][];
    private final float[][][] hrir;
    private final float[][][] filter, targetFilter;
    private final float[][] delay=new float[2][12], targetDelay=new float[2][12];
    private final float[][] gain=new float[2][12], targetGain=new float[2][12];
    private final float[] directGain=new float[2], targetDirectGain=new float[2],
        feedback=new float[4], targetFeedback=new float[4], damp=new float[4];
    private final int[] tailPos=new int[4];
    private int pos;
    private float mix, mixTarget, reflect, reflectTarget, damping, dampingTarget;
    private final float smooth;
    private VirtualRoom configured;
    private boolean initial=true;
    private final float[] q=new float[4];
    VirtualRoomDsp(int rate) {
        if(rate<32000||rate>96000)throw new IllegalArgumentException("32–96 kHz");
        this.rate=rate; taps=(int)Math.ceil(128.0*rate/44100);
        ringSize=(int)(rate*.45)+taps+8;
        history=new float[2][ringSize];
        filter=new float[2][2][taps];targetFilter=new float[2][2][taps];
        hrir=new float[KemarHrir.ANGLES.length][2][taps];
        for(int k=0;k<hrir.length;k++){
            short[] pcm=KemarHrir.SAMPLES[k];double e=0;
            for(int ear=0;ear<2;ear++)for(int j=0;j<taps;j++){
                double t=j*44100.0/rate, sum=0, cutoff=Math.min(1,rate/44100.0);
                for(int s=(int)t-10;s<=(int)t+10;s++){
                    if(s<0||s>=128||Math.abs(t-s)>10)continue;
                    double x=t-s;
                    double f=Math.abs(x)<1e-9?cutoff:Math.sin(Math.PI*x*cutoff)/(Math.PI*x);
                    sum+=pcm[s*2+ear]*f*(.5+.5*Math.cos(Math.PI*x/10))/32768.0;
                }
                hrir[k][ear][j]=(float)sum;e+=sum*sum;
            }
            float scale=(float)(1/Math.sqrt(Math.max(e,1e-8)));
            for(int ear=0;ear<2;ear++)for(int j=0;j<taps;j++)hrir[k][ear][j]*=scale;
        }
        int[] ms={29,37,43,53};
        for(int i=0;i<4;i++)tail[i]=new float[(rate*ms[i]/1000)|1];
        smooth=(float)(1-Math.exp(-1.0/(rate*.035)));
    }
    private static float finite(float v){return Float.isFinite(v)?VirtualRoom.clamp(v,-1,1):0;}
    void configure(VirtualRoom r) {
        if(r==configured)return;
        configured=r;mixTarget=r.amount;
        float lx=r.listenerX*r.width,ly=r.listenerY*r.depth;
        float z=Math.min(1.3f,r.height*.45f);
        for(int s=0;s<2;s++){
            float x=(s==0?r.leftX:r.rightX)*r.width,y=(s==0?r.leftY:r.rightY)*r.depth;
            float dx=x-lx,dy=ly-y;
            double az=Math.toDegrees(Math.atan2(dx,dy));
            float abs=(float)Math.abs(az);
            int hi=0;while(hi<hrir.length-1&&KemarHrir.ANGLES[hi]<abs)hi++;
            int lo=Math.max(0,hi-1);
            float f=hi==lo?0:VirtualRoom.clamp((abs-KemarHrir.ANGLES[lo])/(KemarHrir.ANGLES[hi]-KemarHrir.ANGLES[lo]),0,1);
            float center=VirtualRoom.clamp(abs/15,0,1);
            for(int ear=0;ear<2;ear++)for(int j=0;j<taps;j++){
                int e=az>=0?ear:1-ear;
                float v=hrir[lo][e][j]+f*(hrir[hi][e][j]-hrir[lo][e][j]);
                targetFilter[s][ear][j]=center*v+(1-center)*.5f*(hrir[0][0][j]+hrir[0][1][j]);
            }
            float distance=(float)Math.hypot(dx,dy);
            targetDirectGain[s]=.70f/(float)Math.sqrt(1+.17f*distance);
            for(int wall=0;wall<6;wall++){
                float ix=x,iy=y,iz=z;
                if(wall==0)ix=-x;else if(wall==1)ix=2*r.width-x;else if(wall==2)iy=-y;
                else if(wall==3)iy=2*r.depth-y;else if(wall==4)iz=-z;else iz=2*r.height-z;
                float vx=ix-lx,vy=ly-iy,vz=iz-z;
                float dist=(float)Math.sqrt(vx*vx+vy*vy+vz*vz);
                float pan=vx/Math.max(.1f,dist);
                float lag=Math.max(0,dist-distance)*rate/343f+rate*.002f;
                float amp=(float)Math.sqrt(1-r.absorption)*.28f/(float)Math.sqrt(1+.3*dist);
                for(int ear=0;ear<2;ear++){
                    float near=ear==0?-pan:pan;
                    int n=wall*2+ear;
                    targetDelay[s][n]=VirtualRoom.clamp(lag+rate*.00055f*Math.max(0,-near),1,ringSize-2);
                    targetGain[s][n]=amp*(.74f+.26f*near);
                }
            }
        }
        float volume=r.width*r.depth*r.height;
        float area=2*(r.width*r.depth+r.width*r.height+r.depth*r.height);
        float rt=VirtualRoom.clamp(.161f*volume/(area*r.absorption),.17f,3.2f);
        for(int i=0;i<4;i++)targetFeedback[i]=(float)Math.pow(10,-3.0*tail[i].length/rate/rt);
        reflectTarget=.35f+.35f*(1-r.absorption);dampingTarget=.12f+.4f*(1-r.absorption);
        if(initial){
            for(int s=0;s<2;s++){
                for(int ear=0;ear<2;ear++)System.arraycopy(targetFilter[s][ear],0,filter[s][ear],0,taps);
                System.arraycopy(targetDelay[s],0,delay[s],0,12);System.arraycopy(targetGain[s],0,gain[s],0,12);
                directGain[s]=targetDirectGain[s];
            }
            System.arraycopy(targetFeedback,0,feedback,0,4);reflect=reflectTarget;damping=dampingTarget;
            initial=false;
        }
    }
    private float read(int channel,float d){
        int n=(int)d;float f=d-n;int p=pos-n;if(p<0)p+=ringSize;
        int z=p==0?ringSize-1:p-1;
        return history[channel][p]*(1-f)+history[channel][z]*f;
    }
    void process(float[] data,int frames,VirtualRoom room,boolean headphones){
        if(frames<0||frames>data.length/2)throw new IllegalArgumentException("frames");
        configure(room);float want=headphones?mixTarget:0;
        for(int frame=0;frame<frames;frame++){
            float l=finite(data[2*frame]),r=finite(data[2*frame+1]);
            history[0][pos]=l;history[1][pos]=r;
            mix+=(want-mix)*smooth;if(Math.abs(want-mix)<1e-5f)mix=want;
            reflect+=(reflectTarget-reflect)*smooth;damping+=(dampingTarget-damping)*smooth;
            float wl=0,wr=0;
            for(int s=0;s<2;s++){
                directGain[s]+=(targetDirectGain[s]-directGain[s])*smooth;
                float a=0,b=0;int p=pos;
                for(int j=0;j<taps;j++){
                    float fl=filter[s][0][j],fr=filter[s][1][j];
                    fl+=(targetFilter[s][0][j]-fl)*smooth;fr+=(targetFilter[s][1][j]-fr)*smooth;
                    filter[s][0][j]=fl;filter[s][1][j]=fr;
                    float v=history[s][p];a+=v*fl;b+=v*fr;if(--p<0)p=ringSize-1;
                }
                wl+=a*directGain[s];wr+=b*directGain[s];
                for(int i=0;i<12;i++){
                    // Limit moving tap speed; no discontinuous delay pointer jumps.
                    delay[s][i]+=VirtualRoom.clamp((targetDelay[s][i]-delay[s][i])*smooth,-.15f,.15f);
                    gain[s][i]+=(targetGain[s][i]-gain[s][i])*smooth;
                    float v=read(s,delay[s][i])*gain[s][i];
                    if((i&1)==0)wl+=v;else wr+=v;
                }
            }
            if(++pos==ringSize)pos=0;
            for(int i=0;i<4;i++){
                damp[i]+=damping*(tail[i][tailPos[i]]-damp[i]);q[i]=damp[i];
                feedback[i]+=(targetFeedback[i]-feedback[i])*smooth;
            }
            float a=q[0],b=q[1],c=q[2],d=q[3];
            write(0,.10f*l+.025f*r,(a+b+c+d)*.5f);
            write(1,.10f*r+.025f*l,(a-b+c-d)*.5f);
            write(2,.075f*l-.02f*r,(a+b-c-d)*.5f);
            write(3,.075f*r-.02f*l,(a-b-c+d)*.5f);
            wl+=reflect*(a+b-c+d);wr+=reflect*(a-b+c+d);
            data[2*frame]=mix==0?l:soft(l+(wl-l)*mix);
            data[2*frame+1]=mix==0?r:soft(r+(wr-r)*mix);
        }
    }
    private void write(int i,float in,float v){tail[i][tailPos[i]]=in+feedback[i]*v;if(++tailPos[i]==tail[i].length)tailPos[i]=0;}
    private static float soft(float v){float a=Math.abs(v);return a<=.9f?v:Math.copySign(.9f+.1f*(float)Math.tanh((a-.9f)*10),v);}
    void reset(){for(float[] h:history)Arrays.fill(h,0);for(float[] h:tail)Arrays.fill(h,0);Arrays.fill(tailPos,0);Arrays.fill(damp,0);pos=0;mix=0;configured=null;initial=true;}
}
