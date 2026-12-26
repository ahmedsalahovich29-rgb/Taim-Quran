package com.example.data.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AdhanSettingEntity
import com.example.data.local.PrayerTimeEntity
import com.example.receiver.AdhanAlarmReceiver
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_ADHAN = "taim_adhan_channel"
    const val CHANNEL_REMINDERS = "taim_reminders_channel"
    const val CHANNEL_PERSISTENT = "taim_persistent_channel"
    const val PERSISTENT_NOTIF_ID = 9001

    const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_MODE = "extra_mode"
    const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"
    const val EXTRA_PRE_MINUTES = "extra_pre_minutes"
    const val EXTRA_MUEZZIN_ID = "extra_muezzin_id"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val adhanSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val adhanChannel = NotificationChannel(
                CHANNEL_ADHAN,
                context.getString(R.string.notification_channel_adhan),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات الأذان ومواقيت الصلاة الدقيقة"
                enableVibration(true)
                setSound(
                    adhanSound,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            }

            val remindersChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                context.getString(R.string.notification_channel_reminders),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تذكيرات الأذكار وقراءة القرآن والصيام"
            }

            val persistentChannel = NotificationChannel(
                CHANNEL_PERSISTENT,
                context.getString(R.string.notification_channel_persistent),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعار دائم اختياري بموعد الصلاة القادمة"
                setShowBadge(false)
            }

            nm.createNotificationChannels(listOf(adhanChannel, remindersChannel, persistentChannel))
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun schedulePrayerAlarms(
        context: Context,
        prayerTimes: PrayerTimeEntity,
        settings: List<AdhanSettingEntity>,
        sleepMode: Boolean,
        mosqueMode: Boolean
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val timeMap = PrayerTimeCalculator.extractPrayerTimeMap(prayerTimes, settings)
        val exactAllowed = canScheduleExactAlarms(context)

        settings.forEachIndexed { idx, setting ->
            val requestMain = 2000 + idx
            val requestPre = 3000 + idx
            cancelAlarm(context, am, requestMain)
            cancelAlarm(context, am, requestPre)

            if (!setting.enabled || setting.mode == "silent" || mosqueMode) return@forEachIndexed
            if (sleepMode && setting.prayerKey != "fajr") return@forEachIndexed
            if (setting.prayerKey == "sunrise") return@forEachIndexed

            val timeStr = timeMap[setting.prayerKey] ?: return@forEachIndexed
            var triggerAt = PrayerTimeCalculator.timeToMillisToday(timeStr)
            if (triggerAt <= now + 5_000L) {
                triggerAt += 24L * 60L * 60L * 1000L
            }

            val mainIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_KEY, setting.prayerKey)
                putExtra(EXTRA_PRAYER_NAME, setting.displayNameAr)
                putExtra(EXTRA_MODE, setting.mode)
                putExtra(EXTRA_IS_PRE_REMINDER, false)
                putExtra(EXTRA_MUEZZIN_ID, setting.muezzinId)
            }
            val mainPending = PendingIntent.getBroadcast(
                context,
                requestMain,
                mainIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleExactOrFallback(am, triggerAt, mainPending, exactAllowed)

            if (setting.preReminderMinutes > 0) {
                val preAt = triggerAt - setting.preReminderMinutes * 60L * 1000L
                if (preAt > now + 5_000L) {
                    val preIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                        putExtra(EXTRA_PRAYER_KEY, setting.prayerKey)
                        putExtra(EXTRA_PRAYER_NAME, setting.displayNameAr)
                        putExtra(EXTRA_MODE, "notify")
                        putExtra(EXTRA_IS_PRE_REMINDER, true)
                        putExtra(EXTRA_PRE_MINUTES, setting.preReminderMinutes)
                    }
                    val prePending = PendingIntent.getBroadcast(
                        context,
                        requestPre,
                        preIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    scheduleExactOrFallback(am, preAt, prePending, exactAllowed)
                }
            }
        }
    }

    private fun scheduleExactOrFallback(
        am: AlarmManager,
        triggerAt: Long,
        pendingIntent: PendingIntent,
        exactAllowed: Boolean
    ) {
        try {
            if (exactAllowed) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    private fun cancelAlarm(context: Context, am: AlarmManager, requestCode: Int) {
        val intent = Intent(context, AdhanAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) am.cancel(pending)
    }

    fun showAdhanNotification(
        context: Context,
        prayerKey: String,
        prayerName: String,
        mode: String,
        isPreReminder: Boolean,
        preMinutes: Int
    ) {
        if (!hasNotificationPermission(context)) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val openIntent = PendingIntent.getActivity(
            context,
            prayerKey.hashCode(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = if (isPreReminder) {
            "اقترب موعد صلاة $prayerName"
        } else {
            "حان الآن موعد صلاة $prayerName"
        }
        val body = if (isPreReminder) {
            "متبقي $preMinutes دقيقة على أذان $prayerName"
        } else {
            "تقبل الله طاعتكم — تيم قرآن"
        }
        val channel = if (isPreReminder || mode == "notify") CHANNEL_REMINDERS else CHANNEL_ADHAN
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setPriority(if (isPreReminder) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)

        if (mode == "vibrate") {
            builder.setVibrate(longArrayOf(0, 400, 200, 400))
        }
        nm.notify(prayerKey.hashCode() + if (isPreReminder) 500 else 100, builder.build())
    }

    fun updatePersistentNotification(
        context: Context,
        enabled: Boolean,
        cityName: String,
        nextPrayerName: String,
        nextPrayerTime: String
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!enabled || !hasNotificationPermission(context)) {
            nm.cancel(PERSISTENT_NOTIF_ID)
            return
        }
        val openIntent = PendingIntent.getActivity(
            context,
            PERSISTENT_NOTIF_ID,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_PERSISTENT)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("$nextPrayerName • $nextPrayerTime")
            .setContentText("تيم قرآن — $cityName")
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        nm.notify(PERSISTENT_NOTIF_ID, notification)
    }

    fun todayKey(): String = PrayerTimeCalculator.formatDateKey(Calendar.getInstance())
}
