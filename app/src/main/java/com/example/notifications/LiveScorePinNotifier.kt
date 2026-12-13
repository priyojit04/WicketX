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
  publicMatches: List<LocalMatchRecord>,
): PinnedScoreSummary? {
  if (pinnedMatchId.isBlank()) return null

  val targetId = pinnedMatchId.removePrefix("local:")
  val rec = publicMatches.firstOrNull { it.id == targetId } ?: return null
  val scoreLine =
    if (rec.status == "upcoming") {
      "${rec.teamAName} vs ${rec.teamBName} • Upcoming"
    } else if (rec.inningsNumber == 1L) {
      "${rec.teamAName} ${rec.teamARuns}/${rec.teamAWickets} (${rec.oversDisplay(rec.teamABalls)} ov)"
    } else {
      "${rec.teamBName} ${rec.teamBRuns}/${rec.teamBWickets} (${rec.oversDisplay(rec.teamBBalls)} ov) • ${rec.teamAName} ${rec.teamARuns}/${rec.teamAWickets}"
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

  return PinnedScoreSummary(
    matchId = pinnedMatchId,
    badgeText =
      when (rec.status) {
        "completed" -> "COMPLETED"
        "upcoming" -> "UPCOMING"
        "abandoned" -> "ABANDONED"
        else -> "LIVE"
      },
    titleLine = rec.matchTitle,
    scoreLine = scoreLine,
    summaryLine = detailLine,
    lastBall = rec.recentBalls.lastOrNull(),
    isLocalClub = true,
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
