package com.lilqupa2.duxtih.presentation.dialog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.SurfaceLow
import com.lilqupa2.duxtih.core.theme.TextMuted
import com.lilqupa2.duxtih.core.theme.TextPrimary
import com.lilqupa2.duxtih.core.theme.TextSecondary

@Composable
private fun RuleStep(index: String, body: String, rising: Boolean, offset: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(modifier = Modifier.size(28.dp)) {
            val color = if (rising) AccentCyan else TextMuted
            val centerX = size.width / 2f
            val centerY = size.height / 2f + offset * size.height * 0.22f
            drawCircle(color = color.copy(alpha = 0.22f), radius = size.minDimension * 0.40f, center = Offset(centerX, centerY))
            drawCircle(color = color, radius = size.minDimension * 0.22f, center = Offset(centerX, centerY))
        }
        Column {
            Text(
                text = index,
                style = MaterialTheme.typography.labelSmall,
                color = AccentCyan
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
    val rise = -0.85f
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceLow,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                RuleStep(
                    index = stringResource(R.string.rules_step_one),
                    body = stringResource(R.string.rules_body_one),
                    rising = true,
                    offset = rise
                )
                RuleStep(
                    index = stringResource(R.string.rules_step_two),
                    body = stringResource(R.string.rules_body_two),
                    rising = false,
                    offset = -rise
                )
                RuleStep(
                    index = stringResource(R.string.rules_step_three),
                    body = stringResource(R.string.rules_body_three),
                    rising = true,
                    offset = rise
                )
                Text(
                    text = stringResource(R.string.rules_footer),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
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
