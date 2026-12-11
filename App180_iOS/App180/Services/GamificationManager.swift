import Foundation

class GamificationManager: ObservableObject {
    @Published var streakDays: Int = 0
    @Published var points: Int = 0
    @Published var level: Int = 1
    @Published var levelProgress: Int = 0
    
    private let defaults = UserDefaults.standard
    private let calendar = Calendar.current
    
    init() {
        loadData()
    }
    
    func loadData() {
        self.streakDays = calculateStreak()
        self.points = defaults.integer(forKey: "user_points")
        self.level = max(1, 1 + (points / 500))
        self.levelProgress = points % 500
    }
    
    func calculateStreak() -> Int {
        guard let startDate = defaults.object(forKey: "streak_start_date") as? Date else {
            let now = Date()
            defaults.set(now, forKey: "streak_start_date")
            return 1
        }
        
        let components = calendar.dateComponents([.day], from: calendar.startOfDay(for: startDate), to: calendar.startOfDay(for: Date()))
        return max(1, (components.day ?? 0) + 1)
    }
    
    func resetStreak() {
        defaults.set(Date(), forKey: "streak_start_date")
        loadData()
    }
    
    func addPoints(_ amount: Int) {
        let current = defaults.integer(forKey: "user_points")
        defaults.set(current + amount, forKey: "user_points")
        loadData()
    }
    
    // Commitments
    func isCommitmentCompleted(_ key: String) -> Bool {
        let todayKey = todayDateString() + "_" + key
        return defaults.bool(forKey: todayKey)
    }
    
    func setCommitmentCompleted(_ key: String, completed: Bool) {
        let todayKey = todayDateString() + "_" + key
        let previous = defaults.bool(forKey: todayKey)
        defaults.set(completed, forKey: todayKey)
        
        if completed && !previous {
            addPoints(10)
        } else if !completed && previous {
            addPoints(-10)
        }
    }
    
    func isDevotionalCompletedToday() -> Bool {
        let todayKey = todayDateString() + "_devotional_completed"
        return defaults.bool(forKey: todayKey)
    }
    
    func setDevotionalCompletedToday() {
        let todayKey = todayDateString() + "_devotional_completed"
        if !defaults.bool(forKey: todayKey) {
            defaults.set(true, forKey: todayKey)
            addPoints(50)
        }
    }
    
    private func todayDateString() -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: Date())
    }
}
