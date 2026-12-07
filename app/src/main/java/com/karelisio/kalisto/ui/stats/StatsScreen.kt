package com.karelisio.kalisto.ui.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.stats.DatedLog
import com.karelisio.kalisto.domain.stats.Heatmap
import com.karelisio.kalisto.domain.stats.MuscleVolume
import com.karelisio.kalisto.domain.stats.PersonalRecord
import com.karelisio.kalisto.domain.stats.StatsSnapshot
import com.karelisio.kalisto.domain.stats.Streak
import com.karelisio.kalisto.domain.stats.WeekCount
import com.karelisio.kalisto.player.engine.PlayerEngine
import com.karelisio.kalisto.ui.components.BadgeTone
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.components.EmptyState
import com.karelisio.kalisto.ui.theme.LocalReduceMotion
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.columnModel
import com.patrykandpatrick.vico.compose.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

private val DAY_TITLE = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH)
private val DAY_SHORT = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRENCH)
private val HOUR = DateTimeFormatter.ofPattern("HH:mm", Locale.FRENCH)

/**
 * Onglet Stats : jours d'affilée, calendrier des séances (17 semaines), séances par semaine
 * (Vico), volume par muscle sur 4 semaines, records perso. Calculs dans `domain/stats`.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StatsScreen(viewModel: StatsViewModel) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    var selectedDay by rememberSaveable { mutableStateOf<String?>(null) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { LargeFlexibleTopAppBar(title = { Text(stringResource(R.string.tab_stats)) }, scrollBehavior = scrollBehavior) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        val s = stats ?: return@Scaffold
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("stats-list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (s.isEmpty) {
                item(key = "empty") {
                    EmptyState(
                        emoji = "📊",
                        title = stringResource(R.string.stats_empty_title),
                        message = stringResource(R.string.stats_empty_text),
                        modifier = Modifier.testTag("stats-empty"),
                    )
                }
                return@LazyColumn
            }
            item(key = "streak") { StreakCard(s.streak, s.logs.size) }
            item(key = "heatmap") {
                StatsCard(stringResource(R.string.stats_calendar_title), stringResource(R.string.stats_calendar_desc)) {
                    HeatmapGrid(s.heatmap, s.today, onDay = { selectedDay = it.toString() })
                }
            }
            item(key = "weekly") {
                StatsCard(stringResource(R.string.stats_weekly_title), stringResource(R.string.stats_weekly_desc)) {
                    WeeklyChart(s.weekly)
                }
            }
            item(key = "muscles") {
                StatsCard(stringResource(R.string.stats_muscles_title), stringResource(R.string.stats_muscles_desc)) {
                    MuscleBars(s.muscles)
                }
            }
            item(key = "records") {
                StatsCard(stringResource(R.string.stats_records_title), stringResource(R.string.stats_records_desc)) {
                    RecordsList(s.records)
                }
            }
        }
        selectedDay?.let { iso ->
            DaySheet(LocalDate.parse(iso), s, onDismiss = { selectedDay = null })
        }
    }
}

@Composable
private fun StatsCard(title: String, subtitle: String?, content: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

// ---------------------------------------------------------------- Jours d'affilée

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StreakCard(streak: Streak, total: Int) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.fillMaxWidth().testTag("stats-streak"),
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            EmojiBadge("🔥", seed = "streak", size = 72.dp, shape = MaterialShapes.Sunny, tone = BadgeTone.Tertiary)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                AnimatedCount(streak.current) { n ->
                    Text(
                        pluralStringResource(R.plurals.stats_streak_days, n, n),
                        style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                    )
                }
                Text(
                    stringResource(if (streak.activeToday) R.string.stats_streak_today else R.string.stats_streak_keep),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(
                        R.string.stats_streak_best,
                        pluralStringResource(R.plurals.stats_days, streak.best, streak.best),
                        pluralStringResource(R.plurals.sessions_count, total, total),
                    ),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

/** Nombre qui défile jusqu'à [value] (instantané si les animations sont réduites). */
@Composable
private fun AnimatedCount(value: Int, content: @Composable (Int) -> Unit) {
    val reduceMotion = LocalReduceMotion.current
    val animated = remember { Animatable(if (reduceMotion) value.toFloat() else 0f) }
    LaunchedEffect(value, reduceMotion) {
        if (reduceMotion) animated.snapTo(value.toFloat()) else animated.animateTo(value.toFloat(), tween(ENTER_MS))
    }
    content(animated.value.roundToInt())
}

// ---------------------------------------------------------------- Calendrier

