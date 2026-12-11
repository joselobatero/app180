package com.example.app180.data

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GamificationManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("App180Prefs", Context.MODE_PRIVATE)

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
    }

    // Points
    fun getPoints(): Int = prefs.getInt("totalPoints", 0)

    fun addPoints(amount: Int) {
        val current = getPoints()
        prefs.edit().putInt("totalPoints", current + amount).apply()
    }

    // Commitments
    fun isCommitmentCompleted(id: String): Boolean {
        return prefs.getBoolean("commit_${id}_${getTodayDateString()}", false)
    }

    fun setCommitmentCompleted(id: String, completed: Boolean) {
        val wasCompleted = isCommitmentCompleted(id)
        prefs.edit().putBoolean("commit_${id}_${getTodayDateString()}", completed).apply()
        
        // Award points only when newly completed
        if (completed && !wasCompleted) {
            addPoints(10)
        } else if (!completed && wasCompleted) {
            // Optional: remove points if unchecked
            val current = getPoints()
            prefs.edit().putInt("totalPoints", (current - 10).coerceAtLeast(0)).apply()
        }
    }

    fun getTodayCompletedCommitmentsCount(): Int {
        val ids = listOf("orar", "biblia", "hablar", "servir")
        return ids.count { isCommitmentCompleted(it) }
    }

    // Devotional
    fun isDevotionalCompletedToday(): Boolean {
        return prefs.getBoolean("devo_${getTodayDateString()}", false)
    }

    fun setDevotionalCompleted() {
        if (!isDevotionalCompletedToday()) {
            prefs.edit().putBoolean("devo_${getTodayDateString()}", true).apply()
            addPoints(50) // Bonus
        }
    }

    // Level calculation
    fun getCurrentLevel(): Int {
        val points = getPoints()
        // Simple formula: every 500 points is a level, plus base level 1
        return (points / 500) + 1
    }

    fun getLevelProgress(): Int {
        return getPoints() % 500
    }

    // Streak
    fun getStreakDays(): Int {
        val installDate = prefs.getLong("lastIncidentDate", 0L)
        if (installDate == 0L) {
            prefs.edit().putLong("lastIncidentDate", System.currentTimeMillis()).apply()
            return 1
        }
        val daysDiff = ((System.currentTimeMillis() - installDate) / (1000 * 60 * 60 * 24)).toInt() + 1
        return daysDiff.coerceAtLeast(1)
    }
}
