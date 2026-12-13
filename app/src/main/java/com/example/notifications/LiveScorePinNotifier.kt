package com.example.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.LocalMatchRecord
import com.example.data.preferences.InMemoryLiveScorePreferencesStore
import com.example.data.preferences.LiveScorePreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class PinnedScoreSummary(
  val matchId: String,
  val badgeText: String,
  val titleLine: String,
  val scoreLine: String,
  val summaryLine: String,
  val lastBall: String?,
  val isLocalClub: Boolean,
  val teamAName: String = "",
  val teamBName: String = "",
  val teamAScore: String = "",
  val teamBScore: String = "",
  val oversText: String = "",
  val tournamentName: String = "",
  val trackingLabel: String = "",
  val progressPercent: Int = 0,
  val shortChipText: String = "",
  val statusRaw: String = "live",
)

fun resolvePinnedScore(
  pinnedMatchId: String,
  publicMatches: List<LocalMatchRecord>,
): PinnedScoreSummary? {
  if (pinnedMatchId.isBlank()) return null

  val targetId = InMemoryLiveScorePreferencesStore.normalizeMatchId(pinnedMatchId)
  val rec = publicMatches.firstOrNull { it.id == targetId || it.id == pinnedMatchId } ?: return null
  val teamAScore = "${rec.teamARuns}/${rec.teamAWickets} (${rec.oversDisplay(rec.teamABalls)} ov)"
  val hasTeamBStarted = rec.inningsNumber >= 2L || rec.teamBBalls > 0L || rec.teamBRuns > 0L
  val teamBScore =
    if (hasTeamBStarted) "${rec.teamBRuns}/${rec.teamBWickets} (${rec.oversDisplay(rec.teamBBalls)} ov)"
    else "Yet to bat"

  val scoreLine =
    if (rec.status == "upcoming") {
      "${rec.teamAName} vs ${rec.teamBName} • Upcoming"
    } else if (rec.inningsNumber == 1L) {
      "${rec.teamAName} $teamAScore"
    } else {
      "${rec.teamBName} $teamBScore • ${rec.teamAName} ${rec.teamARuns}/${rec.teamAWickets}"
    }
  val rrr = rec.chaseRrr()
  val rateSuffix =
    if (rec.status == "live") {
      buildList {
        add("CRR ${rec.activeCrr()}")
        if (rrr != null) add("RRR $rrr")
      }.joinToString(" · ")
    } else {
      ""
    }
  val baseSummary = rec.resultText.ifBlank {
    if (rec.status == "live") "Match in progress" else "Completed"
  }
  val detailLine =
    if (rateSuffix.isNotBlank()) "$baseSummary ($rateSuffix)"
    else baseSummary

  val activeRuns = if (rec.battingTeamIndex == 2L) rec.teamBRuns else rec.teamARuns
  val activeWickets = if (rec.battingTeamIndex == 2L) rec.teamBWickets else rec.teamAWickets
  val activeBalls = if (rec.battingTeamIndex == 2L) rec.teamBBalls else rec.teamABalls
  val oversText = "${rec.oversDisplay(activeBalls)}/${rec.totalOvers} ov"

  val maxInningsBalls = (rec.totalOvers.coerceAtLeast(1L) * 6L).toFloat()
  val progressPercent =
    when (rec.status) {
      "completed", "abandoned" -> 100
      "upcoming" -> 0
      else -> {
        val inningsFraction = (activeBalls.toFloat() / maxInningsBalls).coerceIn(0f, 1f)
        if (rec.inningsNumber <= 1L) {
          (inningsFraction * 50f).toInt().coerceIn(5, 50)
        } else {
          (50f + inningsFraction * 50f).toInt().coerceIn(52, 99)
        }
      }
    }

  return PinnedScoreSummary(
    matchId = pinnedMatchId,
    badgeText =
      when (rec.status) {
        "completed" -> "COMPLETED"
        "upcoming" -> "UPCOMING"
        "abandoned" -> "ABANDONED"
        else -> "LIVE"
      },
    titleLine = rec.matchTitle.ifBlank { "${rec.teamAName} vs ${rec.teamBName}" },
    scoreLine = scoreLine,
    summaryLine = detailLine,
    lastBall = rec.recentBalls.lastOrNull(),
    isLocalClub = true,
    teamAName = rec.teamAName,
    teamBName = rec.teamBName,
    teamAScore = teamAScore,
    teamBScore = teamBScore,
    oversText = oversText,
    tournamentName = rec.tournamentName,
    progressPercent = progressPercent,
    shortChipText = "${activeRuns}/${activeWickets}".take(7),
    statusRaw = rec.status,
  )
}

