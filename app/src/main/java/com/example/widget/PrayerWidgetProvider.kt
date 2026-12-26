package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.TaimDatabase
import com.example.data.local.UserPreferences
import com.example.data.util.NotificationHelper
import com.example.data.util.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class PrayerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferences(context).state.first()
                val db = TaimDatabase.getInstance(context)
                val today = db.prayerDao().getPrayerTime(NotificationHelper.todayKey(), prefs.selectedCityId)
                    ?: PrayerTimeCalculator.calculateDaily(
                        Calendar.getInstance(),
                        prefs.selectedCityId,
                        prefs.latitude,
                        prefs.longitude,
                        java.util.TimeZone.getDefault().id,
                        prefs.calculationMethod,
                        prefs.asrSchool,
                        prefs.hijriOffsetDays
                    )
                val offsets = db.prayerDao().getAdhanSettingsList().associate { it.prayerKey to it.minuteOffset }
                val next = PrayerTimeCalculator.computeNextPrayer(today, offsets)
                val isAr = prefs.language == "ar"
                val cityTitle = if (isAr) "تيم قرآن • ${prefs.selectedCityNameAr}" else "Taim Quran • ${prefs.selectedCityNameEn}"
                val nextName = if (isAr) "الصلاة القادمة: ${next.nameAr}" else "Next: ${next.nameEn}"
                val nextTime = PrayerTimeCalculator.format12Hour(next.timeFormatted, isAr)

                val clickIntent = PendingIntent.getActivity(
                    context, 0, Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                appWidgetIds.forEach { widgetId ->
                    val views = RemoteViews(context.packageName, R.layout.widget_prayer_times).apply {
                        setTextViewText(R.id.widget_city_title, cityTitle)
                        setTextViewText(R.id.widget_next_prayer_name, nextName)
                        setTextViewText(R.id.widget_next_prayer_time, nextTime)
                        setOnClickPendingIntent(R.id.widget_root, clickIntent)
                    }
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
