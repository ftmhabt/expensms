package ir.vida.kharj;

import android.app.*;
import android.content.*;
import android.os.Build;
import android.provider.Telephony;
import android.provider.Settings;
import android.telephony.SmsMessage;

public class SmsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        SmsMessage[] parts = Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if (parts == null) return;
        StringBuilder body = new StringBuilder();
        for (SmsMessage p : parts) body.append(p.getMessageBody());
        handle(c, body.toString());
    }

    /** Called for both the SMS itself and its notification, so each message is shown once. */
    static synchronized void handle(Context c, String text) {
        long amount = Parser.parse(text);
        if (amount <= 0) return;

        android.content.SharedPreferences seen = c.getSharedPreferences("seen", Context.MODE_PRIVATE);
        String key = "|" + Parser.normalize(text).replaceAll("\\D", "") + "|";
        String old = seen.getString("keys", "");
        if (old.contains(key)) return;
        String keys = key + old;
        seen.edit().putString("keys", keys.substring(0, Math.min(keys.length(), 2000))).apply();

        int id = (int) System.currentTimeMillis();
        Intent add = new Intent(c, AddActivity.class)
                .putExtra("amount", amount).putExtra("id", id)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);

        // Notification stays until saved, in case the popup is blocked or the phone is locked
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        Notification.Builder n;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel("kharj", "خرج", NotificationManager.IMPORTANCE_HIGH));
            n = new Notification.Builder(c, "kharj");
        } else n = new Notification.Builder(c);
        n.setSmallIcon(android.R.drawable.ic_menu_edit)
         .setContentTitle("خرج جدید: " + String.format("%,d", amount) + " ریال")
         .setContentText("برای نوشتن عنوان بزن")
         .setAutoCancel(true)
         .setContentIntent(PendingIntent.getActivity(c, id, add,
                 PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        nm.notify(id, n.build());

        if (Settings.canDrawOverlays(c)) c.startActivity(add);
    }
}
