package in.lalitenterprises.sales;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/** Daily attendance reminders at 09:45 and 19:00 IST (skipped on Sunday). */
final class Reminders {
    static final String PREF = "le_reminders";
    static final int ID_IN = 1945, ID_OUT = 1900;
    private static final TimeZone IST = TimeZone.getTimeZone("Asia/Kolkata");

    static void saveState(Context c, String date, String status) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putString("date", date == null ? "" : date)
            .putString("status", status == null ? "none" : status)
            .apply();
    }

    static String today() {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        f.setTimeZone(IST);
        return f.format(System.currentTimeMillis());
    }

    static String statusToday(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return today().equals(p.getString("date", "")) ? p.getString("status", "none") : "none";
    }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        scheduleAt(c, am, ID_IN, 9, 45);
        scheduleAt(c, am, ID_OUT, 19, 0);
    }

    private static void scheduleAt(Context c, AlarmManager am, int id, int hour, int minute) {
        Calendar cal = Calendar.getInstance(IST);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DATE, 1);
        while (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) cal.add(Calendar.DATE, 1);
        Intent i = new Intent(c, ReminderReceiver.class).setAction("in.lalitenterprises.sales.REMIND").putExtra("kind", id);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getBroadcast(c, id, i, flags);
        try {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            } else if (Build.VERSION.SDK_INT >= 23) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            } else {
                am.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            }
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
        }
    }
}
