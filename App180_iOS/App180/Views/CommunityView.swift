import SwiftUI
import FirebaseAuth
import FirebaseFirestore

struct CommunityView: View {
    @ObservedObject var firestoreService: FirestoreService
    @EnvironmentObject var themeManager: ThemeManager
    
    @State private var posts: [CommunityPost] = []
    @State private var isLoading: Bool = true
    @State private var showingCreatePost: Bool = false
    @State private var newPostText: String = ""
    @State private var postAnonymously: Bool = false
    @State private var selectedPost: CommunityPost? = nil
    @State private var listener: ListenerRegistration? = nil
    @State private var reportMessage: String? = nil
    
    var body: some View {
        NavigationView {
            ZStack(alignment: .bottomTrailing) {
                App180Colors.darkBackground.ignoresSafeArea()
                
                if isLoading {
                    ProgressView("Cargando comunidad...")
                        .tint(App180Colors.accentGreen)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                } else if posts.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "bubble.left.and.bubble.right.fill")
                            .font(.system(size: 44))
                            .foregroundColor(App180Colors.textMuted)
                        Text("No hay publicaciones aún")
                            .font(.system(size: 17, weight: .bold))
                            .foregroundColor(App180Colors.textLight)
                        Text("¡Sé el primero en compartir tu testimonio o animar a otros!")
                            .font(.system(size: 14))
                            .foregroundColor(App180Colors.textMuted)
                            .multilineTextAlignment(.center)
                            .padding(.horizontal, 32)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                } else {
                    ScrollView {
                        LazyVStack(spacing: 14) {
                            ForEach(posts) { post in
                                PostCardView(
                                    post: post,
                                    onTap: { selectedPost = post },
                                    onReport: { reportPost(post) }
                                )
                            }
                        }
                        .padding(.horizontal, 16)
                        .padding(.top, 12)
                        .padding(.bottom, 90)
                    }
                }
                
                // Botón flotante Nueva Publicación
                Button(action: { showingCreatePost = true }) {
                    Image(systemName: "plus")
                        .font(.system(size: 22, weight: .bold))
                        .foregroundColor(.white)
                        .frame(width: 56, height: 56)
                        .background(App180Colors.accentGreen)
                        .clipShape(Circle())
                        .shadow(color: App180Colors.accentGreen.opacity(0.4), radius: 8, x: 0, y: 4)
                }
                .padding(.trailing, 20)
                .padding(.bottom, 20)
            }
            .navigationTitle("Comunidad 180")
            .onAppear(perform: startListening)
            .onDisappear {
                listener?.remove()
                listener = nil
            }
            .sheet(isPresented: $showingCreatePost) {
                CreatePostSheet(
                    postText: $newPostText,
                    isAnonymous: $postAnonymously,
                    onPublish: publishPost,
                    onCancel: { showingCreatePost = false }
                )
                .preferredColorScheme(themeManager.isDarkMode ? .dark : .light)
            }
            .sheet(item: $selectedPost) { post in
                ThreadView(post: post, firestoreService: firestoreService)
                    .preferredColorScheme(themeManager.isDarkMode ? .dark : .light)
            }
            .alert("Reporte enviado", isPresented: Binding(
                get: { reportMessage != nil },
                set: { if !$0 { reportMessage = nil } }
            )) {
                Button("OK", role: .cancel) { reportMessage = nil }
            } message: {
                Text(reportMessage ?? "")
            }
        }
    }
    
    private func startListening() {
        guard listener == nil else { return }
        listener = Firestore.firestore().collection("posts")
            .order(by: "timestamp", descending: true)
            .addSnapshotListener { snapshot, error in
                isLoading = false
                guard error == nil, let docs = snapshot?.documents else { return }
                self.posts = docs.map { CommunityPost(id: $0.documentID, data: $0.data()) }
            }
    }
    
    private func publishPost() {
        let trimmed = newPostText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty, let uid = Auth.auth().currentUser?.uid else { return }
        
        let displayName = postAnonymously
            ? "Guerrero Anónimo"
            : (firestoreService.userProfile?.name.isEmpty == false ? firestoreService.userProfile!.name : "Guerrero")
        
        let data: [String: Any] = [
            "authorId": uid,
            "authorName": displayName,
            "text": trimmed,
            "timestamp": Timestamp(date: Date()),
            "isAnonymous": postAnonymously,
            "commentCount": 0,
            "reportCount": 0
        ]
        
        Firestore.firestore().collection("posts").addDocument(data: data) { _ in
            newPostText = ""
            postAnonymously = false
            showingCreatePost = false
        }
    }
    
    private func reportPost(_ post: CommunityPost) {
        Firestore.firestore().collection("posts").document(post.id).updateData([
            "reportCount": FieldValue.increment(Int64(1))
        ])
        reportMessage = "Gracias por cuidar la comunidad. Revisaremos esta publicación."
    }
}

