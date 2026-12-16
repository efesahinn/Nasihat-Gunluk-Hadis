package app.nasihat.gunlukhadis;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Layout;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Uygulamanın tek ekranı: günün hadisi, "Kilit ekranıma koy" düğmesi ve kilit ekranının iki ayarı. */
public class AnaEkran extends Activity implements View.OnClickListener {
    private static final int KREM = 0xFFF6E3D3;
    private static final int LACIVERT = 0xFF14223C;
    private static final int KOYU_MAVI = 0xFF2F4464;
    private static final int FOTOGRAF_SEC = 1;

    private SahneView sahne;
    private LinearLayout icerik;
    private TextView tarih;
    private TextView metin;
    private TextView kaynak;
    private Button koy;
    private LinearLayout kilitAyarlari;
    private Button arkaPlan;
    private Button yer;
    private Button paylas;
    private Button boyut;
    private Button hakkinda;
    private AlertDialog pencere;

    /**
     * Duvar kâğıdı değişince Android renkleri yeniler ve ekranı baştan kurar.
     * Sonuç penceresi kaybolmasın diye durum, ekranın değil uygulamanın ömrünce tutulur.
     */
    private static boolean calisiyor;
    private static Integer gosterilecekSonuc;
    private static AnaEkran gorunen;

    @Override
    protected void onCreate(Bundle durum) {
        super.onCreate(durum);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        setContentView(ekraniKur());
    }

    @Override
    protected void onResume() {
        super.onResume();
        gorunen = this;
        hepsiniYenile();
        sonucuGoster();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (gorunen == this) gorunen = null;
    }

    @Override
    protected void onDestroy() {
        if (pencere != null) pencere.dismiss();
        super.onDestroy();
    }

