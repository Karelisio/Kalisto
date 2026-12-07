package com.karelisio.kalisto.ui.tracking

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.components.PlaceholderScreen

@Composable
fun TrackingScreen() {
    PlaceholderScreen(
        title = stringResource(R.string.tab_tracking),
        message = stringResource(R.string.placeholder_tracking),
        icon = R.drawable.ic_tab_tracking,
    )
}
