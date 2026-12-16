import SwiftUI

/// Kilit ekranında saatin altındaki alan: üstte hadis, altında kaynağı.
/// Hadis yarım görünmesin diye sığan en büyük yazı seçilir; hiçbiri sığmazsa okumaya çağırır.
struct KilitGorunumu: View {
    let hadis: Hadis

    var body: some View {
        ViewThatFits(in: .vertical) {
            ForEach([22, 20, 18, 17, 16, 15, 14, 13, 12, 11], id: \.self) { (punto: CGFloat) in
                VStack(alignment: .leading, spacing: 2) {
                    Text(hadis.metin)
                        .font(.custom("Figtree-SemiBold", fixedSize: punto))
                    Text(hadis.kaynak)
                        .font(.custom("Figtree-Bold", fixedSize: max(11, punto * 0.78)))
                        .opacity(0.75)
                        .lineLimit(1)
                        .minimumScaleFactor(0.7)
                }
            }
            VStack(alignment: .leading, spacing: 2) {
                Text("Günün hadisi").font(.custom("Figtree-Bold", fixedSize: 16))
                Text("Okumak için dokun").font(.custom("Figtree-SemiBold", fixedSize: 14))
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Günün hadisi. \(hadis.metin) \(hadis.kaynak)")
    }
}
