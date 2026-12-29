import ManagedSettings
import ManagedSettingsUI
import UIKit

class ShieldConfigurationExtension: ShieldConfigurationDataSource {
    
    override func configuration(shielding application: Application) -> ShieldConfiguration {
        return create180Shield()
    }
    
    override func configuration(shielding application: Application, in category: ActivityCategory) -> ShieldConfiguration {
        return create180Shield()
    }
    
    override func configuration(shielding webDomain: WebDomain) -> ShieldConfiguration {
        return create180Shield()
    }
    
    override func configuration(shielding webDomain: WebDomain, in category: ActivityCategory) -> ShieldConfiguration {
        return create180Shield()
    }
    
    private func create180Shield() -> ShieldConfiguration {
        let backgroundColor = UIColor(red: 0.78, green: 0.14, blue: 0.16, alpha: 1.0)
        
        let title = ShieldConfiguration.Label(
            text: "ESCUDO 180 ACTIVADO",
            color: .white
        )
        
        let subtitle = ShieldConfiguration.Label(
            text: "«Hice pacto con mis ojos» (Job 31:1). No estás solo en esta lucha. Respira profundo y vuelve a tu propósito.",
            color: UIColor(white: 1.0, alpha: 0.92)
        )
        
        let primaryButton = ShieldConfiguration.Label(
            text: "🛡️ Salir y Pedir Ayuda en 180",
            color: .white
        )
        
        return ShieldConfiguration(
            backgroundBlurStyle: .systemThickMaterialDark,
            backgroundColor: backgroundColor,
            icon: UIImage(systemName: "shield.lefthalf.filled"),
            title: title,
            subtitle: subtitle,
            primaryButtonLabel: primaryButton,
            primaryButtonBackgroundColor: UIColor(red: 0.06, green: 0.73, blue: 0.51, alpha: 1.0),
            secondaryButtonLabel: nil
        )
    }
}
