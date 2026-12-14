import SwiftUI

struct SOSView: View {
    @ObservedObject var firestoreService: FirestoreService
    var onDismiss: () -> Void
    
    @State private var breathingText = "Inhala profundamente..."
    @State private var scale: CGFloat = 1.0
    @State private var selectedVerseIndex = 0
    
    let timer = Timer.publish(every: 4, on: .main, in: .common).autoconnect()
    
    var body: some View {
        ZStack {
            // Fondo oscuro protector con aura de alerta roja suave
            App180Colors.darkBackground.ignoresSafeArea()
            
            RadialGradient(
                gradient: Gradient(colors: [App180Colors.accentRed.opacity(0.25), Color.clear]),
                center: .top,
                startRadius: 20,
                endRadius: 400
            )
            .ignoresSafeArea()
            
            ScrollView {
                VStack(spacing: 24) {
                    // Header de Emergencia
                    HStack {
                        Spacer()
                        Button(action: onDismiss) {
                            Image(systemName: "xmark.circle.fill")
                                .font(.system(size: 28))
                                .foregroundColor(App180Colors.textMuted)
                        }
                    }
                    .padding(.top, 16)
                    
                    VStack(spacing: 8) {
                        Image(systemName: "shield.lefthalf.filled")
                            .font(.system(size: 44))
                            .foregroundColor(App180Colors.accentRed)
                        
                        Text("SALA DE RESCATE 180")
                            .font(.system(size: 22, weight: .black))
                            .foregroundColor(App180Colors.textLight)
                            .tracking(1.5)
                        
                        Text("Detén la mirada. Suelta la pantalla. Dios está contigo en este segundo exacto.")
                            .font(.system(size: 14))
                            .multilineTextAlignment(.center)
                            .foregroundColor(App180Colors.textMuted)
                            .padding(.horizontal, 20)
                    }
                    
                    // Círculo de Respiración Guiada
                    VStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .stroke(App180Colors.accentRed.opacity(0.3), lineWidth: 4)
                                .frame(width: 150, height: 150)
                            
                            Circle()
                                .fill(App180Colors.accentRed.opacity(0.2))
                                .frame(width: 130, height: 130)
                                .scaleEffect(scale)
                                .animation(.easeInOut(duration: 4).repeatForever(autoreverses: true), value: scale)
                            
                            Text(breathingText)
                                .font(.system(size: 13, weight: .bold))
                                .multilineTextAlignment(.center)
                                .foregroundColor(.white)
                                .frame(width: 100)
                        }
                        .padding(.vertical, 10)
                        .onAppear {
                            scale = 1.25
                        }
                        .onReceive(timer) { _ in
                            if breathingText == "Inhala profundamente..." {
                                breathingText = "Sostén el aire..."
                            } else if breathingText == "Sostén el aire..." {
                                breathingText = "Exhala con calma..."
                            } else {
                                breathingText = "Inhala profundamente..."
                            }
                        }
                    }
                    
                    // Botón de WhatsApp al Compañero de Batalla
                    if let phone = firestoreService.userProfile?.accountabilityPartnerPhone, !phone.isEmpty {
                        Button(action: {
                            let cleanPhone = phone.replacingOccurrences(of: "[^0-9]", with: "", options: .regularExpression)
                            let msg = "Hola, estoy experimentando una fuerte tentación y acabo de activar el botón de SOS en la app 180. Por favor ora por mí y escríbeme."
                            if let encoded = msg.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed),
                               let url = URL(string: "https://api.whatsapp.com/send?phone=\(cleanPhone)&text=\(encoded)") {
                                UIApplication.shared.open(url)
                            }
                        }) {
                            HStack(spacing: 12) {
                                Image(systemName: "message.fill")
                                    .font(.system(size: 18))
                                Text("Pedir auxilio a mi compañero (WhatsApp)")
                                    .font(.system(size: 15, weight: .bold))
                            }
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 16)
                            .background(Color(red: 0.15, green: 0.68, blue: 0.38)) // WhatsApp Green
                            .cornerRadius(16)
                        }
                    }
                    
                    // Promesa Bíblica de Escape
                    let text = BibleContent.rescueTexts[selectedVerseIndex % BibleContent.rescueTexts.count]
                    VStack(alignment: .leading, spacing: 12) {
                        HStack {
                            Text(text.reference)
                                .font(.system(size: 13, weight: .bold))
                                .foregroundColor(App180Colors.accentOrange)
                            Spacer()
                            Button("Siguiente promesa →") {
                                selectedVerseIndex += 1
                            }
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundColor(App180Colors.accentBlue)
                        }
                        
                        Text("«\(text.passage)»")
                            .font(.system(size: 14))
                            .italic()
                            .foregroundColor(App180Colors.textLight)
                            .lineSpacing(4)
                        
                        Divider().background(App180Colors.cardLight)
                        
                        Text(text.commentary)
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                            .lineSpacing(3)
                    }
                    .padding(20)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(20)
                    
                    // Botón de Salir
                    Button(action: onDismiss) {
                        Text("He vencido este momento, volver")
                            .font(.system(size: 15, weight: .bold))
                            .foregroundColor(App180Colors.textLight)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .background(App180Colors.cardLight)
                            .cornerRadius(16)
                    }
                    .padding(.bottom, 20)
                }
                .padding(.horizontal, 20)
            }
        }
        .preferredColorScheme(.dark)
    }
}
