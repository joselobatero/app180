import Foundation
import FamilyControls
import ManagedSettings
import UserNotifications

@MainActor
class ScreenTimeManager: ObservableObject {
    @Published var isAuthorized: Bool = false
    @Published var isWebFilterActive: Bool = false
    @Published var activitySelection = FamilyActivitySelection()
    @Published var lastError: String? = nil
    
    private let center = AuthorizationCenter.shared
    private let store = ManagedSettingsStore()
    private let selectionKey = "app180_family_activity_selection"
    private let webFilterKey = "app180_web_filter_active"
    
    // Lista extra (máximo 50 dominios permitidos por Apple) sumada al filtro inteligente .auto() de Apple.
    // Incluye sitios adultos clásicos + sitios de dibujos, cómics, manga, anime y livecams +18.
    static let extraBlockedDomains: Set<WebDomain> = Set([
        "pornhub.com",
        "xvideos.com",
        "xnxx.com",
        "xhamster.com",
        "redtube.com",
        "youporn.com",
        "tube8.com",
        "spankbang.com",
        "eporner.com",
        "txxx.com",
        "hqporner.com",
        "beeg.com",
        "brazzers.com",
        "bangbros.com",
        "naughtyamerica.com",
        "realitykings.com",
        "chaturbate.com",
        "stripchat.com",
        "bongacams.com",
        "cam4.com",
        "livejasmin.com",
        "myfreecams.com",
        "camsoda.com",
        "onlyfans.com",
        "fansly.com",
        "manyvids.com",
        "erome.com",
        "fapello.com",
        "coomer.su",
        "rule34.xxx",
        "nhentai.net",
        "hanime.tv",
        "e-hentai.org",
        "gelbooru.com",
        "danbooru.donmai.us",
        "e621.net",
        "hitomi.la",
        "chochox.com",
        "vercomicsporno.com",
        "tmohentai.com",
        "hentaila.com",
        "hentaihaven.xxx",
        "porntrex.com",
        "motherless.com",
        "youjizz.com",
        "serviporno.com",
        "petardas.com",
        "sex.com",
        "porn.com",
        "xxx.com"
    ].map { WebDomain(domain: $0) })
    
    var protectedItemsCount: Int {
        activitySelection.applicationTokens.count +
        activitySelection.categoryTokens.count +
        activitySelection.webDomainTokens.count
    }
    
    init() {
        loadSavedSelection()
        checkStatus()
        if isAuthorized && UserDefaults.standard.bool(forKey: webFilterKey) {
            applyShields()
        }
    }
    
    func checkStatus() {
        self.isAuthorized = center.authorizationStatus == .approved
        self.isWebFilterActive = isAuthorized && UserDefaults.standard.bool(forKey: webFilterKey)
    }
    
    func requestAuthorizationAndActivate() async -> Bool {
        lastError = nil
        do {
            try await center.requestAuthorization(for: .individual)
            self.isAuthorized = center.authorizationStatus == .approved
            
            // Pedir permiso de notificaciones para el botón de Rescate del Escudo 180
            _ = try? await UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge])
            
            if self.isAuthorized {
                activateFullProtection()
            }
            return self.isAuthorized
        } catch {
            self.lastError = "No se pudo autorizar Tiempo en Pantalla: \(error.localizedDescription)"
            self.isAuthorized = center.authorizationStatus == .approved
            return false
        }
    }
    
    func activateFullProtection() {
        guard center.authorizationStatus == .approved else { return }
        UserDefaults.standard.set(true, forKey: webFilterKey)
        applyShields()
        self.isWebFilterActive = true
    }
    
    func applyShields() {
        guard center.authorizationStatus == .approved else { return }
        
        // 1. Filtro inteligente global de Apple para adultos + lista extra (funciona en Safari, Chrome y todas las apps)
        store.webContent.blockedByFilter = .auto(Self.extraBlockedDomains)
        
        // 2. Escudo Rojo 180 sobre apps, categorías y webs seleccionadas por el usuario
        store.shield.applications = activitySelection.applicationTokens.isEmpty ? nil : activitySelection.applicationTokens
        store.shield.applicationCategories = activitySelection.categoryTokens.isEmpty ? nil : .specific(activitySelection.categoryTokens)
        store.shield.webDomains = activitySelection.webDomainTokens.isEmpty ? nil : activitySelection.webDomainTokens
        
        saveSelection()
    }
    
    func deactivateShields() {
        UserDefaults.standard.set(false, forKey: webFilterKey)
        store.webContent.blockedByFilter = nil
        store.shield.applications = nil
        store.shield.applicationCategories = nil
        store.shield.webDomains = nil
        self.isWebFilterActive = false
    }
    
    private func saveSelection() {
        if let encoded = try? JSONEncoder().encode(activitySelection) {
            UserDefaults.standard.set(encoded, forKey: selectionKey)
        }
    }
    
    private func loadSavedSelection() {
        if let data = UserDefaults.standard.data(forKey: selectionKey),
           let decoded = try? JSONDecoder().decode(FamilyActivitySelection.self, from: data) {
            self.activitySelection = decoded
        }
    }
}
