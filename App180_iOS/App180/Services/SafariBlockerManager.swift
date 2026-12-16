import Foundation
import SafariServices

@MainActor
class SafariBlockerManager: ObservableObject {
    @Published var isBlockerEnabled: Bool = false
    @Published var lastChecked: Date? = nil
    @Published var statusMessage: String = "Verificando estado..."
    
    static let blockerIdentifier = "com.legacy.app180.SafariBlocker"
    
    init() {
        refreshStatus()
    }
    
    func refreshStatus() {
        SFContentBlockerManager.getStateOfContentBlocker(withIdentifier: Self.blockerIdentifier) { state, error in
            Task { @MainActor in
                self.lastChecked = Date()
                if let error = error {
                    self.isBlockerEnabled = false
                    self.statusMessage = "No activado en Ajustes de Safari (\(error.localizedDescription))"
                } else if let state = state {
                    self.isBlockerEnabled = state.isEnabled
                    self.statusMessage = state.isEnabled
                        ? "Activo y bloqueando contenido adulto en Safari"
                        : "Desactivado — Actívalo en Ajustes → Apps → Safari → Extensiones"
                }
            }
        }
        
        SFContentBlockerManager.reloadContentBlocker(withIdentifier: Self.blockerIdentifier) { _ in }
    }
}