@Composable
private fun HeatmapGrid(heatmap: Heatmap, today: LocalDate, onDay: (LocalDate) -> Unit) {
    val reduceMotion = LocalReduceMotion.current
    val appear = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reduceMotion) { if (reduceMotion) appear.snapTo(1f) else appear.animateTo(1f, tween(ENTER_MS)) }
    val weeks = heatmap.weeks.size
    val empty = MaterialTheme.colorScheme.surfaceContainerHighest
    val accent = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline
    val labelWidth = 20.dp
    val gap = 3.dp
    BoxWithConstraints(Modifier.fillMaxWidth().testTag("stats-heatmap")) {
        // Colonne des jours (libellé + espace) puis une colonne (case + espace) par semaine.
        val cell = ((maxWidth - labelWidth - gap - gap * weeks) / weeks).coerceIn(8.dp, 28.dp)
        val shape = RoundedCornerShape(cell / 4)
        Column {
            // Libellés de mois au-dessus de leur première colonne.
            Box(Modifier.padding(start = labelWidth + gap).height(18.dp).fillMaxWidth()) {
                heatmap.months.forEach { m ->
                    Text(
                        m.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.padding(start = (cell + gap) * m.week),
                    )
                }
            }
            Row {
                Column(Modifier.width(labelWidth + gap), verticalArrangement = Arrangement.spacedBy(gap)) {
                    DayOfWeek.entries.forEach { d ->
                        Box(Modifier.height(cell), contentAlignment = Alignment.CenterStart) {
                            Text(
                                d.getDisplayName(TextStyle.NARROW, Locale.FRENCH),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                heatmap.weeks.forEachIndexed { w, days ->
                    Column(Modifier.padding(end = gap), verticalArrangement = Arrangement.spacedBy(gap)) {
                        days.forEach { day ->
                            // Apparition en vague, colonne par colonne.
                            val progress = ((appear.value * (weeks + 4) - w) / 4f).coerceIn(0f, 1f)
                            val level = heatmap.level(day.count)
                            val color = when {
                                day.future -> Color.Transparent
                                level == 0 -> empty
                                else -> accent.copy(alpha = LEVEL_ALPHA[level - 1] * progress)
                            }
                            val description = dayDescription(day.date, day.count)
                            Box(
                                Modifier
                                    .size(cell)
                                    .clip(shape)
                                    .background(color)
                                    .then(if (day.date == today) Modifier.border(1.5.dp, outline, shape) else Modifier)
                                    .then(
                                        if (day.future) {
                                            Modifier
                                        } else {
                                            Modifier
                                                .clickable(role = Role.Button) { onDay(day.date) }
                                                .semantics { contentDescription = description }
                                        },
                                    ),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.stats_less), style = MaterialTheme.typography.labelSmall)
                (0..Heatmap.LEVELS).forEach { l ->
                    Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(if (l == 0) empty else accent.copy(alpha = LEVEL_ALPHA[l - 1])))
                }
                Text(stringResource(R.string.stats_more), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun dayDescription(date: LocalDate, count: Int): String =
    "${DAY_TITLE.format(date)} : ${pluralStringResource(R.plurals.sessions_count, count, count)}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DaySheet(date: LocalDate, stats: StatsSnapshot, onDismiss: () -> Unit) {
    val logs = remember(date, stats) { stats.logsOn(date) }
    ModalBottomSheet(onDismissRequest = onDismiss, modifier = Modifier.testTag("stats-day-sheet")) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp)) {
            Text(
                DAY_TITLE.format(date).replaceFirstChar { it.titlecase(Locale.FRENCH) },
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(12.dp))
            if (logs.isEmpty()) {
                Text(stringResource(R.string.stats_day_none), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            logs.forEach { DayLogRow(it) }
        }
    }
}

@Composable
private fun DayLogRow(d: DatedLog) {
    val sets = d.log.exercises.sumOf { it.actualSets }
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        EmojiBadge(d.log.exercises.firstOrNull()?.icon ?: "💪", seed = d.log.sessionName, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(d.log.sessionName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                stringResource(
                    R.string.stats_day_line,
                    HOUR.format(d.at),
                    pluralStringResource(R.plurals.session_sets, sets, sets),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ---------------------------------------------------------------- Séances par semaine (Vico)

@Composable
private fun WeeklyChart(weeks: List<WeekCount>) {
    val reduceMotion = LocalReduceMotion.current
    val producer = remember { CartesianChartModelProducer() }
    LaunchedEffect(weeks) {
        producer.runTransaction { columnModel { series(weeks.map { it.count }) } }
    }
    val labels = remember(weeks) { weeks.map { "${it.weekStart.dayOfMonth}/${it.weekStart.monthValue}" } }
    val bottomFormatter = remember(labels) {
        CartesianValueFormatter { _, x, _ -> labels.getOrNull(x.roundToInt()).orEmpty() }
    }
    val max = weeks.maxOfOrNull { it.count } ?: 0
    val step = maxOf(1.0, ceil(max / 4.0))
    val maxY = maxOf(step * 4, max.toDouble(), 1.0)
    val primary = MaterialTheme.colorScheme.primary
    val description = pluralStringResource(R.plurals.stats_weekly_a11y, weeks.lastOrNull()?.count ?: 0, weeks.lastOrNull()?.count ?: 0)
    ProvideVicoTheme(rememberM3VicoTheme()) {
        CartesianChartHost(
            chart = rememberCartesianChart(
                rememberColumnCartesianLayer(
                    columnProvider = ColumnCartesianLayer.ColumnProvider.series(
                        rememberLineComponent(
                            fill = Fill(primary),
                            thickness = 14.dp,
                            shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp),
                        ),
                    ),
                    rangeProvider = remember(maxY) { CartesianLayerRangeProvider.fixed(minY = 0.0, maxY = maxY) },
                ),
                startAxis = VerticalAxis.rememberStart(
                    valueFormatter = remember { CartesianValueFormatter.decimal(decimalCount = 0) },
                    itemPlacer = remember(step) { VerticalAxis.ItemPlacer.step({ step }) },
                ),
                bottomAxis = HorizontalAxis.rememberBottom(
                    valueFormatter = bottomFormatter,
                    itemPlacer = remember { HorizontalAxis.ItemPlacer.aligned(spacing = { 2 }) },
                ),
            ),
            modelProducer = producer,
            modifier = Modifier.fillMaxWidth().height(200.dp).semantics { contentDescription = description }.testTag("stats-weekly"),
            scrollState = rememberVicoScrollState(scrollEnabled = false),
            animationSpec = if (reduceMotion) null else spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        )
    }
}

// ---------------------------------------------------------------- Volume par muscle

/**
 * Barres horizontales (Vico n'a pas d'orientation horizontale) : une ligne par muscle, barre
 * proportionnelle au plus sollicité, qui se remplit à l'arrivée (ressort, sauf animations réduites).
 */
@Composable
private fun MuscleBars(muscles: List<MuscleVolume>) {
    if (muscles.isEmpty()) {
        Text(stringResource(R.string.stats_muscles_empty), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    val reduceMotion = LocalReduceMotion.current
    val grow = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(muscles, reduceMotion) {
        if (reduceMotion) {
            grow.snapTo(1f)
        } else {
            grow.snapTo(0f)
            grow.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessVeryLow))
        }
    }
    val max = muscles.first().sets.toFloat()
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val bar = MaterialTheme.colorScheme.secondary
    Column(Modifier.testTag("stats-muscles"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        muscles.forEachIndexed { i, m ->
            val percent = (m.share * 100).roundToInt()
            val label = stringResource(R.string.stats_muscle_value, pluralStringResource(R.plurals.session_sets, m.sets, m.sets), percent)
            Column(Modifier.semantics(mergeDescendants = true) {}) {
                Row(Modifier.fillMaxWidth()) {
                    Text(m.muscle, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(4.dp))
                Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(track)) {
                    // Décalage en cascade : chaque barre démarre un peu après la précédente.
                    val delayed = (grow.value * (1f + i * STAGGER) - i * STAGGER).coerceIn(0f, 1.2f)
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth((m.sets / max * delayed).coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(6.dp))
                            .background(bar),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Records

@Composable
private fun RecordsList(records: List<PersonalRecord>) {
    if (records.isEmpty()) {
        Text(stringResource(R.string.stats_records_empty), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    Column(Modifier.testTag("stats-records"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        records.forEach { r ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(r.icon, seed = r.name, size = 40.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(r.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        stringResource(R.string.stats_record_date, DAY_SHORT.format(r.date)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(recordValue(r), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun recordValue(r: PersonalRecord): String = when (r.type) {
    ExoType.TIME -> PlayerEngine.formatTime(r.best)
    ExoType.REPS -> pluralStringResource(R.plurals.reps_count, r.best, r.best)
}

private val LEVEL_ALPHA = floatArrayOf(0.3f, 0.5f, 0.75f, 1f)
private const val ENTER_MS = 700
private const val STAGGER = 0.08f
