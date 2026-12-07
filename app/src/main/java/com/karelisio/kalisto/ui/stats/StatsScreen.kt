package com.karelisio.kalisto.ui.stats

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.components.PlaceholderScreen

@Composable
fun StatsScreen() {
    PlaceholderScreen(
        title = stringResource(R.string.tab_stats),
        message = stringResource(R.string.placeholder_stats),
        icon = R.drawable.ic_tab_stats,
    )
}
