package com.buddyapps.kokerqualizer;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import java.util.Locale;

/** Standard accessible controls are the primary input; the schematic is an optional touch shortcut. */
final class SoundstagePanel {
    static void show(Context context){new SoundstagePanel(context).open();}
    private final Context ctx;
    private final SoundstageSettings settings;
    private final PlayerEngine player;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final SeekBar[] bars=new SeekBar[11];
    private final TextView[] labels=new TextView[11];
    private final int[] steps={54,74,78,80,100,90,90,90,90,90,90};
    private final float[] mins={3,3,2.4f,.1f,0,.05f,.05f,.05f,.05f,.05f,.05f};
    private final float[] increments={.5f,.5f,.2f,.01f,.01f,.01f,.01f,.01f,.01f,.01f,.01f};
    private final String[] names={"Room width","Room depth","Ceiling height","Surface absorption","Effect amount",
        "Listener left / right","Listener front / back","Left speaker left / right","Left speaker front / back",
        "Right speaker left / right","Right speaker front / back"};
    private TextView status;
    private RoomView diagram;
    private AlertDialog dialog;
    private boolean syncing;
    private final Runnable save=this::saveRoom;
    private void saveRoom(){settings.save();}
    private final Runnable refresh=this::refreshStatus;
    private void refreshStatus(){
        if(dialog==null||!dialog.isShowing())return;
        updateStatus();handler.postDelayed(refresh,300);
    }
    private SoundstagePanel(Context c){ctx=c;settings=SoundstageSettings.get(c);player=PlayerEngine.get(c);}
    private TextView text(String s, boolean title){
        TextView t=new TextView(ctx);t.setText(s);t.setTextSize(title?15:13);
        t.setTextColor(UiStyle.TEXT_PRIMARY);t.setPadding(0,UiStyle.dp(ctx,title?10:4),0,UiStyle.dp(ctx,4));
        if(title)t.setTypeface(null,android.graphics.Typeface.BOLD);
        return t;
    }
    private String description(int i,float value){
        if(i<3)return String.format(Locale.getDefault(),"%s: %.1f m",names[i],value);
        if(i<5)return String.format(Locale.getDefault(),"%s: %d%%",names[i],Math.round(value*100));
        float extent=(i&1)==1?settings.room.width:settings.room.depth;
        return String.format(Locale.getDefault(),"%s: %.1f m (%d%%)",names[i],value*extent,Math.round(value*100));
    }
    private void open(){
        LinearLayout wrap=new LinearLayout(ctx);wrap.setOrientation(LinearLayout.VERTICAL);
        int padding=UiStyle.dp(ctx,16);wrap.setPadding(padding,padding,padding,padding);
        Switch enabled=new Switch(ctx);enabled.setText("Enable experimental Soundstage");enabled.setTextColor(UiStyle.TEXT_PRIMARY);
        enabled.setTextSize(15);enabled.setMinHeight(UiStyle.dp(ctx,48));enabled.setChecked(settings.enabled);
        wrap.addView(enabled);
        status=text("",false);status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);wrap.addView(status);
        wrap.addView(text("For headphones and AEPro's own local music. Enable once to switch playback engines. Room controls and bypass then work live without restarting. Radio, podcasts and other apps retain ordinary playback.",false));
        enabled.setOnCheckedChangeListener((button,on)->{
            settings.setEnabled(on);player.soundstageEnabledChanged(on);updateStatus();
        });
        LinearLayout presets=new LinearLayout(ctx);presets.setOrientation(LinearLayout.VERTICAL);
        String[] presetNames={"Studio","Concert Hall","Cathedral","Immersive"};
        LinearLayout row=null;
        for(int i=0;i<presetNames.length;i++){
            if((i&1)==0){row=new LinearLayout(ctx);row.setOrientation(LinearLayout.HORIZONTAL);presets.addView(row);}
            final int index=i;
            Button b=new Button(ctx);b.setText(presetNames[i]);b.setMinHeight(UiStyle.dp(ctx,48));
            b.setOnClickListener(v->change(VirtualRoom.preset(index)));
            row.addView(b,new LinearLayout.LayoutParams(0,-2,1));
        }
        wrap.addView(presets);
        wrap.addView(text("Virtual room (top view)",true));
        diagram=new RoomView(ctx);
        // All positions have equivalent labeled adjustable controls beneath the diagram.
        diagram.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        wrap.addView(diagram,new LinearLayout.LayoutParams(-1,UiStyle.dp(ctx,250)));
        wrap.addView(text("Drag L, R or Listener. Or use the labeled controls below.",false));
        for(int i=0;i<bars.length;i++){
            final int index=i;
            TextView label=text("",true);
            SeekBar b=new SeekBar(ctx);b.setId(View.generateViewId());b.setMax(steps[i]);b.setMinHeight(UiStyle.dp(ctx,48));b.setFocusable(true);
            b.setKeyProgressIncrement(1);UiStyle.tintSeekBar(b,ProTheme.accent(ctx));
            label.setLabelFor(b.getId());labels[i]=label;bars[i]=b;wrap.addView(label);wrap.addView(b);
            b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                @Override public void onProgressChanged(SeekBar bar,int progress,boolean fromUser){
                    if(!syncing)change(settings.room.change(index,mins[index]+increments[index]*progress));
                }
                @Override public void onStartTrackingTouch(SeekBar bar){}
                @Override public void onStopTrackingTouch(SeekBar bar){settings.save();}
            });
        }
        Button reset=new Button(ctx);reset.setText("Reset room");reset.setOnClickListener(v->change(VirtualRoom.preset(0)));wrap.addView(reset);
        ScrollView scroll=new ScrollView(ctx);scroll.addView(wrap);
        dialog=new AlertDialog.Builder(ctx).setTitle("Virtual Soundstage").setView(scroll)
            .setPositiveButton("Done",(d,w)->{}).create();
        dialog.setOnDismissListener(d->{handler.removeCallbacks(refresh);handler.removeCallbacks(save);settings.save();});
        sync();dialog.show();updateStatus();handler.postDelayed(refresh,300);
    }
    private void change(VirtualRoom room){
        settings.setRoom(room);sync();handler.removeCallbacks(save);handler.postDelayed(save,300);
    }
    private void sync(){
        syncing=true;float[] vals=settings.room.values();
        for(int i=0;i<bars.length;i++){
            if(bars[i]==null)continue;
            int p=Math.max(0,Math.min(steps[i],Math.round((vals[i]-mins[i])/increments[i])));
            bars[i].setProgress(p);String desc=description(i,vals[i]);
            labels[i].setText(desc);
            bars[i].setContentDescription(names[i]);if(android.os.Build.VERSION.SDK_INT>=30)bars[i].setStateDescription(desc);else bars[i].setContentDescription(desc);
        }
        syncing=false;if(diagram!=null)diagram.invalidate();
        if(status!=null)updateStatus();
    }
    private void updateStatus(){
        String s;
        if(!settings.enabled)s="Off • dry playback";
        else if(player.soundstagePcmActive()){
            if(player.state()!=PlayerEngine.PLAYING)s="Ready • play a local track";
            else if(!player.soundstageHeadphones())s="Dry • headphone/stereo Bluetooth route not detected";
            else if(settings.room.amount==0)s="Active • dry bypass (effect 0%)";
            else s="Active • live room processing";
        }else if(player.soundstageFallback())s="Unavailable for this file • ordinary playback";
        else s="Ready • select a local music track";
        if(!s.contentEquals(status.getText()))status.setText(s);
    }
    private final class RoomView extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds=new RectF();
        private int grabbed=-1;
        RoomView(Context c){super(c);setClickable(true);}
        private void bounds(){
            float inset=UiStyle.dp(ctx,22);
            float w=Math.max(1,getWidth()-2*inset),h=Math.max(1,getHeight()-2*inset);
            float a=settings.room.width/settings.room.depth;
            float bw=Math.min(w,h*a),bh=Math.min(h,w/a);
            bounds.set((getWidth()-bw)/2,(getHeight()-bh)/2,(getWidth()+bw)/2,(getHeight()+bh)/2);
        }
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);bounds();VirtualRoom r=settings.room;
            p.setColor(UiStyle.BORDER_SUBTLE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(UiStyle.dp(ctx,2));c.drawRect(bounds,p);
            p.setStyle(Paint.Style.FILL);p.setColor(UiStyle.TEXT_SECONDARY);p.setTextSize(UiStyle.dp(ctx,12));p.setTextAlign(Paint.Align.CENTER);
            c.drawText("Front",bounds.centerX(),bounds.top-UiStyle.dp(ctx,5),p);
            float[] v=r.values();
            for(int i=1;i<=2;i++){
                p.setColor(UiStyle.TEXT_MUTED);p.setStrokeWidth(UiStyle.dp(ctx,1));
                c.drawLine(x(v[5]),y(v[6]),x(v[5+i*2]),y(v[6+i*2]),p);
            }
            String[] n={"Listener","L","R"};
            for(int i=0;i<3;i++){
                float x=x(v[5+i*2]),y=y(v[6+i*2]);
                p.setColor(i==0?ProTheme.accent(ctx):UiStyle.TEXT_SECONDARY);c.drawCircle(x,y,UiStyle.dp(ctx,8),p);
                p.setColor(UiStyle.TEXT_PRIMARY);c.drawText(n[i],x,y-UiStyle.dp(ctx,12),p);
            }
        }
        float x(float v){return bounds.left+bounds.width()*v;}
        float y(float v){return bounds.top+bounds.height()*v;}
        @Override public boolean onTouchEvent(MotionEvent e){
            bounds();
            switch(e.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    float[] v=settings.room.values();float best=Float.MAX_VALUE;grabbed=-1;
                    for(int i=0;i<3;i++){
                        float d=(float)Math.hypot(e.getX()-x(v[5+i*2]),e.getY()-y(v[6+i*2]));
                        if(d<best){best=d;grabbed=i;}
                    }
                    if(best>UiStyle.dp(ctx,36)){grabbed=-1;return false;}
                    getParent().requestDisallowInterceptTouchEvent(true);return true;
                case MotionEvent.ACTION_MOVE:
                    if(grabbed>=0)change(settings.room.move(grabbed,(e.getX()-bounds.left)/bounds.width(),(e.getY()-bounds.top)/bounds.height()));
                    return grabbed>=0;
                case MotionEvent.ACTION_UP:
                    performClick();
                    return finishDrag();
                case MotionEvent.ACTION_CANCEL:
                    return finishDrag();
                default:return false;
            }
        }
        private boolean finishDrag(){
            grabbed=-1;getParent().requestDisallowInterceptTouchEvent(false);settings.save();return true;
        }
        @Override public boolean performClick(){super.performClick();return true;}
    }
}
