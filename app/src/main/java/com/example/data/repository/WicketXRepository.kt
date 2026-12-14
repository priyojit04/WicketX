package com.example.data.repository

import com.example.data.auth.PendingAuthProfile
import com.example.data.model.ClubRecord
import com.example.data.model.EntitlementFeature
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchPlayerSlot
import com.example.data.model.ModerationReport
import com.example.data.model.PaginatedLiveMatches
import com.example.data.model.PaymentTransaction
import com.example.data.model.PlayerIdCodec
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionCatalog
import com.example.data.model.SubscriptionHistoryEntry
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.SupportTicket
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.example.data.model.UserAccount
import com.example.data.model.UserSubscription
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class WicketXRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("Please sign in to perform this action.")

  // Public read-only streams (accessible by Guests and Authenticated Users)
  fun observePublicTournaments(): Flow<List<TournamentRecord>> {
    val queryRef =
      db.collection("tournaments")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(50)
    return queryRef.snapshots()
      .map { snap ->
        snap.toObjects(TournamentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }
      .catch { error ->
        logPublicSnapshotError(error, OperationType.LIST, "tournaments")
        emit(emptyList())
      }
  }

  fun observePublicTeams(): Flow<List<TeamRecord>> {
    val queryRef =
      db.collection("teams")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(50)
    return queryRef.snapshots()
      .map { snap ->
        snap.toObjects(TeamRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }
      .catch { error ->
        logPublicSnapshotError(error, OperationType.LIST, "teams")
        emit(emptyList())
      }
  }

  fun observePublicClubs(): Flow<List<ClubRecord>> {
    val queryRef =
      db.collection("clubs")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(50)
    return queryRef.snapshots()
      .map { snap ->
        snap.toObjects(ClubRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }
      .catch { error ->
        logPublicSnapshotError(error, OperationType.LIST, "clubs")
        emit(emptyList())
      }
  }

  fun observeUserSupportTickets(uid: String): Flow<List<SupportTicket>> {
    val queryRef =
      db.collection("support_tickets")
        .whereEqualTo("userId", uid)
        .limit(50)
    return queryRef.snapshots()
      .map { snap ->
        snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .sortedByDescending { it.createdAt?.seconds ?: 0L }
      }
      .catch { error ->
        logSnapshotError(error, OperationType.LIST, "support_tickets", uid)
        emit(emptyList())
      }
  }

  fun observePublicPlayers(): Flow<List<PlayerProfileRecord>> {
    val queryRef =
      db.collection("players")
        .orderBy("totalRuns", Query.Direction.DESCENDING)
        .limit(50)
    return queryRef.snapshots()
      .map { snap ->
        snap.toObjects(PlayerProfileRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }
      .catch { error ->
        logPublicSnapshotError(error, OperationType.LIST, "players")
        emit(emptyList())
      }
  }

  fun observePublicMatches(limitCount: Long = 100L): Flow<List<LocalMatchRecord>> {
    val boundedLimit = limitCount.coerceIn(1L, 500L)
    val queryRef =
      db.collection("matches")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(boundedLimit)
    return queryRef.snapshots()
      .map { snap ->
        snap.toObjects(LocalMatchRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .distinctBy { it.id }
      }
      .catch { error ->
        logPublicSnapshotError(error, OperationType.LIST, "matches")
        emit(emptyList())
      }
  }

  fun observeLiveMatchesPaginated(limitCount: Long = 20L): Flow<PaginatedLiveMatches> {
    val boundedLimit = limitCount.coerceIn(1L, 500L)
    val queryRef =
      db.collection("matches")
        .whereEqualTo("status", "live")
        .limit(boundedLimit)
    return queryRef.snapshots()
      .map { snap ->
        val items =
          snap.toObjects(LocalMatchRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .distinctBy { it.id }
            .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
        PaginatedLiveMatches(
          matches = items,
          pageLimit = boundedLimit,
          hasMore = snap.size() >= boundedLimit,
        )
      }
      .catch { error ->
        logPublicSnapshotError(error, OperationType.LIST, "matches")
        emit(PaginatedLiveMatches(matches = emptyList(), pageLimit = boundedLimit, hasMore = false))
      }
  }

  fun observeModerationReports(): Flow<List<ModerationReport>> {
    val queryRef =
      db.collection("moderation_reports")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(50)
    return queryRef.snapshots()
      .map { snap ->
        snap.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }
      .catch { error ->
        logSnapshotError(error, OperationType.LIST, "moderation_reports", auth.currentUser?.uid ?: "")
        emit(emptyList())
      }
  }

  fun observeUserAccount(uid: String): Flow<UserAccount?> {
    val docRef = db.collection("users").document(uid)
    return docRef.snapshots()
      .map { snap -> snap.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
      .catch { error ->
        logSnapshotError(error, OperationType.GET, docRef.path, uid)
        throw error
      }
  }

  fun observeSubscriptions(uid: String): Flow<List<UserSubscription>> {
    val colRef = db.collection("users").document(uid).collection("subscriptions")
    return colRef.snapshots()
      .map { snap ->
        snap.toObjects(UserSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .sortedByDescending { it.startedAtMs }
      }
      .catch { error ->
        logSnapshotError(error, OperationType.LIST, colRef.path, uid)
        throw error
      }
  }

  fun observeTransactions(uid: String): Flow<List<PaymentTransaction>> {
    val colRef = db.collection("users").document(uid).collection("transactions")
    return colRef.snapshots()
      .map { snap ->
        snap.toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .sortedByDescending { it.createdAt?.seconds ?: 0L }
      }
      .catch { error ->
        logSnapshotError(error, OperationType.LIST, colRef.path, uid)
        throw error
      }
  }

  fun observeHistory(uid: String): Flow<List<SubscriptionHistoryEntry>> {
    val colRef = db.collection("users").document(uid).collection("subscription_history")
    return colRef.snapshots()
      .map { snap ->
        snap.toObjects(SubscriptionHistoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .sortedByDescending { it.createdAt?.seconds ?: 0L }
      }
      .catch { error ->
        logSnapshotError(error, OperationType.LIST, colRef.path, uid)
        throw error
      }
  }

  fun observeLocalMatches(uid: String): Flow<List<LocalMatchRecord>> {
    val colRef = db.collection("users").document(uid).collection("local_matches")
    return colRef.snapshots()
      .map { snap ->
        snap.toObjects(LocalMatchRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .sortedByDescending { it.createdAt?.seconds ?: 0L }
      }
      .catch { error ->
        logSnapshotError(error, OperationType.LIST, colRef.path, uid)
        throw error
      }
  }

  fun observePlayerProfile(playerUniqueId: String): Flow<PlayerProfileRecord?> {
    val normalized = PlayerIdCodec.normalize(playerUniqueId)
    if (!PlayerIdCodec.isValid(normalized)) return flowOf(null)
    val docRef = db.collection("players").document(normalized)
    return docRef.snapshots()
      .map { snap -> snap.toObject(PlayerProfileRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
      .catch { error ->
        logPublicSnapshotError(error, OperationType.GET, docRef.path)
        emit(null)
      }
  }

  fun observeOwnedPlayerProfiles(uid: String): Flow<List<PlayerProfileRecord>> {
    val queryRef = db.collection("players").whereEqualTo("ownerUserId", uid).limit(50)
    return queryRef.snapshots()
      .map { snap ->
        snap.toObjects(PlayerProfileRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .sortedByDescending { it.matchesPlayed }
      }
      .catch { error ->
        logSnapshotError(error, OperationType.LIST, "players", uid)
        throw error
      }
  }

  private fun logSnapshotError(error: Throwable, op: OperationType, path: String, uid: String) {
    val firestoreError =
      generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val toLog = firestoreError ?: (error as? Exception)
    if (toLog != null && auth.currentUser?.uid == uid) {
      handleFirestoreError(toLog, op, path)
    }
  }

  private fun logPublicSnapshotError(error: Throwable, op: OperationType, path: String) {
    val firestoreError =
      generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val toLog = firestoreError ?: (error as? Exception)
    if (toLog != null) {
      handleFirestoreError(toLog, op, path)
    }
  }

  private suspend fun resolveAvailablePlayerUniqueId(uid: String): String {
    val candidate = PlayerIdCodec.deterministicIdForUid(uid)
    val snap = db.collection("players").document(candidate).get().await()
    if (!snap.exists() || snap.getString("ownerUserId") == uid) {
      return candidate
    }
    return PlayerIdCodec.generateRandomId()
  }

  suspend fun ensureUserInitialized(user: FirebaseUser): Result<Unit> {
    val docPath = "users/${user.uid}"
    return try {
      val docRef = db.collection("users").document(user.uid)
      val existing = docRef.get().await()
      val safePhone = (user.phoneNumber ?: "").take(32)
      val fallbackName =
        if (safePhone.isNotBlank()) "Player ${safePhone.takeLast(4)}" else "Cricket Fan"
      val safeName = (user.displayName?.takeIf { it.isNotBlank() } ?: fallbackName).take(80)
      val safeEmail = (user.email ?: "").take(255)

      val resolvedPlayerId =
        if (!existing.exists()) {
          val newPlayerId = resolveAvailablePlayerUniqueId(user.uid)
          val payload =
            mapOf(
              "userId" to user.uid,
              "email" to safeEmail,
              "phoneNumber" to safePhone,
              "fullName" to safeName,
              "role" to "user",
              "suspended" to false,
              "activePlanId" to SubscriptionPlanId.FREE.wireId,
              "favoriteTeams" to listOf("India", "RCB", "Australia"),
              "favoritePlayers" to listOf("Virat Kohli", "J. Bumrah"),
              "reminderMatchIds" to emptyList<String>(),
              "customAlertWickets" to true,
              "customAlertMilestones" to false,
              "customAlertPowerplay" to false,
              "pinnedMatchId" to "",
              "playerUniqueId" to newPlayerId,
              "followedClubIds" to emptyList<String>(),
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          docRef.set(payload).await()
          newPlayerId
        } else {
          val existingPlayerId = existing.getString("playerUniqueId")?.trim().orEmpty()
          if (PlayerIdCodec.isValid(existingPlayerId)) {
            PlayerIdCodec.normalize(existingPlayerId)
          } else {
            val assignedId = resolveAvailablePlayerUniqueId(user.uid)
            docRef.update(
              mapOf(
                "playerUniqueId" to assignedId,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            ).await()
            assignedId
          }
        }

      val playerDocRef = db.collection("players").document(resolvedPlayerId)
      val playerSnap = playerDocRef.get().await()
      if (!playerSnap.exists()) {
        val accountName =
          existing.getString("fullName")?.takeIf { it.isNotBlank() }?.take(80) ?: safeName
        val validRoles = listOf("Batter", "Bowler", "All-Rounder", "Wicketkeeper")
        val initialRole =
          PendingAuthProfile.preferredRole.takeIf { it in validRoles } ?: "All-Rounder"
        val initialPhoto = (user.photoUrl?.toString() ?: "").take(512)
        playerDocRef.set(
          mapOf(
            "playerUniqueId" to resolvedPlayerId,
            "ownerUserId" to user.uid,
            "claimed" to true,
            "displayName" to accountName,
            "roleLabel" to initialRole,
            "nationality" to "",
            "battingStyle" to "",
            "bowlingStyle" to "",
            "photoUrl" to initialPhoto,
            "catches" to 0L,
            "matchesPlayed" to 0L,
            "totalRuns" to 0L,
            "totalBalls" to 0L,
            "fours" to 0L,
            "sixes" to 0L,
            "wickets" to 0L,
            "highScore" to 0L,
            "bowlingBalls" to 0L,
            "runsConceded" to 0L,
            "lastTournamentName" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  // Public lookup allowed for Guests and Authenticated Users
  suspend fun lookupPlayerByUniqueId(rawId: String): Result<PlayerProfileRecord?> {
    val normalized = PlayerIdCodec.normalize(rawId)
    if (!PlayerIdCodec.isValid(normalized)) {
      return Result.failure(IllegalArgumentException("Enter a valid Player Unique ID (e.g. WX-A1B2C3)."))
    }
    val path = "players/$normalized"
    return try {
      val snap = db.collection("players").document(normalized).get().await()
      val profile =
        if (snap.exists()) {
          snap.toObject(PlayerProfileRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } else {
          null
        }
      Result.success(profile)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, path)
      Result.failure(e)
    }
  }

  suspend fun createAdditionalPlayerProfile(
    displayName: String,
    roleLabel: String,
    claimedByCreator: Boolean = false,
  ): Result<PlayerProfileRecord> {
    var path = "players/new"
    return try {
      val uid = requireUserId()
      val cleanName = displayName.trim().take(80)
      require(cleanName.isNotEmpty()) { "Player name is required." }
      val cleanRole = roleLabel.trim().ifEmpty { "All-Rounder" }.take(40)
      val newId = PlayerIdCodec.generateRandomId()
      val docRef = db.collection("players").document(newId)
      path = docRef.path
      docRef.set(
        mapOf(
          "playerUniqueId" to newId,
          "ownerUserId" to uid,
          "claimed" to claimedByCreator,
          "displayName" to cleanName,
          "roleLabel" to cleanRole,
          "matchesPlayed" to 0L,
          "totalRuns" to 0L,
          "totalBalls" to 0L,
          "fours" to 0L,
          "sixes" to 0L,
          "wickets" to 0L,
          "highScore" to 0L,
          "bowlingBalls" to 0L,
          "runsConceded" to 0L,
          "lastTournamentName" to "",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(
        PlayerProfileRecord(
          id = newId,
          playerUniqueId = newId,
          ownerUserId = uid,
          claimed = claimedByCreator,
          displayName = cleanName,
          roleLabel = cleanRole,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun claimAndLinkPlayerProfile(rawPlayerUniqueId: String): Result<PlayerProfileRecord> {
    val normalized = PlayerIdCodec.normalize(rawPlayerUniqueId)
    if (!PlayerIdCodec.isValid(normalized)) {
      return Result.failure(IllegalArgumentException("Enter a valid Player Unique ID (e.g. WX-A1B2C3)."))
    }
    val path = "players/$normalized"
    return try {
      val uid = requireUserId()
      val playerRef = db.collection("players").document(normalized)
      val userRef = db.collection("users").document(uid)

      val claimedRecord =
        db.runTransaction { tx ->
          val snap = tx.get(playerRef)
          if (!snap.exists()) {
            throw IllegalStateException("No player profile found for ID $normalized.")
          }
          val ownerUid = snap.getString("ownerUserId").orEmpty()
          val alreadyClaimed = snap.getBoolean("claimed") ?: true
          if (alreadyClaimed && ownerUid != uid) {
            throw IllegalStateException("Player ID $normalized is already claimed by another account.")
          }
          tx.update(
            playerRef,
            mapOf(
              "ownerUserId" to uid,
              "claimed" to true,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          tx.update(
            userRef,
            mapOf(
              "playerUniqueId" to normalized,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          snap.toObject(PlayerProfileRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?.copy(ownerUserId = uid, claimed = true)
            ?: PlayerProfileRecord(id = normalized, playerUniqueId = normalized, ownerUserId = uid, claimed = true)
        }.await()

      Result.success(claimedRecord)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateUserFullName(fullName: String): Result<Unit> {
    var path = "users/unknown"
    return try {
      val uid = requireUserId()
      val cleanName = fullName.trim().take(80)
      require(cleanName.isNotEmpty()) { "Name cannot be empty." }
      path = "users/$uid"
      db.collection("users").document(uid)
        .update(
          mapOf(
            "fullName" to cleanName,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updatePlayerRole(playerUniqueId: String, roleLabel: String): Result<Unit> {
    val normalized = PlayerIdCodec.normalize(playerUniqueId)
    val path = "players/$normalized"
    return try {
      requireUserId()
      require(PlayerIdCodec.isValid(normalized)) { "Invalid Player Unique ID." }
      db.collection("players").document(normalized)
        .update(
          mapOf(
            "roleLabel" to roleLabel.trim().ifEmpty { "All-Rounder" }.take(40),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updatePlayerBio(
    playerUniqueId: String,
    displayName: String,
    roleLabel: String,
    nationality: String,
    battingStyle: String,
    bowlingStyle: String,
    photoUrl: String,
    syncAccountName: Boolean = true,
  ): Result<Unit> {
    val normalized = PlayerIdCodec.normalize(playerUniqueId)
    val path = "players/$normalized"
    return try {
      val uid = requireUserId()
      require(PlayerIdCodec.isValid(normalized)) { "Invalid Player Unique ID." }
      val cleanName = displayName.trim().take(80)
      require(cleanName.length >= 2) { "Player name must be at least 2 characters." }
      val updates =
        mapOf(
          "displayName" to cleanName,
          "roleLabel" to roleLabel.trim().ifEmpty { "All-Rounder" }.take(40),
          "nationality" to nationality.trim().take(60),
          "battingStyle" to battingStyle.trim().take(40),
          "bowlingStyle" to bowlingStyle.trim().take(40),
          "photoUrl" to photoUrl.trim().take(512),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      db.collection("players").document(normalized).update(updates).await()
      if (syncAccountName) {
        db.collection("users").document(uid)
          .update(
            mapOf(
              "fullName" to cleanName,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun createTournament(
    name: String,
    formatTag: String,
    venue: String,
    seasonSummary: String,
    maxTeams: Int,
    organizerName: String,
  ): Result<String> {
    var path = "tournaments/new"
    return try {
      val uid = requireUserId()
      val cleanName = name.trim().take(80)
      require(cleanName.length >= 2) { "Tournament name must be at least 2 characters." }
      val safeFormat = formatTag.takeIf { it in listOf("T20", "ODI", "TEST", "T10") } ?: "T20"
      val cleanVenue = venue.trim().ifEmpty { "Local Cricket Ground" }.take(80)
      val cleanOrgName = organizerName.trim().ifEmpty { "WicketX Organizer" }.take(80)
      val docRef = db.collection("tournaments").document()
      path = docRef.path
      docRef.set(
        mapOf(
          "name" to cleanName,
          "formatTag" to safeFormat,
          "organizerUid" to uid,
          "organizerName" to cleanOrgName,
          "venue" to cleanVenue,
          "seasonSummary" to seasonSummary.trim().ifEmpty { "Community $safeFormat tournament" }.take(300),
          "maxTeams" to maxTeams.coerceIn(2, 32).toLong(),
          "registeredTeamIds" to emptyList<String>(),
          "registeredTeamNames" to emptyList<String>(),
          "status" to "open",
          "moderated" to false,
          "moderationNote" to "",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateTournamentStatus(tournamentId: String, status: String): Result<Unit> {
    val path = "tournaments/$tournamentId"
    return try {
      requireUserId()
      require(status in listOf("open", "live", "completed")) { "Invalid tournament status." }
      db.collection("tournaments").document(tournamentId)
        .update(
          mapOf(
            "status" to status,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteTournament(tournamentId: String): Result<Unit> {
    val path = "tournaments/$tournamentId"
    return try {
      requireUserId()
      db.collection("tournaments").document(tournamentId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun createTeam(
    name: String,
    shortCode: String,
    city: String,
    captainName: String,
    initialRosterIds: List<String> = emptyList(),
  ): Result<String> {
    var path = "teams/new"
    return try {
      val uid = requireUserId()
      val cleanName = name.trim().take(60)
      require(cleanName.length >= 2) { "Team name must be at least 2 characters." }
      val cleanCode =
        shortCode.trim().uppercase().filter { it.isLetterOrDigit() }
          .ifEmpty { cleanName.filter { it.isLetterOrDigit() }.uppercase() }
          .take(5)
          .let { if (it.length < 2) "WX" else it }
      val cleanCaptain = captainName.trim().ifEmpty { "Captain" }.take(80)
      val docRef = db.collection("teams").document()
      path = docRef.path
      docRef.set(
        mapOf(
          "name" to cleanName,
          "shortCode" to cleanCode,
          "city" to city.trim().take(60),
          "captainName" to cleanCaptain,
          "ownerUserId" to uid,
          "rosterPlayerIds" to initialRosterIds.map { PlayerIdCodec.normalize(it) }.distinct().take(25),
          "tournamentIds" to emptyList<String>(),
          "moderated" to false,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun registerTeamInTournament(tournamentId: String, team: TeamRecord): Result<Unit> {
    val path = "tournaments/$tournamentId"
    return try {
      val uid = requireUserId()
      require(team.id.isNotBlank()) { "Team ID is required." }
      require(team.ownerUserId == uid) { "You can only register teams you own." }
      val tourneyRef = db.collection("tournaments").document(tournamentId)
      val teamRef = db.collection("teams").document(team.id)

      db.runTransaction { tx ->
        val tourneySnap = tx.get(tourneyRef)
        if (!tourneySnap.exists()) throw IllegalStateException("Tournament not found.")
        val currentIds =
          (tourneySnap.get("registeredTeamIds") as? List<*>)?.filterIsInstance<String>().orEmpty()
        val currentNames =
          (tourneySnap.get("registeredTeamNames") as? List<*>)?.filterIsInstance<String>().orEmpty()
        val maxTeams = (tourneySnap.getLong("maxTeams") ?: 8L).toInt()
        if (currentIds.contains(team.id)) {
          throw IllegalStateException("${team.name} is already registered in this tournament.")
        }
        if (currentIds.size >= maxTeams) {
          throw IllegalStateException("This tournament has reached its team limit ($maxTeams).")
        }
        tx.update(
          tourneyRef,
          mapOf(
            "registeredTeamIds" to (currentIds + team.id),
            "registeredTeamNames" to (currentNames + team.name),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        tx.update(
          teamRef,
          mapOf(
            "tournamentIds" to (team.tournamentIds + tournamentId).distinct().take(20),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
      }.await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun submitModerationReport(
    targetType: String,
    targetId: String,
    targetName: String,
    reason: String,
  ): Result<Unit> {
    var path = "moderation_reports/new"
    return try {
      val uid = requireUserId()
      val cleanReason = reason.trim().take(300)
      require(cleanReason.length >= 3) { "Please describe the issue (at least 3 characters)." }
      val safeType = targetType.takeIf { it in listOf("tournament", "team", "player", "match") } ?: "tournament"
      val docRef = db.collection("moderation_reports").document()
      path = docRef.path
      docRef.set(
        mapOf(
          "reporterUid" to uid,
          "targetType" to safeType,
          "targetId" to targetId.take(128),
          "targetName" to targetName.trim().ifEmpty { targetId }.take(120),
          "reason" to cleanReason,
          "status" to "open",
          "adminNote" to "",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun adminModerateTournament(
    tournamentId: String,
    suspendTournament: Boolean,
    note: String,
  ): Result<Unit> {
    val path = "tournaments/$tournamentId"
    return try {
      requireUserId()
      db.collection("tournaments").document(tournamentId)
        .update(
          mapOf(
            "status" to if (suspendTournament) "suspended" else "open",
            "moderated" to suspendTournament,
            "moderationNote" to note.trim().take(200),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun adminDeleteTeam(teamId: String): Result<Unit> {
    val path = "teams/$teamId"
    return try {
      requireUserId()
      db.collection("teams").document(teamId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun adminResolveModerationReport(
    reportId: String,
    status: String,
    note: String,
  ): Result<Unit> {
    val path = "moderation_reports/$reportId"
    return try {
      requireUserId()
      require(status in listOf("resolved", "dismissed")) { "Invalid resolution status." }
      db.collection("moderation_reports").document(reportId)
        .update(
          mapOf(
            "status" to status,
            "adminNote" to note.trim().take(240),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateFavoriteTeams(teams: List<String>): Result<Unit> {
    var docPath = "users/unknown"
    return try {
      val uid = requireUserId()
      docPath = "users/$uid"
      val bounded = teams.distinct().take(10)
      db.collection("users").document(uid)
        .update(
          mapOf(
            "favoriteTeams" to bounded,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleFavoritePlayer(playerName: String, current: List<String>): Result<Unit> {
    var docPath = "users/unknown"
    return try {
      val uid = requireUserId()
      docPath = "users/$uid"
      val next =
        if (current.contains(playerName)) current.filterNot { it == playerName }
        else (current + playerName).distinct().take(15)
      db.collection("users").document(uid)
        .update(
          mapOf(
            "favoritePlayers" to next,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleMatchReminder(matchId: String, current: List<String>): Result<Unit> {
    var docPath = "users/unknown"
    return try {
      val uid = requireUserId()
      docPath = "users/$uid"
      val next =
        if (current.contains(matchId)) current.filterNot { it == matchId }
        else (current + matchId).distinct().take(30)
      db.collection("users").document(uid)
        .update(
          mapOf(
            "reminderMatchIds" to next,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateCustomAlerts(wickets: Boolean, milestones: Boolean, powerplay: Boolean): Result<Unit> {
    var docPath = "users/unknown"
    return try {
      val uid = requireUserId()
      docPath = "users/$uid"
      db.collection("users").document(uid)
        .update(
          mapOf(
            "customAlertWickets" to wickets,
            "customAlertMilestones" to milestones,
            "customAlertPowerplay" to powerplay,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updatePinnedMatch(matchId: String): Result<Unit> {
    var docPath = "users/unknown"
    return try {
      val uid = requireUserId()
      docPath = "users/$uid"
      db.collection("users").document(uid)
        .update(
          mapOf(
            "pinnedMatchId" to matchId.take(128),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun refreshSubscriptionStatus(): Result<SubscriptionStatusSummary> {
    var path = "users/unknown/subscriptions"
    return try {
      val uid = requireUserId()
      val userDocRef = db.collection("users").document(uid)
      val subsColRef = userDocRef.collection("subscriptions")
      path = subsColRef.path

      val accountSnap =
        try {
          userDocRef.get(Source.SERVER).await()
        } catch (_: Exception) {
          userDocRef.get().await()
        }
      val subsSnap =
        try {
          subsColRef.get(Source.SERVER).await()
        } catch (_: Exception) {
          subsColRef.get().await()
        }

      val account = accountSnap.toObject(UserAccount::class.java)
      val subscriptions =
        subsSnap.toObjects(UserSubscription::class.java).sortedByDescending { it.startedAtMs }
      val nowMs = System.currentTimeMillis()

      subscriptions
        .filter {
          it.id.isNotBlank() &&
            it.status != "expired" &&
            it.planId != SubscriptionPlanId.FREE.wireId &&
            it.expiresAtMs in 1L..nowMs
        }
        .forEach { expiredSub ->
          expireOrRevokeToFree(expiredSub, isAutoExpiry = true)
        }

      val refreshedSubs =
        if (subscriptions.any { it.status != "expired" && it.planId != SubscriptionPlanId.FREE.wireId && it.expiresAtMs in 1L..nowMs }) {
          subsColRef.get().await().toObjects(UserSubscription::class.java).sortedByDescending { it.startedAtMs }
        } else {
          subscriptions
        }

      Result.success(resolveStatusSummary(account, refreshedSubs, nowMs))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, path)
      Result.failure(e)
    }
  }

  suspend fun verifyBackendPayment(
    planId: SubscriptionPlanId,
    provider: String,
    paymentToken: String,
    orderId: String? = null,
    signature: String? = null,
    idempotencyKey: String = UUID.randomUUID().toString(),
    verificationEndpointUrl: String = "",
  ): Result<SubscriptionStatusSummary> {
    return try {
      val user =
        auth.currentUser
          ?: throw IllegalStateException("Please sign in to verify a subscription payment.")
      require(planId != SubscriptionPlanId.FREE) { "Free plan does not require payment verification." }
      require(provider == "google_play" || provider == "razorpay") {
        "Unsupported payment verification provider: $provider"
      }
      require(paymentToken.isNotBlank()) { "Payment token or purchase ID is required." }

      val endpoint = verificationEndpointUrl.trim()
      if (endpoint.isEmpty()) {
        return Result.failure(
          IllegalStateException(
            "Payment verification server is not configured in this build. Paid plans require server-verified Google Play Billing or Razorpay checkout."
          )
        )
      }
      require(endpoint.startsWith("https://")) {
        "Backend payment verification endpoint must use HTTPS."
      }

      val idToken =
        user.getIdToken(false).await().token
          ?: throw IllegalStateException("Unable to retrieve Firebase ID token for payment verification.")

      withContext(Dispatchers.IO) {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
          requestMethod = "POST"
          connectTimeout = 15_000
          readTimeout = 15_000
          doOutput = true
          setRequestProperty("Content-Type", "application/json; charset=UTF-8")
          setRequestProperty("Authorization", "Bearer $idToken")
        }
        try {
          val bodyJson =
            JSONObject().apply {
              put("planId", planId.wireId)
              put("provider", provider)
              put("paymentToken", paymentToken)
              put("idempotencyKey", idempotencyKey)
              if (!orderId.isNullOrBlank()) put("orderId", orderId)
              if (!signature.isNullOrBlank()) put("signature", signature)
            }
          connection.outputStream.use { out ->
            out.write(bodyJson.toString().toByteArray(Charsets.UTF_8))
          }
          val responseCode = connection.responseCode
          if (responseCode !in 200..299) {
            val errorBody =
              connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            throw IllegalStateException(
              errorBody.ifBlank { "Payment verification failed (HTTP $responseCode)." }
            )
          }
        } finally {
          connection.disconnect()
        }
      }

      refreshSubscriptionStatus()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun adminGrantSubscription(
    currentPlanId: SubscriptionPlanId,
    existingActiveSub: UserSubscription?,
    targetPlanId: SubscriptionPlanId,
    idempotencyKey: String = UUID.randomUUID().toString(),
    customDurationDays: Int? = null,
    notesOverride: String? = null,
  ): Result<PaymentTransaction> {
    var path = "users/unknown/subscriptions"
    return try {
      val uid = requireUserId()
      require(targetPlanId != SubscriptionPlanId.FREE) { "Cannot grant Free plan as a paid subscription." }
      val planSpec = SubscriptionCatalog.findPlan(targetPlanId)

      val txCol = db.collection("users").document(uid).collection("transactions")
      val dupCheck = txCol.whereEqualTo("idempotencyKey", idempotencyKey).get().await()
      if (!dupCheck.isEmpty) {
        val existingTx = dupCheck.documents.first().toObject(PaymentTransaction::class.java)
        if (existingTx != null) return Result.success(existingTx)
      }

      val nowMs = System.currentTimeMillis()
      val durationDays = customDurationDays ?: planSpec.durationDays ?: 30
      val expiresMs = nowMs + durationDays.toLong() * 86_400_000L
      val subRef = db.collection("users").document(uid).collection("subscriptions").document()
      val txRef = txCol.document()
      val histRef = db.collection("users").document(uid).collection("subscription_history").document()
      path = subRef.path

      val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(nowMs))
      val suffix = UUID.randomUUID().toString().take(4).uppercase()
      val invoiceNumber = "ADM-INV-$datePart-$suffix"

      val batch = db.batch()
      if (existingActiveSub != null && existingActiveSub.id.isNotBlank() && existingActiveSub.status != "expired") {
        val oldRef = db.collection("users").document(uid).collection("subscriptions").document(existingActiveSub.id)
        batch.update(
          oldRef,
          mapOf(
            "status" to "expired",
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
      }

      val subPayload =
        mapOf(
          "userId" to uid,
          "planId" to targetPlanId.wireId,
          "status" to "active",
          "provider" to "admin_grant",
          "startedAtMs" to nowMs,
          "expiresAtMs" to expiresMs,
          "cancelAtPeriodEnd" to false,
          "demoMode" to false,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      batch.set(subRef, subPayload)

      val txPayload =
        mapOf(
          "userId" to uid,
          "subscriptionId" to subRef.id,
          "planId" to targetPlanId.wireId,
          "amountInr" to 0L,
          "discountInr" to 0L,
          "currency" to "INR",
          "provider" to "admin_grant",
          "idempotencyKey" to idempotencyKey,
          "status" to "captured",
          "invoiceNumber" to invoiceNumber,
          "demoMode" to false,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      batch.set(txRef, txPayload)

      val noteText =
        (notesOverride ?: "Admin grant of ${planSpec.name}").take(300)

      batch.set(
        histRef,
        mapOf(
          "userId" to uid,
          "subscriptionId" to subRef.id,
          "action" to "admin_granted",
          "fromPlanId" to currentPlanId.wireId,
          "toPlanId" to targetPlanId.wireId,
          "notes" to noteText,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      )

      batch.update(
        db.collection("users").document(uid),
        mapOf(
          "activePlanId" to targetPlanId.wireId,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      )

      batch.commit().await()

      Result.success(
        PaymentTransaction(
          id = txRef.id,
          userId = uid,
          subscriptionId = subRef.id,
          planId = targetPlanId.wireId,
          amountInr = 0L,
          discountInr = 0L,
          currency = "INR",
          provider = "admin_grant",
          idempotencyKey = idempotencyKey,
          status = "captured",
          invoiceNumber = invoiceNumber,
          demoMode = false,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun cancelSubscriptionAtPeriodEnd(subscription: UserSubscription): Result<Unit> {
    var path = "users/unknown/subscriptions/${subscription.id}"
    return try {
      val uid = requireUserId()
      require(subscription.id.isNotBlank()) { "Subscription ID missing" }
      val subRef = db.collection("users").document(uid).collection("subscriptions").document(subscription.id)
      val histRef = db.collection("users").document(uid).collection("subscription_history").document()
      path = subRef.path

      val batch = db.batch()
      batch.update(
        subRef,
        mapOf(
          "status" to "cancelled",
          "cancelAtPeriodEnd" to true,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      )
      batch.set(
        histRef,
        mapOf(
          "userId" to uid,
          "subscriptionId" to subscription.id,
          "action" to "cancelled",
          "fromPlanId" to subscription.planId,
          "toPlanId" to subscription.planId,
          "notes" to "Cancelled at period end; access remains active until expiry.",
          "createdAt" to FieldValue.serverTimestamp(),
        )
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun expireOrRevokeToFree(
    subscription: UserSubscription,
    isAutoExpiry: Boolean,
  ): Result<Unit> {
    var path = "users/unknown/subscriptions/${subscription.id}"
    return try {
      val uid = requireUserId()
      require(subscription.id.isNotBlank()) { "Subscription ID missing" }
      val subRef = db.collection("users").document(uid).collection("subscriptions").document(subscription.id)
      val histRef = db.collection("users").document(uid).collection("subscription_history").document()
      path = subRef.path
      val batch = db.batch()
      batch.update(
        subRef,
        mapOf(
          "status" to "expired",
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      )
      batch.update(
        db.collection("users").document(uid),
        mapOf(
          "activePlanId" to SubscriptionPlanId.FREE.wireId,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      )
      batch.set(
        histRef,
        mapOf(
          "userId" to uid,
          "subscriptionId" to subscription.id,
          "action" to if (isAutoExpiry) "expired_downgrade" else "admin_revoked",
          "fromPlanId" to subscription.planId,
          "toPlanId" to SubscriptionPlanId.FREE.wireId,
          "notes" to
            if (isAutoExpiry) "Subscription expired and automatically downgraded to Free Plan."
            else "Administrator revoked paid subscription back to Free Plan.",
          "createdAt" to FieldValue.serverTimestamp(),
        )
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun createLocalMatch(
    matchTitle: String,
    tournamentName: String,
    tournamentId: String = "",
    venue: String,
    totalOvers: Int,
    teamAName: String,
    teamBName: String,
    rosterPlayers: List<MatchPlayerSlot>,
    creatorName: String = "",
    initialStatus: String = "live",
  ): Result<String> {
    var path = "matches"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("matches").document()
      path = docRef.path
      val cleanTeamA = teamAName.trim().ifEmpty { "Team A" }.take(40)
      val cleanTeamB = teamBName.trim().ifEmpty { "Team B" }.take(40)
      val cleanTitle = matchTitle.trim().ifEmpty { "$cleanTeamA vs $cleanTeamB" }.take(100)
      val cleanVenue = venue.trim().ifEmpty { "Local Ground" }.take(80)
      val cleanCreator =
        creatorName.trim()
          .ifEmpty { auth.currentUser?.displayName?.trim().orEmpty() }
          .ifEmpty { "WicketX Scorer" }
          .take(80)
      val safeStatus = if (initialStatus == "upcoming") "upcoming" else "live"
      val initialSummary =
        if (safeStatus == "upcoming") "Scheduled fixture"
        else "1st innings in progress"
      val boundedRoster = rosterPlayers.take(22).map { it.toFirestoreMap() }
      val payload =
        mapOf(
          "userId" to uid,
          "creatorName" to cleanCreator,
          "matchTitle" to cleanTitle,
          "tournamentName" to tournamentName.trim().take(80),
          "tournamentId" to tournamentId.trim().take(128),
          "venue" to cleanVenue,
          "totalOvers" to totalOvers.coerceIn(1, 50).toLong(),
          "teamAName" to cleanTeamA,
          "teamBName" to cleanTeamB,
          "battingTeamIndex" to 1L,
          "inningsNumber" to 1L,
          "teamARuns" to 0L,
          "teamAWickets" to 0L,
          "teamABalls" to 0L,
          "teamBRuns" to 0L,
          "teamBWickets" to 0L,
          "teamBBalls" to 0L,
          "recentBalls" to emptyList<String>(),
          "rosterPlayers" to boundedRoster,
          "statsSynced" to false,
          "status" to safeStatus,
          "resultText" to initialSummary,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateLocalMatch(record: LocalMatchRecord): Result<Unit> {
    var path = "matches/${record.id}"
    return try {
      requireUserId()
      require(record.id.isNotBlank()) { "Match ID required" }
      val safeStatus =
        record.status.takeIf { it in setOf("live", "upcoming", "completed", "abandoned") } ?: "live"
      val docRef = db.collection("matches").document(record.id)
      path = docRef.path
      docRef.update(
        mapOf(
          "battingTeamIndex" to record.battingTeamIndex,
          "inningsNumber" to record.inningsNumber,
          "teamARuns" to record.teamARuns,
          "teamAWickets" to record.teamAWickets,
          "teamABalls" to record.teamABalls,
          "teamBRuns" to record.teamBRuns,
          "teamBWickets" to record.teamBWickets,
          "teamBBalls" to record.teamBBalls,
          "recentBalls" to record.recentBalls.takeLast(18),
          "rosterPlayers" to record.rosterPlayers.take(22).map { it.toFirestoreMap() },
          "statsSynced" to record.statsSynced,
          "status" to safeStatus,
          "resultText" to record.resultText.take(140),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  /**
   * Syncs tournament/match statistics ONLY to Player Profiles whose slots are linked with a
   * verified Player Unique ID. Guest players added without a Unique ID are intentionally excluded
   * so their data is never added or saved to any persistent player profile.
   */
  suspend fun syncMatchPlayerStatsToProfiles(
    tournamentName: String,
    matchTitle: String,
    rosterPlayers: List<MatchPlayerSlot>,
  ): Result<Int> {
    var path = "players/sync"
    return try {
      requireUserId()
      val linkedSlots = PlayerIdCodec.filterPersistableSlots(rosterPlayers)
      if (linkedSlots.isEmpty()) {
        return Result.success(0)
      }
      val resolvedTournament = tournamentName.trim().ifEmpty { matchTitle.trim() }.take(100)
      val groupedById = linkedSlots.groupBy { PlayerIdCodec.normalize(it.playerUniqueId) }
      var updatedCount = 0

      for ((playerUniqueId, slots) in groupedById) {
        val totalAddRuns = slots.sumOf { it.runs.coerceAtLeast(0L) }
        val totalAddBalls = slots.sumOf { it.balls.coerceAtLeast(0L) }
        val totalAddFours = slots.sumOf { it.fours.coerceAtLeast(0L) }
        val totalAddSixes = slots.sumOf { it.sixes.coerceAtLeast(0L) }
        val totalAddWickets = slots.sumOf { it.wickets.coerceAtLeast(0L) }
        val totalAddBowlingBalls = slots.sumOf { it.bowlingBalls.coerceAtLeast(0L) }
        val totalAddRunsConceded = slots.sumOf { it.runsConceded.coerceAtLeast(0L) }
        val matchBest = slots.maxOfOrNull { it.runs.coerceAtLeast(0L) } ?: 0L

        val playerRef = db.collection("players").document(playerUniqueId)
        path = playerRef.path
        val wasUpdated =
          db.runTransaction { tx ->
            val snap = tx.get(playerRef)
            if (!snap.exists()) return@runTransaction false
            val curMatches = (snap.getLong("matchesPlayed") ?: 0L).coerceAtLeast(0L)
            val curRuns = (snap.getLong("totalRuns") ?: 0L).coerceAtLeast(0L)
            val curBalls = (snap.getLong("totalBalls") ?: 0L).coerceAtLeast(0L)
            val curFours = (snap.getLong("fours") ?: 0L).coerceAtLeast(0L)
            val curSixes = (snap.getLong("sixes") ?: 0L).coerceAtLeast(0L)
            val curWickets = (snap.getLong("wickets") ?: 0L).coerceAtLeast(0L)
            val curHigh = (snap.getLong("highScore") ?: 0L).coerceAtLeast(0L)
            val curBowlBalls = (snap.getLong("bowlingBalls") ?: 0L).coerceAtLeast(0L)
            val curRunsConceded = (snap.getLong("runsConceded") ?: 0L).coerceAtLeast(0L)

            tx.update(
              playerRef,
              mapOf(
                "matchesPlayed" to (curMatches + 1L),
                "totalRuns" to (curRuns + totalAddRuns),
                "totalBalls" to (curBalls + totalAddBalls),
                "fours" to (curFours + totalAddFours),
                "sixes" to (curSixes + totalAddSixes),
                "wickets" to (curWickets + totalAddWickets),
                "highScore" to maxOf(curHigh, matchBest),
                "bowlingBalls" to (curBowlBalls + totalAddBowlingBalls),
                "runsConceded" to (curRunsConceded + totalAddRunsConceded),
                "lastTournamentName" to resolvedTournament,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            true
          }.await()
        if (wasUpdated) updatedCount++
      }

      Result.success(updatedCount)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteLocalMatch(matchId: String): Result<Unit> {
    var path = "matches/$matchId"
    return try {
      requireUserId()
      val docRef = db.collection("matches").document(matchId)
      path = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteTeam(teamId: String): Result<Unit> {
    val path = "teams/$teamId"
    return try {
      requireUserId()
      db.collection("teams").document(teamId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun registerClub(
    name: String,
    shortCode: String,
    city: String,
    homeGround: String,
    category: String,
    description: String,
    ownerName: String,
  ): Result<String> {
    var path = "clubs/new"
    return try {
      val uid = requireUserId()
      val cleanName = name.trim().take(80)
      require(cleanName.length >= 2) { "Club name must be at least 2 characters." }
      val cleanCode =
        shortCode.trim().uppercase().filter { it.isLetterOrDigit() }
          .ifEmpty { cleanName.filter { it.isLetterOrDigit() }.uppercase() }
          .take(6)
          .let { if (it.length < 2) "CLB" else it }
      val allowedCategories = listOf("Community Club", "Academy", "Corporate", "District Association")
      val safeCategory = category.takeIf { it in allowedCategories } ?: "Community Club"
      val cleanOwner = ownerName.trim().ifEmpty { "Club Admin" }.take(80)
      val docRef = db.collection("clubs").document()
      path = docRef.path
      docRef.set(
        mapOf(
          "name" to cleanName,
          "shortCode" to cleanCode,
          "city" to city.trim().take(60),
          "homeGround" to homeGround.trim().take(80),
          "category" to safeCategory,
          "description" to description.trim().take(300),
          "ownerUserId" to uid,
          "ownerName" to cleanOwner,
          "memberUserIds" to listOf(uid),
          "status" to "active",
          "moderated" to false,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteClub(clubId: String): Result<Unit> {
    val path = "clubs/$clubId"
    return try {
      requireUserId()
      db.collection("clubs").document(clubId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun toggleFollowClub(clubId: String, current: List<String>): Result<Unit> {
    var docPath = "users/unknown"
    return try {
      val uid = requireUserId()
      docPath = "users/$uid"
      val next =
        if (current.contains(clubId)) current.filterNot { it == clubId }
        else (current + clubId).distinct().take(30)
      db.collection("users").document(uid)
        .update(
          mapOf(
            "followedClubIds" to next,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun submitSupportTicket(
    userName: String,
    category: String,
    subject: String,
    message: String,
  ): Result<String> {
    var path = "support_tickets/new"
    return try {
      val uid = requireUserId()
      val cleanSubject = subject.trim().take(100)
      val cleanMessage = message.trim().take(500)
      require(cleanSubject.length >= 3) { "Subject must be at least 3 characters." }
      require(cleanMessage.length >= 5) { "Message must be at least 5 characters." }
      val allowedCategories =
        listOf("General Help", "Account & ID", "Scoring & Matches", "Club & Tournament", "Billing & Plans", "Bug Report")
      val safeCategory = category.takeIf { it in allowedCategories } ?: "General Help"
      val safeUserName = userName.trim().ifEmpty { "WicketX Member" }.take(80)
      val docRef = db.collection("support_tickets").document()
      path = docRef.path
      docRef.set(
        mapOf(
          "userId" to uid,
          "userName" to safeUserName,
          "category" to safeCategory,
          "subject" to cleanSubject,
          "message" to cleanMessage,
          "status" to "open",
          "adminReply" to "",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  companion object {
    const val VERIFIED_ADMIN_EMAIL = "priyojitchowdhury2001@gmail.com"

    fun resolveStatusSummary(
      account: UserAccount?,
      subscriptions: List<UserSubscription>,
      nowMs: Long = System.currentTimeMillis(),
    ): SubscriptionStatusSummary {
      val latestSub = subscriptions.firstOrNull()
      val activeCandidate =
        subscriptions.firstOrNull {
          it.status != "expired" && it.planId != SubscriptionPlanId.FREE.wireId &&
            (it.expiresAtMs == 0L || it.expiresAtMs > nowMs)
        }

      if (activeCandidate != null) {
        val planId = SubscriptionPlanId.fromWireId(activeCandidate.planId)
        val planSpec = SubscriptionCatalog.findPlan(planId)
        val sevenDaysMs = 7L * 86_400_000L
        val statusKey =
          when {
            activeCandidate.cancelAtPeriodEnd || activeCandidate.status == "cancelled" -> SubscriptionStatusKey.CANCELLED
            activeCandidate.expiresAtMs - nowMs <= sevenDaysMs -> SubscriptionStatusKey.EXPIRING_SOON
            else -> SubscriptionStatusKey.ACTIVE
          }
        val statusMessage =
          when (statusKey) {
            SubscriptionStatusKey.ACTIVE -> "Your subscription is active."
            SubscriptionStatusKey.EXPIRING_SOON -> "Your subscription is ending soon."
            SubscriptionStatusKey.CANCELLED -> "Your subscription is cancelled but remains active until the expiry date."
            SubscriptionStatusKey.EXPIRED -> "Your subscription has expired. You are now on the Free Plan."
            SubscriptionStatusKey.NONE -> "You haven't purchased a subscription yet."
          }
        val badge =
          if (planId == SubscriptionPlanId.PREMIUM_YEARLY) {
            SubscriptionBadge("PREMIUM MEMBER", "premium")
          } else {
            SubscriptionBadge("PRO MEMBER", "pro")
          }
        val unlocked =
          EntitlementFeature.entries
            .filter { it.requiredTierRank <= planId.tierRank }
            .map { it.label }

        return SubscriptionStatusSummary(
          planId = planId,
          planName = planSpec.name,
          badge = badge,
          statusKey = statusKey,
          statusMessage = statusMessage,
          priceDisplay = planSpec.priceDisplay,
          startedAtMs = activeCandidate.startedAtMs,
          expiresAtMs = activeCandidate.expiresAtMs,
          cancelAtPeriodEnd = activeCandidate.cancelAtPeriodEnd,
          unlockedFeatures = unlocked,
          demoMode = activeCandidate.demoMode,
          activeSubscriptionDocId = activeCandidate.id,
        )
      }

      val hasExpiredPaidHistory =
        latestSub != null && latestSub.planId != SubscriptionPlanId.FREE.wireId
      val freeSpec = SubscriptionCatalog.findPlan(SubscriptionPlanId.FREE)
      return SubscriptionStatusSummary(
        planId = SubscriptionPlanId.FREE,
        planName = freeSpec.name,
        badge = SubscriptionBadge("FREE MEMBER", "free"),
        statusKey = if (hasExpiredPaidHistory) SubscriptionStatusKey.EXPIRED else SubscriptionStatusKey.NONE,
        statusMessage =
          if (hasExpiredPaidHistory) "Your subscription has expired. You are now on the Free Plan."
          else "You haven't purchased a subscription yet.",
        priceDisplay = freeSpec.priceDisplay,
        startedAtMs = account?.createdAt?.toDate()?.time ?: nowMs,
        expiresAtMs = 0L,
        cancelAtPeriodEnd = false,
        unlockedFeatures =
          EntitlementFeature.entries
            .filter { it.requiredTierRank == 0 }
            .map { it.label },
        demoMode = false,
        activeSubscriptionDocId = null,
      )
    }
  }
}
