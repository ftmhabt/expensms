package ir.vida.kharj;

import android.Manifest;
import android.app.*;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;
import org.json.JSONArray;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout box;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        box.setPadding(32, 32, 32, 32);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{Manifest.permission.RECEIVE_SMS, Manifest.permission.POST_NOTIFICATIONS}, 1);
        else requestPermissions(new String[]{Manifest.permission.RECEIVE_SMS}, 1);
    }

    @Override
    protected void onResume() { super.onResume(); draw(); }

    private void button(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(l);
        box.addView(b);
    }

    private void text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setPadding(0, 16, 0, 16);
        box.addView(t);
    }

    private void draw() {
        box.removeAllViews();
        if (!Settings.canDrawOverlays(this))
            button("اجازه‌ی باز شدن پنجره روی برنامه‌ها", v -> startActivity(new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))));
        String listeners = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        if (listeners == null || !listeners.contains(getPackageName() + "/"))
            button("اجازه‌ی خواندن اعلان پیامک‌ها", v -> startActivity(
                    new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")));
        button("افزودن دستی", v -> startActivity(new Intent(this, AddActivity.class)));

        JSONArray a = Store.all(this);
        long total = 0;
        StringBuilder export = new StringBuilder();
        SimpleDateFormat f = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US);
        for (int i = 0; i < a.length(); i++) total += a.optJSONObject(i).optLong("a");
        text("جمع کل: " + String.format("%,d", total) + " ریال", 20);
        for (int i = a.length() - 1; i >= 0; i--) {
            JSONObject o = a.optJSONObject(i);
            String row = o.optString("t") + "  —  " + String.format("%,d", o.optLong("a")) + " ریال\n" + f.format(new Date(o.optLong("d")));
            export.append(row).append("\n\n");
            text(row, 16);
            final int index = i;
            box.getChildAt(box.getChildCount() - 1).setOnLongClickListener(v -> {
                new AlertDialog.Builder(this).setMessage("این مورد پاک بشه؟")
                        .setPositiveButton("پاک کن", (d, w) -> { Store.remove(this, index); draw(); })
                        .setNegativeButton("نه", null).show();
                return true;
            });
        }
        if (a.length() > 0)
            button("خروجی گرفتن", v -> startActivity(Intent.createChooser(
                    new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, export.toString()), "ارسال")));
    }
}
