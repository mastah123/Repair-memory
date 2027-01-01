package com.repairmemory.app

import android.app.*
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.repairmemory.app.data.AppDatabase
import kotlinx.coroutines.*

private const val ID = 1
private const val CHANNEL = "unfinished"
private const val WEEK = 7 * 24 * 60 * 60 * 1000L

object Reminders {
    private fun scheduler(context: Context) = context.getSystemService(JobScheduler::class.java)
    fun isOn(context: Context) = scheduler(context).getPendingJob(ID) != null

    fun set(context: Context, on: Boolean) {
        if (!on) return scheduler(context).cancel(ID)
        val job = JobInfo.Builder(ID, ComponentName(context, ReminderJob::class.java))
            .setPeriodic(WEEK).setPersisted(true).build()
        scheduler(context).schedule(job)
    }
}

class ReminderJob : JobService() {
    private val scope = CoroutineScope(Dispatchers.IO)
    private var work: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        work = scope.launch {
            val count = AppDatabase.get(applicationContext).dao().unfinishedCount()
            if (count > 0) notifyUnfinished(count)
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        work?.cancel()
        return true
    }

    private fun notifyUnfinished(count: Int) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Unfinished repairs", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Unfinished repairs: $count")
            .setContentText("Tap to pick up where you left off.")
            .setContentIntent(open).setAutoCancel(true).build()
        manager.notify(ID, notification)
    }
}
