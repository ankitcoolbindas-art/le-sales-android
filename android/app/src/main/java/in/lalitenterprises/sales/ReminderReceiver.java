package in.lalitenterprises.sales;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import java.util.Calendar;
import java.util.TimeZone;

public class ReminderReceiver extends BroadcastReceiver {
    private static final String CH = "attendance";

    @Override
    public void onReceive(Context c, Intent intent) {
        String act = intent != null ? intent.getAction() : null;
        if (Intent.ACTION_BOOT_COMPLETED.equals(act) || "android.intent.action.LOCKED_BOOT_COMPLETED".equals(act)
            || Intent.ACTION_MY_PACKAGE_REPLACED.equals(act)) {
            Reminders.schedule(c);
            return;
        }
        int kind = intent != null ? intent.getIntExtra("kind", 0) : 0;
        Calendar now = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        if (now.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
            String st = Reminders.statusToday(c);
            if (kind == Reminders.ID_IN && ("none".equals(st) || st.isEmpty())) {
                show(c, "Start your day — mark attendance", 1);
            } else if (kind == Reminders.ID_OUT && "in".equals(st)) {
                show(c, "End your day — check out", 2);
            }
        }
        Reminders.schedule(c);
    }

    private static void show(Context c, String text, int id) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CH) == null) {
            NotificationChannel ch = new NotificationChannel(CH, "Attendance reminders", NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription("Check-in and check-out reminders for LE Sales");
            nm.createNotificationChannel(ch);
        }
        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(c, 0, open, flags);
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CH)
            .setSmallIcon(R.drawable.ic_tracking)
            .setContentTitle("LE Sales")
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        try { NotificationManagerCompat.from(c).notify(id, b.build()); } catch (SecurityException ignored) {}
    }
}
