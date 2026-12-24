package com.machi.walktimer;

import android.app.*;
import android.content.*;
import android.os.*;
import android.media.*;
import android.speech.tts.TextToSpeech;
import java.util.*;

public class TimerService extends Service {
    private Handler handler; private int stage=0, remaining=300; private TextToSpeech tts; private ToneGenerator tone;
    private final String[] names={"Brisk walk","Slow walk","Normal walk"};
    private final int[] durations={300,300,600};
    private Runnable tick=new Runnable(){ public void run(){
        if(stage>=3){ announce("Session completed"); stopSelf(); return; }
        if(remaining<=0){ stage++; if(stage>=3){ announce("Session completed"); stopSelf(); return; }
            remaining=durations[stage]; announce(names[stage]+" start");
        }
        updateNotification(); remaining--; handler.postDelayed(this,1000);
    }};
    @Override public void onCreate(){ super.onCreate(); handler=new Handler(Looper.getMainLooper()); tone=new ToneGenerator(AudioManager.STREAM_ALARM,90);
        tts=new TextToSpeech(getApplicationContext(), status->{ if(status==TextToSpeech.SUCCESS) tts.setLanguage(Locale.ENGLISH); });
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent!=null && "START".equals(intent.getAction())){
            stage=0; remaining=durations[0]; startForeground(1,notification("Brisk walk — 05:00")); announce("Brisk walk start"); handler.removeCallbacks(tick); handler.post(tick);
        }
        return START_NOT_STICKY;
    }
    private void announce(String msg){
        tone.startTone(ToneGenerator.TONE_PROP_BEEP2,700);
        ((android.os.Vibrator)getSystemService(VIBRATOR_SERVICE)).vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE));
        if(tts!=null) tts.speak(msg,TextToSpeech.QUEUE_FLUSH,null,"walk-alert");
    }
    private Notification notification(String text){
        String channel="walk_timer";
        if(Build.VERSION.SDK_INT>=26){ NotificationChannel c=new NotificationChannel(channel,"Walk timer",NotificationManager.IMPORTANCE_HIGH); ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c); }
        return new Notification.Builder(this,channel).setContentTitle("Machi Walk Timer").setContentText(text).setSmallIcon(android.R.drawable.ic_media_play).setOngoing(true).build();
    }
    private void updateNotification(){ if(stage<3) ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).notify(1,notification(names[stage]+" — "+String.format(Locale.US,"%02d:%02d",remaining/60,remaining%60))); }
    @Override public void onDestroy(){ if(handler!=null) handler.removeCallbacks(tick); if(tts!=null) tts.shutdown(); if(tone!=null) tone.release(); stopForeground(true); super.onDestroy(); }
    @Override public android.os.IBinder onBind(Intent i){ return null; }
}
