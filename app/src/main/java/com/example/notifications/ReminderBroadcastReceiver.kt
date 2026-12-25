package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val dramaId = intent.getStringExtra(ReminderNotificationHelper.EXTRA_DRAMA_ID) ?: return
        val dramaTitle = intent.getStringExtra(ReminderNotificationHelper.EXTRA_DRAMA_TITLE)
            ?: "K-Drama World"
        val episodeLabel = intent.getStringExtra(ReminderNotificationHelper.EXTRA_EPISODE_LABEL)
            ?: "A new episode"

        ReminderNotificationHelper.showEpisodeNotification(
            context = context,
            dramaId = dramaId,
            dramaTitle = dramaTitle,
            episodeLabel = episodeLabel,
            isConfirmation = false
        )
    }
}
