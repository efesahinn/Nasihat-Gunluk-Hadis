package app.nasihat.gunlukhadis;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Kullanıcının kilit ekranı için seçtiği fotoğraf. Ekran boyutuna kırpılmış bir kopyası
 * uygulamanın kendi klasöründe durur; yedeklere girmez, telefondan çıkmaz.
 */
final class ArkaPlan {
    /** Bundan büyük resim belleğe açılmaz, önce küçültülür. */
    private static final long EN_COK_PIKSEL = 16000000;

    private ArkaPlan() {}

    private static File dosya(Context c) {
        return new File(c.getNoBackupFilesDir(), "arka.jpg");
    }

    /** Fotoğraf değişince değişen sayı, fotoğraf yoksa 0. */
    static long surum(Context c) {
        return dosya(c).lastModified();
    }

    static void sil(Context c) {
        dosya(c).delete();
    }

    /** Seçilen fotoğrafı ekranı dolduracak biçimde ortadan kırpıp saklar. */
    static boolean kaydet(Context c, Uri foto, int en, int boy) {
        File gecici = new File(c.getCacheDir(), "secilen");
        File yeni = new File(c.getNoBackupFilesDir(), "arka.yeni");
        try {
            kopyala(c, foto, gecici);
            Bitmap b = kirp(gecici.getPath(), en, boy);
            if (b == null) return false;
            OutputStream cikis = new FileOutputStream(yeni);
            try {
                if (!b.compress(Bitmap.CompressFormat.JPEG, 92, cikis)) return false;
            } finally {
                cikis.close();
            }
            return yeni.renameTo(dosya(c));
        } catch (Exception e) {
            Log.w("Nasihat", "Fotoğraf açılamadı", e);
            return false;
        } catch (OutOfMemoryError e) {
            Log.w("Nasihat", "Fotoğraf belleğe sığmadı", e);
            return false;
        } finally {
            gecici.delete();
            yeni.delete();
        }
    }

    private static void kopyala(Context c, Uri foto, File hedef) throws Exception {
        InputStream giris = c.getContentResolver().openInputStream(foto);
        if (giris == null) throw new IllegalStateException("Fotoğraf boş");
        try {
            OutputStream cikis = new FileOutputStream(hedef);
            try {
                byte[] tampon = new byte[65536];
                int n;
                while ((n = giris.read(tampon)) > 0) cikis.write(tampon, 0, n);
            } finally {
                cikis.close();
            }
        } finally {
            giris.close();
        }
    }

    private static Bitmap kirp(String yol, int en, int boy) throws Exception {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(yol, o);
        if (o.outWidth <= 0 || o.outHeight <= 0) return null;

        int yon = yon(yol);
        boolean yatik = yon >= ExifInterface.ORIENTATION_TRANSPOSE && yon <= ExifInterface.ORIENTATION_ROTATE_270;
        int hedefEn = yatik ? boy : en;
        int hedefBoy = yatik ? en : boy;
        int bolen = 1;
        while ((o.outWidth / (bolen * 2) >= hedefEn && o.outHeight / (bolen * 2) >= hedefBoy)
                || (long) (o.outWidth / bolen) * (o.outHeight / bolen) > EN_COK_PIKSEL) {
            bolen *= 2;
        }
        o = new BitmapFactory.Options();
        o.inSampleSize = bolen;
        Bitmap kaynak = BitmapFactory.decodeFile(yol, o);
        if (kaynak == null) return null;

        Bitmap b = Bitmap.createBitmap(en, boy, Bitmap.Config.ARGB_8888);
        Canvas t = new Canvas(b);
        t.drawColor(Color.BLACK);
        doldur(t, kaynak, yon, en, boy);
        kaynak.recycle();
        return b;
    }

    private static int yon(String yol) {
        try {
            return new ExifInterface(yol).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        } catch (Exception e) {
            return ExifInterface.ORIENTATION_NORMAL;
        }
    }

    /** Resmi düz çevirir, boşluk kalmayacak kadar büyütür ve ortalar. */
    private static void doldur(Canvas t, Bitmap kaynak, int yon, int en, int boy) {
        float w = kaynak.getWidth();
        float h = kaynak.getHeight();
        Matrix m = new Matrix();
        m.postTranslate(-w / 2, -h / 2);
        switch (yon) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                m.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                m.postRotate(180);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                m.postScale(1, -1);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                m.postRotate(90);
                m.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_90:
                m.postRotate(90);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                m.postRotate(270);
                m.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                m.postRotate(270);
                break;
            default:
                break;
        }
        boolean yatik = yon >= ExifInterface.ORIENTATION_TRANSPOSE && yon <= ExifInterface.ORIENTATION_ROTATE_270;
        float k = yatik ? Math.max(en / h, boy / w) : Math.max(en / w, boy / h);
        m.postScale(k, k);
        m.postTranslate(en / 2f, boy / 2f);
        t.drawBitmap(kaynak, m, new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG));
    }

    /** Fotoğraf varsa tuvale çizer. */
    static boolean ciz(Context c, Canvas t, int en, int boy) {
        if (surum(c) == 0) return false;
        Bitmap b = BitmapFactory.decodeFile(dosya(c).getPath());
        if (b == null) return false;
        doldur(t, b, ExifInterface.ORIENTATION_NORMAL, en, boy);
        b.recycle();
        return true;
    }
}
