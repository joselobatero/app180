import SwiftUI

struct SOSView: View {
    @ObservedObject var firestoreService: FirestoreService
    var onDismiss: () -> Void
    
    @AppStorage("mainPurpose") private var mainPurpose: String = ""
    @AppStorage("personalCommitments") private var commitmentsString: String = ""
    
    @State private var remainingSeconds: Int = 60
    @State private var breathingText = "Inhala profundamente..."
    @State private var scale: CGFloat = 1.0
    @State private var selectedVerseIndex = 0
    
    let countdownTimer = Timer.publish(every: 1, on: .main, in: .common).autoconnect()
    
    private var firstCommitment: String {
        commitmentsString.split(separator: "|").map(String.init).first(where: { !$0.trimmingCharacters(in: .whitespaces).isEmpty })
            ?? "Elijo proteger mi mente, mi corazón y mis relaciones. Hoy camino en libertad."
    }
    
    var body: some View {
        ZStack {
            App180Colors.darkBackground.ignoresSafeArea()
            
            RadialGradient(
                gradient: Gradient(colors: [App180Colors.accentRed.opacity(0.32), Color.clear]),
                center: .top,
                startRadius: 20,
                endRadius: 420
            )
            .ignoresSafeArea()
            
            ScrollView {
                VStack(spacing: 20) {
                    // Header de Emergencia
                    HStack {
                        Spacer()
                        Button(action: onDismiss) {
                            Image(systemName: "xmark.circle.fill")
                                .font(.system(size: 28))
                                .foregroundColor(App180Colors.textMuted)
                        }
                    }
                    .padding(.top, 14)
                    
                    VStack(spacing: 8) {
                        Image(systemName: "shield.lefthalf.filled")
                            .font(.system(size: 44))
                            .foregroundColor(App180Colors.accentRed)
                        
                        Text("ESCUDO Y RESCATE 180")
                            .font(.system(size: 22, weight: .black))
                            .foregroundColor(.white)
                            .tracking(1.4)
                        
                        Text("Detén la mirada. Suelta la pantalla. Dios está contigo en este segundo exacto.")
                            .font(.system(size: 14))
                            .multilineTextAlignment(.center)
                            .foregroundColor(Color(white: 0.78))
                            .padding(.horizontal, 16)
                    }
                    
                    // Contador Regresivo de 60s + Respiración Guiada
                    VStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .stroke(App180Colors.accentRed.opacity(0.35), lineWidth: 5)
                                .frame(width: 156, height: 156)
                            
                            Circle()
                                .fill(App180Colors.accentRed.opacity(0.22))
                                .frame(width: 136, height: 136)
                                .scaleEffect(scale)
                                .animation(.easeInOut(duration: 4).repeatForever(autoreverses: true), value: scale)
                            
                            VStack(spacing: 4) {
                                Text(remainingSeconds > 0 ? "\(remainingSeconds)s" : "✓")
                                    .font(.system(size: 36, weight: .black))
                                    .foregroundColor(.white)
                                Text(remainingSeconds > 0 ? breathingText : "¡Superaste el pico!")
                                    .font(.system(size: 11, weight: .bold))
                                    .multilineTextAlignment(.center)
                                    .foregroundColor(Color(white: 0.9))
                                    .frame(width: 110)
                            }
                        }
                        .padding(.vertical, 6)
                        .onAppear {
                            scale = 1.2
                        }
                        .onReceive(countdownTimer) { _ in
                            if remainingSeconds > 0 {
                                remainingSeconds -= 1
                                let phase = (60 - remainingSeconds) / 4 % 3
                                if phase == 0 {
                                    breathingText = "Inhala profundo..."
                                } else if phase == 1 {
                                    breathingText = "Sostén el aire..."
                                } else {
                                    breathingText = "Exhala con calma..."
                                }
                            }
                        }
                    }
                    
                    // Mi Propósito y Compromiso Personal
                    VStack(alignment: .leading, spacing: 8) {
                        Label("Tu Propósito y Compromiso", systemImage: "checkmark.seal.fill")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(App180Colors.accentGreen)
                        
                        if !mainPurpose.isEmpty {
                            Text("«\(mainPurpose)»")
                                .font(.system(size: 15, weight: .semibold))
                                .italic()
                                .foregroundColor(.white)
                        }
                        
                        Text(firstCommitment)
                            .font(.system(size: 13))
                            .foregroundColor(Color(white: 0.82))
                            .lineSpacing(3)
                    }
                    .padding(16)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(App180Colors.accentGreen.opacity(0.14))
                    .overlay(RoundedRectangle(cornerRadius: 16).stroke(App180Colors.accentGreen.opacity(0.4), lineWidth: 1))
                    .cornerRadius(16)
                    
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
                            .background(Color(red: 0.15, green: 0.68, blue: 0.38))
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
                            .foregroundColor(.white)
                            .lineSpacing(4)
                        
                        Divider().background(App180Colors.cardLight)
                        
                        Text(text.commentary)
                            .font(.system(size: 13))
                            .foregroundColor(Color(white: 0.75))
                            .lineSpacing(3)
                    }
                    .padding(18)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // Botón de Salir
                    Button(action: onDismiss) {
                        Text("He vencido este momento, volver")
                            .font(.system(size: 15, weight: .bold))
                            .foregroundColor(.white)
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
