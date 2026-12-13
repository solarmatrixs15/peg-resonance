package com.lilqupa2.duxtih.presentation.levels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.di.AppViewModelFactory
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.AccentSuccess
import com.lilqupa2.duxtih.core.theme.AccentViolet
import com.lilqupa2.duxtih.core.theme.HairLine
import com.lilqupa2.duxtih.core.theme.MonoCaption
import com.lilqupa2.duxtih.core.theme.SurfaceCool
import com.lilqupa2.duxtih.core.theme.SurfaceHigh
import com.lilqupa2.duxtih.core.theme.TextMuted
import com.lilqupa2.duxtih.core.theme.TextPrimary
import com.lilqupa2.duxtih.core.theme.TextSecondary
import com.lilqupa2.duxtih.core.ui.ScreenBackground

@Composable
private fun GridTile(
    tile: LevelTile,
    lockedLabel: String,
    readyLabel: String,
    stateLabel: String?,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when {
        tile.cleared -> AccentSuccess
        tile.unlocked -> AccentCyan
        else -> HairLine
    }
    Button(
        onClick = onSelect,
        enabled = tile.unlocked,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(10.dp),
        elevation = null,
        border = BorderStroke(1.dp, if (tile.cleared) AccentViolet else accent.copy(alpha = 0.5f)),
        colors = ButtonDefaults.buttonColors(
            containerColor = SurfaceHigh.copy(alpha = 0.78f),
            disabledContainerColor = SurfaceCool.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .height(104.dp)
            .alpha(if (tile.unlocked) 1f else 0.34f)
            .semantics { if (stateLabel != null) stateDescription = stateLabel }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (tile.unlocked) {
                Text(
                    text = stringResource(R.string.fmt_two_digits, tile.index + 1),
                    style = MonoCaption,
                    color = accent,
                    fontSize = 24.sp
                )
                Text(
                    text = stringResource(tile.nameResId),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                if (tile.bestScore > 0) {
                    Text(
                        text = tile.bestScore.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentSuccess
                    )
                } else {
                    Text(
                        text = readyLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_lock),
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = lockedLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
fun LevelSelectScreen(
    onSelect: (Int) -> Unit,
    onBack: () -> Unit
) {
    val levelViewModel: LevelSelectViewModel = viewModel(factory = AppViewModelFactory)
    val state by levelViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        levelViewModel.refresh()
    }

    val readyLabel = stringResource(R.string.level_ready)
    val lockedState = stringResource(R.string.state_locked)

    ScreenBackground(
        overlay = listOf(
            SurfaceCool.copy(alpha = 0.86f),
            SurfaceHigh.copy(alpha = 0.90f)
        ),
        bloomColor = AccentViolet,
        bloomX = 0.85f,
        bloomY = 0.12f,
        bloomAlpha = 0.24f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Image(
                        painter = painterResource(R.drawable.icon_home),
                        contentDescription = stringResource(R.string.cd_home),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.menu_levels),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(start = 6.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(
                        R.string.level_cleared,
                        state.cleared,
                        state.totalGrids
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentCyan
                )
            }
            Text(
                text = stringResource(R.string.level_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    items(state.tiles) { tile ->
                        GridTile(
                            tile = tile,
                            lockedLabel = stringResource(R.string.level_locked, tile.index),
                            readyLabel = readyLabel,
                            stateLabel = if (tile.unlocked) null else lockedState,
                            onSelect = { onSelect(tile.index) }
                        )
                    }
                }
            }
        }
    }
}
