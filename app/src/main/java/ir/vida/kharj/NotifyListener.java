package ir.vida.kharj;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class NotifyListener extends NotificationListenerService {
    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (getPackageName().equals(sbn.getPackageName())) return;
        Bundle e = sbn.getNotification().extras;
        CharSequence text = e.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (text == null) text = e.getCharSequence(Notification.EXTRA_TEXT);
        // messaging apps often keep each message separately; take the newest
        android.os.Parcelable[] messages = e.getParcelableArray(Notification.EXTRA_MESSAGES);
        if (messages != null && messages.length > 0) {
            CharSequence last = ((Bundle) messages[messages.length - 1]).getCharSequence("text");
            if (last != null) text = last;
        }
        if (text != null) SmsReceiver.handle(this, text.toString());
    }
}
