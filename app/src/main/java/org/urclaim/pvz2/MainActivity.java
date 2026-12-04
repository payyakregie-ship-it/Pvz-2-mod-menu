package org.urclaim.pvz2;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {
    private static final int PICK_MOD = 41;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 48, 32, 32);
        root.setBackgroundColor(Color.rgb(12,12,12));
        TextView title = new TextView(this);
        title.setText("URCLAIM PVZ 2");
        title.setTextColor(Color.rgb(229,9,20));
        title.setTextSize(28);
        root.addView(title);
        TextView info = new TextView(this);
        info.setText("Enable overlay permission, then launch Plants vs. Zombies 2. The floating circle opens the menu. Imported files are stored as files only; game-specific loading is not implemented.");
        info.setTextColor(Color.WHITE);
        info.setPadding(0,24,0,24);
        root.addView(info);
        Button permission = new Button(this);
        permission.setText("ENABLE FLOATING TAB");
        permission.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
            } else {
                startService(new Intent(this, OverlayService.class));
                launchPvz();
            }
        });
        root.addView(permission);
        Button launch = new Button(this);
        launch.setText("OPEN PVZ 2");
        launch.setOnClickListener(v -> launchPvz());
        root.addView(launch);
        Button add = new Button(this);
        add.setText("ADD MOD FILE");
        add.setOnClickListener(v -> pickMod());
        root.addView(add);
        setContentView(root);
    }

    private void launchPvz() {
        Intent launch = getPackageManager().getLaunchIntentForPackage("com.ea.game.pvz2_row");
        if (launch == null) launch = getPackageManager().getLaunchIntentForPackage("com.ea.game.pvz2");
        if (launch != null) startActivity(launch);
        else android.widget.Toast.makeText(this, "PVZ 2 was not found. Install the game first.", android.widget.Toast.LENGTH_LONG).show();
    }

    public void pickMod() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("*/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, PICK_MOD);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_MOD && resultCode == RESULT_OK && data != null) {
            getContentResolver().takePersistableUriPermission(data.getData(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
            getSharedPreferences("mods", MODE_PRIVATE).edit().putString("last_mod", data.getData().toString()).apply();
            android.widget.Toast.makeText(this, "File imported. A compatible game loader is still required to activate it.", android.widget.Toast.LENGTH_LONG).show();
        }
    }
}
