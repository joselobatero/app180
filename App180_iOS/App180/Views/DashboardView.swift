import SwiftUI

struct DashboardView: View {
    @ObservedObject var authService: AuthenticationService
    @ObservedObject var firestoreService: FirestoreService
    @ObservedObject var gamification: GamificationManager
    @EnvironmentObject var safariBlocker: SafariBlockerManager
    @Environment(\.scenePhase) private var scenePhase
    
    var onSOS: () -> Void
    var onReadDevotional: () -> Void
    var onOpenProtection: () -> Void = {}
    
    @State private var showingAddCommitment = false
    @State private var newCommitmentTitle = ""
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                // Header Bar
                HStack {
                    HStack(spacing: 6) {
                        Image(systemName: "sparkles")
                            .foregroundColor(App180Colors.accentGreen)
                            .font(.system(size: 14))
                        Text("180 Santuario")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(App180Colors.accentGreen)
                    }
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .background(App180Colors.accentGreen.opacity(0.12))
                    .cornerRadius(12)
                    
                    Spacer()
                    
                    Button(action: onSOS) {
                        HStack(spacing: 6) {
                            Image(systemName: "shield.fill")
                            Text("SOS")
                                .fontWeight(.bold)
                        }
                        .font(.system(size: 14))
                        .foregroundColor(.white)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                        .background(App180Colors.accentRed)
                        .cornerRadius(20)
                        .shadow(color: App180Colors.accentRed.opacity(0.4), radius: 6, x: 0, y: 3)
                    }
                }
                .padding(.top, 10)
                
                // Greeting
                VStack(alignment: .leading, spacing: 4) {
                    Text("Buenos días, \(firestoreService.userProfile?.name.isEmpty == false ? firestoreService.userProfile!.name : "Guerrero")")
                        .font(.system(size: 26, weight: .bold))
                        .foregroundColor(App180Colors.textLight)
                    
                    Text("La gracia abunda hoy. Camina con calma.")
                        .font(.system(size: 14))
                        .foregroundColor(App180Colors.textMuted)
                }
                
                // Banner de Estado de Protección y Permisos
                Button(action: onOpenProtection) {
                    HStack(spacing: 14) {
                        ZStack {
                            RoundedRectangle(cornerRadius: 12)
                                .fill((safariBlocker.isBlockerEnabled ? App180Colors.accentGreen : App180Colors.accentOrange).opacity(0.2))
                                .frame(width: 44, height: 44)
                            Image(systemName: safariBlocker.isBlockerEnabled ? "checkmark.shield.fill" : "exclamationmark.shield.fill")
                                .font(.system(size: 20))
                                .foregroundColor(safariBlocker.isBlockerEnabled ? App180Colors.accentGreen : App180Colors.accentOrange)
                        }
                        
                        VStack(alignment: .leading, spacing: 2) {
                            Text(safariBlocker.isBlockerEnabled ? "Protección Web Activa" : "Activar Bloqueo y Permisos")
                                .font(.system(size: 15, weight: .bold))
                                .foregroundColor(App180Colors.textLight)
                            Text(safariBlocker.isBlockerEnabled
                                 ? "180 Blocker protegiendo Safari • Ver ajustes"
                                 : "Tu escudo web está desactivado. Toca aquí para configurarlo.")
                                .font(.system(size: 12))
                                .foregroundColor(App180Colors.textMuted)
                                .multilineTextAlignment(.leading)
                        }
                        
                        Spacer()
                        
                        Image(systemName: "chevron.right")
                            .font(.system(size: 14, weight: .semibold))
                            .foregroundColor(App180Colors.textMuted)
                    }
                    .padding(14)
                    .background(safariBlocker.isBlockerEnabled ? App180Colors.cardBackground : App180Colors.accentOrange.opacity(0.12))
                    .overlay(
                        RoundedRectangle(cornerRadius: 16)
                            .stroke(safariBlocker.isBlockerEnabled ? Color.clear : App180Colors.accentOrange.opacity(0.5), lineWidth: 1.5)
                    )
                    .cornerRadius(16)
                }
                
