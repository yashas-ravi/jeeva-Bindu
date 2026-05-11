package com.jeevabindu.app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.jeevabindu.app.data.model.ChatMessage
import com.jeevabindu.app.data.model.EmergencyAlert
import com.jeevabindu.app.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class Screen { object Landing : Screen(); object Onboarding : Screen(); object Main : Screen() }

class MainViewModel : ViewModel() {

    private val db: FirebaseFirestore = Firebase.firestore

    private val _screen = MutableStateFlow<Screen>(Screen.Landing)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _alerts = MutableStateFlow<List<EmergencyAlert>>(emptyList())
    val alerts: StateFlow<List<EmergencyAlert>> = _alerts.asStateFlow()

    private val _donors = MutableStateFlow<List<UserProfile>>(emptyList())
    val donors: StateFlow<List<UserProfile>> = _donors.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isUpdating = MutableStateFlow(false)
    val isUpdating: StateFlow<Boolean> = _isUpdating.asStateFlow()

    fun setSignInLoading(loading: Boolean) {
        _isLoading.value = loading
    }

    private var currentUid: String? = null

    fun onAuthStateChanged(firebaseUser: FirebaseUser?) {
        if (firebaseUser == null) {
            _screen.value = Screen.Landing
            _profile.value = null
            currentUid = null
        } else {
            currentUid = firebaseUser.uid
            viewModelScope.launch { fetchProfile(firebaseUser.uid) }
            Log.d("AUTH", "User = ${firebaseUser.uid}")
        }
    }

