package com.karelisio.kalisto.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.graphics.shapes.RoundedPolygon
import com.karelisio.kalisto.R
import com.karelisio.kalisto.permissions.AppPermission
import com.karelisio.kalisto.permissions.AppPermissions
import com.karelisio.kalisto.transfer.WebApp
import com.karelisio.kalisto.ui.components.AnimatedCheck
import com.karelisio.kalisto.ui.components.MorphingEmoji
import com.karelisio.kalisto.ui.components.PageIndicator
import com.karelisio.kalisto.ui.permissions.rememberPermissionRequester
import com.karelisio.kalisto.ui.permissions.rememberPermissionStatus
import com.karelisio.kalisto.ui.theme.LocalReduceMotion
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Pages de la présentation. */
private sealed interface OnboardingPage {
    data object Welcome : OnboardingPage
    data object WebApp : OnboardingPage
    data class Permission(val permission: AppPermission) : OnboardingPage
    data object Ready : OnboardingPage
}

/**
 * Présentation animée du premier lancement (relançable depuis les Réglages) : bienvenue,
 * transfert depuis la version web, une page par autorisation, « C'est parti ».
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OnboardingScreen(onImport: () -> Unit, onFinish: () -> Unit) {
    val permissions = remember { AppPermissions.available() }
    val pages = remember(permissions) {
        listOf(OnboardingPage.Welcome, OnboardingPage.WebApp) + permissions.map(OnboardingPage::Permission) + OnboardingPage.Ready
    }
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalReduceMotion.current
    val context = LocalContext.current
    val status = rememberPermissionStatus(permissions)
    val request = rememberPermissionRequester { status.value = permissions.associate { it.id to it.isGranted(context) } }
    val pageSpring = spring<Float>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)

    fun goTo(page: Int) {
        scope.launch {
            if (reduceMotion) pager.scrollToPage(page) else pager.animateScrollToPage(page, animationSpec = pageSpring)
        }
    }
    BackHandler(enabled = pager.currentPage > 0) { goTo(pager.currentPage - 1) }

    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("onboarding"),
    ) {
        HorizontalPager(
            state = pager,
            modifier = Modifier.weight(1f),
            flingBehavior = PagerDefaults.flingBehavior(state = pager, snapAnimationSpec = if (reduceMotion) spring() else pageSpring),
            key = { i -> pages[i].toString() },
        ) { index ->
            Box(
                Modifier
                    .fillMaxSize()
                    .pageTransition(pager, index, reduceMotion),
            ) {
                when (val page = pages[index]) {
                    OnboardingPage.Welcome -> PageLayout(
                        emoji = "💪",
                        shapes = MaterialShapes.Cookie9Sided to MaterialShapes.Sunny,
                        title = stringResource(R.string.onboarding_welcome_title),
                        text = stringResource(R.string.onboarding_welcome_text),
                    )
                    OnboardingPage.WebApp -> PageLayout(
                        emoji = "🌐",
                        shapes = MaterialShapes.Clover4Leaf to MaterialShapes.Flower,
                        title = stringResource(R.string.onboarding_web_title),
                        text = stringResource(R.string.onboarding_web_text),
                    ) {
                        Button(
                            onClick = { WebApp.open(context) },
                            modifier = Modifier.fillMaxWidth().testTag("onboarding-open-web"),
                        ) { Text(stringResource(R.string.onboarding_open_web)) }
                        FilledTonalButton(
                            onClick = onImport,
                            modifier = Modifier.fillMaxWidth().testTag("onboarding-import"),
                        ) { Text(stringResource(R.string.onboarding_import)) }
                    }
                    is OnboardingPage.Permission -> {
                        val p = page.permission
                        val granted = status.value[p.id] == true
                        PageLayout(
                            emoji = p.icon,
                            shapes = MaterialShapes.SoftBurst to MaterialShapes.Cookie6Sided,
                            title = stringResource(p.title),
                            text = stringResource(p.description),
                            tip = p.tip?.let { stringResource(it) },
                        ) {
                            AnimatedContent(
                                targetState = granted,
                                transitionSpec = {
                                    if (reduceMotion) {
                                        fadeIn() togetherWith fadeOut()
                                    } else {
                                        (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith fadeOut()
                                    }
                                },
                                label = "granted",
                            ) { ok ->
                                if (ok) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        AnimatedCheck(size = 48.dp)
                                        Text(stringResource(R.string.permission_granted), style = MaterialTheme.typography.titleMedium)
                                    }
                                } else {
                                    Button(
                                        onClick = { request(p) },
                                        modifier = Modifier.fillMaxWidth().testTag("onboarding-allow-${p.id}"),
                                    ) { Text(stringResource(R.string.permission_allow)) }
                                }
                            }
                        }
                    }
                    OnboardingPage.Ready -> PageLayout(
                        emoji = "🚀",
                        shapes = MaterialShapes.Gem to MaterialShapes.Clover8Leaf,
                        title = stringResource(R.string.onboarding_ready_title),
                        text = stringResource(R.string.onboarding_ready_text),
                    )
                }
            }
        }

        // ---- Bas : indicateur de pages et navigation.
        val position by remember { derivedStateOf { pager.currentPage + pager.currentPageOffsetFraction } }
        val current = pages[pager.currentPage]
        val last = pager.currentPage == pages.lastIndex
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PageIndicator(pageCount = pages.size, position = position)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (pager.currentPage > 0) {
                    TextButton(onClick = { goTo(pager.currentPage - 1) }) { Text(stringResource(R.string.onboarding_previous)) }
                }
                Spacer(Modifier.weight(1f))
                val label = when {
                    last -> R.string.onboarding_start
                    current == OnboardingPage.Welcome -> R.string.onboarding_begin
                    current is OnboardingPage.Permission && status.value[current.permission.id] != true -> R.string.permission_later
                    else -> R.string.onboarding_next
                }
                val onClick = { if (last) onFinish() else goTo(pager.currentPage + 1) }
                if (current is OnboardingPage.Permission && label == R.string.permission_later) {
                    OutlinedButton(onClick = onClick, modifier = Modifier.testTag("onboarding-next")) { Text(stringResource(label)) }
                } else {
                    Button(onClick = onClick, modifier = Modifier.testTag("onboarding-next")) { Text(stringResource(label)) }
                }
            }
        }
    }
}

/** Les pages voisines rétrécissent et s'estompent pendant le glissement (sauf animations réduites). */
private fun Modifier.pageTransition(pager: PagerState, index: Int, reduceMotion: Boolean): Modifier =
    if (reduceMotion) {
        this
    } else {
        graphicsLayer {
            val offset = abs((pager.currentPage - index) + pager.currentPageOffsetFraction).coerceIn(0f, 1f)
            val scale = lerp(1f, 0.86f, offset)
            scaleX = scale
            scaleY = scale
            alpha = lerp(1f, 0.4f, offset)
        }
    }

@Composable
private fun PageLayout(
    emoji: String,
    shapes: Pair<RoundedPolygon, RoundedPolygon>,
    title: String,
    text: String,
    tip: String? = null,
    actions: @Composable () -> Unit = {},
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        MorphingEmoji(emoji = emoji, from = shapes.first, to = shapes.second, size = 168.dp)
        Spacer(Modifier.height(32.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        tip?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(24.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            actions()
        }
        Spacer(Modifier.size(8.dp))
    }
}
