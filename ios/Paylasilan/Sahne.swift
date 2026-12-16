import SwiftUI

extension Color {
    init(hex: UInt32, opaklik: Double = 1) {
        self.init(.sRGB,
                  red: Double((hex >> 16) & 0xFF) / 255,
                  green: Double((hex >> 8) & 0xFF) / 255,
                  blue: Double(hex & 0xFF) / 255,
                  opacity: opaklik)
    }

    static let krem = Color(hex: 0xF6E3D3)
    static let lacivert = Color(hex: 0x14223C)
    static let koyuMavi = Color(hex: 0x2F4464)
}

private let isik = Gradient(stops: [
    .init(color: Color(hex: 0xF4BD9B), location: 0),
    .init(color: Color(hex: 0xC98D80, opaklik: 0.65), location: 0.5),
    .init(color: Color(hex: 0x3D587C, opaklik: 0), location: 1)
])

/// Büyük daireden küçüğü çıkarılarak çizilen hilal.
private struct Hilal: View {
    let merkez: CGPoint
    let yaricap: CGFloat
    let kesenMerkez: CGPoint
    let kesenYaricap: CGFloat

    private func daire(_ m: CGPoint, _ r: CGFloat) -> CGRect {
        CGRect(x: m.x - r, y: m.y - r, width: 2 * r, height: 2 * r)
    }

    var body: some View {
        Path { $0.addEllipse(in: daire(merkez, yaricap)) }
            .fill(Color.krem)
            .mask {
                Path { p in
                    p.addRect(daire(merkez, yaricap * 3))
                    p.addEllipse(in: daire(kesenMerkez, kesenYaricap))
                }
                .fill(style: FillStyle(eoFill: true))
            }
    }
}

private func minare(sol: CGFloat, sag: CGFloat, omuz: CGFloat, uc: CGFloat, alt: CGFloat) -> Path {
    Path { p in
        p.move(to: CGPoint(x: sol, y: alt))
        p.addLine(to: CGPoint(x: sol, y: omuz))
        p.addLine(to: CGPoint(x: (sol + sag) / 2, y: uc))
        p.addLine(to: CGPoint(x: sag, y: omuz))
        p.addLine(to: CGPoint(x: sag, y: alt))
        p.closeSubpath()
    }
}

private func tepe(_ bas: CGPoint, _ a: [CGPoint], _ b: [CGPoint], alt: CGFloat) -> Path {
    Path { p in
        p.move(to: bas)
        p.addCurve(to: a[2], control1: a[0], control2: a[1])
        p.addCurve(to: b[2], control1: b[0], control2: b[1])
        p.addLine(to: CGPoint(x: b[2].x, y: alt))
        p.addLine(to: CGPoint(x: bas.x, y: alt))
        p.closeSubpath()
    }
}

private func n(_ x: CGFloat, _ y: CGFloat) -> CGPoint { CGPoint(x: x, y: y) }

/// Uygulamanın arka planı.
struct GeceSahnesi: View {
    var ustBosluk: CGFloat = 0

    var body: some View {
        GeometryReader { g in
            let k = g.size.width / 390
            ZStack(alignment: .topLeading) {
                LinearGradient(colors: [Color(hex: 0x101C34), Color(hex: 0x3D587C)],
                               startPoint: .top, endPoint: UnitPoint(x: 0.5, y: 0.62))

                Hilal(merkez: n(321, 71), yaricap: 27, kesenMerkez: n(332, 66), kesenYaricap: 24.2)
                    .frame(width: 390, height: 120)
                    .scaleEffect(k, anchor: .topLeading)
                    .offset(y: ustBosluk)

                ZStack(alignment: .topLeading) {
                    Path { $0.addEllipse(in: CGRect(x: 90, y: 350, width: 420, height: 420)) }
                        .fill(.radialGradient(isik, center: UnitPoint(x: 300 / 390, y: 560 / 844), startRadius: 0, endRadius: 210))
                    tepe(n(0, 520), [n(60, 500), n(120, 530), n(190, 552)],
                         [n(260, 572), n(320, 560), n(390, 540)], alt: 845)
                        .fill(Color(hex: 0x4A5F80))
                    cami.fill(Color(hex: 0x2A3E5C))
                    minare(sol: 324, sag: 333, omuz: 528, uc: 511, alt: 612)
                        .fill(Color(hex: 0x2A3E5C))
                    tepe(n(0, 572), [n(80, 548), n(160, 590), n(240, 596)],
                         [n(300, 600), n(350, 590), n(390, 580)], alt: 845)
                        .fill(Color(hex: 0x2A3E5C))
                    tepe(n(0, 634), [n(90, 606), n(180, 640), n(260, 644)],
                         [n(320, 646), n(360, 636), n(390, 628)], alt: 845)
                        .fill(Color(hex: 0x16243F))
                }
                .frame(width: 390, height: 844)
                .scaleEffect(k, anchor: .topLeading)
                .offset(y: g.size.height - 844 * k)
            }
            .frame(width: g.size.width, height: g.size.height, alignment: .topLeading)
            .clipped()
        }
        .accessibilityHidden(true)
    }

