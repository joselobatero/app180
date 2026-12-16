import SwiftUI

struct ProtectionSettingsView: View {
    @ObservedObject var safariBlocker: SafariBlockerManager
    @ObservedObject var screenTime: ScreenTimeManager
    @Environment(\.scenePhase) private var scenePhase
    @Environment(\.dismiss) private var dismiss
    
    @State private var screenTimeMessage: String? = nil
    
    var body: some View {
        NavigationView {
            ScrollView {
                VStack(alignment: .leading, spacing: 18) {
                    // Cabecera de Estado General
                    HStack(spacing: 14) {
                        ZStack {
                            Circle()
                                .fill((safariBlocker.isBlockerEnabled ? App180Colors.accentGreen : App180Colors.accentOrange).opacity(0.18))
                                .frame(width: 52, height: 52)
                            Image(systemName: safariBlocker.isBlockerEnabled ? "checkmark.shield.fill" : "exclamationmark.shield.fill")
                                .font(.system(size: 26))
                                .foregroundColor(safariBlocker.isBlockerEnabled ? App180Colors.accentGreen : App180Colors.accentOrange)
                        }
                        
                        VStack(alignment: .leading, spacing: 4) {
                            Text(safariBlocker.isBlockerEnabled ? "Protección Web Activa" : "Protección Pendiente")
                                .font(.system(size: 18, weight: .bold))
                                .foregroundColor(App180Colors.textLight)
                            Text(safariBlocker.isBlockerEnabled
                                 ? "180 Blocker está protegiendo tu navegación en Safari."
                                 : "Activa los permisos abajo para bloquear sitios para adultos en tu iPhone.")
                                .font(.system(size: 13))
                                .foregroundColor(App180Colors.textMuted)
                        }
                    }
                    .padding(18)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // CAPA 1: Safari Content Blocker (180 Blocker)
                    VStack(alignment: .leading, spacing: 14) {
                        HStack {
                            Label("1. Filtro Web en Safari (180 Blocker)", systemImage: "safari.fill")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(App180Colors.accentBlue)
                            Spacer()
                            Text(safariBlocker.isBlockerEnabled ? "ACTIVO" : "INACTIVO")
                                .font(.system(size: 11, weight: .black))
                                .foregroundColor(.white)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 4)
                                .background(safariBlocker.isBlockerEnabled ? App180Colors.accentGreen : App180Colors.accentOrange)
                                .cornerRadius(8)
                        }
                        
                        Text("Bloquea automáticamente sitios pornográficos y contenido adulto directamente en Safari sin leer tus contraseñas ni ralentizar tu iPhone.")
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                            .lineSpacing(3)
                        
                        VStack(alignment: .leading, spacing: 6) {
                            Text("Cómo activarlo en 15 segundos:")
                                .font(.system(size: 13, weight: .bold))
                                .foregroundColor(App180Colors.textLight)
                            Text("1. Toca «Abrir Ajustes» abajo.")
                            Text("2. Entra en Apps → Safari → Extensiones (o Bloqueadores de contenido).")
                            Text("3. Enciende el interruptor de «180 Blocker».")
                            Text("4. Vuelve aquí y verás el estado en verde ACTIVO.")
                        }
                        .font(.system(size: 13))
                        .foregroundColor(App180Colors.textMuted)
                        .padding(14)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(App180Colors.cardLight.opacity(0.45))
                        .cornerRadius(12)
                        
                        HStack(spacing: 10) {
                            Button(action: {
                                if let url = URL(string: UIApplication.openSettingsURLString) {
                                    UIApplication.shared.open(url)
                                }
                            }) {
                                HStack {
                                    Image(systemName: "gearshape.fill")
                                    Text("Abrir Ajustes")
                                        .fontWeight(.bold)
                                }
                                .font(.system(size: 14))
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 13)
                                .background(App180Colors.accentBlue)
                                .cornerRadius(12)
                            }
                            
                            Button(action: {
                                safariBlocker.refreshStatus()
                            }) {
                                HStack {
                                    Image(systemName: "arrow.clockwise")
                                    Text("Verificar")
                                        .fontWeight(.semibold)
                                }
                                .font(.system(size: 14))
                                .foregroundColor(App180Colors.textLight)
                                .padding(.horizontal, 16)
                                .padding(.vertical, 13)
                                .background(App180Colors.cardLight)
                                .cornerRadius(12)
                            }
                        }
                    }
                    .padding(18)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // CAPA 2: Restricción Nativa de Apple (protege Safari, Chrome y todas las apps)
                    VStack(alignment: .leading, spacing: 12) {
                        Label("2. Bloqueo Global en Todo el iPhone (Safari, Chrome y Apps)", systemImage: "lock.shield.fill")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(App180Colors.accentGreen)
                        
                        Text("En iOS, Apple no permite que una app externa intercepte otros navegadores como Chrome. Para bloquear contenido adulto en TODO tu iPhone de forma permanente, activa el filtro nativo de Apple:")
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                            .lineSpacing(3)
                        
                        VStack(alignment: .leading, spacing: 6) {
                            Text("1. Ve a Ajustes → Tiempo en pantalla.")
                            Text("2. Toca «Restricciones de contenido y privacidad» y actívalo.")
                            Text("3. Entra en «App Store, contenido web y juegos» → «Contenido web».")
                            Text("4. Selecciona «Limitar sitios web para adultos».")
                            Text("5. Opcional: Pide a tu Compañero de Batalla que ponga el código de Tiempo en pantalla.")
                        }
                        .font(.system(size: 13))
                        .foregroundColor(App180Colors.textMuted)
                        .padding(14)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(App180Colors.cardLight.opacity(0.45))
                        .cornerRadius(12)
                    }
                    .padding(18)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // CAPA 3: Screen Time API (FamilyControls)
                    VStack(alignment: .leading, spacing: 12) {
                        HStack {
                            Label("3. Escudo Screen Time (Beta)", systemImage: "hourglass")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(App180Colors.accentOrange)
                            Spacer()
                            if screenTime.isAuthorized {
                                Text("ACTIVO")
                                    .font(.system(size: 11, weight: .black))
                                    .foregroundColor(.white)
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 4)
                                    .background(App180Colors.accentGreen)
                                    .cornerRadius(8)
                            }
                        }
                        
                        Text("Autoriza el permiso de Tiempo en Pantalla para habilitar el escudo nativo de aplicaciones.")
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                        
                        if let msg = screenTimeMessage {
                            Text(msg)
                                .font(.system(size: 12))
                                .foregroundColor(App180Colors.accentOrange)
                        }
                        
                        Button(action: {
                            Task {
                                let ok = await screenTime.requestAuthorization()
                                if ok {
                                    screenTime.activateShield()
                                    screenTimeMessage = "Permiso de Screen Time autorizado correctamente."
                                } else {
                                    screenTimeMessage = "Pendiente de habilitación de Apple Family Controls o rechazado por el usuario. Usa las Capas 1 y 2 para protección inmediata."
                                }
                            }
                        }) {
                            Text(screenTime.isAuthorized ? "Screen Time Autorizado ✓" : "Solicitar Permiso de Screen Time")
                                .font(.system(size: 14, weight: .bold))
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 13)
                                .background(screenTime.isAuthorized ? App180Colors.accentGreen : App180Colors.accentOrange)
                                .cornerRadius(12)
                        }
                    }
                    .padding(18)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    Spacer(minLength: 30)
                }
                .padding(20)
            }
            .background(App180Colors.darkBackground.ignoresSafeArea())
            .navigationTitle("Protección y Permisos")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Listo") { dismiss() }
                }
            }
            .onAppear {
                safariBlocker.refreshStatus()
                screenTime.checkStatus()
            }
            .onChange(of: scenePhase) { newPhase in
                if newPhase == .active {
                    safariBlocker.refreshStatus()
                    screenTime.checkStatus()
                }
            }
        }
    }
}
