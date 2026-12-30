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
                            Text(isFullyProtected ? "Escudo Total 180 Activo" : "Activa el Escudo Total 180")
                                .font(.system(size: 18, weight: .bold))
                                .foregroundColor(App180Colors.textLight)
                            Text(isFullyProtected
                                 ? "Bloqueo global activo en Safari, Chrome y apps protegidas."
                                 : "Activa el filtro oficial de Apple con 1 toque para proteger todo tu iPhone.")
                                .font(.system(size: 13))
                                .foregroundColor(App180Colors.textMuted)
                        }
                    }
                    .padding(18)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // CAPA 1 (PRINCIPAL): Escudo Total 180 (Apple Family Controls / Screen Time)
                    VStack(alignment: .leading, spacing: 14) {
                        HStack {
                            Label("1. Escudo Total 180 (Global)", systemImage: "lock.shield.fill")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(App180Colors.accentGreen)
                            Spacer()
                            Text(screenTime.isWebFilterActive ? "ACTIVO ✓" : "PENDIENTE")
                                .font(.system(size: 11, weight: .black))
                                .foregroundColor(.white)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 4)
                                .background(screenTime.isWebFilterActive ? App180Colors.accentGreen : App180Colors.accentOrange)
                                .cornerRadius(8)
                        }
                        
                        Text("Activa el bloqueo nativo de Apple en TODO tu iPhone: filtra sitios adultos y dibujos/cómics +18 en Safari, Chrome y cualquier navegador, y levanta el Escudo Rojo 180 sobre las apps de riesgo que elijas.")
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
                            // Ya está autorizado y activo: mostrar selector de apps/sitios
                            Button(action: { showingActivityPicker = true }) {
                                HStack {
                                    Image(systemName: "apps.iphone")
                                    Text(screenTime.protectedItemsCount > 0
                                         ? "Apps y Sitios Protegidos (\(screenTime.protectedItemsCount)) • Editar"
                                         : "Elegir Apps de Riesgo a Bloquear (ej. Chrome, X, Reddit)")
                                        .fontWeight(.bold)
                                }
                                .font(.system(size: 14))
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 14)
                                .background(App180Colors.accentBlue)
                                .cornerRadius(12)
                            }
                            
                            Text("✓ Filtro automático de contenido adulto + lista de sitios y cómics +18 activo en Safari, Chrome y todas las apps.")
                                .font(.system(size: 12, weight: .medium))
                                .foregroundColor(App180Colors.accentGreen)
                        }
                    }
                    .padding(18)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // CAPA 2: Escudo Web al Tipear y Buscar (Safari Web Extension con Contador, Versículo y Compromiso)
                    VStack(alignment: .leading, spacing: 14) {
                        HStack {
                            Label("2. Escudo al Tipear y Buscar (Safari)", systemImage: "keyboard.badge.eye")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(App180Colors.accentRed)
                            Spacer()
                            Text("RECOMENDADO")
                                .font(.system(size: 10, weight: .black))
                                .foregroundColor(.white)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 4)
                                .background(App180Colors.accentRed)
                                .cornerRadius(8)
                        }
                        
                        Text("Detecta al instante cuando tipeas o buscas términos explícitos o dibujos/cómics +18 en Google o Safari, y levanta la Pantalla Roja 180 con contador de 60s, versículo, tu compromiso y botón directo a la Sala de Rescate.")
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                            .lineSpacing(3)
                        
                        VStack(alignment: .leading, spacing: 8) {
                            StepGuideRow(number: "1", text: "Toca «Abrir Ajustes» → atrás (<) → Safari → Extensiones → «180 Escudo Web».")
                            StepGuideRow(number: "2", text: "Enciende «Permitir extensión» y «Permitir en navegación privada».")
                            StepGuideRow(number: "3", text: "Abajo en Permisos → «Otros sitios web» → selecciona «Permitir».")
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
                                Image(systemName: "shield.lefthalf.filled")
                                Text("Activar 180 Escudo Web en Ajustes")
                                    .fontWeight(.bold)
                            }
                            .font(.system(size: 14))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(App180Colors.accentRed)
                            .cornerRadius(12)
                        }
                    }
                    .padding(18)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // CAPA 3 (COMPLEMENTO): Extensión 180 Blocker en Safari
                    VStack(alignment: .leading, spacing: 14) {
                        HStack {
                            Label("3. Refuerzo Extra en Safari", systemImage: "safari.fill")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(App180Colors.accentBlue)
                            Spacer()
                            Text(safariBlocker.isBlockerEnabled ? "ACTIVO ✓" : "OPCIONAL")
                                .font(.system(size: 11, weight: .black))
                                .foregroundColor(.white)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 4)
                                .background(safariBlocker.isBlockerEnabled ? App180Colors.accentGreen : App180Colors.textMuted)
                                .cornerRadius(8)
                        }
                        
                        Text("Capa adicional que oculta páginas explícitas directamente en Safari y navegación privada.")
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                            .lineSpacing(3)
                        
                        if !safariBlocker.reloadStatus.isEmpty {
                            Text(safariBlocker.reloadStatus)
                                .font(.system(size: 12, weight: .semibold))
                                .foregroundColor(safariBlocker.rulesLoadedOk ? App180Colors.accentGreen : App180Colors.accentRed)
                        }
                        
                        if !safariBlocker.isBlockerEnabled {
                            VStack(alignment: .leading, spacing: 8) {
                                StepGuideRow(number: "1", text: "Toca «Abrir Ajustes» → atrás (<) → Safari → Extensiones → 180.")
                                StepGuideRow(number: "2", text: "Enciende «Permitir extensión» y «Permitir en navegación privada».")
                            }
                            .padding(12)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .background(App180Colors.cardLight.opacity(0.4))
                            .cornerRadius(12)
                        }
                        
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
                                .padding(.vertical, 12)
                                .background(App180Colors.accentBlue)
                                .cornerRadius(12)
                            }
                            
                            Button(action: {
                                safariBlocker.refreshStatus()
                                screenTime.checkStatus()
                            }) {
                                HStack {
                                    Image(systemName: "arrow.clockwise")
                                    Text("Verificar")
                                        .fontWeight(.semibold)
                                }
                                .font(.system(size: 14))
                                .foregroundColor(App180Colors.textLight)
                                .padding(.horizontal, 16)
                                .padding(.vertical, 12)
                                .background(App180Colors.cardLight)
                                .cornerRadius(12)
                            }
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
