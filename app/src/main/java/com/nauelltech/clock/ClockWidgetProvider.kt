package com.nauelltech.clock

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class ClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
        schedule(context)
    }
    override fun onEnabled(context: Context) { schedule(context) }
    override fun onDisabled(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.cancel(tickIntent(context))
    }
    companion object {
        fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.clock_widget)
            views.setImageViewBitmap(R.id.clock_image, ClockRenderer.render())
            manager.updateAppWidget(id, views)
        }
        fun schedule(context: Context) {
            val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            // Best-effort 1-second refresh; Android may batch widget alarms to save battery.
            alarm.setInexactRepeating(AlarmManager.RTC, System.currentTimeMillis()+1_000L,
                1_000L, tickIntent(context))
        }
        private fun tickIntent(context: Context): PendingIntent {
            val intent = Intent(context, ClockTickReceiver::class.java)
            return PendingIntent.getBroadcast(context,410,intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
    }
}