    private var cami: Path {
        Path { p in
            p.addEllipse(in: CGRect(x: 246, y: 551, width: 54, height: 54))
            p.addRect(CGRect(x: 246, y: 578, width: 54, height: 34))
            p.addRect(CGRect(x: 271.5, y: 539, width: 3, height: 14))
            p.addEllipse(in: CGRect(x: 232, y: 574, width: 20, height: 20))
            p.addRect(CGRect(x: 232, y: 584, width: 20, height: 28))
            p.addEllipse(in: CGRect(x: 294, y: 574, width: 20, height: 20))
            p.addRect(CGRect(x: 294, y: 584, width: 20, height: 28))
        }
    }
}

/// Ana ekran widget'ının arka planı.
struct WidgetSahnesi: View {
    static func olcek(_ yukseklik: CGFloat) -> CGFloat { max(0.5, min(1.15, yukseklik / 256)) }

    var body: some View {
        GeometryReader { g in
            let k = Self.olcek(g.size.height)
            let sag = g.size.width - 350 * k
            let alt = g.size.height - 256 * k
            let enine = g.size.width / 350
            ZStack(alignment: .topLeading) {
                LinearGradient(colors: [Color(hex: 0x12203B), Color(hex: 0x3D587C)],
                               startPoint: .top, endPoint: UnitPoint(x: 0.5, y: 0.85))

                Path { $0.addEllipse(in: CGRect(x: 218, y: 102, width: 208, height: 208)) }
                    .fill(.radialGradient(isik, center: UnitPoint(x: 322 / 350, y: 206 / 256), startRadius: 0, endRadius: 104))
                    .frame(width: 350, height: 256)
                    .scaleEffect(k, anchor: .topLeading)
                    .offset(x: sag, y: alt)

                Hilal(merkez: n(303.3, 53), yaricap: 19, kesenMerkez: n(311, 49.5), kesenYaricap: 17)
                    .frame(width: 350, height: 256)
                    .scaleEffect(k, anchor: .topLeading)
                    .offset(x: sag)

                tepe(n(0, 206), [n(60, 200), n(120, 202), n(190, 207)],
                     [n(240, 210), n(300, 204), n(350, 192)], alt: 258)
                    .fill(Color(hex: 0x33496A))
                    .frame(width: 350, height: 256)
                    .scaleEffect(x: enine, y: k, anchor: .topLeading)
                    .offset(y: alt)

                ZStack(alignment: .topLeading) {
                    Path { p in
                        p.addEllipse(in: CGRect(x: 286, y: 185, width: 28, height: 28))
                        p.addRect(CGRect(x: 286, y: 199, width: 28, height: 31))
                        p.addRect(CGRect(x: 299.2, y: 178, width: 1.6, height: 9))
                    }
                    .fill(Color(hex: 0x22354F))
                    minare(sol: 321, sag: 326, omuz: 169, uc: 160, alt: 230)
                        .fill(Color(hex: 0x22354F))
                }
                .frame(width: 350, height: 256)
                .scaleEffect(k, anchor: .topLeading)
                .offset(x: sag, y: alt)

                tepe(n(0, 216), [n(70, 208), n(130, 212), n(200, 216)],
                     [n(260, 219), n(310, 212), n(350, 206)], alt: 258)
                    .fill(Color(hex: 0x1A2B46))
                    .frame(width: 350, height: 256)
                    .scaleEffect(x: enine, y: k, anchor: .topLeading)
                    .offset(y: alt)
            }
            .frame(width: g.size.width, height: g.size.height, alignment: .topLeading)
            .clipped()
        }
        .accessibilityHidden(true)
    }
}
