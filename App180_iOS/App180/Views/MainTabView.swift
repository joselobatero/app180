import SwiftUI

struct MainTabView: View {
    @ObservedObject var authService: AuthenticationService
    @ObservedObject var firestoreService: FirestoreService
    @ObservedObject var gamification: GamificationManager
    @ObservedObject var storeKit: StoreKitManager
    @Binding var externalShowSOS: Bool
    @EnvironmentObject var themeManager: ThemeManager
    @EnvironmentObject var safariBlocker: SafariBlockerManager
    @EnvironmentObject var screenTime: ScreenTimeManager
    
    @State private var selectedTab = 0
    @State private var showingSOS = false
    @State private var showingDevotional = false
    @State private var showingProtection = false
    
    var body: some View {
        ZStack {
            TabView(selection: $selectedTab) {
                // Tab 1: Inicio (Dashboard)
                DashboardView(
                    authService: authService,
                    firestoreService: firestoreService,
                    gamification: gamification,
                    onSOS: { showingSOS = true },
                    onReadDevotional: { showingDevotional = true },
                    onOpenProtection: { showingProtection = true }
                )
                .tabItem {
                    Label("Inicio", systemImage: "house.fill")
                }
                .tag(0)
                
                // Tab 2: Recursos
                ResourcesView(firestoreService: firestoreService)
                    .tabItem {
                        Label("Recursos", systemImage: "books.vertical.fill")
                    }
                    .tag(1)
                
                // Tab 3: Mi Proceso
                ProcessView()
                    .tabItem {
                        Label("Proceso", systemImage: "target")
                    }
                    .tag(2)
                
                // Tab 4: Comunidad
                CommunityView(firestoreService: firestoreService)
                    .tabItem {
                        Label("Comunidad", systemImage: "bubble.left.and.bubble.right.fill")
                    }
                    .tag(3)
                
                // Tab 5: Perfil y Ajustes
                ProfileSettingsView(
                    authService: authService,
                    firestoreService: firestoreService,
                    gamification: gamification,
                    onOpenProtection: { showingProtection = true }
                )
                .tabItem {
                    Label("Perfil", systemImage: "person.crop.circle.fill")
                }
                .tag(4)
            }
            .tint(App180Colors.accentGreen)
        }
        .fullScreenCover(isPresented: $showingSOS) {
            SOSView(firestoreService: firestoreService) {
                showingSOS = false
                externalShowSOS = false
            }
        }
        .onChange(of: externalShowSOS) { shouldOpen in
            if shouldOpen {
                showingSOS = true
            }
        }
        .sheet(isPresented: $showingDevotional) {
            DevotionalView(gamification: gamification) {
                showingDevotional = false
            }
            .preferredColorScheme(themeManager.isDarkMode ? .dark : .light)
        }
        .sheet(isPresented: $showingProtection) {
            ProtectionSettingsView(safariBlocker: safariBlocker, screenTime: screenTime)
                .preferredColorScheme(themeManager.isDarkMode ? .dark : .light)
        }
    }
}

struct ProfileSettingsView: View {
    @ObservedObject var authService: AuthenticationService
    @ObservedObject var firestoreService: FirestoreService
    @ObservedObject var gamification: GamificationManager
    @EnvironmentObject var themeManager: ThemeManager
    @EnvironmentObject var safariBlocker: SafariBlockerManager
    var onOpenProtection: () -> Void
    
    var body: some View {
        NavigationView {
            List {
                Section(header: Text("Protección y Permisos")) {
                    Button(action: onOpenProtection) {
                        HStack {
                            Image(systemName: safariBlocker.isBlockerEnabled ? "checkmark.shield.fill" : "exclamationmark.shield.fill")
                                .foregroundColor(safariBlocker.isBlockerEnabled ? App180Colors.accentGreen : App180Colors.accentOrange)
                            VStack(alignment: .leading, spacing: 2) {
                                Text("Escudo y Bloqueo Web")
                                    .foregroundColor(App180Colors.textLight)
                                    .fontWeight(.semibold)
                                Text(safariBlocker.isBlockerEnabled ? "180 Blocker Activo" : "Desactivado — Toca para activar")
                                    .font(.caption)
                                    .foregroundColor(safariBlocker.isBlockerEnabled ? App180Colors.accentGreen : App180Colors.accentOrange)
                            }
                            Spacer()
                            Image(systemName: "chevron.right")
                                .font(.caption)
                                .foregroundColor(App180Colors.textMuted)
                        }
                    }
                }
                
                Section(header: Text("Apariencia")) {
                    Toggle(isOn: $themeManager.isDarkMode) {
                        Label("Modo Oscuro", systemImage: themeManager.isDarkMode ? "moon.fill" : "sun.max.fill")
                    }
                    .tint(App180Colors.accentGreen)
                }

                Section(header: Text("Mi Cuenta")) {
                    HStack {
                        Text("Nombre")
                        Spacer()
                        Text(firestoreService.userProfile?.name ?? "Usuario")
                            .foregroundColor(App180Colors.textMuted)
                    }
                    HStack {
                        Text("Correo")
                        Spacer()
                        Text(authService.currentUser?.email ?? "")
                            .foregroundColor(App180Colors.textMuted)
                    }
                }
                
                Section(header: Text("Compañero de Batalla")) {
                    HStack {
                        Text("Teléfono")
                        Spacer()
                        Text(firestoreService.userProfile?.accountabilityPartnerPhone.isEmpty == false ? firestoreService.userProfile!.accountabilityPartnerPhone : "No asignado")
                            .foregroundColor(App180Colors.textMuted)
                    }
                }
                
                Section(header: Text("Progreso")) {
                    HStack {
                        Text("Racha limpia")
                        Spacer()
                        Text("\(gamification.streakDays) días")
                            .foregroundColor(App180Colors.accentGreen)
                            .fontWeight(.bold)
                    }
                    HStack {
                        Text("Nivel")
                        Spacer()
                        Text("Nivel \(gamification.level)")
                            .foregroundColor(App180Colors.accentBlue)
                    }
                    HStack {
                        Text("Puntos totales")
                        Spacer()
                        Text("\(gamification.points) XP")
                            .foregroundColor(App180Colors.accentOrange)
                    }
                }
                
                Section(header: Text("Suscripción")) {
                    Button(action: {
                        if let url = URL(string: "https://apps.apple.com/account/subscriptions") {
                            UIApplication.shared.open(url)
                        }
                    }) {
                        Label("Gestionar Suscripción en Apple", systemImage: "creditcard.fill")
                            .foregroundColor(App180Colors.accentBlue)
                    }
                }
                
                Section {
                    Button(role: .destructive, action: {
                        authService.signOut()
                    }) {
                        HStack {
                            Spacer()
                            Text("Cerrar Sesión")
                                .fontWeight(.bold)
                            Spacer()
                        }
                    }
                }
            }
            .navigationTitle("Mi Perfil")
            .onAppear {
                safariBlocker.refreshStatus()
            }
        }
    }
}
