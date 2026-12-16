import SwiftUI
import FirebaseAuth
import FirebaseFirestore

struct ProcessView: View {
    @AppStorage("mainPurpose") private var mainPurpose: String = ""
    @AppStorage("relationshipStatus") private var relationshipStatus: String = "Soltero"
    @AppStorage("personalCommitments") private var commitmentsString: String = ""
    
    @State private var isEditingPurpose: Bool = false
    @State private var editPurposeText: String = ""
    @State private var showingAddCommitment: Bool = false
    @State private var newCommitmentText: String = ""
    
    private var commitments: [String] {
        commitmentsString.split(separator: "|").map(String.init).filter { !$0.trimmingCharacters(in: .whitespaces).isEmpty }
    }
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                VStack(alignment: .leading, spacing: 6) {
                    Text("Mi Proceso 180")
                        .font(.system(size: 26, weight: .bold))
                        .foregroundColor(App180Colors.textLight)
                    Text("Define por qué luchas y construye compromisos concretos.")
                        .font(.system(size: 14))
                        .foregroundColor(App180Colors.textMuted)
                }
                .padding(.top, 12)
                
                // Sección Mi Propósito
                VStack(alignment: .leading, spacing: 14) {
                    HStack {
                        Label("Mi Propósito", systemImage: "target")
                            .font(.system(size: 17, weight: .bold))
                            .foregroundColor(App180Colors.accentBlue)
                        Spacer()
                        if !isEditingPurpose {
                            Button(action: {
                                editPurposeText = mainPurpose
                                isEditingPurpose = true
                            }) {
                                Image(systemName: "pencil")
                                    .foregroundColor(App180Colors.accentBlue)
                            }
                        }
                    }
                    
                    if isEditingPurpose || mainPurpose.isEmpty {
                        TextField(
                            "",
                            text: $editPurposeText,
                            prompt: Text("¿Por qué o por quién estás luchando?").foregroundColor(App180Colors.placeholderText),
                            axis: .vertical
                        )
                        .lineLimit(3...5)
                        .padding(12)
                        .background(App180Colors.inputBackground)
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(App180Colors.inputBorder, lineWidth: 1))
                        .cornerRadius(12)
                        .foregroundColor(App180Colors.textLight)
                        
                        Picker("Estado", selection: $relationshipStatus) {
                            Text("Soltero").tag("Soltero")
                            Text("Casado").tag("Casado")
                        }
                        .pickerStyle(.segmented)
                        
                        Button(action: savePurpose) {
                            Text("Guardar Propósito")
                                .font(.system(size: 15, weight: .bold))
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 12)
                                .background(App180Colors.accentBlue)
                                .cornerRadius(12)
                        }
                    } else {
                        Text("«\(mainPurpose)»")
                            .font(.system(size: 16))
                            .italic()
                            .foregroundColor(App180Colors.textLight)
                            .lineSpacing(4)
                        
                        Text("Estado: \(relationshipStatus)")
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundColor(App180Colors.textMuted)
                    }
                }
                .padding(20)
                .background(App180Colors.cardBackground)
                .cornerRadius(18)
                
                // Sección Mis Compromisos Personales
                VStack(alignment: .leading, spacing: 14) {
                    HStack {
                        Label("Mis Compromisos", systemImage: "checkmark.seal.fill")
                            .font(.system(size: 17, weight: .bold))
                            .foregroundColor(App180Colors.accentGreen)
                        Spacer()
                        Button(action: { showingAddCommitment = true }) {
                            Label("Agregar", systemImage: "plus.circle.fill")
                                .font(.system(size: 14, weight: .bold))
                                .foregroundColor(App180Colors.accentGreen)
                        }
                    }
                    
                    if commitments.isEmpty {
                        Text("Aún no has agregado compromisos personales. Ejemplo: «No llevar el celular al baño ni al dormitorio de noche».")
                            .font(.system(size: 13))
                            .foregroundColor(App180Colors.textMuted)
                            .lineSpacing(3)
                    } else {
                        VStack(spacing: 10) {
                            ForEach(Array(commitments.enumerated()), id: \.offset) { index, item in
                                HStack(spacing: 12) {
                                    Image(systemName: "checkmark.circle.fill")
                                        .foregroundColor(App180Colors.accentGreen)
                                    Text(item)
                                        .font(.system(size: 14))
                                        .foregroundColor(App180Colors.textLight)
                                    Spacer()
                                    Button(action: { removeCommitment(at: index) }) {
                                        Image(systemName: "trash")
                                            .font(.system(size: 13))
                                            .foregroundColor(App180Colors.textMuted)
                                    }
                                }
                                .padding(12)
                                .background(App180Colors.cardLight.opacity(0.45))
                                .cornerRadius(12)
                            }
                        }
                    }
                }
                .padding(20)
                .background(App180Colors.cardBackground)
                .cornerRadius(18)
                
                Spacer(minLength: 40)
            }
            .padding(.horizontal, 20)
        }
        .background(App180Colors.darkBackground.ignoresSafeArea())
        .onAppear {
            if mainPurpose.isEmpty {
                isEditingPurpose = true
            }
        }
        .alert("Nuevo Compromiso", isPresented: $showingAddCommitment) {
            TextField("Ej: Dejar el teléfono fuera del cuarto", text: $newCommitmentText)
            Button("Cancelar", role: .cancel) { newCommitmentText = "" }
            Button("Guardar") {
                addCommitment(newCommitmentText)
                newCommitmentText = ""
            }
        }
    }
    
    private func savePurpose() {
        let trimmed = editPurposeText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return }
        mainPurpose = trimmed
        isEditingPurpose = false
        
        if let uid = Auth.auth().currentUser?.uid {
            Firestore.firestore().collection("users").document(uid).setData([
                "mainPurpose": trimmed,
                "relationshipStatus": relationshipStatus
            ], merge: true)
        }
    }
    
    private func addCommitment(_ text: String) {
        let trimmed = text.trimmingCharacters(in: .whitespacesAndNewlines).replacingOccurrences(of: "|", with: " ")
        guard !trimmed.isEmpty else { return }
        var list = commitments
        list.append(trimmed)
        commitmentsString = list.joined(separator: "|")
    }
    
    private func removeCommitment(at index: Int) {
        var list = commitments
        guard list.indices.contains(index) else { return }
        list.remove(at: index)
        commitmentsString = list.joined(separator: "|")
    }
}
