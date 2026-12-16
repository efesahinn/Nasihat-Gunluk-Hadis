package app.nasihat.gunlukhadis;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.ArrayList;
import java.util.List;

/** Seher resmini (gök, hilal, tepeler, cami) ve üstündeki yazıyı çizer. */
final class Sahne {
    private static final int GECE = 0xFF101C34;
    private static final int GECE_WIDGET = 0xFF12203B;
    private static final int UFUK = 0xFF3D587C;
    private static final int KREM = 0xFFF6E3D3;
    private static final int[] ISIK = {0xFFF4BD9B, 0xA6C98D80, 0x003D587C};
    private static final float[] ISIK_YERI = {0f, 0.5f, 1f};
    private static final float SATIR = 1.34f;

    private Sahne() {}

    private static Paint boya(int renk) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(renk);
        return p;
    }

    private static Paint boya(Shader s) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        p.setShader(s);
        return p;
    }

    private static Path hilal(float x, float y, float r, float x2, float y2, float r2) {
        Path buyuk = new Path();
        buyuk.addCircle(x, y, r, Path.Direction.CW);
        Path kesen = new Path();
        kesen.addCircle(x2, y2, r2, Path.Direction.CW);
        buyuk.op(kesen, Path.Op.DIFFERENCE);
        return buyuk;
    }

    /** Uygulamanın arka planı. Ölçüler piksel; ustBosluk durum çubuğunun yüksekliği. */
    static void uygulama(Canvas c, float w, float h, float ustBosluk) {
        float k = w / 390f;
        c.drawRect(0, 0, w, h, boya(new LinearGradient(0, 0, 0, h * 0.62f, GECE, UFUK, Shader.TileMode.CLAMP)));

        c.save();
        c.translate(0, ustBosluk);
        c.scale(k, k);
        c.drawPath(hilal(321f, 71f, 27f, 332f, 66f, 24.2f), boya(KREM));
        c.restore();

        manzara(c, k, h - 844f * k, 210);
    }

    /** Ufuk ışığı, tepeler ve cami. y0, 390x844'lük tasarımın üst kenarının yeri. */
    private static void manzara(Canvas c, float k, float y0, float isikYaricapi) {
        c.save();
        c.translate(0, y0);
        c.scale(k, k);
        c.drawRect(0, 330, 390, 844, boya(new RadialGradient(300, 560, isikYaricapi, ISIK, ISIK_YERI, Shader.TileMode.CLAMP)));

        Path p = new Path();
        p.moveTo(0, 520);
        p.cubicTo(60, 500, 120, 530, 190, 552);
        p.cubicTo(260, 572, 320, 560, 390, 540);
        p.lineTo(390, 844);
        p.lineTo(0, 844);
        p.close();
        c.drawPath(p, boya(0xFF4A5F80));

        Paint orta = boya(0xFF2A3E5C);
        c.drawCircle(273, 578, 27, orta);
        c.drawRect(246, 578, 300, 612, orta);
        c.drawRect(271.5f, 539, 274.5f, 553, orta);
        c.drawCircle(242, 584, 10, orta);
        c.drawRect(232, 584, 252, 612, orta);
        c.drawCircle(304, 584, 10, orta);
        c.drawRect(294, 584, 314, 612, orta);
        c.drawPath(minare(324, 333, 528, 511, 612), orta);

        p = new Path();
        p.moveTo(0, 572);
        p.cubicTo(80, 548, 160, 590, 240, 596);
        p.cubicTo(300, 600, 350, 590, 390, 580);
        p.lineTo(390, 844);
        p.lineTo(0, 844);
        p.close();
        c.drawPath(p, orta);

        p = new Path();
        p.moveTo(0, 634);
        p.cubicTo(90, 606, 180, 640, 260, 644);
        p.cubicTo(320, 646, 360, 636, 390, 628);
        p.lineTo(390, 845);
        p.lineTo(0, 845);
        p.close();
        c.drawPath(p, boya(0xFF16243F));
        c.restore();
    }

    private static Path minare(float sol, float sag, float omuz, float uc, float alt) {
        Path p = new Path();
        p.moveTo(sol, alt);
        p.lineTo(sol, omuz);
        p.lineTo((sol + sag) / 2, uc);
        p.lineTo(sag, omuz);
        p.lineTo(sag, alt);
        p.close();
        return p;
    }

    /**
     * Kilit ekranı resmi. Ölçüler dp. Saat üstte, parmak izi alanı altta kalsın diye
     * hadis ekranın ortasının biraz altına yazılır.
     */
    static void kilit(Canvas c, float w, float h, Hadis hadis, boolean buyuk,
                      Typeface yazi, Typeface kucukYazi) {
        float k = w / 390f;
        c.drawRect(0, 0, w, h, boya(new LinearGradient(0, 0, 0, h * 0.8f, GECE, UFUK, Shader.TileMode.CLAMP)));
        manzara(c, k, h * 0.82f - 560 * k, 165);

        float en = Math.min(w - 56, 480);
        float ust = h * 0.45f;
        float alt = h * 0.745f;
        float hilalYeri = 42;
        float kucukBoy = buyuk ? 20 : 17;
        float kaynakYeri = 10 + kucukBoy * 1.3f;

        Paint metin = boya(0xFFFFFFFF);
        metin.setTypeface(yazi);
        float yer = alt - ust - hilalYeri - kaynakYeri;
        List<String> satirlar = sigdir(hadis.metin, metin, buyuk ? 37 : 30, en, yer);
        float satir = metin.getTextSize() * SATIR;
        float y = ust + Math.max(0, (yer - satirlar.size() * satir) / 2);

        c.save();
        c.translate(w / 2, y + 13);
        c.drawPath(hilal(0, 0, 13, 5.3f, -2.4f, 11.6f), boya(KREM));
        c.restore();
        y += hilalYeri;

        metin.setTextAlign(Paint.Align.CENTER);
        for (String s : satirlar) {
            c.drawText(s, w / 2, satirTabani(metin, y, satir), metin);
            y += satir;
        }
        Paint ufak = boya(0xFFE6ECF4);
        ufak.setTypeface(kucukYazi);
        ufak.setTextSize(kucukBoy);
        ufak.setTextAlign(Paint.Align.CENTER);
        c.drawText(hadis.kaynak, w / 2, satirTabani(ufak, y + 10, kucukBoy * 1.3f), ufak);
    }

    /** Widget'ın tamamı. w ve h dp cinsinden; tuval önceden yoğunluğa göre büyütülür. */
    static void widget(Canvas c, float w, float h, Hadis hadis, String baslik, boolean buyuk,
                       Typeface yazi, Typeface kucukYazi) {
        float k = Math.max(0.5f, Math.min(1.15f, h / 256f));
        float sagX = w - 350f * k;
        float altY = h - 256f * k;

        c.drawRect(0, 0, w, h, boya(new LinearGradient(0, 0, 0, h * 0.85f, GECE_WIDGET, UFUK, Shader.TileMode.CLAMP)));

        c.save();
        c.translate(sagX, altY);
        c.scale(k, k);
        c.drawRect(218, 102, 350, 256, boya(new RadialGradient(322, 206, 104, ISIK, ISIK_YERI, Shader.TileMode.CLAMP)));
        c.restore();

        c.save();
        c.translate(sagX, 0);
        c.scale(k, k);
        c.drawPath(hilal(303.3f, 53f, 19f, 311f, 49.5f, 17f), boya(KREM));
        c.restore();

        // Tepeler bütün genişliğe yayılır, cami sağ alta sabittir.
        c.save();
        c.translate(0, altY);
        c.scale(w / 350f, k);
        Path p = new Path();
        p.moveTo(0, 206);
        p.cubicTo(60, 200, 120, 202, 190, 207);
        p.cubicTo(240, 210, 300, 204, 350, 192);
        p.lineTo(350, 257);
        p.lineTo(0, 257);
        p.close();
        c.drawPath(p, boya(0xFF33496A));
        c.restore();

        c.save();
        c.translate(sagX, altY);
        c.scale(k, k);
        Paint cami = boya(0xFF22354F);
        c.drawCircle(300, 199, 14, cami);
        c.drawRect(286, 199, 314, 230, cami);
        c.drawRect(299.2f, 178, 300.8f, 187, cami);
        c.drawPath(minare(321, 326, 169, 160, 230), cami);
        c.restore();

        c.save();
        c.translate(0, altY);
        c.scale(w / 350f, k);
        p = new Path();
        p.moveTo(0, 216);
        p.cubicTo(70, 208, 130, 212, 200, 216);
        p.cubicTo(260, 219, 310, 212, 350, 206);
        p.lineTo(350, 257);
        p.lineTo(0, 257);
        p.close();
        c.drawPath(p, boya(0xFF1A2B46));
        c.restore();

        yaziyiCiz(c, w, h, k, hadis, baslik, buyuk, yazi, kucukYazi);
    }

    private static void yaziyiCiz(Canvas c, float w, float h, float k, Hadis hadis, String baslik,
                                  boolean buyuk, Typeface yazi, Typeface kucukYazi) {
        // Alçak widget'ta ve büyük yazıda yer, başlık yerine hadise verilir.
        boolean alcak = h < 150;
        boolean baslikVar = !alcak && !(buyuk && h < 220);
        float yan = w < 260 ? 16 : 24;
        float dikey = alcak ? 12 : Math.min(22, h * 0.09f);
        float kucukBoy = alcak ? 13 : (buyuk ? 17 : 15);

        Paint ufak = boya(0xFFE6ECF4);
        ufak.setTypeface(kucukYazi);
        ufak.setTextSize(kucukBoy);
        float ufakSatir = kucukBoy * 1.3f;

        float ust = dikey;
        if (baslikVar) {
            c.drawText(baslik, yan, satirTabani(ufak, ust, ufakSatir), ufak);
            ust += ufakSatir + 4;
        }
        float alt = h - dikey - ufakSatir;
        c.drawText(hadis.kaynak, yan, satirTabani(ufak, alt, ufakSatir), ufak);
        alt -= 4;

        // Yazı, hilal ve caminin soluna sığacak en büyük boyda yazılır.
        float en = w - yan - 78 * k;
        Paint metin = boya(0xFFFFFFFF);
        metin.setTypeface(yazi);
        List<String> satirlar = sigdir(hadis.metin, metin, buyuk ? 31 : 25, en, alt - ust);

        float satir = metin.getTextSize() * SATIR;
        float y = ust + Math.max(0, (alt - ust - satirlar.size() * satir) / 2);
        for (int i = 0; i < satirlar.size(); i++) {
            c.drawText(satirlar.get(i), yan, satirTabani(metin, y + i * satir, satir), metin);
        }
    }

    /** Yazıyı verilen alana sığan en büyük boya ayarlar ve satırlarını döndürür. */
    private static List<String> sigdir(String yazi, Paint p, float boy, float en, float yukseklik) {
        while (true) {
            p.setTextSize(boy);
            List<String> satirlar = sar(yazi, p, en);
            boolean sigdi = satirlar.size() * boy * SATIR <= yukseklik && enGenis(satirlar, p) <= en;
            if (sigdi || boy <= 8) return dengele(yazi, p, en, satirlar.size());
            boy -= 0.5f;
        }
    }

    private static float satirTabani(Paint p, float ust, float yukseklik) {
        float cikis = -p.ascent();
        float inis = p.descent();
        return ust + (yukseklik - cikis - inis) / 2 + cikis;
    }

    static List<String> sar(String metin, Paint p, float en) {
        List<String> satirlar = new ArrayList<String>();
        String satir = "";
        for (String kelime : metin.trim().split("\\s+")) {
            String deneme = satir.isEmpty() ? kelime : satir + " " + kelime;
            if (!satir.isEmpty() && p.measureText(deneme) > en) {
                satirlar.add(satir);
                satir = kelime;
            } else {
                satir = deneme;
            }
        }
        satirlar.add(satir);
        return satirlar;
    }

    private static float enGenis(List<String> satirlar, Paint p) {
        float m = 0;
        for (String s : satirlar) m = Math.max(m, p.measureText(s));
        return m;
    }

    /** Satır sayısını artırmadan satır uzunluklarını birbirine yaklaştırır. */
    private static List<String> dengele(String metin, Paint p, float en, int satirSayisi) {
        float az = en * 0.4f;
        float cok = en;
        for (int i = 0; i < 8; i++) {
            float orta = (az + cok) / 2;
            List<String> s = sar(metin, p, orta);
            if (s.size() <= satirSayisi && enGenis(s, p) <= orta) cok = orta;
            else az = orta;
        }
        return sar(metin, p, cok);
    }
}