    private suspend fun fetchProfile(uid: String) {

        _isLoading.value = true
        Log.d("AUTH", "Fetching profile...")
        try {

            val snap = db.collection("users")
                .document(uid)
                .get()
                .await()

            if (snap.exists()) {
                val profileData = snap.toObject(UserProfile::class.java)
                if (profileData != null) {
                    _profile.value = profileData
                    _screen.value = Screen.Main

                    listenAlerts(uid)
                    listenDonors(uid)

                    initChat(profileData.displayName)
                    Log.d("AUTH", "Profile loaded: ${profileData.displayName}")
                } else {
                    Log.w("AUTH", "Profile exists but could not be parsed. Redirecting to Onboarding.")
                    _screen.value = Screen.Onboarding
                }
            } else {
                Log.d("AUTH", "Profile does not exist. Redirecting to Onboarding.")
                _screen.value = Screen.Onboarding
            }

        } catch (e: Exception) {

            Log.e("VM", "fetchProfile error", e)

            // IMPORTANT FIX
            // Prevent app getting stuck forever

            _screen.value = Screen.Onboarding

        } finally {

            _isLoading.value = false
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val data = hashMapOf(
                    "uid" to profile.uid,
                    "displayName" to profile.displayName,
                    "email" to profile.email,
                    "mobileNo" to profile.mobileNo,
                    "bloodGroup" to profile.bloodGroup,
                    "age" to profile.age,
                    "location" to profile.location,
                    "longitude" to profile.longitude,
                    "latitude" to profile.latitude,
                    "status" to profile.status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("users").document(profile.uid).set(data).await()
                fetchProfile(profile.uid)
            } catch (e: Exception) {
                Log.e("VM", "saveProfile error", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun listenAlerts(uid: String) {
        db.collection("alerts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                _alerts.value = snap?.documents?.mapNotNull { it.toObject(EmergencyAlert::class.java)?.copy(id = it.id) } ?: emptyList()
            }
    }

    private fun listenDonors(uid: String) {
        db.collection("users").addSnapshotListener { snap, err ->
            if (err != null) return@addSnapshotListener
            _donors.value = snap?.documents?.mapNotNull { it.toObject(UserProfile::class.java) }
                ?.filter { it.status == "available" && it.uid != uid } ?: emptyList()
        }
    }

    fun postAlert(alert: EmergencyAlert) {
        Log.d("POST_ALERT", "Called with: $alert")
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val data = hashMapOf(
                    "requesterId" to alert.requesterId,
                    "bloodGroupNeeded" to alert.bloodGroupNeeded,
                    "hospitalName" to alert.hospitalName,
                    "location" to alert.location,
                    "longitude" to alert.longitude,
                    "latitude" to alert.latitude,
                    "message" to alert.message,
                    "priority" to alert.priority,
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("alerts").add(data).await()
            } catch (e: Exception) {
                Log.e("VM", "postAlert error", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun respondToAlert(alertId: String) {
        viewModelScope.launch {
            try {
                db.collection("alerts").document(alertId)
                    .update("responderId", currentUid, "responderName", _profile.value?.displayName,"responderMobNo", _profile.value?.mobileNo).await()
            } catch (e: Exception) {
                Log.e("VM", "respondToAlert error", e)
            }
        }
    }

    fun resolveAlert(alertId: String) {
        viewModelScope.launch {
            try {
                db.collection("alerts").document(alertId)
                    .update("status", "resolved").await()
            } catch (e: Exception) {
                Log.e("VM", "resolveAlert error", e)
            }
        }
    }

    fun toggleStatus() {
        val uid = currentUid ?: return
        val current = _profile.value ?: return
        val newStatus = if (current.status == "available") "unavailable" else "available"
        viewModelScope.launch {
            _isUpdating.value = true
            try {
                db.collection("users").document(uid).update("status", newStatus).await()
                _profile.value = current.copy(status = newStatus)
            } catch (e: Exception) {
                Log.e("VM", "toggleStatus error", e)
            } finally {
                _isUpdating.value = false
            }
        }
    }

    fun markDonated() {
        val uid = currentUid ?: return
        val current = _profile.value ?: return
        val now = java.time.Instant.now().toString()
        viewModelScope.launch {
            _isUpdating.value = true
            try {
                db.collection("users").document(uid).update(
                    mapOf(
                        "lastDonationDate" to now,
                        "status" to "unavailable"
                    )
                ).await()
                _profile.value = current.copy(lastDonationDate = now, status = "unavailable")
            } catch (e: Exception) {
                Log.e("VM", "markDonated error", e)
            } finally {
                _isUpdating.value = false
            }
        }
    }

    private fun initChat(displayName: String) {
        _chatMessages.value = listOf(
            ChatMessage(
                id = "init",
                userId = currentUid ?: "",
                role = "model",
                text = "Hello $displayName! I'm here to answer any questions about blood donation. Did you know a single donation can save up to 3 lives?",
                createdAt = java.time.Instant.now().toString()
            )
        )
    }

    fun sendChatMessage(text: String) {
        val uid = currentUid ?: return
        val userMsg = ChatMessage(
            id = System.currentTimeMillis().toString(),
            userId = uid,
            role = "user",
            text = text,
            createdAt = java.time.Instant.now().toString()
        )
        _chatMessages.value += userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            try {
                // Build conversation history for Gemini/AI — here we use a simple heuristic
                // In production, call your AI service (Firebase Genkit / Vertex AI)
                val history = _chatMessages.value
                    .filter { it.role != "model" || it.id == "init" }
                    .joinToString("\n") { "[${it.role}]: ${it.text}" }

                // Placeholder AI response (replace with actual API call)
                val aiResponse = generateAwarenessResponse(text, history)

                val modelMsg = ChatMessage(
                    id = (System.currentTimeMillis() + 1).toString(),
                    userId = uid,
                    role = "model",
                    text = aiResponse,
                    createdAt = java.time.Instant.now().toString()
                )
                _chatMessages.value += modelMsg
            } catch (e: Exception) {
                Log.e("VM", "sendChatMessage error", e)
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    private fun generateAwarenessResponse(userInput: String, history: String): String {
        // Implement your AI integration here (e.g., Gemini API, Firebase Genkit)
        // For now, returning informative static responses based on keywords
        return when {
            userInput.lowercase().contains("eligib") ->
                "You're generally eligible to donate whole blood every 56 days (8 weeks). Platelet donors can give more frequently — up to 24 times per year."
            userInput.lowercase().contains("type") || userInput.lowercase().contains("group") ->
                "There are 8 main blood types: A+, A-, B+, B-, AB+, AB-, O+, O-. O- is the universal donor type, while AB+ is the universal recipient."
            userInput.lowercase().contains("safe") || userInput.lowercase().contains("risk") ->
                "Blood donation is very safe. A new, sterile needle is used for each donor. You may feel slight discomfort during the needle insertion, but the process is generally pain-free."
            userInput.lowercase().contains("benefit") ->
                "Donating blood can: help save up to 3 lives per donation, reduce your risk of heart disease, give you a free mini health check-up, and provide a sense of fulfillment."
            userInput.lowercase().contains("prepare") || userInput.lowercase().contains("before") ->
                "Before donating: drink plenty of water, eat a healthy meal, avoid fatty foods, get enough sleep, and bring valid ID. Wear comfortable clothing with sleeves that roll up easily."
            else ->
                "I can't help you with that. Is there something specific about blood donation you'd like to know?"
        }
    }
}
