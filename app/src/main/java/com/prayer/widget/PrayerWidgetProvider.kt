package com.prayer.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews

class PrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) {
            val options = manager.getAppWidgetOptions(id)
            updateWidget(context, manager, id, options)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        id: Int,
        newOptions: Bundle
    ) {
        updateWidget(context, manager, id, newOptions)
    }

    private fun updateWidget(
        context: Context,
        manager: AppWidgetManager,
        id: Int,
        options: Bundle
    ) {
        val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110)
        val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
        val status = PrayerCalculator.getStatus()

        val layoutId = when {
            minH >= 260 -> R.layout.widget_4x6
            minW >= 220 -> R.layout.widget_4x2
            else -> R.layout.widget_2x2
        }

        val views = RemoteViews(context.packageName, layoutId)
        views.setTextViewText(R.id.tv_next_name, status.next.name)
        views.setTextViewText(R.id.tv_next_time, status.next.formatted())
        views.setTextViewText(R.id.tv_remaining, "متبقي: ${status.remainingText}")
        views.setTextViewText(R.id.tv_elapsed, "مضى (${status.prev.name}): ${status.elapsedText}")

        if (layoutId == R.layout.widget_4x6) {
            views.setTextViewText(R.id.tv_fajr, "الفجر  ${status.prayers[0].formatted()}")
            views.setTextViewText(R.id.tv_sunrise, "الشروق  ${status.prayers[1].formatted()}")
            views.setTextViewText(R.id.tv_dhuhr, "الظهر  ${status.prayers[2].formatted()}")
            views.setTextViewText(R.id.tv_asr, "العصر  ${status.prayers[3].formatted()}")
            views.setTextViewText(R.id.tv_maghrib, "المغرب  ${status.prayers[4].formatted()}")
            views.setTextViewText(R.id.tv_isha, "العشاء  ${status.prayers[5].formatted()}")
        }

        val intent = Intent(context, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pending)

        manager.updateAppWidget(id, views)
    }
}
