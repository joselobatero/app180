import SwiftUI
import StoreKit

struct PaywallView: View {
    @ObservedObject var storeKit: StoreKitManager
    var onDismiss: () -> Void
    var onSignOut: (() -> Void)? = nil
    
    @State private var selectedPlan: Int = 1 // 0: Monthly, 1: Yearly
    
    var body: some View {
        ZStack {
            App180Colors.darkBackground.ignoresSafeArea()
            
            ScrollView {
                VStack(spacing: 24) {
                    // Header con cerrar si aplica
                    HStack {
                        Spacer()
                        Button(action: onDismiss) {
                            Image(systemName: "xmark.circle.fill")
                                .font(.system(size: 26))
                                .foregroundColor(App180Colors.textMuted)
                        }
                    }
                    .padding(.top, 16)
                    
                    // Logo y Título
                    VStack(spacing: 8) {
                        Image(systemName: "shield.checkered")
                            .font(.system(size: 48))
                            .foregroundColor(App180Colors.accentGreen)
                        
                        Text("Protección Total 180")
                            .font(.system(size: 26, weight: .bold))
                            .foregroundColor(App180Colors.textLight)
                        
                        Text("Acceso ilimitado al escudo de bloqueo, comunidad de apoyo y devocionales diarios.")
                            .font(.system(size: 14))
                            .multilineTextAlignment(.center)
                            .foregroundColor(App180Colors.textMuted)
                            .padding(.horizontal, 20)
                    }
                    
                    // Beneficios
                    VStack(alignment: .leading, spacing: 14) {
                        BenefitRow(icon: "shield.fill", color: App180Colors.accentGreen, title: "Escudo de Bloqueo Infranqueable", desc: "Filtrado automático de páginas para adultos en Safari y apps.")
                        BenefitRow(icon: "hands.sparkles.fill", color: App180Colors.accentBlue, title: "Botón SOS Inmediato", desc: "Alerta automática a tu compañero de batalla y sala de rescate.")
                        BenefitRow(icon: "flame.fill", color: App180Colors.accentOrange, title: "Contador de Racha y Gamificación", desc: "Seguimiento diario de libertad con niveles y recompensas.")
                        BenefitRow(icon: "book.fill", color: App180Colors.accentPurple, title: "Devocionales Bíblicos Guiados", desc: "Renovación mental diaria basada en principios de pureza.")
                    }
                    .padding(20)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(20)
                    
                    // Selector de Planes
                    VStack(spacing: 12) {
                        // Plan Anual (Destacado)
                        Button(action: { selectedPlan = 1 }) {
                            HStack {
                                VStack(alignment: .leading, spacing: 4) {
                                    HStack {
                                        Text("Plan Anual")
                                            .font(.system(size: 16, weight: .bold))
                                            .foregroundColor(App180Colors.textLight)
                                        Text("MEJOR VALOR")
                                            .font(.system(size: 10, weight: .black))
                                            .foregroundColor(.black)
                                            .padding(.horizontal, 6)
                                            .padding(.vertical, 2)
                                            .background(App180Colors.accentGreen)
                                            .cornerRadius(6)
                                    }
                                    Text("7 días gratis, luego $39.99 USD / año")
                                        .font(.system(size: 13))
                                        .foregroundColor(App180Colors.textMuted)
                                }
                                Spacer()
                                Image(systemName: selectedPlan == 1 ? "checkmark.circle.fill" : "circle")
                                    .font(.system(size: 22))
                                    .foregroundColor(selectedPlan == 1 ? App180Colors.accentGreen : App180Colors.textMuted)
                            }
                            .padding(16)
                            .background(selectedPlan == 1 ? App180Colors.accentGreen.opacity(0.12) : App180Colors.cardBackground)
                            .overlay(
                                RoundedRectangle(cornerRadius: 16)
                                    .stroke(selectedPlan == 1 ? App180Colors.accentGreen : Color.clear, lineWidth: 2)
                            )
                            .cornerRadius(16)
                        }
                        
                        // Plan Mensual
                        Button(action: { selectedPlan = 0 }) {
                            HStack {
                                VStack(alignment: .leading, spacing: 4) {
                                    Text("Plan Mensual")
                                        .font(.system(size: 16, weight: .bold))
                                        .foregroundColor(App180Colors.textLight)
                                    Text("$4.99 USD / mes")
                                        .font(.system(size: 13))
                                        .foregroundColor(App180Colors.textMuted)
                                }
                                Spacer()
                                Image(systemName: selectedPlan == 0 ? "checkmark.circle.fill" : "circle")
                                    .font(.system(size: 22))
                                    .foregroundColor(selectedPlan == 0 ? App180Colors.accentGreen : App180Colors.textMuted)
                            }
                            .padding(16)
                            .background(selectedPlan == 0 ? App180Colors.accentGreen.opacity(0.12) : App180Colors.cardBackground)
                            .overlay(
                                RoundedRectangle(cornerRadius: 16)
                                    .stroke(selectedPlan == 0 ? App180Colors.accentGreen : Color.clear, lineWidth: 2)
                            )
                            .cornerRadius(16)
                        }
                    }
                    
                    // Botón Continuar / Iniciar
                    Button(action: {
                        // Si hay productos de StoreKit cargados, procedemos a comprar
                        if let product = storeKit.subscriptions.first(where: {
                            selectedPlan == 1 ? $0.id.contains("yearly") : $0.id.contains("monthly")
                        }) {
                            Task {
                                let success = await storeKit.purchase(product)
                                if success {
                                    onDismiss()
                                }
                            }
                        } else {
                            // Mientras los productos no estén configurados en App Store Connect (TestFlight/evaluación), permitir continuar
                            onDismiss()
                        }
                    }) {
                        if storeKit.isLoading {
                            ProgressView().tint(.white)
                        } else {
                            Text(selectedPlan == 1 ? "Comenzar Prueba Gratuita de 7 Días" : "Suscribirme Ahora")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(.white)
                        }
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                    .background(App180Colors.accentGreen)
                    .cornerRadius(16)
                    .disabled(storeKit.isLoading)
                    
                    // Restaurar Compras y Enlaces Legales (Exigencia de Apple)
                    VStack(spacing: 10) {
                        Button("Restaurar compras anteriores") {
                            Task {
                                try? await AppStore.sync()
                                await storeKit.updateSubscriptionStatus()
                                if storeKit.isSubscribed {
                                    onDismiss()
                                }
                            }
                        }
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundColor(App180Colors.accentBlue)
                        
                        if let onSignOut = onSignOut {
                            Button("Cerrar sesión") {
                                onSignOut()
                            }
                            .font(.system(size: 12))
                            .foregroundColor(App180Colors.textMuted)
                        }
                        
                        HStack(spacing: 16) {
                            Link("Términos de Uso (EULA)", destination: URL(string: "https://www.apple.com/legal/internet-services/itunes/dev/stdeula/")!)
                            Text("•")
                            Link("Política de Privacidad", destination: URL(string: "https://docs.google.com/document/d/e/2PACX-1vQ5MIBgiWgWx8HyCLUkxjB-hAnyQkJt6breUSlfyFZEbugafFwo8blx6zYtXMwmoBUHUGk3BlVnAJ7U/pub")!)
                        }
                        .font(.system(size: 11))
                        .foregroundColor(App180Colors.textMuted)
                    }
                    .padding(.bottom, 24)
                }
                .padding(.horizontal, 20)
            }
        }
    }
}

struct BenefitRow: View {
    let icon: String
    let color: Color
    let title: String
    let desc: String
    
    var body: some View {
        HStack(alignment: .top, spacing: 14) {
            Image(systemName: icon)
                .font(.system(size: 18))
                .foregroundColor(color)
                .frame(width: 24, height: 24)
            
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(App180Colors.textLight)
                Text(desc)
                    .font(.system(size: 12))
                    .foregroundColor(App180Colors.textMuted)
            }
        }
    }
}
