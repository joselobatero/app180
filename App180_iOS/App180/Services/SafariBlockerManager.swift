import Foundation
import SafariServices

@MainActor
class SafariBlockerManager: ObservableObject {
    @Published var isBlockerEnabled: Bool = false
    @Published var rulesLoadedOk: Bool = false
    @Published var lastChecked: Date? = nil
    @Published var statusMessage: String = "Verificando estado..."
    @Published var reloadStatus: String = ""
    
    static let blockerIdentifier = "com.legacy.app180.SafariBlocker"
    
    init() {
        refreshStatus()
    }
    
    func refreshStatus() {
        SFContentBlockerManager.reloadContentBlocker(withIdentifier: Self.blockerIdentifier) { error in
            Task { @MainActor in
                if let error = error {
                    self.rulesLoadedOk = false
                    self.reloadStatus = "Error al cargar reglas: \(error.localizedDescription)"
                } else {
                    self.rulesLoadedOk = true
                    self.reloadStatus = "Lista de bloqueo compilada y activa en Safari ✓"
                }
            }
        }
        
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
    }
}
