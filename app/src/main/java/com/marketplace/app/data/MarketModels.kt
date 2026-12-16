package com.marketplace.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class UserProfile(
    val uid: String,
    val username: String,
    val usernameLowercase: String,
    val email: String
)

data class Listing(
    val id: String = "",
    val uid: String = "",
    val username: String = "",
    val name: String = "",
    val nameLowercase: String = "",
    val category: String = "",
    val categoryLowercase: String = "",
    val price: Long = 0L,
    val location: String = "",
    val locationLowercase: String = "",
    val description: String = "",
    val photoBase64: String = "",
    val createdAt: Timestamp? = null
) {
    companion object {
        fun fromDocument(document: DocumentSnapshot): Listing? {
            val uid = document.getString("uid") ?: return null
            return Listing(
                id = document.id,
                uid = uid,
                username = document.getString("username") ?: "seller",
                name = document.getString("name") ?: "",
                nameLowercase = document.getString("nameLowercase") ?: "",
                category = document.getString("category") ?: "",
                categoryLowercase = document.getString("categoryLowercase") ?: "",
                price = document.getLong("price") ?: 0L,
                location = document.getString("location") ?: "",
                locationLowercase = document.getString("locationLowercase") ?: "",
                description = document.getString("description") ?: "",
                photoBase64 = document.getString("photoBase64") ?: "",
                createdAt = document.getTimestamp("createdAt")
            )
        }
    }
}