struct PostCardView: View {
    let post: CommunityPost
    let onTap: () -> Void
    let onReport: () -> Void
    
    private var formattedDate: String {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "es")
        formatter.dateFormat = "d MMM, HH:mm"
        return formatter.string(from: post.timestamp)
    }
    
    var body: some View {
        Button(action: onTap) {
            VStack(alignment: .leading, spacing: 12) {
                HStack {
                    ZStack {
                        Circle()
                            .fill(App180Colors.accentGreen.opacity(0.18))
                            .frame(width: 36, height: 36)
                        Image(systemName: post.isAnonymous ? "person.fill.questionmark" : "person.fill")
                            .font(.system(size: 16))
                            .foregroundColor(App180Colors.accentGreen)
                    }
                    
                    VStack(alignment: .leading, spacing: 2) {
                        Text(post.isAnonymous ? "Guerrero Anónimo" : post.authorName)
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(App180Colors.textLight)
                        Text(formattedDate)
                            .font(.system(size: 11))
                            .foregroundColor(App180Colors.textMuted)
                    }
                    
                    Spacer()
                    
                    Menu {
                        Button(role: .destructive, action: onReport) {
                            Label("Reportar publicación", systemImage: "flag")
                        }
                    } label: {
                        Image(systemName: "ellipsis")
                            .foregroundColor(App180Colors.textMuted)
                            .padding(8)
                    }
                }
                
                Text(post.text)
                    .font(.system(size: 15))
                    .foregroundColor(App180Colors.textLight)
                    .multilineTextAlignment(.leading)
                    .lineSpacing(3)
                
                HStack(spacing: 6) {
                    Image(systemName: "bubble.right")
                        .font(.system(size: 13))
                        .foregroundColor(App180Colors.accentGreen)
                    Text("\(post.commentCount) comentarios • Responder")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundColor(App180Colors.textMuted)
                }
            }
            .padding(16)
            .background(App180Colors.cardBackground)
            .cornerRadius(16)
        }
    }
}

struct CreatePostSheet: View {
    @Binding var postText: String
    @Binding var isAnonymous: Bool
    let onPublish: () -> Void
    let onCancel: () -> Void
    
    var body: some View {
        NavigationView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Comparte una victoria, petición de oración o palabra de ánimo.")
                    .font(.system(size: 14))
                    .foregroundColor(App180Colors.textMuted)
                
                TextEditor(text: $postText)
                    .frame(minHeight: 140)
                    .padding(10)
                    .background(App180Colors.inputBackground)
                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(App180Colors.inputBorder, lineWidth: 1))
                    .cornerRadius(12)
                    .foregroundColor(App180Colors.textLight)
                
                Toggle("Publicar como anónimo", isOn: $isAnonymous)
                    .tint(App180Colors.accentGreen)
                    .foregroundColor(App180Colors.textLight)
                
                Spacer()
                
                Button(action: onPublish) {
                    Text("Publicar en la Comunidad")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 15)
                        .background(postText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? App180Colors.textMuted : App180Colors.accentGreen)
                        .cornerRadius(14)
                }
                .disabled(postText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
            }
            .padding(20)
            .background(App180Colors.darkBackground.ignoresSafeArea())
            .navigationTitle("Nueva Publicación")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancelar", action: onCancel)
                }
            }
        }
    }
}

