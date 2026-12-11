package com.example.app180.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val accountabilityPartnerEmail: String = "",
    val accountabilityPartnerPhone: String = "",
    val preferredMusicPlatform: String = "SPOTIFY",
    val preferredTheme: String = "Serenidad",
    val struggles: List<String> = emptyList(),
    val gender: String = "",
    val maritalStatus: String = ""
)

class UserRepository {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private val usersCollection by lazy { db.collection("users") }

    var lastErrorMessage: String? = null
        private set

    /**
     * Authenticates a user with email and password, sends verification email.
     */
    suspend fun signUp(email: String, pass: String, name: String): Boolean {
        val cleanEmail = email.trim().replace("\\s+".toRegex(), "")
        val cleanPass = pass.trim()
        lastErrorMessage = null

        if (cleanEmail.isEmpty() || cleanPass.isEmpty()) {
            lastErrorMessage = "Por favor ingresa un correo y una contraseña válidos."
            return false
        }

        return try {
            val currentUser = auth.currentUser
            if (currentUser != null && currentUser.email.equals(cleanEmail, ignoreCase = true)) {
                return true
            }

            val result = auth.createUserWithEmailAndPassword(cleanEmail, cleanPass).await()
            try {
                result.user?.sendEmailVerification()?.await()
            } catch (verifyEx: Exception) {
                android.util.Log.w("App180", "Warning sending verification email: ${verifyEx.message}")
            }
            true
        } catch (collisionEx: FirebaseAuthUserCollisionException) {
            // Si el correo ya existe, intentamos iniciar sesión con la misma contraseña
            try {
                auth.signInWithEmailAndPassword(cleanEmail, cleanPass).await()
                true
            } catch (signInEx: Exception) {
                android.util.Log.e("App180", "Email already in use: ${collisionEx.message}", collisionEx)
                lastErrorMessage = "Este correo ya está registrado. Inicia sesión o verifica tu contraseña."
                false
            }
        } catch (weakPassEx: FirebaseAuthWeakPasswordException) {
            android.util.Log.e("App180", "Weak password in signUp: ${weakPassEx.message}", weakPassEx)
            lastErrorMessage = "La contraseña debe tener al menos 6 caracteres."
            false
        } catch (invalidCredEx: FirebaseAuthInvalidCredentialsException) {
            android.util.Log.e("App180", "Invalid credentials in signUp: ${invalidCredEx.message}", invalidCredEx)
            lastErrorMessage = "El formato del correo electrónico no es válido."
            false
        } catch (networkEx: FirebaseNetworkException) {
            android.util.Log.e("App180", "Network error in signUp: ${networkEx.message}", networkEx)
            lastErrorMessage = "Sin conexión a internet. Verifica tu red e intenta de nuevo."
            false
        } catch (e: Exception) {
            android.util.Log.e("App180", "Error in signUp: ${e.message}", e)
            lastErrorMessage = "Error al crear la cuenta. Verifica tus datos o tu conexión."
            false
        }
    }

    /**
     * Authenticates an existing user with email and password.
     */
    suspend fun signIn(email: String, pass: String): Boolean {
        val cleanEmail = email.trim().replace("\\s+".toRegex(), "")
        val cleanPass = pass.trim()
        lastErrorMessage = null

        return try {
            auth.signInWithEmailAndPassword(cleanEmail, cleanPass).await()
            true
        } catch (e: Exception) {
            android.util.Log.e("App180", "Error in signIn: ${e.message}", e)
            false
        }
    }

    /**
     * Saves the user profile during the Onboarding flow.
     */
    suspend fun saveProfile(profile: UserProfile): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        val profileWithUid = profile.copy(uid = uid)
        
        return try {
            usersCollection.document(uid).set(profileWithUid).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Retrieves the user's profile to know their theme and music preferences.
     */
    suspend fun getProfile(): UserProfile? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            val snapshot = usersCollection.document(uid).get().await()
            snapshot.toObject(UserProfile::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Logs an incident in Firestore. A Cloud Function could listen to this
     * collection and automatically send an email/SMS to the Accountability Partner.
     */
    fun logIncident(type: String) {
        val uid = auth.currentUser?.uid ?: return
        
        val incidentData = hashMapOf(
            "uid" to uid,
            "type" to type,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("incidents").add(incidentData)
    }
}
