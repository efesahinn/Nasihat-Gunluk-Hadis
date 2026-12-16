package app.nasihat.gunlukhadis;

import java.util.Calendar;
import java.util.TimeZone;

/** Hangi gün hangi hadisin görüneceğini hesaplar. iPhone sürümü de aynı hesabı yapar. */
final class Gun {
    /** Listenin ilk hadisi 16 Aralık 2026'da görünür (1 Ocak 1970'ten beri geçen gün). */
    static final long BASLANGIC = 20803L;
    private static final long GUN_MS = 86400000L;

    private Gun() {}

    /** Telefonun kendi saat dilimine göre gün numarası. */
    static long numarasi(long zamanMs, TimeZone dilim) {
        return (zamanMs + dilim.getOffset(zamanMs)) / GUN_MS;
    }

    /** O günün hadisinin listedeki sırası. */
    static int sirasi(long gunNumarasi, int hadisSayisi) {
        long kalan = (gunNumarasi - BASLANGIC) % hadisSayisi;
        return (int) (kalan < 0 ? kalan + hadisSayisi : kalan);
    }

    /** Bir sonraki gece yarısından bir dakika sonrası. */
    static long sonrakiDegisim(long zamanMs, TimeZone dilim) {
        Calendar c = Calendar.getInstance(dilim);
        c.setTimeInMillis(zamanMs);
        c.add(Calendar.DAY_OF_MONTH, 1);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 1);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
