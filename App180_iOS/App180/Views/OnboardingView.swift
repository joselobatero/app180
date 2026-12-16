import SwiftUI

struct OnboardingView: View {
    @ObservedObject var authService: AuthenticationService
    @ObservedObject var firestoreService: FirestoreService
    @ObservedObject var screenTime: ScreenTimeManager
    @EnvironmentObject var themeManager: ThemeManager
    var onFinish: () -> Void
    
    @State private var currentStep = 1
    let totalSteps = 10
    
    // Form States
    @State private var name = ""
    @State private var email = ""
    @State private var password = ""
    @State private var partnerEmail = ""
    @State private var partnerPhone = ""
    @State private var gender = "Hombre"
    @State private var maritalStatus = "Soltero"
    @State private var frequency = "Varias veces por semana"
    
    // Login Modal
    @State private var showingLogin = false
    @State private var loginEmail = ""
    @State private var loginPassword = ""
    @State private var loginError: String? = nil
    
    var body: some View {
        ZStack {
            App180Colors.darkBackground.ignoresSafeArea()
            
            VStack {
                // Barra de Progreso
                if currentStep > 1 && currentStep < totalSteps {
                    HStack {
                        Button(action: { if currentStep > 1 { currentStep -= 1 } }) {
                            Image(systemName: "arrow.left")
                                .foregroundColor(App180Colors.textLight)
                                .font(.system(size: 16, weight: .bold))
                        }
                        
                        ProgressView(value: Double(currentStep - 1), total: Double(totalSteps - 1))
                            .tint(App180Colors.accentGreen)
                            .padding(.horizontal, 12)
                        
                        Text("\(currentStep)/\(totalSteps)")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(App180Colors.textMuted)
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 16)
                }
                
                ScrollView {
                    VStack(alignment: .leading, spacing: 24) {
                        switch currentStep {
                        case 1:
                            // Bienvenida
                            VStack(spacing: 20) {
                                Spacer(minLength: 40)
                                Image(systemName: "shield.checkered")
                                    .font(.system(size: 64))
                                    .foregroundColor(App180Colors.accentGreen)
                                
                                Text("Giro 180")
                                    .font(.system(size: 32, weight: .black))
                                    .foregroundColor(App180Colors.textLight)
                                
                                Text("Un giro completo de 180° hacia la libertad, la pureza y el propósito que Dios diseñó para ti.")
                                    .font(.system(size: 16))
                                    .multilineTextAlignment(.center)
                                    .foregroundColor(App180Colors.textMuted)
                                    .lineSpacing(4)
                                    .padding(.horizontal, 16)
                                
                                Spacer(minLength: 40)
                                
                                Button(action: { currentStep += 1 }) {
                                    Text("Comenzar Diagnóstico")
                                        .font(.system(size: 16, weight: .bold))
                                        .foregroundColor(.white)
                                        .frame(maxWidth: .infinity)
                                        .padding(.vertical, 16)
                                        .background(App180Colors.accentGreen)
                                        .cornerRadius(16)
                                }
                                
                                Button(action: { showingLogin = true }) {
                                    Text("¿Ya tienes una cuenta? Iniciar Sesión")
                                        .font(.system(size: 14, weight: .semibold))
                                        .foregroundColor(App180Colors.accentBlue)
                                }
                            }
                            
                        case 2:
                            // Género
                            QuestionView(
                                title: "¿Cuál es tu género?",
                                desc: "Personalizamos los devocionales y el enfoque según tu identidad.",
                                options: ["Hombre", "Mujer"],
                                selected: $gender
                            ) { currentStep += 1 }
                            
                        case 3:
                            // Estado Civil
                            QuestionView(
                                title: "¿Cuál es tu estado civil?",
                                desc: "La dinámica de pureza y compromisos varía si estás casado o soltero.",
                                options: ["Soltero", "En una relación", "Comprometido", "Casado"],
                                selected: $maritalStatus
                            ) { currentStep += 1 }
                            
                        case 4:
                            // Frecuencia
                            QuestionView(
                                title: "¿Con qué frecuencia enfrentas la tentación?",
                                desc: "No hay juicio aquí. Reconocer la frecuencia es el primer paso.",
                                options: ["Diariamente", "Varias veces por semana", "Una vez por semana", "Ocasionalmente"],
                                selected: $frequency
                            ) { currentStep += 1 }
                            
                        case 5:
                            // Datos de Compañero de Batalla
                            VStack(alignment: .leading, spacing: 16) {
                                Text("Compañero de Batalla")
                                    .font(.system(size: 22, weight: .bold))
                                    .foregroundColor(App180Colors.textLight)
                                
                                Text("La soledad es el terreno fértil de la tentación. Ingresa los datos de una persona de confianza (mentor, cónyuge, líder o amigo).")
                                    .font(.system(size: 14))
                                    .foregroundColor(App180Colors.textMuted)
                                
                                TextField("", text: $partnerPhone, prompt: Text("Teléfono con código de país (ej: +569...)").foregroundColor(App180Colors.placeholderText))
                                    .keyboardType(.phonePad)
                                    .padding(14)
                                    .background(App180Colors.inputBackground)
                                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(App180Colors.inputBorder, lineWidth: 1))
                                    .cornerRadius(12)
                                    .foregroundColor(App180Colors.textLight)
                                
                                TextField("", text: $partnerEmail, prompt: Text("Correo de tu compañero").foregroundColor(App180Colors.placeholderText))
                                    .keyboardType(.emailAddress)
                                    .autocapitalization(.none)
                                    .padding(14)
                                    .background(App180Colors.inputBackground)
                                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(App180Colors.inputBorder, lineWidth: 1))
                                    .cornerRadius(12)
                                    .foregroundColor(App180Colors.textLight)
                                
                                Button(action: { currentStep += 1 }) {
                                    Text("Continuar")
                                        .font(.system(size: 16, weight: .bold))
                                        .foregroundColor(.white)
                                        .frame(maxWidth: .infinity)
                                        .padding(.vertical, 16)
                                        .background(App180Colors.accentGreen)
                                        .cornerRadius(16)
                                }
                                .padding(.top, 10)
                            }
                            
                        case 6:
                            // Registro de Cuenta
                            VStack(alignment: .leading, spacing: 16) {
                                Text("Crea tu cuenta segura")
                                    .font(.system(size: 22, weight: .bold))
                                    .foregroundColor(App180Colors.textLight)
                                
                                Text("Tus datos están protegidos y encriptados en Firebase.")
                                    .font(.system(size: 14))
                                    .foregroundColor(App180Colors.textMuted)
                                
                                TextField("", text: $name, prompt: Text("Tu nombre").foregroundColor(App180Colors.placeholderText))
                                    .padding(14)
                                    .background(App180Colors.inputBackground)
                                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(App180Colors.inputBorder, lineWidth: 1))
                                    .cornerRadius(12)
                                    .foregroundColor(App180Colors.textLight)
                                
                                TextField("", text: $email, prompt: Text("Tu correo electrónico").foregroundColor(App180Colors.placeholderText))
                                    .keyboardType(.emailAddress)
                                    .autocapitalization(.none)
                                    .padding(14)
                                    .background(App180Colors.inputBackground)
                                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(App180Colors.inputBorder, lineWidth: 1))
                                    .cornerRadius(12)
                                    .foregroundColor(App180Colors.textLight)
                                
                                SecureField("", text: $password, prompt: Text("Tu contraseña (mínimo 6 caracteres)").foregroundColor(App180Colors.placeholderText))
                                    .padding(14)
                                    .background(App180Colors.inputBackground)
                                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(App180Colors.inputBorder, lineWidth: 1))
                                    .cornerRadius(12)
                                    .foregroundColor(App180Colors.textLight)
                                
                                if let err = authService.errorMessage {
                                    Text(err)
                                        .font(.system(size: 12))
                                        .foregroundColor(App180Colors.accentRed)
                                }
                                
                                Button(action: {
                                    Task {
                                        let success = await authService.signUp(email: email, pass: password, name: name)
                                        if success {
                                            let profile = UserProfile(
                                                uid: authService.currentUser?.uid ?? "",
                                                name: name,
                                                email: email,
                                                accountabilityPartnerEmail: partnerEmail,
                                                accountabilityPartnerPhone: partnerPhone,
                                                gender: gender,
                                                maritalStatus: maritalStatus
                                            )
                                            _ = await firestoreService.saveProfile(profile)
                                            currentStep += 1
                                        }
                                    }
                                }) {
                                    if authService.isLoading {
                                        ProgressView().tint(.white)
                                    } else {
                                        Text("Crear Mi Cuenta")
                                            .font(.system(size: 16, weight: .bold))
                                            .foregroundColor(.white)
                                    }
                                }
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 16)
                                .background(App180Colors.accentGreen)
                                .cornerRadius(16)
                                .disabled(authService.isLoading || email.isEmpty || password.count < 6)
                            }
                            