struct ThreadView: View {
    let post: CommunityPost
    @ObservedObject var firestoreService: FirestoreService
    @Environment(\.dismiss) private var dismiss
    
    @State private var comments: [CommunityComment] = []
    @State private var newCommentText: String = ""
    @State private var listener: ListenerRegistration? = nil
    
    var body: some View {
        NavigationView {
            VStack(spacing: 0) {
                ScrollView {
                    VStack(alignment: .leading, spacing: 16) {
                        // Publicación original
                        VStack(alignment: .leading, spacing: 10) {
                            Text(post.isAnonymous ? "Guerrero Anónimo" : post.authorName)
                                .font(.system(size: 15, weight: .bold))
                                .foregroundColor(App180Colors.accentGreen)
                            Text(post.text)
                                .font(.system(size: 16))
                                .foregroundColor(App180Colors.textLight)
                                .lineSpacing(4)
                        }
                        .padding(16)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(App180Colors.cardBackground)
                        .cornerRadius(16)
                        
                        Text("Comentarios (\(comments.count))")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(App180Colors.textMuted)
                        
                        ForEach(comments) { comment in
                            VStack(alignment: .leading, spacing: 6) {
                                Text(comment.authorName)
                                    .font(.system(size: 13, weight: .bold))
                                    .foregroundColor(App180Colors.textLight)
                                Text(comment.text)
                                    .font(.system(size: 14))
                                    .foregroundColor(App180Colors.textLight.opacity(0.9))
                            }
                            .padding(14)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .background(App180Colors.cardBackground)
                            .cornerRadius(12)
                        }
                    }
                    .padding(16)
                }
                
                // Barra inferior para escribir comentario
                HStack(spacing: 10) {
                    TextField("", text: $newCommentText, prompt: Text("Escribe un mensaje de apoyo...").foregroundColor(App180Colors.placeholderText))
                        .padding(12)
                        .background(App180Colors.inputBackground)
                        .overlay(RoundedRectangle(cornerRadius: 20).stroke(App180Colors.inputBorder, lineWidth: 1))
                        .cornerRadius(20)
                        .foregroundColor(App180Colors.textLight)
                    
                    Button(action: sendComment) {
                        Image(systemName: "paperplane.fill")
                            .font(.system(size: 18))
                            .foregroundColor(.white)
                            .frame(width: 42, height: 42)
                            .background(newCommentText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? App180Colors.textMuted : App180Colors.accentGreen)
                            .clipShape(Circle())
                    }
                    .disabled(newCommentText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 12)
                .background(App180Colors.cardBackground)
            }
            .background(App180Colors.darkBackground.ignoresSafeArea())
            .navigationTitle("Hilo")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cerrar") { dismiss() }
                }
            }
            .onAppear(perform: startListeningComments)
            .onDisappear {
                listener?.remove()
                listener = nil
            }
        }
    }
    
    private func startListeningComments() {
        guard listener == nil else { return }
        listener = Firestore.firestore()
            .collection("posts").document(post.id).collection("comments")
            .order(by: "timestamp", descending: false)
            .addSnapshotListener { snapshot, error in
                guard error == nil, let docs = snapshot?.documents else { return }
                self.comments = docs.map { CommunityComment(id: $0.documentID, data: $0.data()) }
            }
    }
    
    private func sendComment() {
        let trimmed = newCommentText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty, let uid = Auth.auth().currentUser?.uid else { return }
        
        let authorName = firestoreService.userProfile?.name.isEmpty == false ? firestoreService.userProfile!.name : "Guerrero"
        let data: [String: Any] = [
            "postId": post.id,
            "authorId": uid,
            "authorName": authorName,
            "text": trimmed,
            "timestamp": Timestamp(date: Date())
        ]
        
        let postRef = Firestore.firestore().collection("posts").document(post.id)
        postRef.collection("comments").addDocument(data: data) { error in
            if error == nil {
                postRef.updateData(["commentCount": FieldValue.increment(Int64(1))])
                newCommentText = ""
            }
        }
    }
}
