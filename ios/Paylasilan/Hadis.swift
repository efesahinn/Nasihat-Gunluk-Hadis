import Foundation

/// Tek bir hadis: metni ve kaynağı.
struct Hadis: Codable, Equatable {
    let metin: String
    let kaynak: String

    static let hepsi: [Hadis] = {
        guard let adres = Bundle.main.url(forResource: "hadisler", withExtension: "json"),
              let veri = try? Data(contentsOf: adres),
              let liste = try? JSONDecoder().decode([Hadis].self, from: veri),
              !liste.isEmpty
        else {
            // Liste uygulamanın içinde geldiği için bu ancak dosya bozuksa olur.
            fatalError("hadisler.json okunamadı")
        }
        return liste
    }()

    static func gunun(_ tarih: Date) -> Hadis {
        hepsi[Gun.sirasi(Gun.numarasi(tarih), adet: hepsi.count)]
    }
}

/// Hangi gün hangi hadisin görüneceğini hesaplar. Android sürümü de aynı hesabı yapar.
enum Gun {
    /// Listenin ilk hadisi 16 Aralık 2026'da görünür (1 Ocak 1970'ten beri geçen gün).
    static let baslangic = 20803

    static func numarasi(_ tarih: Date, dilim: TimeZone = .current) -> Int {
        let yerel = tarih.timeIntervalSince1970 + Double(dilim.secondsFromGMT(for: tarih))
        return Int((yerel / 86_400).rounded(.down))
    }

    static func sirasi(_ gun: Int, adet: Int) -> Int {
        let kalan = (gun - baslangic) % adet
        return kalan < 0 ? kalan + adet : kalan
    }
}
