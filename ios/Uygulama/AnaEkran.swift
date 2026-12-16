import SwiftUI
import WidgetKit

/// Uygulamanın tek ekranı: günün hadisi ve "Kilit ekranıma ekle" düğmesi.
struct AnaEkran: View {
    @AppStorage("buyuk") private var buyuk = false
    @Environment(\.scenePhase) private var durum
    @State private var simdi = Date()
    @State private var ekli = false
    @State private var yardimAcik = false
    @State private var hakkindaAcik = false

    private var hadis: Hadis { Hadis.gunun(simdi) }

    private var tarih: String {
        let b = DateFormatter()
        b.locale = Locale(identifier: "tr_TR")
        b.dateFormat = "d MMMM EEEE"
        return b.string(from: simdi)
    }

    var body: some View {
        GeometryReader { g in
            ZStack {
                GeceSahnesi(ustBosluk: max(0, g.safeAreaInsets.top - 16))
                    .ignoresSafeArea()
                ScrollView(showsIndicators: false) {
                    icerik
                        .padding(.horizontal, 28)
                        .padding(.top, 20)
                        .padding(.bottom, 8)
                        .frame(maxWidth: 616)
                        .frame(maxWidth: .infinity, minHeight: g.size.height)
                }
            }
        }
        .dynamicTypeSize(...DynamicTypeSize.accessibility1)
        .onAppear {
            yenile()
            #if DEBUG
            // Bulut testinde ekran görüntüsü almak için: -yardim YES
            if UserDefaults.standard.bool(forKey: "yardim") { yardimAcik = true }
            #endif
        }
        .onChange(of: durum) { _ in yenile() }
        .onReceive(NotificationCenter.default.publisher(for: UIApplication.significantTimeChangeNotification)) { _ in
            yenile()
        }
        .sheet(isPresented: $yardimAcik) { EklemeYardimi() }
        .alert("Hakkında", isPresented: $hakkindaAcik) {
            Button("Tamam", role: .cancel) {}
        } message: {
            Text("""
            Deneme sürümü: Hadislerin Türkçesi, Arapça asıllarından hazırlanmış taslak çeviridir; bazı uzun hadislerin yalnızca bir bölümü alınmıştır. Henüz bir ilahiyatçı tarafından onaylanmamıştır.

            Nasihat ücretsiz ve reklamsızdır. Hiçbir kişisel bilgi toplamaz, internete bağlanmaz.

            Yazı tipleri: Literata ve Figtree (SIL Open Font License 1.1).
            """)
        }
    }

    private var icerik: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text("Günün hadisi")
                .font(.custom("Figtree-Bold", size: 20, relativeTo: .headline))
                .accessibilityAddTraits(.isHeader)
            Text(tarih)
                .font(.custom("Figtree-SemiBold", size: 17, relativeTo: .body))
                .foregroundColor(Color(hex: 0xD5DFEC))
                .padding(.top, 4)

            Spacer(minLength: 28)

            Text(hadis.metin)
                .font(.custom("Literata-SemiBold", size: buyuk ? 38 : 32, relativeTo: .title))
                .lineSpacing(3)
                .minimumScaleFactor(0.6)
                .fixedSize(horizontal: false, vertical: true)
            Text(hadis.kaynak)
                .font(.custom("Figtree-SemiBold", size: 18, relativeTo: .body))
                .foregroundColor(Color(hex: 0xE6ECF4))
                .padding(.top, 16)

            Spacer(minLength: 28)
            Spacer(minLength: 0)

            VStack(spacing: 12) {
                Button { yardimAcik = true } label: {
                    Label(ekli ? "Kilit ekranında" : "Kilit ekranıma ekle", systemImage: ekli ? "checkmark" : "plus")
                        .font(.custom("Figtree-Bold", size: 21, relativeTo: .title3))
                        .frame(maxWidth: .infinity, minHeight: 68)
                        .background(Color.krem, in: RoundedRectangle(cornerRadius: 22))
                        .foregroundColor(.lacivert)
                }
                HStack(spacing: 12) {
                    ShareLink(item: "\(hadis.metin)\n\n\(hadis.kaynak)") { ikinciDugme("Paylaş") }
                    Button { buyuk.toggle() } label: { ikinciDugme(buyuk ? "Yazıyı küçült" : "Yazıyı büyüt") }
                }
                Button { hakkindaAcik = true } label: {
                    Text("Hakkında")
                        .font(.custom("Figtree-SemiBold", size: 16, relativeTo: .body))
                        .foregroundColor(Color(hex: 0xD5DFEC))
                        .frame(maxWidth: .infinity, minHeight: 44)
                }
            }
            .buttonStyle(.plain)
        }
        .foregroundColor(.white)
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
    }

    private func ikinciDugme(_ yazi: String) -> some View {
        Text(yazi)
            .font(.custom("Figtree-SemiBold", size: 17, relativeTo: .body))
            .multilineTextAlignment(.center)
            .frame(maxWidth: .infinity, minHeight: 56)
            .background(Color.koyuMavi, in: RoundedRectangle(cornerRadius: 22))
            .foregroundColor(.white)
    }

    private func yenile() {
        simdi = Date()
        WidgetCenter.shared.getCurrentConfigurations { sonuc in
            let varMi = ((try? sonuc.get()) ?? []).contains { $0.family == .accessoryRectangular }
            DispatchQueue.main.async { ekli = varMi }
        }
    }
}
