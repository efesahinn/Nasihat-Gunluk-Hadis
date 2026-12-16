package app.nasihat.gunlukhadis;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.TimeZone;

/** Hadis listesi, yazı tipleri ve iki ayar (yazının boyutu ve yeri). İnternet kullanmaz. */
final class Veri {
    private static Hadis[] liste;
    private static Typeface literata;
    private static Typeface figtree;
    private static Typeface figtreeKalin;

    private Veri() {}

    static synchronized Hadis bugun(Context c) {
        if (liste == null) liste = oku(c);
        long gun = Gun.numarasi(System.currentTimeMillis(), TimeZone.getDefault());
        return liste[Gun.sirasi(gun, liste.length)];
    }

    private static Hadis[] oku(Context c) {
        try {
            InputStream giris = c.getAssets().open("hadisler.json");
            ByteArrayOutputStream cikis = new ByteArrayOutputStream();
            try {
                byte[] tampon = new byte[8192];
                int n;
                while ((n = giris.read(tampon)) > 0) cikis.write(tampon, 0, n);
            } finally {
                giris.close();
            }
            JSONArray dizi = new JSONArray(cikis.toString("UTF-8"));
            Hadis[] sonuc = new Hadis[dizi.length()];
            for (int i = 0; i < sonuc.length; i++) {
                JSONObject o = dizi.getJSONObject(i);
                sonuc[i] = new Hadis(o.getString("metin"), o.getString("kaynak"));
            }
            return sonuc;
        } catch (Exception e) {
            // Liste uygulamanın içinde geldiği için bu ancak dosya bozuksa olur.
            throw new IllegalStateException("hadisler.json okunamadı", e);
        }
    }

    static synchronized Typeface literata(Context c) {
        if (literata == null) literata = Typeface.createFromAsset(c.getAssets(), "fonts/Literata-SemiBold.ttf");
        return literata;
    }

    static synchronized Typeface figtree(Context c) {
        if (figtree == null) figtree = Typeface.createFromAsset(c.getAssets(), "fonts/Figtree-SemiBold.ttf");
        return figtree;
    }

    static synchronized Typeface figtreeKalin(Context c) {
        if (figtreeKalin == null) figtreeKalin = Typeface.createFromAsset(c.getAssets(), "fonts/Figtree-Bold.ttf");
        return figtreeKalin;
    }

    private static SharedPreferences ayar(Context c) {
        return c.getSharedPreferences("ayar", Context.MODE_PRIVATE);
    }

    static boolean buyukYazi(Context c) {
        return ayar(c).getBoolean("buyuk", false);
    }

    static void buyukYazi(Context c, boolean buyuk) {
        ayar(c).edit().putBoolean("buyuk", buyuk).apply();
    }

    /** Yazı kilit ekranında saatin altında (üstte) durur; kullanıcı isterse aşağı alır. */
    static boolean yaziAltta(Context c) {
        return ayar(c).getBoolean("altta", false);
    }

    static void yaziAltta(Context c, boolean altta) {
        ayar(c).edit().putBoolean("altta", altta).apply();
    }
}