object LiveScorePinNotifier {
  const val CHANNEL_ID = "wicketx_pinned_score"
  const val NOTIFICATION_ID = 2041
  private const val NOTIFICATION_BASE_ID = 2100
  const val EXTRA_OPEN_MATCH_ID = "extra_open_match_id"
  const val EXTRA_MATCH_ID = "extra_match_id"
  const val ACTION_UNPIN_MATCH = "com.example.ACTION_UNPIN_LIVE_MATCH"
  const val ACTION_DISMISS_MATCH = "com.example.ACTION_DISMISS_LIVE_MATCH"

  private val _unpinEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
  val unpinEvents = _unpinEvents.asSharedFlow()

  private val _dismissEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
  val dismissEvents = _dismissEvents.asSharedFlow()

  fun emitUnpinFromNotification(matchId: String = "") {
    _unpinEvents.tryEmit(InMemoryLiveScorePreferencesStore.normalizeMatchId(matchId))
  }

  fun emitDismissFromNotification(matchId: String = "") {
    _dismissEvents.tryEmit(InMemoryLiveScorePreferencesStore.normalizeMatchId(matchId))
  }

  fun notificationIdFor(matchId: String): Int {
    val clean = InMemoryLiveScorePreferencesStore.normalizeMatchId(matchId)
    if (clean.isEmpty()) return NOTIFICATION_ID
    return NOTIFICATION_BASE_ID + ((clean.hashCode() and 0x7FFFFFFF) % 4096)
  }

