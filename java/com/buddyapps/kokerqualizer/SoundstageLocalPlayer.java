package com.buddyapps.kokerqualizer;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Opt-in decoder for ordinary local music. The existing MediaPlayer remains the fallback.
 * One worker owns the decoder, track and DSP; main-thread transport commands are snapshots. */
final class SoundstageLocalPlayer {
    interface Listener {
        void ready(SoundstageLocalPlayer p,int sessionId);
        void completed(SoundstageLocalPlayer p);
        void failed(SoundstageLocalPlayer p,Throwable reason);
    }
    private final Context app;
    private final Uri uri;
    private final Listener listener;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final SoundstageSettings settings;
    private volatile boolean closed, playing, headphoneRoute;
    private volatile long positionMs,durationMs,seek=-1;
    private volatile float volume=1;
    private volatile int reverbId;
    private final Object commands=new Object();
    private final Object outputGate=new Object();
    private AudioTrack activeTrack;
    SoundstageLocalPlayer(Context c,Uri u,Listener l){app=c.getApplicationContext();uri=u;listener=l;settings=SoundstageSettings.get(app);}
    static boolean eligible(String url){
        if(url==null)return false;
        String s=Uri.parse(url).getScheme();
        return "content".equalsIgnoreCase(s)||"file".equalsIgnoreCase(s);
    }
    void prepare(){new Thread(this::run,"AEPro Soundstage PCM").start();}
    void start(){playing=true;}
    void pause(){playing=false;}
    void release(){
        synchronized(outputGate){
            closed=true;playing=false;
            // Silence queued output before the next source can start; only worker releases.
            if(activeTrack!=null)try{activeTrack.pause();activeTrack.flush();}catch(RuntimeException ignored){}
        }
    }
    void seekTo(long ms){synchronized(commands){seek=Math.max(0,ms);positionMs=seek;}}
    void setVolume(float v){volume=VirtualRoom.clamp(v,0,1);}
    void setReverb(int id){reverbId=id;}
    long position(){return positionMs;}
    long duration(){return durationMs;}
    boolean headphoneRoute(){return headphoneRoute;}
    private long takeSeek(){synchronized(commands){long m=seek;seek=-1;return m;}}
    private void postReady(int id){main.post(()->{if(!closed)listener.ready(this,id);});}
    private static boolean headphones(AudioDeviceInfo d){
        if(d==null)return false;
        switch(d.getType()){
            case AudioDeviceInfo.TYPE_WIRED_HEADPHONES:
            case AudioDeviceInfo.TYPE_WIRED_HEADSET:
            case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:
            case AudioDeviceInfo.TYPE_USB_HEADSET:
            case AudioDeviceInfo.TYPE_HEARING_AID:
            case AudioDeviceInfo.TYPE_BLE_HEADSET:return true;
            default:return false;
        }
    }
    private void run(){
        MediaExtractor extractor=null; MediaCodec codec=null; AudioTrack track=null;
        Throwable failure=null;boolean completed=false;
        try {
            extractor=new MediaExtractor();extractor.setDataSource(app,uri,null);
            MediaFormat format=null;
            for(int i=0;i<extractor.getTrackCount();i++){
                MediaFormat f=extractor.getTrackFormat(i);String mime=f.getString(MediaFormat.KEY_MIME);
                if(mime!=null&&mime.startsWith("audio/")){format=f;extractor.selectTrack(i);break;}
            }
            if(format==null)throw new IllegalArgumentException("no audio track");
            String mime=format.getString(MediaFormat.KEY_MIME);
            int rate=format.getInteger(MediaFormat.KEY_SAMPLE_RATE),channels=format.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
            if(rate<32000||rate>96000||channels<1||channels>2)throw new IllegalArgumentException("unsupported PCM format");
            durationMs=format.containsKey(MediaFormat.KEY_DURATION)?format.getLong(MediaFormat.KEY_DURATION)/1000:0;
            format.setInteger(MediaFormat.KEY_PCM_ENCODING,AudioFormat.ENCODING_PCM_16BIT);
            codec=MediaCodec.createDecoderByType(mime);codec.configure(format,null,null,0);codec.start();
            int min=AudioTrack.getMinBufferSize(rate,AudioFormat.CHANNEL_OUT_STEREO,AudioFormat.ENCODING_PCM_16BIT);
            if(min<=0)throw new IllegalStateException("audio buffer unavailable");
            int buffer=Math.max(min,rate*4/12);
            track=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(new AudioFormat.Builder().setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT).build()).setBufferSizeInBytes(buffer)
                .setTransferMode(AudioTrack.MODE_STREAM).build();
            if(track.getState()!=AudioTrack.STATE_INITIALIZED)throw new IllegalStateException("AudioTrack not initialized");
            synchronized(outputGate){if(closed)return;activeTrack=track;}
            VirtualRoomDsp dsp=new VirtualRoomDsp(rate);
            float[] samples=new float[1024*2];short[] pcm=new short[1024*2];
            MediaCodec.BufferInfo bi=new MediaCodec.BufferInfo();
            boolean inputEnd=false,outputEnd=false,running=false;
            long baseMs=0,discardBeforeUs=0,writtenFrames=0,headBase=0;
            float applied=-1;int appliedReverb=-1,output=-1,remaining=0;
            ByteBuffer decoded=null;
            int writeOffset=0,writeCount=0;
            postReady(track.getAudioSessionId());
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
            while(!closed){
                if(applied!=volume){track.setVolume(volume);applied=volume;}
                if(appliedReverb!=reverbId){
                    try{track.attachAuxEffect(reverbId);track.setAuxEffectSendLevel(reverbId==0?0:1);}
                    catch(RuntimeException ignored){}
                    appliedReverb=reverbId;
                }
                long requested=takeSeek();
                if(requested>=0){
                    if(running){track.pause();running=false;}
                    track.flush();
                    if(output>=0){codec.releaseOutputBuffer(output,false);output=-1;}
                    codec.flush();extractor.seekTo(requested*1000,MediaExtractor.SEEK_TO_PREVIOUS_SYNC);
                    inputEnd=outputEnd=false;remaining=writeCount=writeOffset=0;decoded=null;
                    baseMs=requested;discardBeforeUs=requested*1000;writtenFrames=0;headBase=track.getPlaybackHeadPosition()&0xffffffffL;
                    dsp.reset();positionMs=requested;
                }
                if(!playing){
                    if(running){track.pause();running=false;}
                    Thread.sleep(8);continue;
                }
                if(!running){
                    synchronized(outputGate){if(closed)break;track.play();running=true;}
                }
                long head=((track.getPlaybackHeadPosition()&0xffffffffL)-headBase)&0xffffffffL;
                long elapsed=Math.min(writtenFrames,head)*1000/rate;
                positionMs=durationMs>0?Math.min(durationMs,baseMs+elapsed):baseMs+elapsed;
                headphoneRoute=headphones(track.getRoutedDevice());
                if(writeOffset<writeCount){
                    int n;
                    synchronized(outputGate){if(closed)break;n=track.write(pcm,writeOffset,writeCount-writeOffset,AudioTrack.WRITE_NON_BLOCKING);}
                    if(n<0||(n&1)!=0)throw new IllegalStateException("audio write "+n);
                    if(n==0){Thread.sleep(3);continue;}
                    writeOffset+=n;writtenFrames+=n/2;continue;
                }
                if(remaining>0){
                    int frames=Math.min(1024,remaining);
                    for(int f=0;f<frames;f++){
                        float l=decoded.getShort()/32768f;
                        float r=channels==2?decoded.getShort()/32768f:l;
                        samples[2*f]=l;samples[2*f+1]=r;
                    }
                    remaining-=frames;
                    dsp.process(samples,frames,settings.room,headphoneRoute&&settings.enabled);
                    for(int i=0;i<frames*2;i++)pcm[i]=(short)Math.max(-32768,Math.min(32767,Math.round(samples[i]*32768f)));
                    writeOffset=0;writeCount=frames*2;continue;
                }
                if(output>=0){codec.releaseOutputBuffer(output,false);output=-1;decoded=null;}
                if(outputEnd){
                    if(head>=writtenFrames){completed=true;break;}
                    Thread.sleep(5);continue;
                }
                if(!inputEnd){
                    int i=codec.dequeueInputBuffer(0);
                    if(i>=0){
                        ByteBuffer b=codec.getInputBuffer(i);if(b==null)throw new IllegalStateException("decoder input");
                        b.clear();int n=extractor.readSampleData(b,0);
                        if(n<0){codec.queueInputBuffer(i,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);inputEnd=true;}
                        else{codec.queueInputBuffer(i,0,n,extractor.getSampleTime(),0);extractor.advance();}
                    }
                }
                int o=codec.dequeueOutputBuffer(bi,4000);
                if(o==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){
                    MediaFormat f=codec.getOutputFormat();
                    if(f.getInteger(MediaFormat.KEY_SAMPLE_RATE)!=rate||f.getInteger(MediaFormat.KEY_CHANNEL_COUNT)!=channels||
                        (f.containsKey(MediaFormat.KEY_PCM_ENCODING)&&f.getInteger(MediaFormat.KEY_PCM_ENCODING)!=AudioFormat.ENCODING_PCM_16BIT))
                        throw new IllegalStateException("decoder PCM format changed");
                }else if(o>=0){
                    output=o;outputEnd=(bi.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0;
                    if((bi.flags&MediaCodec.BUFFER_FLAG_CODEC_CONFIG)!=0||bi.size==0)continue;
                    decoded=codec.getOutputBuffer(o);
                    if(decoded==null||bi.size%(2*channels)!=0)throw new IllegalStateException("invalid decoded frame");
                    decoded.order(ByteOrder.LITTLE_ENDIAN);decoded.position(bi.offset);decoded.limit(bi.offset+bi.size);
                    remaining=bi.size/(2*channels);
                    if(discardBeforeUs>bi.presentationTimeUs){
                        long skip=Math.min(remaining,((discardBeforeUs-bi.presentationTimeUs)*rate+999999)/1000000);
                        decoded.position(decoded.position()+(int)skip*channels*2);remaining-=(int)skip;
                    }
                }
            }
        }catch(Throwable e){failure=e;}
        finally{
            headphoneRoute=false;
            synchronized(outputGate){
                activeTrack=null;
                if(track!=null){try{track.pause();track.flush();}catch(RuntimeException ignored){}try{track.release();}catch(RuntimeException ignored){}}
            }
            if(codec!=null){try{codec.stop();}catch(RuntimeException ignored){}try{codec.release();}catch(RuntimeException ignored){}}
            if(extractor!=null)try{extractor.release();}catch(RuntimeException ignored){}
        }
        // No fallback can start until the old AudioTrack is released.
        if(!closed){
            if(completed)main.post(()->{if(!closed)listener.completed(this);});
            else { final Throwable problem=failure;main.post(()->{if(!closed)listener.failed(this,problem);}); }
        }
    }
}
