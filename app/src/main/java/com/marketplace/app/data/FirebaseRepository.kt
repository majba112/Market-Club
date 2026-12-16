package com.marketplace.app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions

/** Firebase data access for the small, free-plan Market Place demonstration. */
class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun createAccount(
        rawUsername: String,
        rawEmail: String,
        password: String,
        onDone: (Result<UserProfile>) -> Unit
    ) {
        val username = rawUsername.trim()
        val usernameLowercase = username.lowercase()
        val email = rawEmail.trim()
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid
                if (uid == null) {
                    onDone(Result.failure(IllegalStateException("Could not create your account.")))
                    return@addOnSuccessListener
                }
                val profile = UserProfile(uid, username, usernameLowercase, email)
                val usernameRef = db.collection("usernames").document(usernameLowercase)
                val userRef = db.collection("users").document(uid)
                db.runTransaction { transaction ->
                    if (transaction.get(usernameRef).exists()) {
                        throw FirebaseFirestoreException("That seller name is already in use.", FirebaseFirestoreException.Code.ABORTED)
                    }
                    transaction.set(usernameRef, mapOf("uid" to uid, "username" to usernameLowercase))
                    transaction.set(userRef, mapOf(
                        "uid" to uid,
                        "username" to username,
                        "usernameLowercase" to usernameLowercase,
                        "email" to email,
                        "createdAt" to FieldValue.serverTimestamp()
                    ))
                    profile
                }.addOnSuccessListener { onDone(Result.success(it)) }
                    .addOnFailureListener { error ->
                        auth.currentUser?.delete()
                        auth.signOut()
                        onDone(Result.failure(error))
                    }
            }
            .addOnFailureListener { onDone(Result.failure(it)) }
    }

    fun addListing(
        rawName: String,
        rawCategory: String,
        price: Long,
        rawLocation: String,
        rawDescription: String,
        photoBase64: String,
        onDone: (Result<Unit>) -> Unit
    ) {
        val user = auth.currentUser
        if (user == null) {
            onDone(Result.failure(IllegalStateException("Please sign in again.")))
            return
        }
        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { profile ->
                val username = profile.getString("username")
                if (username.isNullOrBlank()) {
                    onDone(Result.failure(IllegalStateException("Your seller profile is missing. Please sign in again.")))
                    return@addOnSuccessListener
                }
                val name = rawName.trim()
                val category = rawCategory.trim()
                val location = rawLocation.trim()
                db.collection("listings").document().set(mapOf(
                    "uid" to user.uid,
                    "username" to username,
                    "name" to name,
                    "nameLowercase" to name.lowercase(),
                    "category" to category,
                    "categoryLowercase" to category.lowercase(),
                    "price" to price,
                    "location" to location,
                    "locationLowercase" to location.lowercase(),
                    "description" to rawDescription.trim(),
                    "photoBase64" to photoBase64,
                    "createdAt" to FieldValue.serverTimestamp()
                )).addOnSuccessListener { onDone(Result.success(Unit)) }
                    .addOnFailureListener { onDone(Result.failure(it)) }
            }.addOnFailureListener { onDone(Result.failure(it)) }
    }

    fun listenToFeed(onChanged: (List<Listing>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration =
        db.collection("listings").orderBy("createdAt", Query.Direction.DESCENDING).limit(100)
            .addSnapshotListener { snapshots, error ->
                if (error != null) onError(error)
                else onChanged(snapshots?.documents?.mapNotNull { Listing.fromDocument(it) }.orEmpty())
            }

    fun listenToMyListings(uid: String, onChanged: (List<Listing>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration =
        db.collection("listings").whereEqualTo("uid", uid).addSnapshotListener { snapshots, error ->
            if (error != null) onError(error)
            else onChanged(snapshots?.documents?.mapNotNull { Listing.fromDocument(it) }
                ?.sortedByDescending { it.createdAt?.seconds ?: 0L }.orEmpty())
        }

    fun updateListing(
        listing: Listing,
        rawName: String,
        rawCategory: String,
        price: Long,
        rawLocation: String,
        rawDescription: String,
        photoBase64: String,
        onDone: (Result<Unit>) -> Unit
    ) {
        val name = rawName.trim()
        val category = rawCategory.trim()
        val location = rawLocation.trim()
        db.collection("listings").document(listing.id).set(mapOf(
            "name" to name,
            "nameLowercase" to name.lowercase(),
            "category" to category,
            "categoryLowercase" to category.lowercase(),
            "price" to price,
            "location" to location,
            "locationLowercase" to location.lowercase(),
            "description" to rawDescription.trim(),
            "photoBase64" to photoBase64,
            "updatedAt" to FieldValue.serverTimestamp()
        ), SetOptions.merge()).addOnSuccessListener { onDone(Result.success(Unit)) }
            .addOnFailureListener { onDone(Result.failure(it)) }
    }

    fun deleteListing(id: String, onDone: (Result<Unit>) -> Unit) {
        db.collection("listings").document(id).delete()
            .addOnSuccessListener { onDone(Result.success(Unit)) }
            .addOnFailureListener { onDone(Result.failure(it)) }
    }

    fun listenToFavoriteIds(uid: String, onChanged: (Set<String>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration =
        db.collection("favorites").whereEqualTo("uid", uid).addSnapshotListener { snapshots, error ->
            if (error != null) onError(error)
            else onChanged(snapshots?.documents?.mapNotNull { it.getString("listingId") }?.toSet().orEmpty())
        }

    fun toggleFavorite(listingId: String, currentlyFavorite: Boolean, onDone: (Result<Unit>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onDone(Result.failure(IllegalStateException("Please sign in again.")))
            return
        }
        val ref = db.collection("favorites").document("${uid}_$listingId")
        val task = if (currentlyFavorite) ref.delete() else ref.set(mapOf(
            "uid" to uid,
            "listingId" to listingId,
            "createdAt" to FieldValue.serverTimestamp()
        ))
        task.addOnSuccessListener { onDone(Result.success(Unit)) }
            .addOnFailureListener { onDone(Result.failure(it)) }
    }
}
