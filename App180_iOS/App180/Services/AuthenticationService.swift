import Foundation
import FirebaseAuth

class AuthenticationService: ObservableObject {
    @Published var currentUser: User?
    @Published var isAuthenticated: Bool = false
    @Published var isLoading: Bool = false
    @Published var errorMessage: String? = nil
    
    init() {
        self.currentUser = Auth.auth().currentUser
        self.isAuthenticated = self.currentUser != nil
        
        Auth.auth().addStateDidChangeListener { [weak self] _, user in
            self?.currentUser = user
            self?.isAuthenticated = user != nil
        }
    }
    
    var isWhitelistedTester: Bool {
        guard let email = currentUser?.email?.lowercased().trimmingCharacters(in: .whitespacesAndNewlines) else {
            return false
        }
        return email == "jota.ele.re.ce@gmail.com" ||
               email == "jota.ele.ere.ce@gmail.com" ||
               email.contains("reviewer") ||
               email.contains("test")
    }
    
    func signIn(email: String, pass: String) async -> Bool {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanPass = pass.trimmingCharacters(in: .whitespacesAndNewlines)
        
        await MainActor.run {
            self.isLoading = true
            self.errorMessage = nil
        }
        
        do {
            let result = try await Auth.auth().signIn(withEmail: cleanEmail, password: cleanPass)
            await MainActor.run {
                self.currentUser = result.user
                self.isAuthenticated = true
                self.isLoading = false
            }
            return true
        } catch {
            await MainActor.run {
                self.errorMessage = "Credenciales incorrectas o error de conexión."
                self.isLoading = false
            }
            return false
        }
    }
    
    func signUp(email: String, pass: String, name: String) async -> Bool {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanPass = pass.trimmingCharacters(in: .whitespacesAndNewlines)
        
        await MainActor.run {
            self.isLoading = true
            self.errorMessage = nil
        }
        
        do {
            let result = try await Auth.auth().createUser(withEmail: cleanEmail, password: cleanPass)
            try? await result.user.sendEmailVerification()
            await MainActor.run {
                self.currentUser = result.user
                self.isAuthenticated = true
                self.isLoading = false
            }
            return true
        } catch {
            // Si el correo ya existe, intentamos iniciar sesión
            do {
                let result = try await Auth.auth().signIn(withEmail: cleanEmail, password: cleanPass)
                await MainActor.run {
                    self.currentUser = result.user
                    self.isAuthenticated = true
                    self.isLoading = false
                }
                return true
            } catch {
                await MainActor.run {
                    self.errorMessage = "Error al crear la cuenta. Verifica tus datos o intenta iniciar sesión."
                    self.isLoading = false
                }
                return false
            }
        }
    }
    
    func signOut() {
        try? Auth.auth().signOut()
        self.currentUser = nil
        self.isAuthenticated = false
    }
}
