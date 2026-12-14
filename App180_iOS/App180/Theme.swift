import SwiftUI
import UIKit

class ThemeManager: ObservableObject {
    @AppStorage("isDarkMode") var isDarkMode: Bool = false
}

struct App180Colors {
    private static func dynamic(light: UIColor, dark: UIColor) -> Color {
        Color(UIColor { trait in
            trait.userInterfaceStyle == .dark ? dark : light
        })
    }

    // Fondo principal: Claro (#F0F2F5) / Oscuro (#0D1117)
    static let darkBackground = dynamic(
        light: UIColor(red: 0.94, green: 0.95, blue: 0.96, alpha: 1.0),
        dark: UIColor(red: 0.05, green: 0.07, blue: 0.10, alpha: 1.0)
    )

    // Tarjetas: Blanco (#FFFFFF) / Slate 800 (#1E293B)
    static let cardBackground = dynamic(
        light: UIColor.white,
        dark: UIColor(red: 0.12, green: 0.16, blue: 0.23, alpha: 1.0)
    )

    // Superficies secundarias: Slate 200 (#E2E8F0) / Slate 700 (#293548)
    static let cardLight = dynamic(
        light: UIColor(red: 0.89, green: 0.91, blue: 0.94, alpha: 1.0),
        dark: UIColor(red: 0.16, green: 0.22, blue: 0.31, alpha: 1.0)
    )

    // Texto principal: Slate 900 (#0F172A) / Slate 100 (#F8FAFC)
    static let textLight = dynamic(
        light: UIColor(red: 0.06, green: 0.09, blue: 0.16, alpha: 1.0),
        dark: UIColor(red: 0.97, green: 0.98, blue: 0.99, alpha: 1.0)
    )

    // Texto secundario: Slate 600 (#475569) / Slate 400 (#94A3B8)
    static let textMuted = dynamic(
        light: UIColor(red: 0.28, green: 0.33, blue: 0.41, alpha: 1.0),
        dark: UIColor(red: 0.58, green: 0.64, blue: 0.72, alpha: 1.0)
    )

    // Campos de texto (formularios) con alto contraste
    static let inputBackground = dynamic(
        light: UIColor.white,
        dark: UIColor(red: 0.12, green: 0.16, blue: 0.23, alpha: 1.0)
    )

    static let inputBorder = dynamic(
        light: UIColor(red: 0.78, green: 0.82, blue: 0.88, alpha: 1.0),
        dark: UIColor(red: 0.24, green: 0.31, blue: 0.41, alpha: 1.0)
    )

    static let placeholderText = dynamic(
        light: UIColor(red: 0.42, green: 0.48, blue: 0.56, alpha: 1.0),
        dark: UIColor(red: 0.60, green: 0.66, blue: 0.74, alpha: 1.0)
    )

    // Colores de acento
    static let accentGreen = Color(red: 0.06, green: 0.73, blue: 0.51)   // Emerald 500 (#10B981) - mejor contraste en claro y oscuro
    static let accentOrange = Color(red: 0.96, green: 0.62, blue: 0.04)  // Amber 500 (#F59E0B)
    static let accentBlue = Color(red: 0.23, green: 0.51, blue: 0.96)    // Blue 500 (#3B82F6)
    static let accentRed = Color(red: 0.94, green: 0.27, blue: 0.27)     // Red 500 (#EF4444)
    static let accentPurple = Color(red: 0.55, green: 0.36, blue: 0.96)  // Violet 500 (#8B5CF6)
}
