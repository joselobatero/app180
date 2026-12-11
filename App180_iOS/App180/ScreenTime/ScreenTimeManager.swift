import Foundation
import FamilyControls
import ManagedSettings

class ScreenTimeManager: ObservableObject {
    @Published var isAuthorized: Bool = false
    
    private let center = AuthorizationCenter.shared
    private let store = ManagedSettingsStore()
    
    init() {
        checkStatus()
    }
    
    func checkStatus() {
        self.isAuthorized = center.authorizationStatus == .approved
    }
    
    func requestAuthorization() async -> Bool {
        do {
            try await center.requestAuthorization(for: .individual)
            await MainActor.run {
                self.isAuthorized = center.authorizationStatus == .approved
            }
            return center.authorizationStatus == .approved
        } catch {
            print("Failed to request Screen Time authorization: \(error)")
            return false
        }
    }
    
    func activateShield() {
        // Enforce shield on restricted categories/web domains
        store.shield.webDomainCategories = .all()
    }
    
    func deactivateShield() {
        store.shield.webDomainCategories = nil
    }
}
