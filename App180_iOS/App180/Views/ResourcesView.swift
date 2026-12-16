import SwiftUI

struct ResourceItem: Identifiable {
    let id = UUID()
    let title: String
    let subtitle: String
    let author: String
    let url: String
}

struct ResourcesView: View {
    @ObservedObject var firestoreService: FirestoreService
    
    private var resources: [ResourceItem] {
        let gender = firestoreService.userProfile?.gender ?? ""
        let maritalStatus = firestoreService.userProfile?.maritalStatus ?? ""
        
        var list: [ResourceItem] = [
            ResourceItem(
                title: "El oscuro secreto sobre la pornografía",
                subtitle: "El famoso actor comparte abiertamente cómo la adicción casi destruyó su vida y su matrimonio, y cómo encontró libertad.",
                author: "Terry Crews",
                url: "https://www.youtube.com/results?search_query=terry+crews+pornografia+espa%C3%B1ol"
            )
        ]
        
        if gender.localizedCaseInsensitiveContains("Mujer") {
            list.append(ResourceItem(
                title: "Testimonio de una mujer valiente",
                subtitle: "La lucha silenciosa de muchas mujeres contra la adicción, contada desde la vulnerabilidad, la gracia y la victoria en la fe.",
                author: "Seminario de Mujeres",
                url: "https://www.youtube.com/results?search_query=testimonio+mujer+adiccion+pornografia+cristiana"
            ))
        }
        
        if maritalStatus.localizedCaseInsensitiveContains("Casado") {
            list.append(ResourceItem(
                title: "El impacto de la pornografía en el matrimonio",
                subtitle: "Una charla cruda y honesta sobre el daño invisible en la intimidad y cómo el perdón y la gracia reconstruyen la relación.",
                author: "Seminario de Restauración",
                url: "https://www.youtube.com/results?search_query=el+impacto+de+la+pornografia+en+el+matrimonio"
            ))
        } else {
            list.append(ResourceItem(
                title: "Lidiando con la tentación en la soltería",
                subtitle: "Consejos prácticos y bíblicos para mantener la pureza cuando vives solo o estás soltero, evitando el aislamiento.",
                author: "Pastor Sugel Michelén",
                url: "https://www.youtube.com/results?search_query=sugel+michelen+pureza+solteria"
            ))
        }
        
        list.append(contentsOf: [
            ResourceItem(
                title: "La neurociencia de la adicción (y cómo sanar)",
                subtitle: "Descubre qué le sucede a tu cerebro cuando consumes pornografía y cómo la plasticidad cerebral permite la sanidad total.",
                author: "Dr. Carlos Montoya",
                url: "https://www.youtube.com/results?search_query=neurociencia+adiccion+pornografia"
            ),
            ResourceItem(
                title: "Cómo limpiar tu Instagram y Redes",
                subtitle: "Tutorial paso a paso para usar la función de 'No me interesa', bloquear palabras clave y silenciar cuentas que son tropiezo.",
                author: "Guía de Limpieza Digital",
                url: "https://www.youtube.com/results?search_query=como+limpiar+instagram+contenido+inapropiado"
            ),
            ResourceItem(
                title: "Configuración Segura en tu Celular",
                subtitle: "Aprende a bloquear contenido explícito a nivel de sistema operativo y navegador para proteger tus ojos.",
                author: "Guía de Limpieza Digital",
                url: "https://www.youtube.com/results?search_query=bloquear+contenido+explicito+iphone"
            )
        ])
        
        return list
    }
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                VStack(alignment: .leading, spacing: 6) {
                    Text("Recursos de Apoyo")
                        .font(.system(size: 26, weight: .bold))
                        .foregroundColor(App180Colors.textLight)
                    Text("Explora contenido para fortalecer tu mente y espíritu.")
                        .font(.system(size: 14))
                        .foregroundColor(App180Colors.textMuted)
                }
                .padding(.top, 12)
                .padding(.bottom, 4)
                
                ForEach(resources) { item in
                    Button(action: {
                        if let url = URL(string: item.url) {
                            UIApplication.shared.open(url)
                        }
                    }) {
                        VStack(alignment: .leading, spacing: 12) {
                            HStack(spacing: 12) {
                                ZStack {
                                    RoundedRectangle(cornerRadius: 12)
                                        .fill(App180Colors.accentGreen.opacity(0.18))
                                        .frame(width: 42, height: 42)
                                    Image(systemName: "play.circle.fill")
                                        .font(.system(size: 22))
                                        .foregroundColor(App180Colors.accentGreen)
                                }
                                
                                Text(item.title)
                                    .font(.system(size: 16, weight: .bold))
                                    .foregroundColor(App180Colors.textLight)
                                    .multilineTextAlignment(.leading)
                                
                                Spacer()
                            }
                            
                            Text(item.subtitle)
                                .font(.system(size: 13))
                                .foregroundColor(App180Colors.textMuted)
                                .multilineTextAlignment(.leading)
                                .lineSpacing(3)
                            
                            HStack {
                                Text("Por: \(item.author)")
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundColor(App180Colors.accentGreen)
                                Spacer()
                                Image(systemName: "arrow.up.right")
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundColor(App180Colors.textMuted)
                            }
                        }
                        .padding(16)
                        .background(App180Colors.cardBackground)
                        .cornerRadius(16)
                    }
                }
                
                Spacer(minLength: 40)
            }
            .padding(.horizontal, 20)
        }
        .background(App180Colors.darkBackground.ignoresSafeArea())
    }
}
