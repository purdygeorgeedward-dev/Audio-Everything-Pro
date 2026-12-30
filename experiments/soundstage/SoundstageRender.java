import java.io.*;
import java.nio.file.*;
import javax.sound.sampled.*;

/** Host audition tool. Takes a user-owned, uncompressed stereo PCM16 WAV. */
final class SoundstageRender {
    public static void main(String[] args) throws Exception {
        if(args.length!=6)throw new IllegalArgumentException("input.wav output.wav width[0..1] depth[0..1] amount[0..1] STUDIO|CONCERT_HALL|CATHEDRAL|IMMERSIVE");
        Path input=Paths.get(args[0]), output=Paths.get(args[1]);
        if(input.toAbsolutePath().normalize().equals(output.toAbsolutePath().normalize())||Files.exists(output))
            throw new IllegalArgumentException("Output must be a new file; never overwrite source");
        float width=Float.parseFloat(args[2]),depth=Float.parseFloat(args[3]),amount=Float.parseFloat(args[4]);
        SoundstageDsp.Room room=SoundstageDsp.Room.valueOf(args[5]);
        try(AudioInputStream src=AudioSystem.getAudioInputStream(input.toFile())){
            AudioFormat f=src.getFormat();
            if(!AudioFormat.Encoding.PCM_SIGNED.equals(f.getEncoding())||f.getChannels()!=2||f.getSampleSizeInBits()!=16||f.isBigEndian()||f.getFrameSize()!=4)
                throw new IllegalArgumentException("Use little-endian stereo PCM16 WAV");
            int rate=Math.round(f.getSampleRate());long frames=src.getFrameLength();
            if(frames<0)throw new IllegalArgumentException("Known WAV length required");
            SoundstageDsp dsp=new SoundstageDsp(rate,width,depth,room);dsp.setAmount(amount);dsp.reset();
            // Streaming adapter: no complete-file allocation, no change in sample rate or duration.
            InputStream processed=new InputStream(){
                byte[] buf=new byte[4096];float[] pcm=new float[2048];
                int pos=0,len=0;boolean eof=false;
                boolean refill()throws IOException{
                    if(eof)return false;
                    int got=src.read(buf);
                    if(got<0){eof=true;return false;}
                    if((got%4)!=0)throw new IOException("Malformed PCM frame");
                    if(got==0)return refill();
                    for(int i=0;i<got/2;i++)pcm[i]=(short)((buf[2*i]&255)|(buf[2*i+1]<<8))/32768f;
                    dsp.process(pcm,pcm,got/4);
                    for(int i=0;i<got/2;i++){
                        int x=Math.max(-32768,Math.min(32767,Math.round(pcm[i]*32768f)));
                        buf[2*i]=(byte)x;buf[2*i+1]=(byte)(x>>8);
                    }
                    len=got;pos=0;return true;
                }
                @Override public int read()throws IOException{
                    if(pos>=len&&!refill())return -1;return buf[pos++]&255;
                }
                @Override public int read(byte[] b,int off,int n)throws IOException{
                    if(n==0)return 0;
                    if(pos>=len&&!refill())return -1;
                    int c=Math.min(n,len-pos);System.arraycopy(buf,pos,b,off,c);pos+=c;return c;
                }
            };
            try(AudioInputStream result=new AudioInputStream(processed,f,frames);
                OutputStream sink=Files.newOutputStream(output,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)){
                AudioSystem.write(result,AudioFileFormat.Type.WAVE,sink);
            }
            System.out.println("Rendered "+frames+" frames at "+rate+" Hz to "+output);
        }
    }
}
