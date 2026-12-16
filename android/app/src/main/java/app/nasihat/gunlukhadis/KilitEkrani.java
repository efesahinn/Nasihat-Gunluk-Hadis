package app.nasihat.gunlukhadis;

import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.hardware.display.DisplayManager;
import android.net.Uri;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;

/**
 * Günün hadisini kilit ekranına koyar.
 *
 * Android telefonların çoğu kilit ekranına widget kabul etmez. Bu yüzden hadis, yalnızca
 * kilit ekranının duvar kâğıdına yazılır; ana ekranın resmine dokunulmaz.
 * Android kilit ekranındaki resmi okumaya izin vermediği için kullanıcı, hadisin
 * arkasında durmasını istediği fotoğrafı uygulamada seçer.
 * Buradaki işler yavaştır, ana iş parçacığından çağrılmamalıdır.
 */
final class KilitEkrani {
    /** Çizim değişince artırılır, böylece güncellemeden sonra resim yeniden yapılır. */
    private static final int CIZIM_SURUMU = 3;

    static final int OLDU = 0;
    static final int IZIN_YOK = 1;
    static final int FOTOGRAF_ACILMADI = 2;

    private KilitEkrani() {}

    private static SharedPreferences kayit(Context c) {
        return c.getSharedPreferences("kilit", Context.MODE_PRIVATE);
    }

    static boolean acik(Context c) {
        return kayit(c).getBoolean("acik", false);
    }

    /** foto boşsa arka plana gece manzarası gelir. */
    static synchronized int koy(Context c, Uri foto) {
        DisplayMetrics m = ekran(c);
        if (foto == null) {
            ArkaPlan.sil(c);
        } else if (!ArkaPlan.kaydet(c, foto, kisaKenar(m), uzunKenar(m))) {
            return FOTOGRAF_ACILMADI;
        }
        if (!yaz(c)) return IZIN_YOK;
        kayit(c).edit().putBoolean("acik", true).apply();
        return OLDU;
    }

    static synchronized void kaldir(Context c) {
        unut(c);
        try {
            WallpaperManager.getInstance(c).clear(WallpaperManager.FLAG_LOCK);
        } catch (Exception e) {
            Log.w("Nasihat", "Kilit ekranı resmi kaldırılamadı", e);
        }
    }

    private static void unut(Context c) {
        kayit(c).edit().clear().apply();
        ArkaPlan.sil(c);
    }

    /** Gün, fotoğraf, yazının boyutu ya da yeri değiştiyse resmi yeniler. */
    static synchronized void yenile(Context c) {
        if (!acik(c)) return;
        int bizimki = kayit(c).getInt("kimlik", -1);
        if (bizimki > 0 && WallpaperManager.getInstance(c).getWallpaperId(WallpaperManager.FLAG_LOCK) != bizimki) {
            // Kullanıcı kilit ekranına başka bir resim koymuş: onun seçimini ezme.
            unut(c);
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

    private static int kisaKenar(DisplayMetrics m) {
        return Math.min(m.widthPixels, m.heightPixels);
    }

    private static int uzunKenar(DisplayMetrics m) {
        return Math.max(m.widthPixels, m.heightPixels);
    }

    private static String imza(Context c) {
        Hadis h = Veri.bugun(c);
        DisplayMetrics m = ekran(c);
        return CIZIM_SURUMU + "|" + Veri.buyukYazi(c) + "|" + Veri.yaziAltta(c)
                + "|" + ArkaPlan.surum(c) + "|" + m.widthPixels * m.heightPixels
                + "|" + m.density + "|" + h.metin + "|" + h.kaynak;
    }

    private static boolean yaz(Context c) {
        WallpaperManager yonetici = WallpaperManager.getInstance(c);
        if (!yonetici.isWallpaperSupported() || !yonetici.isSetWallpaperAllowed()) return false;
        DisplayMetrics m = ekran(c);
        int en = kisaKenar(m);
        int boy = uzunKenar(m);
        float w = en / m.density;
        float h = boy / m.density;
        boolean altta = Veri.yaziAltta(c);
        try {
            Bitmap b = Bitmap.createBitmap(en, boy, Bitmap.Config.ARGB_8888);
            Canvas t = new Canvas(b);
            boolean foto = ArkaPlan.ciz(c, t, en, boy);
            t.scale(m.density, m.density);
            if (foto) {
                Sahne.karart(t, w, h, altta, Sahne.karartma(b, altta));
            } else {
                Sahne.kilitManzarasi(t, w, h, altta);
            }
            Sahne.kilitYazisi(t, w, h, Veri.bugun(c), Veri.buyukYazi(c), altta, Veri.literata(c), Veri.figtree(c));
            yonetici.setBitmap(b, null, false, WallpaperManager.FLAG_LOCK);
            kayit(c).edit()
                    .putString("imza", imza(c))
                    .putInt("kimlik", yonetici.getWallpaperId(WallpaperManager.FLAG_LOCK))
                    .apply();
            return true;
        } catch (Exception e) {
            Log.w("Nasihat", "Kilit ekranı resmi konamadı", e);
            return false;
        }
    }
}
