package com.example.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.util.NotificationHelper
import com.example.ui.components.SectionCard
import java.util.Calendar

object ZikrReminder {
    private const val PREFS = "zikr_reminder"
    private const val CHANNEL = "taim_zikr_channel"

    private val messages = listOf(
        "أستغفر الله العظيم وأتوب إليه",
        "اللهم صلِّ وسلم على نبينا محمد",
        "سبحان الله وبحمده، سبحان الله العظيم",
        "لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير",
        "الحمد لله رب العالمين",
        "الله أكبر",
        "لا حول ولا قوة إلا بالله",
        "لا إله إلا أنت سبحانك إني كنت من الظالمين"
    )

    fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun pending(context: Context) = PendingIntent.getBroadcast(
        context, 7700, Intent(context, ZikrReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun setAlarm(context: Context, at: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(context))
        prefs(context).edit().putLong("next", at).apply()
    }

    fun scheduleNext(context: Context) {
        val minutes = prefs(context).getInt("minutes", 0)
        if (minutes > 0) setAlarm(context, System.currentTimeMillis() + minutes * 60_000L)
    }

    /** Restores the alarm after app start or reboot without pushing it later. */
    fun ensure(context: Context) {
        if (prefs(context).getInt("minutes", 0) == 0) return
        val next = prefs(context).getLong("next", 0L)
        if (next > System.currentTimeMillis()) setAlarm(context, next) else scheduleNext(context)
    }

    fun setInterval(context: Context, minutes: Int) {
        prefs(context).edit().putInt("minutes", minutes).apply()
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pending(context))
        scheduleNext(context)
    }

    fun isQuietNow(context: Context): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return prefs(context).getBoolean("quiet", true) && (hour >= 23 || hour < 7)
    }

    fun show(context: Context) {
        if (!NotificationHelper.hasNotificationPermission(context)) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "تذكير الذكر", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val index = prefs(context).getInt("index", 0)
        prefs(context).edit().putInt("index", (index + 1) % messages.size).apply()
        val text = messages[index % messages.size]
        val open = PendingIntent.getActivity(
            context, 7701, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        nm.notify(
            7702,
            NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("اذكر الله")
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
        )
    }
}

class ZikrReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            ZikrReminder.ensure(context)
            return
        }
        if (!ZikrReminder.isQuietNow(context)) ZikrReminder.show(context)
        ZikrReminder.scheduleNext(context)
    }
}

@Composable
fun ZikrReminderCard() {
    val context = LocalContext.current
    var minutes by remember { mutableIntStateOf(ZikrReminder.prefs(context).getInt("minutes", 0)) }
    var quiet by remember { mutableStateOf(ZikrReminder.prefs(context).getBoolean("quiet", true)) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    fun askPermission() {
        if (Build.VERSION.SDK_INT >= 33 && !NotificationHelper.hasNotificationPermission(context)) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    SectionCard {
        Text("تذكير الذكر", style = MaterialTheme.typography.titleLarge)
        val options = listOf(0 to "إيقاف", 15 to "ربع ساعة", 30 to "نصف ساعة", 60 to "ساعة", 120 to "ساعتين", 180 to "٣ ساعات")
        options.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (value, label) ->
                    FilterChip(
                        selected = minutes == value,
                        onClick = {
                            minutes = value
                            ZikrReminder.setInterval(context, value)
                            if (value > 0) askPermission()
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Switch(checked = quiet, onCheckedChange = {
                quiet = it
                ZikrReminder.prefs(context).edit().putBoolean("quiet", it).apply()
            })
            Text("هدوء من ١١ مساءً إلى ٧ صباحاً")
        }
        TextButton(onClick = {
            if (NotificationHelper.hasNotificationPermission(context)) ZikrReminder.show(context) else askPermission()
        }) { Text("جرّب التذكير الآن") }
    }
}
