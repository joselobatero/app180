import Foundation
import FirebaseFirestore

struct CommunityPost: Identifiable {
    let id: String
    let authorId: String
    let authorName: String
    let text: String
    let timestamp: Date
    let isAnonymous: Bool
    let commentCount: Int
    let reportCount: Int
    
    init(id: String, data: [String: Any]) {
        self.id = id
        self.authorId = data["authorId"] as? String ?? ""
        self.authorName = data["authorName"] as? String ?? "Guerrero"
        self.text = data["text"] as? String ?? ""
        if let ts = data["timestamp"] as? Timestamp {
            self.timestamp = ts.dateValue()
        } else {
            self.timestamp = Date()
        }
        self.isAnonymous = data["isAnonymous"] as? Bool ?? false
        self.commentCount = data["commentCount"] as? Int ?? 0
        self.reportCount = data["reportCount"] as? Int ?? 0
    }
}

struct CommunityComment: Identifiable {
    let id: String
    let postId: String
    let authorId: String
    let authorName: String
    let text: String
    let timestamp: Date
    
    init(id: String, data: [String: Any]) {
        self.id = id
        self.postId = data["postId"] as? String ?? ""
        self.authorId = data["authorId"] as? String ?? ""
        self.authorName = data["authorName"] as? String ?? "Guerrero"
        self.text = data["text"] as? String ?? ""
        if let ts = data["timestamp"] as? Timestamp {
            self.timestamp = ts.dateValue()
        } else {
            self.timestamp = Date()
        }
    }
}
