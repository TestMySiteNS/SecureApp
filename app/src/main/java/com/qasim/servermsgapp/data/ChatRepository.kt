package com.qasim.servermsgapp.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * The only class that talks to Firebase.
 *
 * Firestore layout:
 *   users/{uid}                              -> name, email
 *   chats/{uidA_uidB}/messages/{messageId}   -> senderId, text, timestamp
 */
object ChatRepository {

    private val auth = Firebase.auth
    private val db = Firebase.firestore

    val currentUserId: String?
        get() = auth.currentUser?.uid

    // ---------- Authentication ----------

    suspend fun signUp(name: String, email: String, password: String) {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: error("Sign up failed")
        db.collection("users").document(uid).set(User(uid, name, email)).await()
    }

    suspend fun logIn(email: String, password: String) {
        val user = auth.signInWithEmailAndPassword(email, password).await().user ?: return
        // Make sure the profile exists (e.g. if it failed to save during sign up)
        val ref = db.collection("users").document(user.uid)
        if (!ref.get().await().exists()) {
            ref.set(User(user.uid, email.substringBefore("@"), email)).await()
        }
    }

    fun logOut() = auth.signOut()

    // ---------- Users ----------

    /** Live list of every user except me. */
    fun usersFlow(): Flow<List<User>> = callbackFlow {
        val registration = db.collection("users")
            .orderBy("name")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val me = currentUserId
                val users = snapshot?.documents
                    ?.mapNotNull { it.toObject(User::class.java) }
                    ?.filter { it.uid != me }
                    .orEmpty()
                trySend(users)
            }
        awaitClose { registration.remove() }
    }

    // ---------- Messages ----------

    /** Same ID for both people, e.g. "abc_xyz" (UIDs sorted). */
    private fun chatId(uid1: String, uid2: String) = listOf(uid1, uid2).sorted().joinToString("_")

    private fun messagesRef(otherUid: String) =
        db.collection("chats")
            .document(chatId(currentUserId.orEmpty(), otherUid))
            .collection("messages")

    /** Live, real-time list of messages in a conversation, oldest first. */
    fun messagesFlow(otherUid: String): Flow<List<Message>> = callbackFlow {
        val registration = messagesRef(otherUid)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents?.map { doc ->
                    Message(
                        id = doc.id,
                        senderId = doc.getString("senderId").orEmpty(),
                        text = doc.getString("text").orEmpty(),
                        // ESTIMATE = show my own message immediately, before the server confirms it
                        timestamp = doc.getTimestamp(
                            "timestamp",
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.toDate()
                    )
                }.orEmpty()
                trySend(messages)
            }
        awaitClose { registration.remove() }
    }

    /** Firestore saves it locally first and syncs when online, so no need to wait. */
    fun sendMessage(otherUid: String, text: String) {
        val me = currentUserId ?: return
        messagesRef(otherUid).add(
            mapOf(
                "senderId" to me,
                "text" to text,
                "timestamp" to FieldValue.serverTimestamp()
            )
        )
    }
}
