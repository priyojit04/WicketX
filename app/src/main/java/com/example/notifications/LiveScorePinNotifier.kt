package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchStatus
import com.example.data.repository.CricketCatalogData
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
)

fun resolvePinnedScore(
  pinnedMatchId: String,
  localMatches: List<LocalMatchRecord>,
): PinnedScoreSummary? {
  if (pinnedMatchId.isBlank()) return null

  if (pinnedMatchId.startsWith("local:")) {
    val localId = pinnedMatchId.removePrefix("local:")
    val rec = localMatches.firstOrNull { it.id == localId } ?: return null
    val scoreLine =
      if (rec.inningsNumber == 1L) {
        "${rec.teamAName} ${rec.teamARuns}/${rec.teamAWickets} (${rec.oversDisplay(rec.teamABalls)} ov)"
      } else {
        "${rec.teamBName} ${rec.teamBRuns}/${rec.teamBWickets} (${rec.oversDisplay(rec.teamBBalls)} ov) • ${rec.teamAName} ${rec.teamARuns}/${rec.teamAWickets}"
      }
    return PinnedScoreSummary(
      matchId = pinnedMatchId,
      badgeText = if (rec.status == "live") "CLUB LIVE" else "CLUB FINAL",
      titleLine = rec.matchTitle,
      scoreLine = scoreLine,
      summaryLine = rec.resultText,
      lastBall = rec.recentBalls.lastOrNull(),
      isLocalClub = true,
    )
  }

  val match = CricketCatalogData.matches.firstOrNull { it.id == pinnedMatchId } ?: return null
  val scoreLine =
    if (match.status == MatchStatus.UPCOMING) {
      "${match.teamA.code} vs ${match.teamB.code} • Starts ${match.startTime}"
    } else {
      val bScore = if (match.teamB.yetToBat) "Yet to bat" else match.teamB.formattedScore
      "${match.teamA.code} ${match.teamA.formattedScore}  |  ${match.teamB.code} $bScore"
    }
  val rateSuffix =
    buildList {
      if (match.crr.isNotBlank()) add("CRR ${match.crr}")
      if (match.rrr.isNotBlank()) add("RRR ${match.rrr}")
    }.joinToString(" · ")
  val detailLine =
    if (rateSuffix.isNotBlank()) "${match.summaryLine} ($rateSuffix)"
    else match.summaryLine

  return PinnedScoreSummary(
    matchId = match.id,
    badgeText = match.statusBadge,
    titleLine = match.title,
    scoreLine = scoreLine,
    summaryLine = detailLine,
    lastBall = match.recentBalls.lastOrNull(),
    isLocalClub = false,
  )
}

object LiveScorePinNotifier {
  const val CHANNEL_ID = "wicketx_pinned_score"
  const val NOTIFICATION_ID = 2041
  const val EXTRA_OPEN_MATCH_ID = "extra_open_match_id"

  private val _unpinEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
  val unpinEvents = _unpinEvents.asSharedFlow()

  fun emitUnpinFromNotification() {
    _unpinEvents.tryEmit(Unit)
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
    if (!canPostNotifications(context)) return
    ensureChannel(context)

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_OPEN_MATCH_ID, summary.matchId)
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        context,
        101,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val unpinIntent = Intent(context, LiveScoreUnpinReceiver::class.java)
    val unpinPendingIntent =
      PendingIntent.getBroadcast(
        context,
        102,
        unpinIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification_wicketx)
        .setContentTitle("${summary.badgeText} • ${summary.titleLine}")
        .setContentText(summary.scoreLine)
        .setStyle(NotificationCompat.BigTextStyle().bigText("${summary.scoreLine}\n${summary.summaryLine}"))
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setAutoCancel(false)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setContentIntent(openPendingIntent)
        .addAction(0, context.getString(R.string.unpin_score), unpinPendingIntent)
        .build()

    try {
      NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    } catch (_: SecurityException) {
      // Permission was revoked between check and notify
    }
  }

  fun cancelPinnedNotification(context: Context) {
    NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
  }
}

class LiveScoreUnpinReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    LiveScorePinNotifier.cancelPinnedNotification(context)
    LiveScorePinNotifier.emitUnpinFromNotification()
  }
}
