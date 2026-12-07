package com.rafiqk.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rafiqk.app.R
import com.rafiqk.app.data.AzkarData
import com.rafiqk.app.ui.theme.Gold
import com.rafiqk.app.util.ar
import java.time.LocalTime

/** شاشة الأذكار: ذكر واحد كبير في المرة، والضغط عليه يعدّ، وينتقل وحده عند تمام العدد. */
@Composable
fun AdhkarScreen() {
    val haptic = LocalHapticFeedback.current
    var morning by rememberSaveable { mutableStateOf(LocalTime.now().hour < 12) }
    val list = remember(morning) {
        AzkarData.list(if (morning) AzkarData.MORNING else AzkarData.EVENING)
    }
    var index by remember(morning) { mutableIntStateOf(0) }
    var count by remember(morning) { mutableIntStateOf(0) }
    val item = list.getOrNull(index) ?: return
    val scheme = MaterialTheme.colorScheme

    val advance: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        count += 1
        if (count >= item.repeat) {
            index = (index + 1) % list.size
            count = 0
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenTitle(
            stringResource(R.string.adhkar_title),
            stringResource(R.string.adhkar_hint),
            Icons.Filled.Star,
        )

        Segment(morning) { morning = it }

        RCard(
            Modifier
                .clip(RoundedCornerShape(26.dp))
                .clickable { advance() },
        ) {
            Text(item.text, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface)
            Spacer(Modifier.height(10.dp))
            Text(item.source, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(
                    "${count.ar()} من ${item.repeat.ar()}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Gold,
                )
                Text(
                    stringResource(if (count < item.repeat) R.string.dhikr_tap_count else R.string.dhikr_tap_next),
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
        }

        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    index = (index - 1 + list.size) % list.size
                    count = 0
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.adhkar_prev)) }
            Button(
                onClick = {
                    index = (index + 1) % list.size
                    count = 0
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.adhkar_next)) }
        }

        val maxNum = list.maxOfOrNull { it.num } ?: 0
        Text(
            if (maxNum > 0) "الذكر ${item.num.ar()} من ${maxNum.ar()}"
            else "الذكر ${(index + 1).ar()} من ${list.size.ar()}",
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
    }
}

/** مفتاح الصباح/المساء: حبتان في إطار واحد. */
@Composable
private fun Segment(morning: Boolean, onChange: (Boolean) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(50),
        color = scheme.surface.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(4.dp)) {
            SegmentPill(stringResource(R.string.dhikr_morning), morning) { onChange(true) }
            SegmentPill(stringResource(R.string.dhikr_evening), !morning) { onChange(false) }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.SegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(50))
            .background(if (selected) scheme.primary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
