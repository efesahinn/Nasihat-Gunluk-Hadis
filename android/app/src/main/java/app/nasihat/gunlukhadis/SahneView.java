package app.nasihat.gunlukhadis;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

/** Uygulamanın arkasındaki gece resmi. */
final class SahneView extends View {
    private int ustBosluk;

    SahneView(Context c) {
        super(c);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void ustBosluk(int px) {
        if (px == ustBosluk) return;
        ustBosluk = px;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        Sahne.uygulama(c, getWidth(), getHeight(), ustBosluk);
    }
}
