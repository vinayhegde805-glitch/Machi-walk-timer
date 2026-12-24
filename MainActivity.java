package com.machi.walktimer;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    TextView status, clock;
    Button start, stop;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(28,36,28,24); root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFFF6F8F7);
        TextView title=new TextView(this); title.setText("Machi Walk Timer"); title.setTextSize(28); title.setTypeface(null,Typeface.BOLD); title.setTextColor(0xFF174F42);
        root.addView(title);
        TextView sub=new TextView(this); sub.setText("Your walk. Your rhythm."); sub.setTextSize(15); sub.setTextColor(0xFF52645E); root.addView(sub);
        clock=new TextView(this); clock.setText("20:00"); clock.setTextSize(54); clock.setTypeface(Typeface.MONOSPACE,Typeface.BOLD); clock.setTextColor(0xFF173D34); clock.setPadding(0,48,0,24); root.addView(clock);
        status=new TextView(this); status.setText("Ready to start"); status.setTextSize(19); status.setTextColor(0xFF263B35); root.addView(status);
        TextView plan=new TextView(this); plan.setText("\n1. Brisk walk — 5 min\n2. Slow walk — 5 min\n3. Normal walk — 10 min\n\nAt each change: sound + vibration + spoken announcement."); plan.setTextSize(16); plan.setTextColor(0xFF344A43); root.addView(plan);
        start=new Button(this); start.setText("START WALK"); root.addView(start);
        stop=new Button(this); stop.setText("STOP"); root.addView(stop);
        TextView note=new TextView(this); note.setText("\nKeep the notification enabled while walking. The timer continues when the screen is locked."); note.setTextSize(13); note.setTextColor(0xFF66736F); root.addView(note);
        setContentView(root);
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);
        start.setOnClickListener(v->{ Intent i=new Intent(this,TimerService.class); i.setAction("START"); if(Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i); status.setText("Walking session running"); start.setEnabled(false); });
        stop.setOnClickListener(v->{ stopService(new Intent(this,TimerService.class)); status.setText("Stopped"); clock.setText("20:00"); start.setEnabled(true); });
    }
}
