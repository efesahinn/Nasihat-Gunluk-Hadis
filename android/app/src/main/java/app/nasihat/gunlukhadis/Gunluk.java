package app.nasihat.gunlukhadis;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

import java.util.TimeZone;

/** Her gece hadisi değiştiren zamanlayıcı. */
final class Gunluk {
    private static final int IS = 1;
    private static final long SEKIZ_SAAT = 8 * 60 * 60 * 1000L;

    private Gunluk() {}

    /** Yavaş olabilir, ana iş parçacığından çağrılmamalıdır. */
    static void hepsiniYenile(Context c) {
        HadisWidget.hepsiniYenile(c);
        KilitEkrani.yenile(c);
        kur(c);
    }

    /**
     * Gece yarısına alarm kurar. Bazı telefonlar pil için alarmları sildiğinden,
     * günde birkaç kez çalışan ve yeniden başlatmaya dayanan bir yedek iş de bırakır.
     */
    static void kur(Context c) {
        AlarmManager saat = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        JobScheduler isler = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        PendingIntent niyet = PendingIntent.getBroadcast(c, 1, new Intent(c, GunAlici.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (!KilitEkrani.acik(c) && HadisWidget.kimlikler(c).length == 0) {
            saat.cancel(niyet);
            isler.cancel(IS);
            return;
        }
        saat.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
                Gun.sonrakiDegisim(System.currentTimeMillis(), TimeZone.getDefault()), niyet);
        for (JobInfo i : isler.getAllPendingJobs()) if (i.getId() == IS) return;
        isler.schedule(new JobInfo.Builder(IS, new ComponentName(c, YedekIs.class))
                .setPeriodic(SEKIZ_SAAT)
                .setPersisted(true)
                .build());
    }
}
