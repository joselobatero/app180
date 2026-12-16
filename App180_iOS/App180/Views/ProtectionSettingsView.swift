import SwiftUI

struct ProtectionSettingsView: View {
    @ObservedObject var safariBlocker: SafariBlockerManager
    @ObservedObject var screenTime: ScreenTimeManager
    @Environment(\.scenePhase) private var scenePhase
    @Environment(\.dismiss) private var dismiss
    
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
                            Text(safariBlocker.isBlockerEnabled ? "Protección Safari Activa" : "Activa tu Protección en iPhone")
                                .font(.system(size: 18, weight: .bold))
                                .foregroundColor(App180Colors.textLight)
                            Text(safariBlocker.isBlockerEnabled
                                 ? "La extensión 180 está bloqueando sitios para adultos en Safari."
                                 : "Sigue estos 2 pasos simples para proteger tu iPhone.")
                                .font(.system(size: 13))
                                .foregroundColor(App180Colors.textMuted)
                        }
                    }
                    .padding(18)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // CAPA 1: Filtro Web en Safari (Extensión 180)
                    VStack(alignment: .leading, spacing: 14) {
                        HStack {
                            Label("Paso 1: Extensión 180 en Safari", systemImage: "safari.fill")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(App180Colors.accentBlue)
                            Spacer()
                            Text(safariBlocker.isBlockerEnabled ? "ACTIVO ✓" : "PENDIENTE")
                                .font(.system(size: 11, weight: .black))
                                .foregroundColor(.white)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 4)
                                .background(safariBlocker.isBlockerEnabled ? App180Colors.accentGreen : App180Colors.accentOrange)
                                .cornerRadius(8)
                        }
                        
                        Text("Oculta y bloquea automáticamente sitios pornográficos y contenido adulto cuando navegas en Safari (incluyendo navegación privada).")
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                            .lineSpacing(3)
                        
                        if !safariBlocker.reloadStatus.isEmpty {
                            Text(safariBlocker.reloadStatus)
                                .font(.system(size: 12, weight: .semibold))
                                .foregroundColor(safariBlocker.rulesLoadedOk ? App180Colors.accentGreen : App180Colors.accentRed)
                        }
                        
                        VStack(alignment: .leading, spacing: 10) {
                            StepGuideRow(number: "1", text: "Toca el botón azul «Abrir Ajustes» abajo.")
                            StepGuideRow(number: "2", text: "Si se abre la pantalla de «180», toca la flecha atrás (<) arriba a la izquierda para volver a la lista de Apps.")
                            StepGuideRow(number: "3", text: "Busca y toca «Safari» → luego entra en «Extensiones».")
                            StepGuideRow(number: "4", text: "Toca «180» y enciende AMBOS interruptores: «Permitir extensión» y «Permitir en navegación privada».")
                            StepGuideRow(number: "5", text: "Vuelve a esta app y verás el estado en verde ACTIVO ✓.")
                        }
                        .padding(14)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(App180Colors.cardLight.opacity(0.4))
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
                    
                    // CAPA 2: Bloqueo Global de Apple (protege Safari, Chrome y todas las apps)
                    VStack(alignment: .leading, spacing: 14) {
                        Label("Paso 2: Bloqueo Total en Todo el iPhone", systemImage: "lock.shield.fill")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(App180Colors.accentGreen)
                        
                        Text("Por políticas de Apple, las apps en iPhone no pueden controlar Chrome u otros navegadores. Para bloquear sitios para adultos en TODO tu iPhone (Safari, Chrome, Instagram, etc.), activa el escudo nativo de Apple en 30 segundos:")
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                            .lineSpacing(3)
                        
                        VStack(alignment: .leading, spacing: 10) {
                            StepGuideRow(number: "1", text: "Abre Ajustes de tu iPhone y toca «Tiempo en pantalla».")
                            StepGuideRow(number: "2", text: "Entra en «Restricciones de contenido y privacidad» y actívalo arriba.")
                            StepGuideRow(number: "3", text: "Toca «App Store, contenido web y juegos» → «Contenido web».")
                            StepGuideRow(number: "4", text: "Elige «Limitar sitios web para adultos».")
                            StepGuideRow(number: "5", text: "Consejo de oro: pídele a tu Compañero de Batalla que cree el código de Tiempo en pantalla para que no puedas desactivarlo en un momento débil.")
                        }
                        .padding(14)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(App180Colors.cardLight.opacity(0.4))
                        .cornerRadius(12)
                        
                        Button(action: {
                            if let url = URL(string: UIApplication.openSettingsURLString) {
                                UIApplication.shared.open(url)
                            }
                        }) {
                            HStack {
                                Image(systemName: "hand.raised.shield.fill")
                                Text("Ir a Ajustes para activar Paso 2")
                                    .fontWeight(.bold)
                            }
                            .font(.system(size: 14))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 13)
                            .background(App180Colors.accentGreen)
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
            }
            .onChange(of: scenePhase) { newPhase in
                if newPhase == .active {
                    safariBlocker.refreshStatus()
                }
            }
        }
    }
}

struct StepGuideRow: View {
    let number: String
    let text: String
    
    var body: some View {
        HStack(alignment: .top, spacing: 10) {
            Text(number)
                .font(.system(size: 12, weight: .bold))
                .foregroundColor(.white)
                .frame(width: 22, height: 22)
                .background(App180Colors.accentBlue)
                .clipShape(Circle())
            
            Text(text)
                .font(.system(size: 13))
                .foregroundColor(App180Colors.textLight)
                .fixedSize(horizontal: false, vertical: true)
        }
    }
}
