import SwiftUI

struct MainTabView: View {
    @ObservedObject var authService: AuthenticationService
    @ObservedObject var firestoreService: FirestoreService
    @ObservedObject var gamification: GamificationManager
    @ObservedObject var storeKit: StoreKitManager
    @EnvironmentObject var themeManager: ThemeManager
    
    @State private var selectedTab = 0
    @State private var showingSOS = false
    @State private var showingDevotional = false
    
    var body: some View {
        ZStack {
            TabView(selection: $selectedTab) {
                // Tab 1: Dashboard
                DashboardView(
                    authService: authService,
                    firestoreService: firestoreService,
                    gamification: gamification,
                    onSOS: { showingSOS = true },
                    onReadDevotional: { showingDevotional = true }
                )
                .tabItem {
                    Label("Inicio", systemImage: "house.fill")
                }
                .tag(0)
                
                // Tab 2: Devocional
                DevotionalView(gamification: gamification, onDismiss: { selectedTab = 0 })
                    .tabItem {
                        Label("Devocional", systemImage: "book.fill")
                    }
                    .tag(1)
                
                // Tab 3: Perfil y Ajustes
                ProfileSettingsView(
                    authService: authService,
                    firestoreService: firestoreService,
                    gamification: gamification
                )
                .tabItem {
                    Label("Perfil", systemImage: "person.crop.circle.fill")
                }
                .tag(2)
            }
            .tint(App180Colors.accentGreen)
        }
        .fullScreenCover(isPresented: $showingSOS) {
            SOSView(firestoreService: firestoreService) {
                showingSOS = false
            }
        }
        .sheet(isPresented: $showingDevotional) {
            DevotionalView(gamification: gamification) {
                showingDevotional = false
            }
            .preferredColorScheme(themeManager.isDarkMode ? .dark : .light)
        }
    }
}

struct ProfileSettingsView: View {
    @ObservedObject var authService: AuthenticationService
    @ObservedObject var firestoreService: FirestoreService
    @ObservedObject var gamification: GamificationManager
    @EnvironmentObject var themeManager: ThemeManager
    
    var body: some View {
        NavigationView {
            List {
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
        }
    }
}
