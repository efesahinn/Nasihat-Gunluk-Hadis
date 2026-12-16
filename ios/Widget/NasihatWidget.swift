import SwiftUI
import WidgetKit

struct Girdi: TimelineEntry {
    let date: Date
    let hadis: Hadis
}

/// İki haftalık listeyi önceden verir; telefon her gece yarısı sıradaki hadise geçer.
struct Saglayici: TimelineProvider {
    func placeholder(in context: Context) -> Girdi {
        Girdi(date: Date(), hadis: Hadis.gunun(Date()))
    }

    func getSnapshot(in context: Context, completion: @escaping (Girdi) -> Void) {
        completion(Girdi(date: Date(), hadis: Hadis.gunun(Date())))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<Girdi>) -> Void) {
        let takvim = Calendar.current
        let simdi = Date()
        let bugun = takvim.startOfDay(for: simdi)
        var girdiler = [Girdi(date: simdi, hadis: Hadis.gunun(simdi))]
        for i in 1...13 {
            if let gun = takvim.date(byAdding: .day, value: i, to: bugun) {
                girdiler.append(Girdi(date: gun, hadis: Hadis.gunun(gun)))
            }
        }
        completion(Timeline(entries: girdiler, policy: .atEnd))
    }
}

struct WidgetGorunumu: View {
    @Environment(\.widgetFamily) private var boy
    let girdi: Girdi

    var body: some View {
        if boy == .accessoryRectangular {
            kilitEkrani.widgetZemini { Color.clear }
        } else {
            anaEkran.widgetZemini { WidgetSahnesi() }
        }
    }

    private var anaEkran: some View {
        GeometryReader { g in
            let k = WidgetSahnesi.olcek(g.size.height)
            VStack(alignment: .leading, spacing: 4) {
                Text("Günün hadisi")
                    .font(.custom("Figtree-SemiBold", fixedSize: 15))
                Text(girdi.hadis.metin)
                    .font(.custom("Literata-SemiBold", fixedSize: boy == .systemLarge ? 32 : 25))
                    .minimumScaleFactor(0.3)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
                    .padding(.trailing, 78 * k - 20)
                Text(girdi.hadis.kaynak)
                    .font(.custom("Figtree-SemiBold", fixedSize: 15))
            }
            .foregroundColor(.white)
            .padding(.horizontal, 20)
            .padding(.vertical, 14)
        }
        .accessibilityElement(children: .combine)
    }

    /// Hadis yarım görünmesin: sığan en büyük yazı seçilir, hiçbiri sığmazsa okumaya çağırır.
    private var kilitEkrani: some View {
        ViewThatFits(in: .vertical) {
            ForEach([15, 13.5, 12, 11], id: \.self) { (punto: CGFloat) in
                VStack(alignment: .leading, spacing: 1) {
                    Text(girdi.hadis.metin)
                        .font(.custom("Literata-SemiBold", fixedSize: punto))
                    Text(girdi.hadis.kaynak)
                        .font(.custom("Figtree-SemiBold", fixedSize: 11))
                }
            }
            VStack(alignment: .leading, spacing: 2) {
                Text("Günün hadisi").font(.custom("Figtree-Bold", fixedSize: 16))
                Text("Okumak için dokun").font(.custom("Figtree-SemiBold", fixedSize: 14))
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Günün hadisi. \(girdi.hadis.metin) \(girdi.hadis.kaynak)")
    }
}

extension View {
    @ViewBuilder
    func widgetZemini<Z: View>(@ViewBuilder _ zemin: () -> Z) -> some View {
        if #available(iOS 17.0, *) {
            containerBackground(for: .widget, content: zemin)
        } else {
            background(zemin())
        }
    }
}

@main
struct NasihatWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "GununHadisi", provider: Saglayici()) { girdi in
            WidgetGorunumu(girdi: girdi)
        }
        .configurationDisplayName("Günün hadisi")
        .description("Her gün bir kısa hadis.")
        .supportedFamilies([.systemMedium, .systemLarge, .accessoryRectangular])
        .contentMarginsDisabled()
    }
}
