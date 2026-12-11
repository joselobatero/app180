import Foundation

struct UserProfile: Codable, Identifiable {
    var id: String { uid }
    var uid: String = ""
    var name: String = ""
    var email: String = ""
    var accountabilityPartnerEmail: String = ""
    var accountabilityPartnerPhone: String = ""
    var preferredMusicPlatform: String = "SPOTIFY"
    var preferredTheme: String = "Serenidad"
    var struggles: [String] = []
    var gender: String = ""
    var maritalStatus: String = ""
    
    enum CodingKeys: String, CodingKey {
        case uid
        case name
        case email
        case accountabilityPartnerEmail
        case accountabilityPartnerPhone
        case preferredMusicPlatform
        case preferredTheme
        case struggles
        case gender
        case maritalStatus
    }
}
