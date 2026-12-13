package com.example.data.repository

import com.example.data.auth.PendingAuthProfile
import com.example.data.model.EntitlementFeature
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchPlayerSlot
import com.example.data.model.PaymentTransaction
import com.example.data.model.PlayerIdCodec
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionCatalog
import com.example.data.model.SubscriptionHistoryEntry
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.UserAccount
import com.example.data.model.UserSubscription
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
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
      ?: throw IllegalStateException("User must be signed in before accessing Firestore.")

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
        logSnapshotError(error, OperationType.GET, docRef.path, auth.currentUser?.uid ?: "")
        throw error
      }
  }

  fun observeOwnedPlayerProfiles(uid: String): Flow<List<PlayerProfileRecord>> {
    val queryRef = db.collection("players").whereEqualTo("ownerUserId", uid)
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
              "activePlanId" to SubscriptionPlanId.FREE.wireId,
              "favoriteTeams" to listOf("India", "RCB", "Australia"),
              "favoritePlayers" to listOf("Virat Kohli", "J. Bumrah"),
              "reminderMatchIds" to emptyList<String>(),
              "customAlertWickets" to true,
              "customAlertMilestones" to false,
              "customAlertPowerplay" to false,
              "pinnedMatchId" to "",
              "playerUniqueId" to newPlayerId,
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
        playerDocRef.set(
          mapOf(
            "playerUniqueId" to resolvedPlayerId,
            "ownerUserId" to user.uid,
            "displayName" to accountName,
            "roleLabel" to initialRole,
            "matchesPlayed" to 0L,
            "totalRuns" to 0L,
            "totalBalls" to 0L,
            "fours" to 0L,
            "sixes" to 0L,
            "wickets" to 0L,
            "highScore" to 0L,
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

  suspend fun lookupPlayerByUniqueId(rawId: String): Result<PlayerProfileRecord?> {
    val normalized = PlayerIdCodec.normalize(rawId)
    if (!PlayerIdCodec.isValid(normalized)) {
      return Result.failure(IllegalArgumentException("Enter a valid Player Unique ID (e.g. WX-A1B2C3)."))
    }
    val path = "players/$normalized"
    return try {
      requireUserId()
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
          "displayName" to cleanName,
          "roleLabel" to cleanRole,
          "matchesPlayed" to 0L,
          "totalRuns" to 0L,
          "totalBalls" to 0L,
          "fours" to 0L,
          "sixes" to 0L,
          "wickets" to 0L,
          "highScore" to 0L,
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

  suspend fun activateDemoPlan(
    currentPlanId: SubscriptionPlanId,
    existingActiveSub: UserSubscription?,
    targetPlanId: SubscriptionPlanId,
    couponCode: String?,
    idempotencyKey: String,
    customDurationDays: Int? = null,
    provider: String = "demo",
    actionOverride: String? = null,
    notesOverride: String? = null,
  ): Result<PaymentTransaction> {
    var path = "users/unknown/subscriptions"
    return try {
      val uid = requireUserId()
      require(targetPlanId != SubscriptionPlanId.FREE) { "Cannot checkout Free Plan directly." }
      val planSpec = SubscriptionCatalog.findPlan(targetPlanId)
      val cleanCoupon = couponCode?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
      val (validCoupon, discountInr) =
        if (cleanCoupon != null) SubscriptionCatalog.evaluateCoupon(cleanCoupon, planSpec)
        else null to 0
      val finalAmount = (planSpec.priceInr - discountInr).coerceAtLeast(0)

      // Check idempotency key to prevent duplicate demo activations on double tap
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
      val invoiceNumber = "DEMO-INV-$datePart-$suffix"

      val batch = db.batch()
      // If user had an earlier active/cancelled demo subscription, mark it expired so only one is active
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
          "status" to "demo_active",
          "provider" to provider,
          "startedAtMs" to nowMs,
          "expiresAtMs" to expiresMs,
          "cancelAtPeriodEnd" to false,
          "demoMode" to true,
          "couponCode" to validCoupon?.code,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null } as Map<String, Any>
      batch.set(subRef, subPayload)

      val txPayload =
        mapOf(
          "userId" to uid,
          "subscriptionId" to subRef.id,
          "planId" to targetPlanId.wireId,
          "couponCode" to validCoupon?.code,
          "amountInr" to finalAmount.toLong(),
          "discountInr" to discountInr.toLong(),
          "currency" to "INR",
          "provider" to provider,
          "idempotencyKey" to idempotencyKey,
          "status" to "demo_success",
          "invoiceNumber" to invoiceNumber,
          "demoMode" to true,
          "createdAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null } as Map<String, Any>
      batch.set(txRef, txPayload)

      val actionName =
        actionOverride
          ?: if (currentPlanId != SubscriptionPlanId.FREE) "upgraded" else "activated"
      val noteText =
        (notesOverride
          ?: "Demo activation of ${planSpec.name}" +
            (validCoupon?.let { " with coupon ${it.code}" } ?: "")).take(300)

      batch.set(
        histRef,
        mapOf(
          "userId" to uid,
          "subscriptionId" to subRef.id,
          "action" to actionName,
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
          couponCode = validCoupon?.code,
          amountInr = finalAmount.toLong(),
          discountInr = discountInr.toLong(),
          currency = "INR",
          provider = provider,
          idempotencyKey = idempotencyKey,
          status = "demo_success",
          invoiceNumber = invoiceNumber,
          demoMode = true,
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

  suspend fun simulateExpiringSoon(subscription: UserSubscription): Result<Unit> {
    var path = "users/unknown/subscriptions/${subscription.id}"
    return try {
      val uid = requireUserId()
      require(subscription.id.isNotBlank()) { "Subscription ID missing" }
      val subRef = db.collection("users").document(uid).collection("subscriptions").document(subscription.id)
      val histRef = db.collection("users").document(uid).collection("subscription_history").document()
      path = subRef.path
      val soonExpiresMs = System.currentTimeMillis() + (4L * 86_400_000L) // 4 days left (<= 7 days)
      val batch = db.batch()
      batch.update(
        subRef,
        mapOf(
          "status" to "demo_active",
          "cancelAtPeriodEnd" to false,
          "expiresAtMs" to soonExpiresMs,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      )
      batch.set(
        histRef,
        mapOf(
          "userId" to uid,
          "subscriptionId" to subscription.id,
          "action" to "admin_extended",
          "fromPlanId" to subscription.planId,
          "toPlanId" to subscription.planId,
          "notes" to "Demo timer adjusted to 4 days remaining to preview expiring soon status.",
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

  suspend fun extendDemoDays(subscription: UserSubscription, extraDays: Int): Result<Unit> {
    var path = "users/unknown/subscriptions/${subscription.id}"
    return try {
      val uid = requireUserId()
      require(subscription.id.isNotBlank()) { "Subscription ID missing" }
      val subRef = db.collection("users").document(uid).collection("subscriptions").document(subscription.id)
      val histRef = db.collection("users").document(uid).collection("subscription_history").document()
      path = subRef.path
      val baseMs = maxOf(subscription.expiresAtMs, System.currentTimeMillis())
      val newExpires = baseMs + extraDays.toLong() * 86_400_000L
      val batch = db.batch()
      batch.update(
        subRef,
        mapOf(
          "expiresAtMs" to newExpires,
          "status" to "demo_active",
          "cancelAtPeriodEnd" to false,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      )
      batch.set(
        histRef,
        mapOf(
          "userId" to uid,
          "subscriptionId" to subscription.id,
          "action" to "admin_extended",
          "fromPlanId" to subscription.planId,
          "toPlanId" to subscription.planId,
          "notes" to "Demo admin extended subscription by $extraDays days.",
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
            else "Demo admin revoked paid subscription back to Free Plan.",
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
    venue: String,
    totalOvers: Int,
    teamAName: String,
    teamBName: String,
    rosterPlayers: List<MatchPlayerSlot>,
  ): Result<String> {
    var path = "users/unknown/local_matches"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid).collection("local_matches").document()
      path = docRef.path
      val boundedRoster = rosterPlayers.take(22).map { it.toFirestoreMap() }
      val payload =
        mapOf(
          "userId" to uid,
          "matchTitle" to matchTitle.trim().take(100),
          "tournamentName" to tournamentName.trim().take(80),
          "venue" to venue.trim().take(80),
          "totalOvers" to totalOvers.coerceIn(1, 50).toLong(),
          "teamAName" to teamAName.trim().take(40),
          "teamBName" to teamBName.trim().take(40),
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
          "status" to "live",
          "resultText" to "1st innings in progress",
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
    var path = "users/unknown/local_matches/${record.id}"
    return try {
      val uid = requireUserId()
      require(record.id.isNotBlank()) { "Match ID required" }
      val docRef = db.collection("users").document(uid).collection("local_matches").document(record.id)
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
          "status" to record.status,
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
    var path = "users/unknown/local_matches/$matchId"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid).collection("local_matches").document(matchId)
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

  companion object {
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

      // No active paid plan: either expired previously or never purchased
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
        demoMode = true,
        activeSubscriptionDocId = null,
      )
    }
  }
}
