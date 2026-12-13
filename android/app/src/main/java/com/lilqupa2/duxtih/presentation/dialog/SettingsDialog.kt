package com.lilqupa2.duxtih.presentation.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.BorderCyan
import com.lilqupa2.duxtih.core.theme.HairLine
import com.lilqupa2.duxtih.core.theme.SurfaceLow
import com.lilqupa2.duxtih.core.theme.TextPrimary
import com.lilqupa2.duxtih.core.theme.TextSecondary
import com.lilqupa2.duxtih.domain.model.AppSettings

@Composable
private fun SegmentedRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            OutlinedButton(
                onClick = { onSelect(index) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (selected) AccentCyan else HairLine),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selected) AccentCyan.copy(alpha = 0.18f) else SurfaceLow,
                    contentColor = if (selected) TextPrimary else TextSecondary
                ),
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .semantics { stateDescription = label }
            ) {
                Text(text = label, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun SettingsDialog(
    settings: AppSettings,
    onSnapStep: (Int) -> Unit,
    onGhostTrajectory: (Boolean) -> Unit,
    onReplaySpeed: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val snapLabels = listOf(
        stringResource(R.string.snap_coarse),
        stringResource(R.string.snap_fine),
        stringResource(R.string.snap_free)
    )
    val snapSteps = listOf(GameConfig.SNAP_COARSE, GameConfig.SNAP_FINE, GameConfig.SNAP_FREE)
    val speedLabels = listOf(
        stringResource(R.string.speed_quarter),
        stringResource(R.string.speed_half),
        stringResource(R.string.speed_full)
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceLow,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = stringResource(R.string.settings_snap),
                    style = MaterialTheme.typography.labelSmall
                )
                SegmentedRow(
                    labels = snapLabels,
                    selectedIndex = snapSteps.indexOf(settings.phaseSnapStep).coerceAtLeast(0),
                    onSelect = { index -> onSnapStep(snapSteps[index]) }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.settings_ghost),
                        style = MaterialTheme.typography.labelSmall
                    )
                    Switch(
                        checked = settings.ghostTrajectory,
                        onCheckedChange = onGhostTrajectory,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AccentCyan,
                            checkedTrackColor = AccentCyan.copy(alpha = 0.32f),
                            uncheckedBorderColor = BorderCyan
                        )
                    )
                }
                Text(
                    text = stringResource(R.string.settings_speed),
                    style = MaterialTheme.typography.labelSmall
                )
                SegmentedRow(
                    labels = speedLabels,
                    selectedIndex = settings.replaySpeedIndex.coerceIn(0, 2),
                    onSelect = onReplaySpeed
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_close),
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentCyan
                )
            }
        }
    )
}
