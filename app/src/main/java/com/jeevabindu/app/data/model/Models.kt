package com.jeevabindu.app.data.model

import com.google.firebase.Timestamp

enum class BloodGroup(val display: String) {
    A_POS("A+"), A_NEG("A-"),
    B_POS("B+"), B_NEG("B-"),
    AB_POS("AB+"), AB_NEG("AB-"),
    O_POS("O+"), O_NEG("O-");

    companion object {
        fun fromString(s: String): BloodGroup =
            entries.firstOrNull { it.display == s } ?: O_POS
    }
}

data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val mobileNo: String = "",
    val photoUrl: String = "",
    val bloodGroup: String = "O+",
    val age: Int = 18,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val location: String = "",
    val lastDonationDate: String? = null,
    val status: String = "available", // "available" | "unavailable"
    val createdAt: Any? = null
)

data class EmergencyAlert(
    val id: String = "",
    val requesterId: String = "",
    val bloodGroupNeeded: String = "O+",
    val hospitalName: String = "",
    val location: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val message: String = "",
    val status: String = "open", // "open" | "resolved"
    val responderId: String? = null,
    val responderName: String = "",
    val responderMobNo: String = "",
    val priority: String = "normal", // "normal" | "urgent"
    val updatedAt: Any? = null
)

data class ChatMessage(
    val id: String = "",
    val userId: String = "",
    val role: String = "user", // "user" | "model"
    val text: String = "",
    val createdAt: String = ""
)
