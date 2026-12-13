package com.example.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.R
import com.example.data.model.LocalMatchRecord
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.example.data.preferences.LiveScorePreferences
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class LiveScoreSyncWorker(
  appContext: Context,
  workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

  override suspend fun doWork(): Result {
    val prefs = LiveScorePreferences(applicationContext)
    val settings = prefs.currentState()
    if (!LiveScorePinNotifier.canPostNotifications(applicationContext)) {
      return Result.success()
    }
    val hasActiveWatchers =
      (settings.autoLiveScoreEnabled &&
        ((settings.autoFollowTeamsEnabled && settings.followedTeams.isNotEmpty()) ||
          (settings.autoFollowTournamentsEnabled && settings.followedTournaments.isNotEmpty()))) ||
        (settings.manualPinEnabled && settings.manuallyPinnedMatchIds.isNotEmpty())

    if (!hasActiveWatchers) {
      return Result.success()
    }

    return runCatching {
      val dbId = applicationContext.getString(R.string.firestore_database_id)
      val firestore = FirebaseFirestore.getInstance(dbId)

      val matchDocs = firestore.collection("matches").get().await()
      val matches =
        matchDocs.documents.mapNotNull { doc ->
          doc.toObject(LocalMatchRecord::class.java)?.let { record ->
            if (record.id.isBlank()) record.copy(id = doc.id) else record
          }
        }

      val tournamentDocs = firestore.collection("tournaments").get().await()
      val tournaments =
        tournamentDocs.documents.mapNotNull { doc ->
          doc.toObject(TournamentRecord::class.java)?.let { record ->
            if (record.id.isBlank()) record.copy(id = doc.id) else record
          }
        }

      val teamDocs = firestore.collection("teams").get().await()
      val teams =
        teamDocs.documents.mapNotNull { doc ->
          doc.toObject(TeamRecord::class.java)?.let { record ->
            if (record.id.isBlank()) record.copy(id = doc.id) else record
          }
        }

      SmartLiveScoreCoordinator(prefs).syncMatches(
        context = applicationContext,
        matches = matches,
        tournaments = tournaments,
        teams = teams,
      )
      Result.success()
    }.getOrElse {
      Result.retry()
    }
  }
}

object LiveScoreBackgroundScheduler {
  private const val PERIODIC_WORK_NAME = "wicketx_live_score_periodic_sync"

  fun syncSchedule(context: Context, shouldPollInBackground: Boolean) {
    runCatching {
      val workManager = WorkManager.getInstance(context.applicationContext)
      if (!shouldPollInBackground) {
        workManager.cancelUniqueWork(PERIODIC_WORK_NAME)
        return
      }
      val constraints =
        Constraints.Builder()
          .setRequiredNetworkType(NetworkType.CONNECTED)
          .build()
      val request =
        PeriodicWorkRequestBuilder<LiveScoreSyncWorker>(15, TimeUnit.MINUTES)
          .setConstraints(constraints)
          .build()
      workManager.enqueueUniquePeriodicWork(
        PERIODIC_WORK_NAME,
        ExistingPeriodicWorkPolicy.KEEP,
        request,
      )
    }
  }
}
