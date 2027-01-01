package com.nutrilearn.app.ui.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.nutrilearn.app.MainActivity
import com.nutrilearn.app.domain.model.NutrientType

object WidgetIntents {
    const val EXTRA_WIDGET_ROUTE = "com.nutrilearn.app.extra.WIDGET_ROUTE"
    private const val ACTION_WIDGET_LAUNCH = "com.nutrilearn.app.action.WIDGET_LAUNCH"

    const val ROUTE_TODAY = "today"
    const val ROUTE_TODAY_SUGGESTIONS = "today_suggestions"
    const val ROUTE_LOG_FOOD = "log_food"
    const val ROUTE_LEARN = "learn"
    const val ROUTE_BARCODE_SCANNER = "barcode_scanner"
    const val ROUTE_MEAL_VISION = "meal_vision"
    const val ROUTE_NUTRIENT_PREFIX = "nutrient_detail/"

    fun routeNutrientDetail(type: NutrientType): String = "$ROUTE_NUTRIENT_PREFIX${type.name}"

    fun createLaunchIntent(context: Context, route: String): Intent {
        return Intent(context, MainActivity::class.java).apply {
            action = ACTION_WIDGET_LAUNCH
            // Unique URI guarantees Android PendingIntent.filterEquals() never merges
            // two distinct buttons inside the same AppWidget.
            data = Uri.parse("nutrilearn://widget/$route")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_WIDGET_ROUTE, route)
        }
    }

    fun extractWidgetRoute(intent: Intent?): String? {
        if (intent == null) return null
        val fromExtra = intent.getStringExtra(EXTRA_WIDGET_ROUTE)?.takeIf { it.isNotBlank() }
        if (fromExtra != null) return fromExtra
        val uri = intent.data
        if (uri?.scheme == "nutrilearn" && uri.host == "widget") {
            return uri.path?.removePrefix("/")?.takeIf { it.isNotBlank() }
        }
        return null
    }
}
