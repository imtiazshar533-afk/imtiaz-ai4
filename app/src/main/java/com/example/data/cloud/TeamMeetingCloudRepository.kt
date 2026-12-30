package com.example.data.cloud

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Locale

private val ALLOWED_SPEAKERS = setOf("owner", "jarvis", "editor", "manager", "munshi")

@Keep
@IgnoreExtraProperties
data class TeamMeetingChatRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val speakerId: String = "owner",
    val speakerName: String = "",
    val role: String = "",
    val message: String = "",
    val meetingTitle: String = "Monthly Team Meeting",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun formattedTime(): String {
        val date = createdAt?.toDate() ?: return "Just now"
        return SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(date)
    }
}

/**
 * Persists every AI Team Meeting message (Owner Imtiaz + Jarvis, Editor, Manager, Munshi)
 * to Firebase Firestore under `/users/{uid}/team_meeting_chats/{messageId}`.
 */
class TeamMeetingCloudRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String = auth.currentUser?.uid
        ?: throw IllegalStateException("Please sign in with Google to save Team Meeting chats.")

    suspend fun saveMessage(
        speakerId: String,
        speakerName: String,
        role: String,
        message: String,
        meetingTitle: String = "Monthly Team Meeting"
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/team_meeting_chats"
        return try {
            val uid = requireUserId()
            val cleanMsg = message.trim().take(2000)
            if (cleanMsg.isEmpty()) return Result.success(Unit)
            val safeSpeakerId = speakerId.lowercase(Locale.ROOT).takeIf { it in ALLOWED_SPEAKERS } ?: "owner"
            val docRef = db.collection("users").document(uid).collection("team_meeting_chats").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "speakerId" to safeSpeakerId,
                "speakerName" to speakerName.trim().ifBlank { "Imtiaz AI" }.take(80),
                "role" to role.trim().ifBlank { "Team" }.take(80),
                "message" to cleanMsg,
                "meetingTitle" to meetingTitle.trim().ifBlank { "Monthly Team Meeting" }.take(100),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeMessages(limitCount: Long = 60L): Flow<List<TeamMeetingChatRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/team_meeting_chats"
        emitAll(
            db.collection("users").document(uid).collection("team_meeting_chats")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TeamMeetingChatRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }
}
