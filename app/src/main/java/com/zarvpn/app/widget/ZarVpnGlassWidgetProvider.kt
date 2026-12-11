package com.zarvpn.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.zarvpn.app.R
import com.zarvpn.app.core.ExitLocationResolver
import com.zarvpn.app.data.model.VpnConnectionState
import com.zarvpn.app.util.JalaliCalendar

/**
 * Widget Style 4: Frosted Glass Capsule (4x1 Minimalist Semi-Transparent Pill)
 */
class ZarVpnGlassWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, id)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ZarWidgetHelper.ACTION_TOGGLE_VPN) {
            ZarWidgetHelper.handleToggleAction(context)
        }
    }

    companion object {
        fun updateAllInstances(context: Context, mgr: AppWidgetManager) {
            try {
                val ids = mgr.getAppWidgetIds(ComponentName(context, ZarVpnGlassWidgetProvider::class.java))
                ids?.forEach { updateSingleWidget(context, mgr, it) }
            } catch (_: Throwable) {
            }
        }

        private fun updateSingleWidget(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_zar_glass)
            val snap = ZarWidgetHelper.readSnapshot(context)
            val status = snap.status
            val selectedServer = snap.selectedServer
            val selectedSub = snap.selectedSub
            val lang = snap.language
            val tr = { fa: String, en: String, ru: String -> ZarWidgetHelper.tr(lang, fa, en, ru) }

            when (status.state) {
                VpnConnectionState.CONNECTED_VERIFIED -> {
                    views.setImageViewResource(R.id.glassStatusDot, R.drawable.widget_dot_connected)
                    views.setInt(R.id.glassToggleBtn, "setBackgroundResource", R.drawable.widget_orb_connected)
                    views.setInt(R.id.glassPowerIcon, "setColorFilter", Color.parseColor("#04221B"))
                    val loc = ExitLocationResolver.formatLocalizedExitLocation(
                        status.exitCountryCode,
                        status.exitCityRaw,
                        status.exitLocationDisplayFa,
                        lang
                    ).takeIf { it.isNotBlank() }
                    views.setTextViewText(
                        R.id.glassStatusText,
                        if (loc != null) "${tr("متصل", "Connected", "Подключено")} · $loc"
                        else "${tr("متصل", "Connected", "Подключено")} · ZarVPN"
                    )
                    views.setTextColor(R.id.glassStatusText, Color.parseColor("#00E5B0"))
                }

                VpnConnectionState.CONNECTED_NO_TRAFFIC -> {
                    views.setImageViewResource(R.id.glassStatusDot, R.drawable.widget_dot_busy)
                    views.setInt(R.id.glassToggleBtn, "setBackgroundResource", R.drawable.widget_orb_busy)
                    views.setInt(R.id.glassPowerIcon, "setColorFilter", Color.parseColor("#FDE68A"))
                    views.setTextViewText(R.id.glassStatusText, tr("متصل · بدون ترافیک", "Connected · No Traffic", "Подключено · Нет трафика"))
                    views.setTextColor(R.id.glassStatusText, Color.parseColor("#F59E0B"))
                }

                VpnConnectionState.CONNECTING,
                VpnConnectionState.VERIFYING_TRAFFIC,
                VpnConnectionState.RECONNECTING_STATIC_IP -> {
                    views.setImageViewResource(R.id.glassStatusDot, R.drawable.widget_dot_busy)
                    views.setInt(R.id.glassToggleBtn, "setBackgroundResource", R.drawable.widget_orb_busy)
                    views.setInt(R.id.glassPowerIcon, "setColorFilter", Color.parseColor("#FDE68A"))
                    views.setTextViewText(R.id.glassStatusText, tr("در حال اتصال...", "Connecting...", "Подключение..."))
                    views.setTextColor(R.id.glassStatusText, Color.parseColor("#22D3EE"))
                }

                VpnConnectionState.DISCONNECTED,
                VpnConnectionState.ERROR -> {
                    views.setImageViewResource(R.id.glassStatusDot, R.drawable.widget_dot_disconnected)
                    views.setInt(R.id.glassToggleBtn, "setBackgroundResource", R.drawable.widget_orb_disconnected)
                    views.setInt(R.id.glassPowerIcon, "setColorFilter", Color.parseColor("#FFFFFF"))
                    views.setTextViewText(R.id.glassStatusText, tr("ZarVPN · قطع", "ZarVPN · Off", "ZarVPN · Выкл"))
                    views.setTextColor(R.id.glassStatusText, Color.parseColor("#FFFFFF"))
                }
            }

            // Compact subtitle: Server + optional remaining volume
            val srvName = status.activeServerName.ifBlank {
                selectedServer?.name ?: tr("سروری انتخاب نشده", "No server selected", "Сервер не выбран")
            }
            val quotaChip = if (selectedSub != null && !selectedSub.isStandalone && selectedSub.totalBytes > 0L) {
                " · ${JalaliCalendar.formatDataSizeShort(selectedSub.remainingBytes, lang)}"
            } else ""
            views.setTextViewText(R.id.glassSubText, srvName + quotaChip)

            val openPending = ZarWidgetHelper.openAppPendingIntent(context, 3401)
            views.setOnClickPendingIntent(R.id.glassInfoBox, openPending)
            views.setOnClickPendingIntent(R.id.glassStatusDot, openPending)
            views.setOnClickPendingIntent(
                R.id.glassToggleBtn,
                ZarWidgetHelper.togglePendingIntent(context, ZarVpnGlassWidgetProvider::class.java, 3402)
            )

            try {
                mgr.updateAppWidget(widgetId, views)
            } catch (_: Throwable) {
            }
        }
    }
}
