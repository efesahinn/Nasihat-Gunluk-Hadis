package app.nasihat.gunlukhadis;

import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.hardware.display.DisplayManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;

/**
 * Günün hadisini kilit ekranına koyar.
 *
 * Android telefonların çoğu kilit ekranına widget kabul etmez. Bu yüzden hadis, yalnızca
 * kilit ekranının duvar kâğıdına yazılır; ana ekranın resmine dokunulmaz.
 * Buradaki işler yavaştır, ana iş parçacığından çağrılmamalıdır.
 */
final class KilitEkrani {
    /** Çizim değişince artırılır, böylece güncellemeden sonra resim yeniden yapılır. */
    private static final int CIZIM_SURUMU = 1;

    private KilitEkrani() {}

    private static SharedPreferences kayit(Context c) {
        return c.getSharedPreferences("kilit", Context.MODE_PRIVATE);
    }

    static boolean acik(Context c) {
        return kayit(c).getBoolean("acik", false);
    }

    static synchronized boolean koy(Context c) {
        if (!yaz(c)) return false;
        kayit(c).edit().putBoolean("acik", true).apply();
        return true;
    }

    static synchronized void kaldir(Context c) {
        kayit(c).edit().clear().apply();
        try {
            WallpaperManager.getInstance(c).clear(WallpaperManager.FLAG_LOCK);
        } catch (Exception e) {
            Log.w("Nasihat", "Kilit ekranı resmi kaldırılamadı", e);
        }
    }

    /** Gün, yazı boyutu ya da ekran değiştiyse resmi yeniler. */
    static synchronized void yenile(Context c) {
        if (!acik(c)) return;
        int bizimki = kayit(c).getInt("kimlik", -1);
        if (bizimki > 0 && WallpaperManager.getInstance(c).getWallpaperId(WallpaperManager.FLAG_LOCK) != bizimki) {
            // Kullanıcı kilit ekranına başka bir resim koymuş: onun seçimini ezme.
            kayit(c).edit().clear().apply();
            return;
        }
        if (!imza(c).equals(kayit(c).getString("imza", ""))) yaz(c);
    }

    private static DisplayMetrics ekran(Context c) {
        DisplayMetrics m = new DisplayMetrics();
        DisplayManager d = (DisplayManager) c.getSystemService(Context.DISPLAY_SERVICE);
        d.getDisplay(Display.DEFAULT_DISPLAY).getRealMetrics(m);
        return m;
    }

    private static String imza(Context c) {
        Hadis h = Veri.bugun(c);
        DisplayMetrics m = ekran(c);
        return CIZIM_SURUMU + "|" + Veri.buyukYazi(c) + "|" + m.widthPixels * m.heightPixels
                + "|" + m.density + "|" + h.metin + "|" + h.kaynak;
    }

    private static boolean yaz(Context c) {
        WallpaperManager w = WallpaperManager.getInstance(c);
        if (!w.isWallpaperSupported() || !w.isSetWallpaperAllowed()) return false;
        DisplayMetrics m = ekran(c);
        int en = Math.min(m.widthPixels, m.heightPixels);
        int boy = Math.max(m.widthPixels, m.heightPixels);
        try {
            Bitmap b = Bitmap.createBitmap(en, boy, Bitmap.Config.ARGB_8888);
            Canvas t = new Canvas(b);
            t.scale(m.density, m.density);
            Sahne.kilit(t, en / m.density, boy / m.density, Veri.bugun(c), Veri.buyukYazi(c),
                    Veri.literata(c), Veri.figtree(c));
            w.setBitmap(b, null, false, WallpaperManager.FLAG_LOCK);
            kayit(c).edit()
                    .putString("imza", imza(c))
                    .putInt("kimlik", w.getWallpaperId(WallpaperManager.FLAG_LOCK))
                    .apply();
            return true;
        } catch (Exception e) {
            Log.w("Nasihat", "Kilit ekranı resmi konamadı", e);
            return false;
        }
    }
}
