import Foundation
import FirebaseFirestore
import FirebaseAuth

class FirestoreService: ObservableObject {
    @Published var userProfile: UserProfile?
    private let db = Firestore.firestore()
    
    func saveProfile(_ profile: UserProfile) async -> Bool {
        guard let uid = Auth.auth().currentUser?.uid else { return false }
        var p = profile
        p.uid = uid
        
        do {
            let data: [String: Any] = [
                "uid": uid,
                "name": p.name,
                "email": p.email,
                "accountabilityPartnerEmail": p.accountabilityPartnerEmail,
                "accountabilityPartnerPhone": p.accountabilityPartnerPhone,
                "preferredMusicPlatform": p.preferredMusicPlatform,
                "preferredTheme": p.preferredTheme,
                "struggles": p.struggles,
                "gender": p.gender,
                "maritalStatus": p.maritalStatus
            ]
            try await db.collection("users").document(uid).setData(data, merge: true)
            await MainActor.run {
                self.userProfile = p
            }
            return true
        } catch {
            print("Error saving profile: \(error)")
            return false
        }
    }
    
    func loadProfile() async -> UserProfile? {
        guard let uid = Auth.auth().currentUser?.uid else { return nil }
        
        do {
            let document = try await db.collection("users").document(uid).getDocument()
            guard let data = document.data() else { return nil }
            
            let profile = UserProfile(
                uid: data["uid"] as? String ?? uid,
                name: data["name"] as? String ?? "",
                email: data["email"] as? String ?? "",
                accountabilityPartnerEmail: data["accountabilityPartnerEmail"] as? String ?? "",
                accountabilityPartnerPhone: data["accountabilityPartnerPhone"] as? String ?? "",
                preferredMusicPlatform: data["preferredMusicPlatform"] as? String ?? "SPOTIFY",
                preferredTheme: data["preferredTheme"] as? String ?? "Serenidad",
                struggles: data["struggles"] as? [String] ?? [],
                gender: data["gender"] as? String ?? "",
                maritalStatus: data["maritalStatus"] as? String ?? ""
            )
            
            await MainActor.run {
                self.userProfile = profile
            }
            return profile
        } catch {
            print("Error loading profile: \(error)")
            return nil
        }
    }
    
    func logIncident(reason: String) async {
        guard let uid = Auth.auth().currentUser?.uid else { return }
        let incidentData: [String: Any] = [
            "userId": uid,
            "timestamp": Timestamp(date: Date()),
            "reason": reason,
            "platform": "iOS"
        ]
        try? await db.collection("incidents").addDocument(data: incidentData)
    }
}
