import SwiftUI
import FamilyControls

struct ProtectionSettingsView: View {
    @ObservedObject var safariBlocker: SafariBlockerManager
    @ObservedObject var screenTime: ScreenTimeManager
    @Environment(\.scenePhase) private var scenePhase
    @Environment(\.dismiss) private var dismiss
    
    @State private var showingActivityPicker = false
    @State private var isActivating = false
    
    private var isFullyProtected: Bool {
        screenTime.isWebFilterActive
    }
    
    var body: some View {
        NavigationView {
            ScrollView {
                VStack(alignment: .leading, spacing: 18) {
                    // Cabecera de Estado General
                    HStack(spacing: 14) {
                        ZStack {
                            Circle()
                                .fill((isFullyProtected ? App180Colors.accentGreen : App180Colors.accentOrange).opacity(0.18))
                                .frame(width: 52, height: 52)
                            Image(systemName: isFullyProtected ? "checkmark.shield.fill" : "exclamationmark.shield.fill")
                                .font(.system(size: 26))
                                .foregroundColor(isFullyProtected ? App180Colors.accentGreen : App180Colors.accentOrange)
                        }
                        
                        VStack(alignment: .leading, spacing: 4) {
                            Text(isFullyProtected ? "Escudo Total 180 Activo" : "Activa tus 2 Escudos (En Orden)")
                                .font(.system(size: 18, weight: .bold))
                                .foregroundColor(App180Colors.textLight)
                            Text(isFullyProtected
                                 ? "Bloqueo global activo en Safari, Chrome y apps protegidas."
                                 : "Activa primero el Paso 1 (Safari) y luego el Paso 2 (Escudo Global).")
                                .font(.system(size: 13))
                                .foregroundColor(App180Colors.textMuted)
                        }
                    }
                    .padding(18)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // PASO 1 (PRIMERO!): 180 Escudo Web en Safari
                    // IMPORTANTE: Se activa ANTES que Family Controls porque Apple bloquea la edición de extensiones una vez activo el filtro global.
                    VStack(alignment: .leading, spacing: 14) {
                        HStack {
                            Label("Paso 1: Escudo al Tipear (Safari)", systemImage: "keyboard.badge.eye")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(App180Colors.accentRed)
                            Spacer()
                            Text("PRIMERO")
                                .font(.system(size: 10, weight: .black))
                                .foregroundColor(.white)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 4)
                                .background(App180Colors.accentRed)
                                .cornerRadius(8)
                        }
                        
                        Text("Detecta al instante cuando tipeas o buscas términos explícitos o dibujos/cómics +18 en Google o Safari, y muestra la Pantalla Roja 180 con contador de 60s, versículo, compromiso y botón directo a la Sala de Rescate.")
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                            .lineSpacing(3)
                        
                        if screenTime.isWebFilterActive {
                            VStack(alignment: .leading, spacing: 8) {
                                Text("⚠️ Si Apple no te deja activar la extensión en Ajustes porque el Paso 2 ya está encendido, toca abajo «Pausar Paso 2 un momento», activa la extensión en Safari y vuelve a encender el Paso 2.")
                                    .font(.system(size: 12))
                                    .foregroundColor(App180Colors.accentOrange)
                                
                                Button(action: {
                                    screenTime.deactivateShields()
                                }) {
                                    Text("Pausar Paso 2 para configurar Safari")
                                        .font(.system(size: 13, weight: .bold))
                                        .foregroundColor(App180Colors.accentOrange)
                                        .frame(maxWidth: .infinity)
                                        .padding(.vertical, 10)
                                        .background(App180Colors.accentOrange.opacity(0.14))
                                        .cornerRadius(10)
                                }
                            }
                        }
                        
                        VStack(alignment: .leading, spacing: 8) {
                            StepGuideRow(number: "1", text: "Toca «Abrir Ajustes» → atrás (<) → Safari → Extensiones → «180 Escudo Web».")
                            StepGuideRow(number: "2", text: "Enciende «Permitir extensión» y «Permitir en navegación privada».")
                            StepGuideRow(number: "3", text: "MUY IMPORTANTE: abajo en Permisos → «Otros sitios web» → elige «Permitir» (si queda en Preguntar, no se activará en Google).")
                        }
                        .padding(12)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(App180Colors.cardLight.opacity(0.4))
                        .cornerRadius(12)
                        
                        Button(action: {
                            if let url = URL(string: UIApplication.openSettingsURLString) {
                                UIApplication.shared.open(url)
                            }
                        }) {
                            HStack {
                                Image(systemName: "gearshape.fill")
                                Text("Abrir Ajustes para Paso 1")
                                    .fontWeight(.bold)
                            }
                            .font(.system(size: 14))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 13)
                            .background(App180Colors.accentRed)
                            .cornerRadius(12)
                        }
                    }
                    .padding(18)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // PASO 2 (DESPUÉS!): Escudo Total 180 (Apple Family Controls / Screen Time)
                    VStack(alignment: .leading, spacing: 14) {
                        HStack {
                            Label("Paso 2: Escudo Total 180 (Global)", systemImage: "lock.shield.fill")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(App180Colors.accentGreen)
                            Spacer()
                            Text(screenTime.isWebFilterActive ? "ACTIVO ✓" : "DESPUÉS")
                                .font(.system(size: 10, weight: .black))
                                .foregroundColor(.white)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 4)
                                .background(screenTime.isWebFilterActive ? App180Colors.accentGreen : App180Colors.accentOrange)
                                .cornerRadius(8)
                        }
                        
                        Text("Activa el bloqueo oficial de Apple en TODO tu iPhone: filtra sitios adultos y dibujos/cómics +18 en Safari, Chrome y cualquier app, y levanta el Escudo Rojo 180 sobre las apps de riesgo que elijas.")
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                            .lineSpacing(3)
                        
                        if let err = screenTime.lastError {
                            Text(err)
                                .font(.system(size: 12))
                                .foregroundColor(App180Colors.accentRed)
                        }
                        
                        if !screenTime.isAuthorized || !screenTime.isWebFilterActive {
                            Button(action: {
                                isActivating = true
                                Task {
                                    _ = await screenTime.requestAuthorizationAndActivate()
                                    isActivating = false
                                }
                            }) {
                                HStack {
                                    if isActivating {
                                        ProgressView().tint(.white)
                                    } else {
                                        Image(systemName: "checkmark.shield.fill")
                                        Text("Activar Escudo Total 180 (1 toque)")
                                            .fontWeight(.bold)
                                    }
                                }
                                .font(.system(size: 15))
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 14)
                                .background(App180Colors.accentGreen)
                                .cornerRadius(12)
                            }
                            .disabled(isActivating)
                        } else {
                            Button(action: { showingActivityPicker = true }) {
                                HStack {
                                    Image(systemName: "apps.iphone")
                                    Text(screenTime.protectedItemsCount > 0
                                         ? "Apps y Sitios Protegidos (\(screenTime.protectedItemsCount)) • Editar"
                                         : "Elegir Apps de Riesgo a Bloquear (Chrome, X, Reddit)")
                                        .fontWeight(.bold)
                                }
                                .font(.system(size: 14))
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 14)
                                .background(App180Colors.accentBlue)
                                .cornerRadius(12)
                            }
                            
                            Text("✓ Filtro global de Apple + 50 sitios y cómics +18 activo en Safari, Chrome y todas las apps.")
                                .font(.system(size: 12, weight: .medium))
                                .foregroundColor(App180Colors.accentGreen)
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
            .familyActivityPicker(isPresented: $showingActivityPicker, selection: $screenTime.activitySelection)
            .onChange(of: screenTime.activitySelection) { _ in
                screenTime.applyShields()
            }
            .onAppear {
                screenTime.checkStatus()
            }
            .onChange(of: scenePhase) { newPhase in
                if newPhase == .active {
                    screenTime.checkStatus()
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
