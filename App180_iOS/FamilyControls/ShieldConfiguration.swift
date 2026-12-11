import ManagedSettings
import ManagedSettingsUI
import UIKit

// Extensión para personalizar el "Escudo" (Pantalla de Bloqueo) de Apple
class ShieldConfigurationExtension: ShieldConfigurationDataSource {
    
    // Este método se invoca cuando Apple Screen Time bloquea una aplicación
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
        // Configuramos la pantalla de bloqueo impenetrable de iOS (180 Block)
        
        // 1. Color de fondo (Degradado Rojo/Oscuro que configuramos en el Onboarding)
        let backgroundColor = UIColor(red: 0.82, green: 0.18, blue: 0.18, alpha: 1.0)
        
        // 2. Título (Versículo o Mensaje central)
        let title = ShieldConfiguration.VisualContent(
            text: "BLOQUEO 180 ACTIVADO",
            color: .white
        )
        
        // 3. Subtítulo (Explicación terapéutica)
        let subtitle = ShieldConfiguration.VisualContent(
            text: "No estás solo en esta lucha. Toma estos 5 minutos para respirar y reconectar con tu propósito.",
            color: .white
        )
        
        // 4. Botones
        // Apple permite añadir un botón principal (para abrir la app principal y reproducir música)
        let primaryButton = ShieldConfiguration.VisualContent(
            text: "🎵 Reproducir Música de Rescate",
            color: .white
        )
        
        return ShieldConfiguration(
            backgroundColor: backgroundColor,
            title: title,
            subtitle: subtitle,
            primaryButtonLabel: primaryButton,
            primaryButtonBackgroundColor: UIColor.black
        )
    }
}
