package app.nasihat.gunlukhadis;

/** Tek bir hadis: metni ve kaynağı. */
final class Hadis {
    final String metin;
    final String kaynak;

    Hadis(String metin, String kaynak) {
        this.metin = metin;
        this.kaynak = kaynak;
    }
}
