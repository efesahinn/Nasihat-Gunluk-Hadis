package app.nasihat.gunlukhadis;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.RemoteViews;

/** Telefonun widget listesindeki Nasihat widget'ı (ana ekran; destekleyen telefonlarda kilit ekranı sayfası). */
public class HadisWidget extends AppWidgetProvider {
    private static final float KOSE_DP = 28;

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] kimlikler) {
        for (int kimlik : kimlikler) yenile(c, m, kimlik);
        Gunluk.kur(c);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int kimlik, Bundle secenekler) {
        yenile(c, m, kimlik);
    }

    @Override
    public void onDisabled(Context c) {
        Gunluk.kur(c);
    }

    static int[] kimlikler(Context c) {
        return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, HadisWidget.class));
    }

    static void hepsiniYenile(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int kimlik : kimlikler(c)) yenile(c, m, kimlik);
    }

    private static void yenile(Context c, AppWidgetManager m, int kimlik) {
        Bundle s = m.getAppWidgetOptions(kimlik);
        float w = s.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        float h = s.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (w < 60 || h < 40) {
            w = 330;
            h = 180;
        }
        Hadis hadis = Veri.bugun(c);
        RemoteViews g = new RemoteViews(c.getPackageName(), R.layout.widget);
        g.setImageViewBitmap(R.id.resim, ciz(c, w, h, hadis));
        g.setContentDescription(R.id.resim,
                c.getString(R.string.gunun_hadisi) + ". " + hadis.metin + " " + hadis.kaynak);
        Intent ac = new Intent(c, AnaEkran.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        g.setOnClickPendingIntent(R.id.kok, PendingIntent.getActivity(c, 0, ac,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        m.updateAppWidget(kimlik, g);
    }

    private static Bitmap ciz(Context c, float w, float h, Hadis hadis) {
        DisplayMetrics ekran = c.getResources().getDisplayMetrics();
        float olcek = ekran.density;
        // Sistem, widget resimlerini ekran boyutuyla sınırlar; büyük widget'ta çözünürlüğü düşür.
        float enCok = (float) ekran.widthPixels * ekran.heightPixels * 0.6f;
        float alan = w * h * olcek * olcek;
        if (alan > enCok) olcek *= (float) Math.sqrt(enCok / alan);
        int pw = Math.max(1, Math.round(w * olcek));
        int ph = Math.max(1, Math.round(h * olcek));

        Bitmap duz = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888);
        Canvas t = new Canvas(duz);
        t.scale(olcek, olcek);
        Sahne.widget(t, w, h, hadis, c.getString(R.string.gunun_hadisi), Veri.buyukYazi(c),
                Veri.literata(c), Veri.figtree(c));

        Bitmap yuvarlak = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new BitmapShader(duz, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        new Canvas(yuvarlak).drawRoundRect(0, 0, pw, ph, KOSE_DP * olcek, KOSE_DP * olcek, p);
        return yuvarlak;
    }
}
