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

/**
 * Widget Style 2: Minimal Power Orb (2x2 Square Neon Glass)
 */
class ZarVpnOrbWidgetProvider : AppWidgetProvider() {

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
                val ids = mgr.getAppWidgetIds(ComponentName(context, ZarVpnOrbWidgetProvider::class.java))
                ids?.forEach { updateSingleWidget(context, mgr, it) }
            } catch (_: Throwable) {
            }
        }

        private fun updateSingleWidget(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_zar_orb)
            val snap = ZarWidgetHelper.readSnapshot(context)
            val status = snap.status
            val selectedServer = snap.selectedServer
            val lang = snap.language
            val tr = { fa: String, en: String, ru: String -> ZarWidgetHelper.tr(lang, fa, en, ru) }

            when (status.state) {
                VpnConnectionState.CONNECTED_VERIFIED -> {
                    views.setImageViewResource(R.id.orbStatusDot, R.drawable.widget_dot_connected)
                    views.setInt(R.id.orbToggleBtn, "setBackgroundResource", R.drawable.widget_orb_connected)
                    views.setInt(R.id.orbPowerIcon, "setColorFilter", Color.parseColor("#04221B"))
                    views.setTextViewText(R.id.orbStatusText, tr("متصل", "Connected", "Подключено"))
                    views.setTextColor(R.id.orbStatusText, Color.parseColor("#00E5B0"))
                    val loc = ExitLocationResolver.formatLocalizedExitLocation(
                        status.exitCountryCode,
                        status.exitCityRaw,
                        status.exitLocationDisplayFa,
                        lang
                    ).takeIf { it.isNotBlank() }
                    val subTxt = loc ?: status.activeServerName.ifBlank { selectedServer?.name ?: tr("ایمن", "Secure", "Защищено") }
                    views.setTextViewText(R.id.orbSubText, subTxt)
                }

                VpnConnectionState.CONNECTED_NO_TRAFFIC -> {
                    views.setImageViewResource(R.id.orbStatusDot, R.drawable.widget_dot_busy)
                    views.setInt(R.id.orbToggleBtn, "setBackgroundResource", R.drawable.widget_orb_busy)
                    views.setInt(R.id.orbPowerIcon, "setColorFilter", Color.parseColor("#FDE68A"))
                    views.setTextViewText(R.id.orbStatusText, tr("بدون ترافیک", "No Traffic", "Нет трафика"))
                    views.setTextColor(R.id.orbStatusText, Color.parseColor("#F59E0B"))
                    views.setTextViewText(R.id.orbSubText, status.activeServerName.ifBlank { selectedServer?.name ?: "" })
                }

                VpnConnectionState.CONNECTING,
                VpnConnectionState.VERIFYING_TRAFFIC,
                VpnConnectionState.RECONNECTING_STATIC_IP -> {
                    views.setImageViewResource(R.id.orbStatusDot, R.drawable.widget_dot_busy)
                    views.setInt(R.id.orbToggleBtn, "setBackgroundResource", R.drawable.widget_orb_busy)
                    views.setInt(R.id.orbPowerIcon, "setColorFilter", Color.parseColor("#FDE68A"))
                    views.setTextViewText(R.id.orbStatusText, tr("در حال اتصال...", "Connecting...", "Подключение..."))
                    views.setTextColor(R.id.orbStatusText, Color.parseColor("#22D3EE"))
                    views.setTextViewText(R.id.orbSubText, status.activeServerName.ifBlank { selectedServer?.name ?: "" })
                }

                VpnConnectionState.DISCONNECTED,
                VpnConnectionState.ERROR -> {
                    views.setImageViewResource(R.id.orbStatusDot, R.drawable.widget_dot_disconnected)
                    views.setInt(R.id.orbToggleBtn, "setBackgroundResource", R.drawable.widget_orb_disconnected)
                    views.setInt(R.id.orbPowerIcon, "setColorFilter", Color.parseColor("#22D3EE"))
                    views.setTextViewText(R.id.orbStatusText, tr("اتصال", "Connect", "Вкл"))
                    views.setTextColor(R.id.orbStatusText, Color.parseColor("#F1F5F9"))
                    views.setTextViewText(
                        R.id.orbSubText,
                        selectedServer?.name ?: tr("سروری انتخاب نشده", "No server", "Нет сервера")
                    )
                }
            }

            val openPending = ZarWidgetHelper.openAppPendingIntent(context, 3201)
            views.setOnClickPendingIntent(R.id.orbWidgetRoot, openPending)
            views.setOnClickPendingIntent(
                R.id.orbToggleBtn,
                ZarWidgetHelper.togglePendingIntent(context, ZarVpnOrbWidgetProvider::class.java, 3202)
            )

            try {
                mgr.updateAppWidget(widgetId, views)
            } catch (_: Throwable) {
            }
        }
    }
}
