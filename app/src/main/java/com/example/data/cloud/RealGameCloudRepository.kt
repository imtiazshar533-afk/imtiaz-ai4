package com.example.data.cloud

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.util.GameLocationTheme
import com.example.util.GameWeather
import com.example.util.RealGameWorldState
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

const val GEEMS_COLLECTION = "Geems"

@Keep
@IgnoreExtraProperties
data class CloudGameSave(
    @DocumentId val id: String = "",
    val userId: String = "",
    val worldTitle: String = "Imtiaz World",
    val location: String = GameLocationTheme.CITY_NIGHT.name,
    val weather: String = GameWeather.CLEAR.name,
    val carCount: Long = 3L,
    val truckCount: Long = 0L,
    val policeCount: Long = 0L,
    val busCount: Long = 0L,
    val bikeCount: Long = 1L,
    val treeDensity: Long = 2L,
    val buildingDensity: Long = 3L,
    val speedMultiplier: Double = 1.0,
    val nightMode: Boolean = true,
    val headlightsEnabled: Boolean = true,
    val playerLane: Double = 0.0,
    val distanceMeters: Double = 0.0,
    val saveCount: Long = 1L,
    val lastPrompt: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toWorldState(): RealGameWorldState {
        val safeLoc = GameLocationTheme.entries.firstOrNull { it.name == location }
            ?: GameLocationTheme.CITY_NIGHT
        val safeWeather = GameWeather.entries.firstOrNull { it.name == weather }
            ?: GameWeather.CLEAR
        val savedMs = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
        val createdMs = createdAt?.toDate()?.time ?: savedMs
        return RealGameWorldState(
            worldName = worldTitle.ifBlank { "Imtiaz World" },
            location = safeLoc,
            weather = safeWeather,
            carCount = carCount.toInt().coerceIn(0, 12),
            truckCount = truckCount.toInt().coerceIn(0, 8),
            policeCount = policeCount.toInt().coerceIn(0, 6),
            busCount = busCount.toInt().coerceIn(0, 5),
            bikeCount = bikeCount.toInt().coerceIn(0, 8),
            treeDensity = treeDensity.toInt().coerceIn(1, 6),
            buildingDensity = buildingDensity.toInt().coerceIn(1, 6),
            trafficSpeedMultiplier = speedMultiplier.toFloat().coerceIn(0.5f, 2.5f),
            isNightMode = nightMode,
            headlightsOn = headlightsEnabled,
            playerX = playerLane.toFloat().coerceIn(-0.85f, 0.85f),
            distanceMeters = distanceMeters.toFloat().coerceAtLeast(0f),
            saveCount = saveCount.toInt().coerceAtLeast(1),
            lastCommand = lastPrompt.take(240),
            createdAtMillis = createdMs,
            lastSavedMillis = savedMs
        )
    }
}

/**
 * Permanent cloud persistence for Real Game Maker inside the user's `Geems` Firestore collection.
 * Path: /Geems/world_{uid} (deletion disabled in firestore.rules so saves stay forever).
 */
class RealGameCloudRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String = auth.currentUser?.uid
        ?: throw IllegalStateException("Please sign in with Google to save to Geems.")

    private fun docIdFor(uid: String): String = "world_$uid"

    suspend fun saveGame(state: RealGameWorldState): Result<Unit> {
        val currentUid = auth.currentUser?.uid
        var docPath = "$GEEMS_COLLECTION/${currentUid?.let(::docIdFor) ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docId = docIdFor(uid)
            val docRef = db.collection(GEEMS_COLLECTION).document(docId)
            docPath = docRef.path

            val safeTitle = state.worldName.trim().ifBlank { "Imtiaz World" }.take(80)
            val safePrompt = state.lastCommand.trim().take(240)
            val existing = docRef.get().await()

            if (existing.exists()) {
                // Partial update: preserve immutable userId and createdAt
                val updateMap = mapOf(
                    "worldTitle" to safeTitle,
                    "location" to state.location.name,
                    "weather" to state.weather.name,
                    "carCount" to state.carCount.coerceIn(0, 12).toLong(),
                    "truckCount" to state.truckCount.coerceIn(0, 8).toLong(),
                    "policeCount" to state.policeCount.coerceIn(0, 6).toLong(),
                    "busCount" to state.busCount.coerceIn(0, 5).toLong(),
                    "bikeCount" to state.bikeCount.coerceIn(0, 8).toLong(),
                    "treeDensity" to state.treeDensity.coerceIn(0, 6).toLong(),
                    "buildingDensity" to state.buildingDensity.coerceIn(0, 6).toLong(),
                    "speedMultiplier" to state.trafficSpeedMultiplier.coerceIn(0.5f, 2.5f).toDouble(),
                    "nightMode" to state.isNightMode,
                    "headlightsEnabled" to state.headlightsOn,
                    "playerLane" to state.playerX.coerceIn(-1f, 1f).toDouble(),
                    "distanceMeters" to state.distanceMeters.coerceAtLeast(0f).toDouble(),
                    "saveCount" to state.saveCount.coerceIn(0, 1_000_000).toLong(),
                    "lastPrompt" to safePrompt,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            } else {
                // Full create payload without @DocumentId "id" field
                val createMap = mapOf(
                    "userId" to uid,
                    "worldTitle" to safeTitle,
                    "location" to state.location.name,
                    "weather" to state.weather.name,
                    "carCount" to state.carCount.coerceIn(0, 12).toLong(),
                    "truckCount" to state.truckCount.coerceIn(0, 8).toLong(),
                    "policeCount" to state.policeCount.coerceIn(0, 6).toLong(),
                    "busCount" to state.busCount.coerceIn(0, 5).toLong(),
                    "bikeCount" to state.bikeCount.coerceIn(0, 8).toLong(),
                    "treeDensity" to state.treeDensity.coerceIn(0, 6).toLong(),
                    "buildingDensity" to state.buildingDensity.coerceIn(0, 6).toLong(),
                    "speedMultiplier" to state.trafficSpeedMultiplier.coerceIn(0.5f, 2.5f).toDouble(),
                    "nightMode" to state.isNightMode,
                    "headlightsEnabled" to state.headlightsOn,
                    "playerLane" to state.playerX.coerceIn(-1f, 1f).toDouble(),
                    "distanceMeters" to state.distanceMeters.coerceAtLeast(0f).toDouble(),
                    "saveCount" to state.saveCount.coerceIn(0, 1_000_000).toLong(),
                    "lastPrompt" to safePrompt,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Loads the user's saved game from `Geems` collection (checks filtered query too,
     * and migrates once from legacy `/users/{uid}/games/main_world` if `Geems` is empty).
     */
    suspend fun loadGame(): Result<RealGameWorldState?> {
        val currentUid = auth.currentUser?.uid
        var docPath = "$GEEMS_COLLECTION/${currentUid?.let(::docIdFor) ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val primaryRef = db.collection(GEEMS_COLLECTION).document(docIdFor(uid))
            docPath = primaryRef.path

            val primarySnap = primaryRef.get().await()
            if (primarySnap.exists()) {
                val save = primarySnap.toObject(CloudGameSave::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                return Result.success(save?.toWorldState())
            }

            // Secondary check: any existing save owned by this user in Geems
            val querySnap = db.collection(GEEMS_COLLECTION)
                .whereEqualTo("userId", uid)
                .limit(1)
                .get()
                .await()
            val matchedDoc = querySnap.documents.firstOrNull()
            if (matchedDoc != null) {
                val save = matchedDoc.toObject(CloudGameSave::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                return Result.success(save?.toWorldState())
            }

            // One-time safe migration from legacy user-scoped save if present
            val legacyRef = db.collection("users").document(uid).collection("games").document("main_world")
            val legacySnap = runCatching { legacyRef.get().await() }.getOrNull()
            if (legacySnap != null && legacySnap.exists()) {
                val migrated = legacySnap.toObject(CloudGameSave::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toWorldState()
                if (migrated != null) {
                    saveGame(migrated)
                    return Result.success(migrated)
                }
            }

            Result.success(null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    fun observeGame(): Flow<RealGameWorldState?> = flow {
        val uid = requireUserId()
        val docId = docIdFor(uid)
        val path = "$GEEMS_COLLECTION/$docId"
        emitAll(
            db.collection(GEEMS_COLLECTION).document(docId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        CloudGameSave::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toWorldState()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }
}
