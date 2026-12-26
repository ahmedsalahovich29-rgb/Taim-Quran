package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.TaimQuranApp
import com.example.data.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdhanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerKey = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_KEY) ?: return
        val prayerName = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val mode = intent.getStringExtra(NotificationHelper.EXTRA_MODE) ?: "adhan"
        val isPre = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_PRE_REMINDER, false)
        val preMin = intent.getIntExtra(NotificationHelper.EXTRA_PRE_MINUTES, 10)

        NotificationHelper.showAdhanNotification(context, prayerKey, prayerName, mode, isPre, preMin)

        if (!isPre) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val app = context.applicationContext as? TaimQuranApp
                    app?.repository?.syncPrayerTimes(forceRemote = false)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
