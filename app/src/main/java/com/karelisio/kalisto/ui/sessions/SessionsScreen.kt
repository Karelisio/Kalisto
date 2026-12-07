package com.karelisio.kalisto.ui.sessions

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.components.PlaceholderScreen

@Composable
fun SessionsScreen() {
    PlaceholderScreen(
        title = stringResource(R.string.tab_sessions),
        message = stringResource(R.string.placeholder_sessions),
        icon = R.drawable.ic_tab_sessions,
    )
}
