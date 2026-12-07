package com.karelisio.kalisto.widget

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.components.CircleIconButton
import androidx.glance.appwidget.components.FilledButton
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.karelisio.kalisto.KalistoApp
import com.karelisio.kalisto.MainActivity
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.theme.KalistoDarkColors
import com.karelisio.kalisto.ui.theme.KalistoLightColors
import kotlinx.coroutines.flow.first
import java.time.ZonedDateTime

/**
 * Widget d'écran d'accueil : jours d'affilée et prochaine séance (règle de « Démarrer » des
 * rappels). Toucher la séance la démarre (même voie que la notification de rappel), toucher
 * ailleurs ouvre l'appli. Mis à jour par [KalistoWidgets.refresh] à chaque changement des
 * séances ou du suivi, et toutes les heures (changement de jour).
 */
class KalistoWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(SMALL, MEDIUM, LARGE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as KalistoApp).container.repository
        val data = WidgetData.compute(repository.sessions.first(), repository.logs.first(), ZonedDateTime.now())
        provideContent {
            GlanceTheme(colors = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) GlanceTheme.colors else FallbackColors) {
                WidgetContent(data)
            }
        }
    }

    companion object {
        val SMALL = DpSize(110.dp, 110.dp)
        val MEDIUM = DpSize(250.dp, 110.dp)
        val LARGE = DpSize(250.dp, 200.dp)
        private val FallbackColors = ColorProviders(light = KalistoLightColors, dark = KalistoDarkColors)
    }
}

/** Récepteur déclaré dans le manifeste (res/xml/kalisto_widget_info.xml). */
class KalistoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KalistoWidget()
}

/** Rafraîchissement de tous les widgets posés (aucun effet s'il n'y en a pas). */
object KalistoWidgets {
    suspend fun refresh(context: Context) {
        try {
            KalistoWidget().updateAll(context)
        } catch (e: Exception) {
            Log.w("KalistoWidget", "mise à jour du widget", e)
        }
    }
}

@Composable
private fun WidgetContent(data: WidgetData) {
    val context = LocalContext.current
    val size = LocalSize.current
    val layout = WidgetLayout.of(size.width.value, size.height.value)
    val open = actionStartActivity<MainActivity>()
    val start = data.next?.let { startAction(context, it.id) }
    Scaffold(
        backgroundColor = GlanceTheme.colors.widgetBackground,
        horizontalPadding = 12.dp,
        modifier = GlanceModifier.clickable(open),
    ) {
        when {
            layout == WidgetLayout.SMALL || data.next == null || start == null -> StreakBlock(data, centered = true, big = layout != WidgetLayout.SMALL)
            layout == WidgetLayout.MEDIUM -> Row(
                GlanceModifier.fillMaxSize().padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StreakBlock(data, centered = true, big = false, modifier = GlanceModifier.defaultWeight())
                Spacer(GlanceModifier.width(8.dp))
                SessionCard(data.next, start, withButton = false, modifier = GlanceModifier.defaultWeight())
            }
            else -> Column(GlanceModifier.fillMaxSize().padding(vertical = 12.dp)) {
                StreakBlock(data, centered = false, big = true, modifier = GlanceModifier.defaultWeight().fillMaxWidth())
                Spacer(GlanceModifier.height(8.dp))
                SessionCard(data.next, start, withButton = true, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }
}

private fun startAction(context: Context, sessionId: String): Action = actionStartActivity(
    Intent(context, MainActivity::class.java).putExtra(MainActivity.EXTRA_START_SESSION, sessionId),
)

@Composable
private fun StreakBlock(data: WidgetData, centered: Boolean, big: Boolean, modifier: GlanceModifier = GlanceModifier.fillMaxSize()) {
    val context = LocalContext.current
    val colors = GlanceTheme.colors
    val label = if (data.streak == 0) {
        context.getString(R.string.widget_streak_zero)
    } else {
        context.resources.getQuantityString(R.plurals.widget_streak_days, data.streak)
    }
    val align = if (centered) Alignment.CenterHorizontally else Alignment.Start
    Column(modifier, verticalAlignment = Alignment.CenterVertically, horizontalAlignment = align) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🔥", style = TextStyle(fontSize = if (big) 32.sp else 26.sp))
            Spacer(GlanceModifier.width(4.dp))
            Text(
                data.streak.toString(),
                style = TextStyle(color = colors.primary, fontSize = if (big) 48.sp else 40.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
            )
        }
        Text(label, style = TextStyle(color = colors.onSurfaceVariant, fontSize = 13.sp), maxLines = 2)
    }
}

@Composable
private fun SessionCard(session: WidgetSession, start: Action, withButton: Boolean, modifier: GlanceModifier) {
    val context = LocalContext.current
    val colors = GlanceTheme.colors
    val startLabel = context.getString(R.string.widget_start_session, session.name)
    val details = context.resources.getQuantityString(R.plurals.widget_session_details, session.exercises, session.exercises, session.minutes)
    Column(
        modifier
            .cornerRadius(16.dp)
            .background(colors.secondaryContainer)
            .clickable(start)
            .padding(12.dp),
    ) {
        Text(context.getString(R.string.widget_next), style = TextStyle(color = colors.onSecondaryContainer, fontSize = 12.sp), maxLines = 1)
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(GlanceModifier.defaultWeight()) {
                Text(
                    "${session.icon} ${session.name}",
                    style = TextStyle(color = colors.onSecondaryContainer, fontSize = 16.sp, fontWeight = FontWeight.Medium),
                    maxLines = if (withButton) 1 else 2,
                )
                Text(details, style = TextStyle(color = colors.onSecondaryContainer, fontSize = 12.sp), maxLines = 1)
            }
            if (!withButton) {
                CircleIconButton(
                    imageProvider = ImageProvider(R.drawable.ic_play),
                    contentDescription = startLabel,
                    onClick = start,
                    backgroundColor = colors.primary,
                    contentColor = colors.onPrimary,
                )
            }
        }
        if (withButton) {
            Spacer(GlanceModifier.height(8.dp))
            FilledButton(
                text = context.getString(R.string.reminder_notif_start),
                onClick = start,
                icon = ImageProvider(R.drawable.ic_play),
                modifier = GlanceModifier.fillMaxWidth(),
            )
        }
    }
}