  fun canPostNotifications(context: Context): Boolean {
    val enabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
    if (!enabled) return false
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun canPostPromotedLiveUpdates(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < 36) return false
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
    return runCatching { manager.canPostPromotedNotifications() }.getOrDefault(false)
  }

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
      if (manager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel =
          NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.pin_channel_name),
            NotificationManager.IMPORTANCE_LOW,
          ).apply {
            description = context.getString(R.string.pin_channel_desc)
            setShowBadge(false)
          }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun showOrUpdatePinnedNotification(context: Context, summary: PinnedScoreSummary) {
    val tracked =
      TrackedLiveMatch(
        matchId = InMemoryLiveScorePreferencesStore.normalizeMatchId(summary.matchId),
        match = LocalMatchRecord(id = summary.matchId, status = summary.statusRaw),
        summary = summary,
        sources = setOf(LiveMatchTrackingSource.MANUAL_PIN),
        priorityRank = 0,
        isNewlyLive = false,
        matchedLabels = listOfNotNull(summary.trackingLabel.takeIf { it.isNotBlank() }),
      )
    showOrUpdateLiveMatchNotification(context, tracked)
  }

  fun showOrUpdateLiveMatchNotification(
    context: Context,
    tracked: TrackedLiveMatch,
  ) {
    if (!canPostNotifications(context)) return
    ensureChannel(context)

    val summary = tracked.summary
    val cleanId = InMemoryLiveScorePreferencesStore.normalizeMatchId(summary.matchId)
    val notifId = notificationIdFor(cleanId)

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        action = "com.example.ACTION_OPEN_LIVE_MATCH_$cleanId"
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_OPEN_MATCH_ID, cleanId)
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        context,
        notifId * 10 + 1,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val unpinIntent =
      Intent(context, LiveScoreUnpinReceiver::class.java).apply {
        action = ACTION_UNPIN_MATCH
        putExtra(EXTRA_MATCH_ID, cleanId)
      }
    val unpinPendingIntent =
      PendingIntent.getBroadcast(
        context,
        notifId * 10 + 2,
        unpinIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val dismissIntent =
      Intent(context, LiveScoreDismissReceiver::class.java).apply {
        action = ACTION_DISMISS_MATCH
        putExtra(EXTRA_MATCH_ID, cleanId)
      }
    val dismissPendingIntent =
      PendingIntent.getBroadcast(
        context,
        notifId * 10 + 3,
        dismissIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val logoBitmap = loadBrandLogoBitmap(context)
    val subTextLabel =
      buildList {
        add(summary.badgeText)
        if (summary.tournamentName.isNotBlank()) add(summary.tournamentName)
        else if (summary.trackingLabel.isNotBlank()) add(summary.trackingLabel)
      }.joinToString(" · ")

    val teamHeader =
      if (summary.teamAName.isNotBlank() && summary.teamBName.isNotBlank()) {
        "${summary.teamAName} vs ${summary.teamBName}"
      } else {
        summary.titleLine
      }
    val expandedLines =
      buildList {
        if (summary.teamAName.isNotBlank()) add("${summary.teamAName}: ${summary.teamAScore}")
        if (summary.teamBName.isNotBlank()) add("${summary.teamBName}: ${summary.teamBScore}")
        add(summary.summaryLine)
        val extraInfo =
          buildList {
            if (summary.lastBall != null) add("Last ball: ${summary.lastBall}")
            if (summary.trackingLabel.isNotBlank()) add(summary.trackingLabel)
          }.joinToString(" · ")
        if (extraInfo.isNotBlank()) add(extraInfo)
      }.joinToString("\n")

    val notification =
      if (Build.VERSION.SDK_INT >= 36) {
        buildApi36LiveUpdateNotification(
          context = context,
          summary = summary,
          subTextLabel = subTextLabel,
          teamHeader = teamHeader,
          logoBitmap = logoBitmap,
          openPendingIntent = openPendingIntent,
          unpinPendingIntent = unpinPendingIntent,
          dismissPendingIntent = dismissPendingIntent,
        )
      } else {
        NotificationCompat.Builder(context, CHANNEL_ID)
          .setSmallIcon(R.drawable.ic_notification_wicketx)
          .apply { if (logoBitmap != null) setLargeIcon(logoBitmap) }
          .setColor(AndroidColor.parseColor("#22C55E"))
          .setSubText(subTextLabel)
          .setContentTitle("${summary.badgeText} • $teamHeader")
          .setContentText(summary.scoreLine)
          .setStyle(
            NotificationCompat.BigTextStyle()
              .setBigContentTitle("$teamHeader (${summary.oversText})")
              .bigText(expandedLines)
          )
          .setOngoing(true)
          .setOnlyAlertOnce(true)
          .setAutoCancel(false)
          .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
          .setPriority(NotificationCompat.PRIORITY_LOW)
          .setContentIntent(openPendingIntent)
          .setDeleteIntent(dismissPendingIntent)
          .addAction(0, context.getString(R.string.open_match_action), openPendingIntent)
          .addAction(0, context.getString(R.string.unpin_score), unpinPendingIntent)
          .build()
      }

    try {
      NotificationManagerCompat.from(context).notify(notifId, notification)
    } catch (_: SecurityException) {
      // Permission revoked between check and notify
    }
  }

  @RequiresApi(36)
  private fun buildApi36LiveUpdateNotification(
    context: Context,
    summary: PinnedScoreSummary,
    subTextLabel: String,
    teamHeader: String,
    logoBitmap: Bitmap?,
    openPendingIntent: PendingIntent,
    unpinPendingIntent: PendingIntent,
    dismissPendingIntent: PendingIntent,
  ): Notification {
    val completedProgress = summary.progressPercent.coerceIn(1, 100)
    val remainingProgress = (100 - completedProgress).coerceAtLeast(1)
    val progressStyle =
      Notification.ProgressStyle()
        .setStyledByProgress(true)
        .setProgress(completedProgress)
        .setProgressSegments(
          listOf(
            Notification.ProgressStyle.Segment(completedProgress)
              .setColor(AndroidColor.parseColor("#22C55E")),
            Notification.ProgressStyle.Segment(remainingProgress)
              .setColor(AndroidColor.parseColor("#1E293B")),
          )
        )
        .setProgressPoints(
          listOf(
            Notification.ProgressStyle.Point(50)
              .setColor(AndroidColor.parseColor("#4AE176")),
          )
        )

    val extras =
      Bundle().apply {
        putBoolean("android.requestPromotedOngoing", true)
      }

    return Notification.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_notification_wicketx)
      .apply { if (logoBitmap != null) setLargeIcon(logoBitmap) }
      .setColor(AndroidColor.parseColor("#22C55E"))
      .setSubText(subTextLabel)
      .setContentTitle("$teamHeader · ${summary.oversText}")
      .setContentText("${summary.scoreLine} • ${summary.summaryLine}")
      .setShortCriticalText(summary.shortChipText.ifBlank { "LIVE" })
      .setStyle(progressStyle)
      .setOngoing(true)
      .setOnlyAlertOnce(true)
      .setAutoCancel(false)
      .setCategory(Notification.CATEGORY_PROGRESS)
      .setVisibility(Notification.VISIBILITY_PUBLIC)
      .setShowWhen(true)
      .setWhen(System.currentTimeMillis())
      .setContentIntent(openPendingIntent)
      .setDeleteIntent(dismissPendingIntent)
      .addExtras(extras)
      .addAction(
        Notification.Action.Builder(
          null,
          context.getString(R.string.open_match_action),
          openPendingIntent,
        ).build()
      )
      .addAction(
        Notification.Action.Builder(
          null,
          context.getString(R.string.unpin_score),
          unpinPendingIntent,
        ).build()
      )
      .build()
  }

  fun finalizeCompletedMatchNotification(
    context: Context,
    summary: PinnedScoreSummary,
  ) {
    val cleanId = InMemoryLiveScorePreferencesStore.normalizeMatchId(summary.matchId)
    val notifId = notificationIdFor(cleanId)
    NotificationManagerCompat.from(context).cancel(notifId)
    if (!canPostNotifications(context)) return
    ensureChannel(context)

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        action = "com.example.ACTION_OPEN_COMPLETED_MATCH_$cleanId"
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_OPEN_MATCH_ID, cleanId)
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        context,
        notifId * 10 + 4,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val logoBitmap = loadBrandLogoBitmap(context)
    val finalTitle =
      if (summary.teamAName.isNotBlank() && summary.teamBName.isNotBlank()) {
        "COMPLETED • ${summary.teamAName} vs ${summary.teamBName}"
      } else {
        "COMPLETED • ${summary.titleLine}"
      }
    val finalBody =
      buildList {
        if (summary.teamAName.isNotBlank()) add("${summary.teamAName}: ${summary.teamAScore}")
        if (summary.teamBName.isNotBlank()) add("${summary.teamBName}: ${summary.teamBScore}")
        add(summary.summaryLine)
      }.joinToString("\n")

    val finalizedNotification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification_wicketx)
        .apply { if (logoBitmap != null) setLargeIcon(logoBitmap) }
        .setColor(AndroidColor.parseColor("#22C55E"))
        .setSubText(summary.tournamentName.ifBlank { "Match Finished" })
        .setContentTitle(finalTitle)
        .setContentText(summary.summaryLine)
        .setStyle(NotificationCompat.BigTextStyle().bigText(finalBody))
        .setOngoing(false)
        .setOnlyAlertOnce(true)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setContentIntent(openPendingIntent)
        .build()

    try {
      NotificationManagerCompat.from(context).notify(notifId, finalizedNotification)
    } catch (_: SecurityException) {
      // Ignore revoked permission
    }
  }

  fun cancelMatchNotification(context: Context, matchId: String) {
    val cleanId = InMemoryLiveScorePreferencesStore.normalizeMatchId(matchId)
    if (cleanId.isNotBlank()) {
      NotificationManagerCompat.from(context).cancel(notificationIdFor(cleanId))
    }
  }

  fun cancelPinnedNotification(context: Context) {
    NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
  }

  private fun loadBrandLogoBitmap(context: Context): Bitmap? {
    return runCatching {
      BitmapFactory.decodeResource(context.resources, R.drawable.wicketx_logo)
    }.getOrNull()
  }
}

class LiveScoreUnpinReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val matchId = intent?.getStringExtra(LiveScorePinNotifier.EXTRA_MATCH_ID).orEmpty()
    if (matchId.isNotBlank()) {
      LiveScorePinNotifier.cancelMatchNotification(context, matchId)
      LiveScorePreferences(context).dismissMatchNotification(matchId)
    } else {
      LiveScorePinNotifier.cancelPinnedNotification(context)
    }
    LiveScorePinNotifier.emitUnpinFromNotification(matchId)
  }
}

class LiveScoreDismissReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val matchId = intent?.getStringExtra(LiveScorePinNotifier.EXTRA_MATCH_ID).orEmpty()
    if (matchId.isNotBlank()) {
      LiveScorePreferences(context).dismissMatchNotification(matchId)
      LiveScorePinNotifier.emitDismissFromNotification(matchId)
    }
  }
}
