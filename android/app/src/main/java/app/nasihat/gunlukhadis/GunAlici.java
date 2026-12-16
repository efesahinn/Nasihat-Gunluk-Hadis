package app.nasihat.gunlukhadis;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Gece yarısı alarmını, telefonun açılışını, saat ve uygulama güncellemelerini karşılar. */
public class GunAlici extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        final Context uygulama = c.getApplicationContext();
        final PendingResult sonuc = goAsync();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Gunluk.hepsiniYenile(uygulama);
                } finally {
                    sonuc.finish();
                }
            }
        }).start();
    }
}
