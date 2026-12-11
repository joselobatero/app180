import ManagedSettings
import UIKit
import os

// Esta extensión maneja qué ocurre cuando el usuario toca los botones del Escudo (Shield) nativo de iOS
class ShieldActionDelegate: ShieldActionDelegate {
    
    // Se ejecuta cuando el usuario toca el botón principal ("Reproducir Música de Rescate" o "Ir a 180")
    override func handle(action: ShieldAction, for application: ApplicationToken, completionHandler: @escaping (ShieldActionResponse) -> Void) {
        
        switch action {
        case .primaryButtonPressed:
            // El usuario decidió pedir ayuda. 
            // Redirigimos al usuario inmediatamente hacia la aplicación principal "180".
            
            let logger = OSLog(subsystem: "com.example.app180.shield", category: "Redirection")
            os_log("Usuario solicitó ayuda desde el escudo nativo. Redirigiendo a la app...", log: logger, type: .info)
            
            // En iOS 15+, las extensiones de Shield no pueden usar UIApplication.shared.open() directamente.
            // La solución recomendada es usar el URL de la app a través del contexto de la extensión
            // o simplemente devolver .defer y manejar notificaciones locales.
            // Para la redirección directa al abrir el "primary button", devolvemos .none
            // peeeeero enviamos una notificación al sistema.
            
            triggerAppRedirection()
            
            // Mantenemos el candado cerrado para que no puedan entrar a la app mala
            completionHandler(.none)
            
        case .secondaryButtonPressed:
            // Si tuviéramos un botón de "Ignorar" (lo cual no queremos habilitar)
            completionHandler(.none)
            
        @unknown default:
            completionHandler(.none)
        }
    }
    
    private func triggerAppRedirection() {
        // En un entorno de producción, la forma más efectiva de "jalar" al usuario a la app
        // desde un entorno restringido como el teclado o el escudo es lanzar una Notificación Crítica
        // o utilizar un Deep Link si la extensión lo permite.
        
        // Simulación de Deep Link hacia "app180://rescue_room"
        guard let url = URL(string: "app180://rescue_room") else { return }
        
        // En Objective-C/Swift nativo, se usaría un truco con el responder chain para abrir la URL
        // ya que las extensiones no tienen acceso a UIApplication.shared
        var responder: UIResponder? = self as UIResponder
        while responder != nil {
            if responder?.responds(to: Selector("openURL:")) == true {
                responder?.perform(Selector("openURL:"), with: url)
                break
            }
            responder = responder?.next
        }
    }
}
