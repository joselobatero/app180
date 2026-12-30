import SwiftUI
import FirebaseCore
import FirebaseAuth

@main
struct App180App: App {
    @StateObject private var authService = AuthenticationService()
    @StateObject private var firestoreService = FirestoreService()
    @StateObject private var gamification = GamificationManager()
    @StateObject private var storeKit = StoreKitManager()
    @StateObject private var screenTime = ScreenTimeManager()
    @StateObject private var safariBlocker = SafariBlockerManager()
    @StateObject private var themeManager = ThemeManager()
    
    init() {
        FirebaseApp.configure()
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(authService)
                .environmentObject(firestoreService)
                .environmentObject(gamification)
                .environmentObject(storeKit)
                .environmentObject(screenTime)
                .environmentObject(safariBlocker)
                .environmentObject(themeManager)
                .preferredColorScheme(themeManager.isDarkMode ? .dark : .light)
        }
    }
}

struct ContentView: View {
    @EnvironmentObject var authService: AuthenticationService
    @EnvironmentObject var firestoreService: FirestoreService
    @EnvironmentObject var gamification: GamificationManager
    @EnvironmentObject var storeKit: StoreKitManager
    @EnvironmentObject var screenTime: ScreenTimeManager
    @EnvironmentObject var themeManager: ThemeManager
    
    @State private var hasCompletedOnboarding: Bool = false
    @State private var paywallDismissed: Bool = false
    @State private var openSOSFromDeepLink: Bool = false
    
    var body: some View {
        Group {
            if authService.isAuthenticated {
                let hasAccess = storeKit.isSubscribed || authService.isWhitelistedTester || paywallDismissed
                
                if hasAccess {
                    MainTabView(
                        authService: authService,
                        firestoreService: firestoreService,
                        gamification: gamification,
                        storeKit: storeKit,
                        externalShowSOS: $openSOSFromDeepLink
                    )
                } else {
                    PaywallView(
                        storeKit: storeKit,
                        onDismiss: {
                            paywallDismissed = true
                        },
                        onSignOut: {
                            paywallDismissed = false
                            authService.signOut()
                        }
                    )
                }
            } else {
                OnboardingView(
                    authService: authService,
                    firestoreService: firestoreService,
                    screenTime: screenTime
                ) {
                    hasCompletedOnboarding = true
                }
            }
        }
        .onOpenURL { url in
            if url.scheme == "app180" {
                paywallDismissed = true
                openSOSFromDeepLink = true
            }
        }
        .task {
            if authService.isAuthenticated {
                _ = await firestoreService.loadProfile()
            }
        }
    }
}
