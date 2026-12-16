package app.nasihat.gunlukhadis;

import android.app.job.JobParameters;
import android.app.job.JobService;

/** Alarm çalışmazsa hadisi yine de yenileyen yedek iş. */
public class YedekIs extends JobService {
    @Override
    public boolean onStartJob(final JobParameters p) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Gunluk.hepsiniYenile(getApplicationContext());
                jobFinished(p, false);
            }
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters p) {
        return false;
    }
}