    /** İşi arka planda yapar, bitince ekranı yeniler. */
    private void arkada(final Runnable is) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                is.run();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!isDestroyed()) yenile();
                    }
                });
            }
        }).start();
    }

    private View ekraniKur() {
        Typeface kalin = Veri.figtreeKalin(this);
        Typeface orta = Veri.figtree(this);

        TextView baslik = yazi(20, kalin, Color.WHITE);
        baslik.setText(R.string.gunun_hadisi);
        tarih = yazi(17, orta, 0xFFD5DFEC);
        metin = yazi(32, Veri.literata(this), Color.WHITE);
        metin.setLineSpacing(0, 1.12f);
        metin.setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED);
        metin.setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE);
        kaynak = yazi(18, orta, 0xFFE6ECF4);

        koy = dugme(21, kalin, KREM, LACIVERT);
        koy.setMinHeight(dp(68));
        arkaPlan = dugme(17, orta, KOYU_MAVI, Color.WHITE);
        arkaPlan.setText(R.string.arka_plan);
        yer = dugme(17, orta, KOYU_MAVI, Color.WHITE);
        paylas = dugme(17, orta, KOYU_MAVI, Color.WHITE);
        paylas.setText(R.string.paylas);
        boyut = dugme(17, orta, KOYU_MAVI, Color.WHITE);
        hakkinda = dugme(16, orta, Color.TRANSPARENT, 0xFFD5DFEC);
        hakkinda.setText(R.string.hakkinda);
        hakkinda.setMinHeight(dp(48));

        icerik = new LinearLayout(this);
        icerik.setOrientation(LinearLayout.VERTICAL);
        icerik.addView(baslik);
        icerik.addView(tarih, alt(2));
        icerik.addView(bosluk(), esnek(1f));
        icerik.addView(metin, alt(28));
        icerik.addView(kaynak, alt(16));
        icerik.addView(bosluk(), esnek(2.1f));
        icerik.addView(koy, alt(28));

        kilitAyarlari = ikili(arkaPlan, yer);
        icerik.addView(kilitAyarlari, alt(12));
        icerik.addView(ikili(paylas, boyut), alt(12));
        icerik.addView(hakkinda, alt(4));

        ScrollView kaydir = new ScrollView(this);
        kaydir.setFillViewport(true);
        kaydir.setVerticalScrollBarEnabled(false);
        kaydir.addView(icerik, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        sahne = new SahneView(this);
        FrameLayout kok = new FrameLayout(this);
        kok.addView(sahne, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        kok.addView(kaydir, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        bosluklariAyarla(0, 0);
        kok.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets i) {
                bosluklariAyarla(i.getSystemWindowInsetTop(), i.getSystemWindowInsetBottom());
                return i;
            }
        });
        return kok;
    }

    private void bosluklariAyarla(int ust, int altBosluk) {
        // Tablette yazılar ekrana yayılmasın diye içerik en fazla 560 dp genişler.
        int yan = Math.max(dp(28), (getResources().getDisplayMetrics().widthPixels - dp(560)) / 2);
        icerik.setPadding(yan, ust + dp(24), yan, altBosluk + dp(8));
        sahne.ustBosluk(Math.max(0, ust - dp(16)));
    }

    private void yenile() {
        Hadis h = Veri.bugun(this);
        boolean buyuk = Veri.buyukYazi(this);

        tarih.setText(new SimpleDateFormat("d MMMM EEEE", new Locale("tr", "TR")).format(new Date()));
        metin.setText(h.metin);
        metin.setTextSize(TypedValue.COMPLEX_UNIT_PX, metinBoyu(h.metin, buyuk));
        kaynak.setText(h.kaynak);
        boyut.setText(buyuk ? R.string.kucult : R.string.buyut);
        koy.setText(calisiyor ? R.string.bekle : KilitEkrani.acik(this) ? R.string.konuldu : R.string.koy);
        koy.setEnabled(!calisiyor);
        arkaPlan.setEnabled(!calisiyor);
        yer.setText(Veri.yaziAltta(this) ? R.string.yukari_al : R.string.asagi_al);
        kilitAyarlari.setVisibility(KilitEkrani.acik(this) ? View.VISIBLE : View.GONE);
    }

    /** Telefonun yazı boyutu ayarına uyar, ama en uzun kelime ortadan bölünmesin diye gerekirse küçülür. */
    private float metinBoyu(String yazi, boolean buyuk) {
        float boy = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, buyuk ? 38 : 32,
                getResources().getDisplayMetrics());
        int ekran = getResources().getDisplayMetrics().widthPixels;
        float en = ekran - icerik.getPaddingLeft() - icerik.getPaddingRight() - dp(2);
        Paint p = new Paint();
        p.setTypeface(Veri.literata(this));
        p.setTextSize(boy);
        float enUzun = 1;
        for (String kelime : yazi.split("\\s+")) enUzun = Math.max(enUzun, p.measureText(kelime));
        return enUzun > en ? boy * en / enUzun : boy;
    }

    @Override
    public void onClick(View v) {
        if (v == koy) {
            if (KilitEkrani.acik(this)) kaldirmayiSor();
            else arkaPlaniSor(R.string.koy, R.string.koy_metin);
        } else if (v == arkaPlan) {
            arkaPlaniSor(R.string.arka_plan, R.string.arka_plan_metin);
        } else if (v == yer) {
            Veri.yaziAltta(this, !Veri.yaziAltta(this));
            hepsiniYenile();
        } else if (v == paylas) {
            Hadis h = Veri.bugun(this);
            Intent gonder = new Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, h.metin + "\n\n" + h.kaynak);
            startActivity(Intent.createChooser(gonder, getString(R.string.paylas)));
        } else if (v == hakkinda) {
            bilgi(R.string.hakkinda, R.string.hakkinda_metin);
        } else if (v == boyut) {
            Veri.buyukYazi(this, !Veri.buyukYazi(this));
            hepsiniYenile();
        }
    }

    private void hepsiniYenile() {
        yenile();
        arkada(new Runnable() {
            @Override
            public void run() {
                Gunluk.hepsiniYenile(getApplicationContext());
            }
        });
    }

    private void arkaPlaniSor(int baslik, int aciklama) {
        goster(new AlertDialog.Builder(this)
                .setTitle(baslik)
                .setMessage(aciklama)
                .setPositiveButton(R.string.kendi_fotografim, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int hangi) {
                        fotografSec();
                    }
                })
                .setNeutralButton(R.string.gece_manzarasi, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int hangi) {
                        kilideKoy(null);
                    }
                })
                .setNegativeButton(R.string.vazgec, null));
    }

    /** Telefonun kendi fotoğraf seçicisini açar. Uygulama yalnızca seçilen fotoğrafı görür, izin gerekmez. */
    private void fotografSec() {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                startActivityForResult(new Intent("android.provider.action.PICK_IMAGES").setType("image/*"), FOTOGRAF_SEC);
                return;
            } catch (ActivityNotFoundException e) {
                // Bu telefonda yeni seçici yok, aşağıdaki eskisi açılır.
            }
        }
        try {
            startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT)
                    .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), FOTOGRAF_SEC);
        } catch (ActivityNotFoundException e) {
            bilgi(R.string.olmadi_baslik, R.string.secici_yok);
        }
    }

    @Override
    protected void onActivityResult(int istek, int sonuc, Intent veri) {
        super.onActivityResult(istek, sonuc, veri);
        if (istek == FOTOGRAF_SEC && sonuc == RESULT_OK && veri != null && veri.getData() != null) {
            kilideKoy(veri.getData());
        }
    }

    /** foto boşsa arka plana gece manzarası gelir. */
    private void kilideKoy(final Uri foto) {
        calisiyor = true;
        yenile();
        final Context uygulama = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                final int sonuc = KilitEkrani.koy(uygulama, foto);
                Gunluk.kur(uygulama);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        calisiyor = false;
                        gosterilecekSonuc = sonuc;
                        if (gorunen == null) return;
                        gorunen.yenile();
                        gorunen.sonucuGoster();
                    }
                });
            }
        }).start();
    }

    private void sonucuGoster() {
        if (gosterilecekSonuc == null || (pencere != null && pencere.isShowing())) return;
        int sonuc = gosterilecekSonuc;
        boolean oldu = sonuc == KilitEkrani.OLDU;
        goster(new AlertDialog.Builder(this)
                .setTitle(oldu ? R.string.oldu_baslik : R.string.olmadi_baslik)
                .setMessage(oldu ? R.string.oldu_metin
                        : sonuc == KilitEkrani.FOTOGRAF_ACILMADI ? R.string.fotograf_acilmadi : R.string.olmadi_metin)
                .setPositiveButton(R.string.tamam, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int hangi) {
                        gosterilecekSonuc = null;
                    }
                })
                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface d) {
                        gosterilecekSonuc = null;
                    }
                }));
    }

    private void kaldirmayiSor() {
        goster(new AlertDialog.Builder(this)
                .setTitle(R.string.konuldu)
                .setMessage(R.string.konuldu_metin)
                .setNegativeButton(R.string.kaldir, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int hangi) {
                        arkada(new Runnable() {
                            @Override
                            public void run() {
                                KilitEkrani.kaldir(getApplicationContext());
                                Gunluk.kur(getApplicationContext());
                            }
                        });
                    }
                })
                .setPositiveButton(R.string.tamam, null));
    }

    private void bilgi(int baslik, int yazi) {
        goster(new AlertDialog.Builder(this)
                .setTitle(baslik)
                .setMessage(yazi)
                .setPositiveButton(R.string.tamam, null));
    }

    /** Düğmeler BÜYÜK HARFLE yazılmaz: dili İngilizce olan telefonda "ı" ve "i" karışır. */
    private void goster(AlertDialog.Builder b) {
        pencere = b.show();
        for (int i = DialogInterface.BUTTON_POSITIVE; i >= DialogInterface.BUTTON_NEUTRAL; i--) {
            Button d = pencere.getButton(i);
            if (d == null) continue;
            d.setAllCaps(false);
            d.setTextSize(17);
            d.setLetterSpacing(0);
        }
    }

    private TextView yazi(int sp, Typeface tip, int renk) {
        TextView t = new TextView(this);
        t.setTextSize(sp);
        t.setTypeface(tip);
        t.setTextColor(renk);
        return t;
    }

    private Button dugme(int sp, Typeface tip, int zemin, int renk) {
        GradientDrawable sekil = new GradientDrawable();
        sekil.setColor(zemin);
        sekil.setCornerRadius(dp(22));
        Button b = new Button(this);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33808080), sekil, null));
        b.setStateListAnimator(null);
        b.setAllCaps(false);
        b.setTextSize(sp);
        b.setTypeface(tip);
        b.setTextColor(renk);
        b.setLetterSpacing(0);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(56));
        b.setPadding(dp(12), dp(8), dp(12), dp(8));
        b.setOnClickListener(this);
        return b;
    }

    /** İki düğmeyi yan yana, aynı boyda dizer. */
    private LinearLayout ikili(Button soldaki, Button sagdaki) {
        LinearLayout l = new LinearLayout(this);
        LinearLayout.LayoutParams sol = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
        LinearLayout.LayoutParams sag = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
        sag.setMarginStart(dp(12));
        l.addView(soldaki, sol);
        l.addView(sagdaki, sag);
        return l;
    }

    private View bosluk() {
        return new View(this);
    }

    private LinearLayout.LayoutParams esnek(float agirlik) {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, agirlik);
    }

    private LinearLayout.LayoutParams alt(int ustDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(ustDp);
        return p;
    }

    private int dp(float d) {
        return Math.round(d * getResources().getDisplayMetrics().density);
    }
}
