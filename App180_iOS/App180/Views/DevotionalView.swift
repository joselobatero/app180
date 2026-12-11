import SwiftUI

struct DevotionalView: View {
    @ObservedObject var gamification: GamificationManager
    var onDismiss: () -> Void
    
    @State private var hasCompleted = false
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                // Header
                HStack {
                    Button(action: onDismiss) {
                        Image(systemName: "chevron.left")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(App180Colors.textLight)
                    }
                    Spacer()
                    Text("Devocional Diario")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(App180Colors.textLight)
                    Spacer()
                    // Dummy space to center title
                    Image(systemName: "chevron.left").opacity(0)
                }
                .padding(.top, 16)
                
                // Imagen o Banner temático
                ZStack(alignment: .bottomLeading) {
                    RoundedRectangle(cornerRadius: 20)
                        .fill(
                            LinearGradient(
                                colors: [Color(red: 0.1, green: 0.25, blue: 0.2), App180Colors.cardBackground],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            )
                        )
                        .frame(height: 180)
                    
                    VStack(alignment: .leading, spacing: 6) {
                        Text("Día de Victoria")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(App180Colors.accentGreen)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 4)
                            .background(App180Colors.accentGreen.opacity(0.2))
                            .cornerRadius(8)
                        
                        Text("Ojos Puros en un Mundo Ciego")
                            .font(.system(size: 22, weight: .bold))
                            .foregroundColor(App180Colors.textLight)
                    }
                    .padding(20)
                }
                
                // Pasaje Bíblico
                VStack(alignment: .leading, spacing: 10) {
                    Text("Lectura Bíblica")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(App180Colors.accentBlue)
                    
                    Text("«Hice pacto con mis ojos; ¿cómo, pues, había yo de mirar a una virgen?»")
                        .font(.system(size: 16, weight: .medium))
                        .italic()
                        .foregroundColor(App180Colors.textLight)
                    
                    Text("— Job 31:1 (RVR1960)")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundColor(App180Colors.textMuted)
                }
                .padding(20)
                .background(App180Colors.cardBackground)
                .cornerRadius(18)
                
                // Reflexión del Día
                VStack(alignment: .leading, spacing: 12) {
                    Text("Reflexión")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(App180Colors.textLight)
                    
                    Text("La batalla por la pureza no comienza en el cuerpo, sino en la mirada. El cerebro procesa una imagen erótica en menos de 100 milisegundos, liberando dopamina antes de que tengamos tiempo de razonar.\n\nJob entendió este principio biológico y espiritual milenios atrás: no esperes a sentir el deseo para decidir qué hacer; haz un pacto previo con tus ojos. Decidir no mirar una segunda vez te ahorra la guerra contra la tentación.")
                        .font(.system(size: 14))
                        .lineSpacing(5)
                        .foregroundColor(App180Colors.textLight.opacity(0.85))
                }
                .padding(20)
                .background(App180Colors.cardBackground)
                .cornerRadius(18)
                
                // Oración Final
                VStack(alignment: .leading, spacing: 10) {
                    Text("Oración del Día")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(App180Colors.accentOrange)
                    
                    Text("«Señor, hoy renuevo el pacto con mis ojos. Purifica mis pensamientos y ayúdame a ver a cada persona como Tu creación sagrada y no como un objeto de consumo. En el nombre de Jesús, amén.»")
                        .font(.system(size: 14))
                        .italic()
                        .foregroundColor(App180Colors.textLight)
                        .lineSpacing(4)
                }
                .padding(20)
                .background(App180Colors.cardBackground)
                .cornerRadius(18)
                
                // Botón Completar
                Button(action: {
                    gamification.setDevotionalCompletedToday()
                    hasCompleted = true
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
                        onDismiss()
                    }
                }) {
                    HStack(spacing: 8) {
                        Image(systemName: "checkmark.seal.fill")
                        Text(hasCompleted || gamification.isDevotionalCompletedToday() ? "¡Completado! (+50 XP)" : "He meditado en esto (+50 XP)")
                            .font(.system(size: 16, weight: .bold))
                    }
                    .foregroundColor(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                    .background(hasCompleted || gamification.isDevotionalCompletedToday() ? App180Colors.cardLight : App180Colors.accentGreen)
                    .cornerRadius(16)
                }
                .disabled(hasCompleted || gamification.isDevotionalCompletedToday())
                .padding(.bottom, 20)
            }
            .padding(.horizontal, 20)
        }
        .background(App180Colors.darkBackground.ignoresSafeArea())
    }
}