                // Stats Grid
                VStack(spacing: 12) {
                    // Racha
                    HStack(spacing: 16) {
                        ZStack {
                            RoundedRectangle(cornerRadius: 14)
                                .fill(App180Colors.accentOrange.opacity(0.2))
                                .frame(width: 52, height: 52)
                            Image(systemName: "flame.fill")
                                .font(.system(size: 24))
                                .foregroundColor(App180Colors.accentOrange)
                        }
                        
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Racha diaria")
                                .font(.system(size: 13))
                                .foregroundColor(App180Colors.textMuted)
                            HStack(alignment: .lastTextBaseline, spacing: 4) {
                                Text("\(gamification.streakDays)")
                                    .font(.system(size: 26, weight: .bold))
                                    .foregroundColor(App180Colors.textLight)
                                Text("días limpios")
                                    .font(.system(size: 14, weight: .medium))
                                    .foregroundColor(App180Colors.textMuted)
                            }
                        }
                        Spacer()
                    }
                    .padding(16)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                    
                    // Nivel y XP
                    HStack(spacing: 16) {
                        ZStack {
                            RoundedRectangle(cornerRadius: 14)
                                .fill(App180Colors.accentBlue.opacity(0.2))
                                .frame(width: 52, height: 52)
                            Image(systemName: "diamond.fill")
                                .font(.system(size: 22))
                                .foregroundColor(App180Colors.accentBlue)
                        }
                        
                        VStack(alignment: .leading, spacing: 6) {
                            HStack {
                                Text("Nivel \(gamification.level)")
                                    .font(.system(size: 16, weight: .bold))
                                    .foregroundColor(App180Colors.textLight)
                                Spacer()
                                Text("\(gamification.levelProgress) / 500 XP")
                                    .font(.system(size: 12))
                                    .foregroundColor(App180Colors.textMuted)
                            }
                            
                            ProgressView(value: Double(gamification.levelProgress), total: 500.0)
                                .tint(App180Colors.accentBlue)
                        }
                    }
                    .padding(16)
                    .background(App180Colors.cardBackground)
                    .cornerRadius(18)
                }
                
                // Devotional Card
                VStack(alignment: .leading, spacing: 14) {
                    HStack {
                        Label("Devocional del Día", systemImage: "book.fill")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(App180Colors.accentGreen)
                        Spacer()
                        if gamification.isDevotionalCompletedToday() {
                            Text("✓ Completado (+50 XP)")
                                .font(.system(size: 12, weight: .bold))
                                .foregroundColor(App180Colors.accentGreen)
                        }
                    }
                    
                    VStack(alignment: .leading, spacing: 6) {
                        Text("Ojos Puros")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(App180Colors.textLight)
                        Text("«Hice pacto con mis ojos; ¿cómo, pues, había yo de mirar a una virgen?» (Job 31:1)")
                            .font(.system(size: 13))
                            .italic()
                            .foregroundColor(App180Colors.textMuted)
                    }
                    
                    Button(action: onReadDevotional) {
                        HStack {
                            Text(gamification.isDevotionalCompletedToday() ? "Releer devocional" : "Comenzar devocional")
                                .fontWeight(.bold)
                            Spacer()
                            Image(systemName: "arrow.right")
                        }
                        .font(.system(size: 14))
                        .foregroundColor(.white)
                        .padding(.vertical, 12)
                        .padding(.horizontal, 16)
                        .background(App180Colors.accentGreen)
                        .cornerRadius(12)
                    }
                }
                .padding(20)
                .background(App180Colors.cardBackground)
                .cornerRadius(20)
                
                // Compromisos del Día
                VStack(alignment: .leading, spacing: 14) {
                    Text("Compromisos de Hoy")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(App180Colors.textLight)
                    
                    VStack(spacing: 8) {
                        CommitmentRow(
                            title: "Orar 10 minutos con Dios",
                            icon: "hands.sparkles.fill",
                            isCompleted: gamification.isCommitmentCompleted("orar")
                        ) {
                            let curr = gamification.isCommitmentCompleted("orar")
                            gamification.setCommitmentCompleted("orar", completed: !curr)
                        }
                        
                        CommitmentRow(
                            title: "Lectura de la Biblia",
                            icon: "book.closed.fill",
                            isCompleted: gamification.isCommitmentCompleted("biblia")
                        ) {
                            let curr = gamification.isCommitmentCompleted("biblia")
                            gamification.setCommitmentCompleted("biblia", completed: !curr)
                        }
                        
                        CommitmentRow(
                            title: "Escuchar una alabanza",
                            icon: "music.note",
                            isCompleted: gamification.isCommitmentCompleted("alabanza")
                        ) {
                            let curr = gamification.isCommitmentCompleted("alabanza")
                            gamification.setCommitmentCompleted("alabanza", completed: !curr)
                        }
                        
                        CommitmentRow(
                            title: "Orar por otro hermano en batalla",
                            icon: "person.2.fill",
                            isCompleted: gamification.isCommitmentCompleted("orar_otros")
                        ) {
                            let curr = gamification.isCommitmentCompleted("orar_otros")
                            gamification.setCommitmentCompleted("orar_otros", completed: !curr)
                        }
                    }
                }
                .padding(20)
                .background(App180Colors.cardBackground)
                .cornerRadius(20)
                
                Spacer(minLength: 40)
            }
            .padding(.horizontal, 20)
        }
        .background(App180Colors.darkBackground.ignoresSafeArea())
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

struct CommitmentRow: View {
    let title: String
    let icon: String
    let isCompleted: Bool
    let onToggle: () -> Void
    
    var body: some View {
        Button(action: onToggle) {
            HStack(spacing: 14) {
                Image(systemName: isCompleted ? "checkmark.circle.fill" : "circle")
                    .font(.system(size: 22))
                    .foregroundColor(isCompleted ? App180Colors.accentGreen : App180Colors.textMuted)
                
                Image(systemName: icon)
                    .font(.system(size: 16))
                    .foregroundColor(isCompleted ? App180Colors.accentGreen : App180Colors.accentBlue)
                    .frame(width: 20)
                
                Text(title)
                    .font(.system(size: 14, weight: isCompleted ? .semibold : .regular))
                    .foregroundColor(isCompleted ? App180Colors.textLight : App180Colors.textLight.opacity(0.85))
                    .strikethrough(isCompleted, color: App180Colors.accentGreen)
                
                Spacer()
                
                if isCompleted {
                    Text("+10 XP")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundColor(App180Colors.accentGreen)
                }
            }
            .padding(.vertical, 10)
            .padding(.horizontal, 14)
            .background(App180Colors.cardLight.opacity(isCompleted ? 0.3 : 0.6))
            .cornerRadius(12)
        }
    }
}
