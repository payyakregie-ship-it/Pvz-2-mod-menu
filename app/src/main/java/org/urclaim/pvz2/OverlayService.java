package org.urclaim.pvz2;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager wm;
    private View bubble, panel;
    private boolean open = false;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        int type = android.os.Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(58,58,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        TextView b = new TextView(this);
        b.setText("U"); b.setTextColor(Color.WHITE); b.setTextSize(23); b.setTypeface(null, Typeface.BOLD);
        b.setGravity(Gravity.CENTER); b.setBackgroundColor(Color.rgb(229,9,20));
        bubble = b;
        b.setOnClickListener(v -> toggle());
        wm.addView(bubble,p);
    }

    private void toggle() {
        if (open) { if (panel != null) wm.removeView(panel); panel=null; open=false; return; }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL); box.setPadding(20,16,20,16); box.setBackgroundColor(Color.rgb(20,20,20));
        TextView title = new TextView(this); title.setText("URCLAIM PVZ 2"); title.setTextColor(Color.rgb(229,9,20)); title.setTextSize(20); box.addView(title);
        String[] options = {"ADD MOD FILE", "Imported Mods", "Close Menu"};
        for (String s : options) {
            Button btn = new Button(this); btn.setText(s); box.addView(btn);
            if (s.equals("ADD MOD FILE")) btn.setOnClickListener(v -> {
                Intent i = new Intent(this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            });
            else if (s.equals("Close Menu")) btn.setOnClickListener(v -> toggle());
            else btn.setOnClickListener(v -> android.widget.Toast.makeText(this, "Imported files are not automatically activated in PVZ 2.", android.widget.Toast.LENGTH_LONG).show());
        }
        int type = android.os.Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(260, WindowManager.LayoutParams.WRAP_CONTENT,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        panel=box; wm.addView(panel,p); open=true;
    }

    @Override public void onDestroy() { super.onDestroy(); if (bubble != null) wm.removeView(bubble); if (panel != null) wm.removeView(panel); }
    @Override public IBinder onBind(Intent intent) { return null; }
}