                        case 7:
                            // Activación de Protección en Safari
                            VStack(alignment: .leading, spacing: 16) {
                                HStack {
                                    Image(systemName: "safari.fill")
                                        .font(.system(size: 28))
                                        .foregroundColor(App180Colors.accentBlue)
                                    Text("Paso 1: Filtro Web en Safari")
                                        .font(.system(size: 22, weight: .bold))
                                        .foregroundColor(App180Colors.textLight)
                                }
                                
                                Text("Oculta y bloquea automáticamente sitios pornográficos y contenido adulto en Safari (incluyendo navegación privada).")
                                    .font(.system(size: 14))
                                    .foregroundColor(App180Colors.textMuted)
                                    .lineSpacing(4)
                                
                                VStack(alignment: .leading, spacing: 10) {
                                    StepGuideRow(number: "1", text: "Toca «Abrir Ajustes» abajo.")
                                    StepGuideRow(number: "2", text: "Si abre la pantalla de «180», toca atrás (<) arriba a la izquierda.")
                                    StepGuideRow(number: "3", text: "Busca «Safari» → «Extensiones» → «180».")
                                    StepGuideRow(number: "4", text: "Enciende «Permitir extensión» y «Permitir en navegación privada».")
                                }
                                .padding(16)
                                .background(App180Colors.cardBackground)
                                .cornerRadius(14)
                                
                                Button(action: {
                                    if let url = URL(string: UIApplication.openSettingsURLString) {
                                        UIApplication.shared.open(url)
                                    }
                                    currentStep += 1
                                }) {
                                    Text("Abrir Ajustes de iPhone")
                                        .font(.system(size: 16, weight: .bold))
                                        .foregroundColor(.white)
                                        .frame(maxWidth: .infinity)
                                        .padding(.vertical, 16)
                                        .background(App180Colors.accentBlue)
                                        .cornerRadius(16)
                                }
                                
                                Button(action: { currentStep += 1 }) {
                                    Text("Continuar por ahora")
                                        .font(.system(size: 14))
                                        .foregroundColor(App180Colors.textMuted)
                                        .frame(maxWidth: .infinity)
                                }
                            }
                            
