import SwiftUI

/// iPhone, uygulamaların widget'ı kendisinin eklemesine izin vermediği için adımları gösterir.
struct EklemeYardimi: View {
    @Environment(\.dismiss) private var kapat

    private let kilitEkrani = [
        "Kilit ekranına parmağını basılı tut, “Özelleştir”e, sonra soldaki kilit ekranı resmine dokun.",
        "Saatin altındaki kutuya dokun. Kutu doluysa önce birinin köşesindeki “–” ile yer aç.",
        "Listeden Nasihat’i bul, hadise dokun.",
        "Sağ üstteki “Bitti”ye dokun."
    ]
    private let anaEkran = [
        "Ana ekranda boş bir yere parmağını basılı tut.",
        "Üstteki “Düzenle” ya da “+” düğmesine, sonra “Araç Takımı Ekle”ye dokun.",
        "Nasihat’i bul ve “Araç Takımı Ekle”ye dokun."
    ]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 28) {
                onizleme
                bolum("Kilit ekranına ekle", kilitEkrani)
                bolum("İstersen ana ekrana da ekle", anaEkran)
                Button { kapat() } label: {
                    Text("Tamam")
                        .font(.custom("Figtree-Bold", size: 21, relativeTo: .title3))
                        .frame(maxWidth: .infinity, minHeight: 64)
                        .background(Color.krem, in: RoundedRectangle(cornerRadius: 22))
                        .foregroundColor(.lacivert)
                }
                .buttonStyle(.plain)
            }
            .padding(28)
        }
        .foregroundColor(.white)
        .background(Color(hex: 0x16243F).ignoresSafeArea())
        .presentationDragIndicator(.visible)
        .preferredColorScheme(.dark)
    }

    /// Eklenince nasıl duracağını gösteren küçük kilit ekranı.
    private var onizleme: some View {
        VStack(spacing: 6) {
            Text(Date(), style: .time)
                .font(.custom("Figtree-SemiBold", fixedSize: 64))
                .environment(\.locale, Locale(identifier: "tr_TR"))
            KilitGorunumu(hadis: Hadis.gunun(Date()))
                .frame(width: 160, height: 72)
                .frame(maxWidth: 336, alignment: .leading)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 24)
        .frame(maxWidth: .infinity)
        .background(Color(hex: 0x2C4365), in: RoundedRectangle(cornerRadius: 28))
        .accessibilityHidden(true)
    }

    private func bolum(_ baslik: String, _ adimlar: [String]) -> some View {
        VStack(alignment: .leading, spacing: 18) {
            Text(baslik)
                .font(.custom("Literata-SemiBold", size: 28, relativeTo: .title))
                .accessibilityAddTraits(.isHeader)
            ForEach(Array(adimlar.enumerated()), id: \.offset) { sira, adim in
                HStack(alignment: .firstTextBaseline, spacing: 14) {
                    Text("\(sira + 1)")
                        .font(.custom("Figtree-Bold", size: 20, relativeTo: .body))
                        .foregroundColor(.krem)
                    Text(adim)
                        .font(.custom("Figtree-SemiBold", size: 19, relativeTo: .body))
                        .fixedSize(horizontal: false, vertical: true)
                }
            }
        }
    }
}