                        case 8:
                            // Bloqueo Global de Apple (Tiempo en Pantalla)
                            VStack(alignment: .leading, spacing: 16) {
                                HStack {
                                    Image(systemName: "lock.shield.fill")
                                        .font(.system(size: 28))
                                        .foregroundColor(App180Colors.accentGreen)
                                    Text("Paso 2: Bloqueo Global")
                                        .font(.system(size: 22, weight: .bold))
                                        .foregroundColor(App180Colors.textLight)
                                }
                                
                                Text("Para proteger también Chrome y todas las apps de tu iPhone, activa el filtro nativo de Apple en 30 segundos:")
                                    .font(.system(size: 14))
                                    .foregroundColor(App180Colors.textMuted)
                                    .lineSpacing(4)
                                
                                VStack(alignment: .leading, spacing: 10) {
                                    StepGuideRow(number: "1", text: "Ve a Ajustes → Tiempo en pantalla.")
                                    StepGuideRow(number: "2", text: "Activa «Restricciones de contenido y privacidad».")
                                    StepGuideRow(number: "3", text: "Entra en «App Store, contenido web y juegos» → «Contenido web».")
                                    StepGuideRow(number: "4", text: "Elige «Limitar sitios web para adultos».")
                                }
                                .padding(16)
                                .background(App180Colors.cardBackground)
                                .cornerRadius(14)
                                
                                Button(action: {
                                    if let url = URL(string: UIApplication.openSettingsURLString) {
                                        UIApplication.shared.open(url)
                                    }
                                    currentStep += 1
                                }) {
                                    HStack {
                                        Image(systemName: "checkmark.shield.fill")
                                        Text("Abrir Ajustes")
                                            .font(.system(size: 16, weight: .bold))
                                    }
                                    .foregroundColor(.white)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 16)
                                    .background(App180Colors.accentGreen)
                                    .cornerRadius(16)
                                }
                                
                                Button(action: { currentStep += 1 }) {
                                    Text("Configurar más tarde desde Perfil")
                                        .font(.system(size: 14))
                                        .foregroundColor(App180Colors.textMuted)
                                        .frame(maxWidth: .infinity)
                                }
                            }
                            
                        case 9:
                            // Resumen Final
                            VStack(spacing: 20) {
                                Spacer(minLength: 20)
                                Image(systemName: "sparkles")
                                    .font(.system(size: 54))
                                    .foregroundColor(App180Colors.accentGreen)
                                
                                Text("¡Todo Listo para Tu Nueva Vida!")
                                    .font(.system(size: 24, weight: .bold))
                                    .foregroundColor(App180Colors.textLight)
                                    .multilineTextAlignment(.center)
                                
                                Text("Tu santuario está activo. Recuerda que no caminas solo; Dios y tu comunidad están a tu lado.")
                                    .font(.system(size: 15))
                                    .multilineTextAlignment(.center)
                                    .foregroundColor(App180Colors.textMuted)
                                    .lineSpacing(4)
                                
                                Button(action: onFinish) {
                                    Text("Entrar al Santuario 180")
                                        .font(.system(size: 16, weight: .bold))
                                        .foregroundColor(.white)
                                        .frame(maxWidth: .infinity)
                                        .padding(.vertical, 16)
                                        .background(App180Colors.accentGreen)
                                        .cornerRadius(16)
                                }
                                .padding(.top, 20)
                            }
                            
                        default:
                            EmptyView()
                        }
                    }
                    .padding(20)
                }
            }
        }
        .sheet(isPresented: $showingLogin) {
            ZStack {
                App180Colors.darkBackground.ignoresSafeArea()
                
                VStack(spacing: 20) {
                    Text("Iniciar Sesión")
                        .font(.system(size: 22, weight: .bold))
                        .foregroundColor(App180Colors.textLight)
                    
                    TextField("", text: $loginEmail, prompt: Text("Correo electrónico").foregroundColor(App180Colors.placeholderText))
                        .keyboardType(.emailAddress)
                        .autocapitalization(.none)
                        .padding(14)
                        .background(App180Colors.inputBackground)
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(App180Colors.inputBorder, lineWidth: 1))
                        .cornerRadius(12)
                        .foregroundColor(App180Colors.textLight)
                    
                    SecureField("", text: $loginPassword, prompt: Text("Contraseña").foregroundColor(App180Colors.placeholderText))
                        .padding(14)
                        .background(App180Colors.inputBackground)
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(App180Colors.inputBorder, lineWidth: 1))
                        .cornerRadius(12)
                        .foregroundColor(App180Colors.textLight)
                    
                    if let err = loginError {
                        Text(err)
                            .font(.system(size: 12))
                            .foregroundColor(App180Colors.accentRed)
                    }
                    
                    Button(action: {
                        Task {
                            let ok = await authService.signIn(email: loginEmail, pass: loginPassword)
                            if ok {
                                _ = await firestoreService.loadProfile()
                                showingLogin = false
                                onFinish()
                            } else {
                                loginError = authService.errorMessage ?? "Error al iniciar sesión."
                            }
                        }
                    }) {
                        if authService.isLoading {
                            ProgressView().tint(.white)
                        } else {
                            Text("Entrar")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(.white)
                        }
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                    .background(App180Colors.accentGreen)
                    .cornerRadius(14)
                    
                    Button("Cancelar") { showingLogin = false }
                        .foregroundColor(App180Colors.textMuted)
                }
                .padding(24)
            }
            .preferredColorScheme(themeManager.isDarkMode ? .dark : .light)
        }
    }
}

struct QuestionView: View {
    let title: String
    let desc: String
    let options: [String]
    @Binding var selected: String
    let onNext: () -> Void
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text(title)
                .font(.system(size: 22, weight: .bold))
                .foregroundColor(App180Colors.textLight)
            
            Text(desc)
                .font(.system(size: 14))
                .foregroundColor(App180Colors.textMuted)
            
            VStack(spacing: 10) {
                ForEach(options, id: \.self) { opt in
                    Button(action: {
                        selected = opt
                        onNext()
                    }) {
                        HStack {
                            Text(opt)
                                .font(.system(size: 15, weight: selected == opt ? .bold : .medium))
                                .foregroundColor(App180Colors.textLight)
                            Spacer()
                            if selected == opt {
                                Image(systemName: "checkmark")
                                    .foregroundColor(App180Colors.accentGreen)
                            }
                        }
                        .padding(16)
                        .background(selected == opt ? App180Colors.accentGreen.opacity(0.15) : App180Colors.cardBackground)
                        .overlay(
                            RoundedRectangle(cornerRadius: 14)
                                .stroke(selected == opt ? App180Colors.accentGreen : App180Colors.inputBorder, lineWidth: selected == opt ? 1.5 : 1)
                        )
                        .cornerRadius(14)
                    }
                }
            }
        }
    }
}
