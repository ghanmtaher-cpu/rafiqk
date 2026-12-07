package com.rafiqk.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafiqk.app.R
import com.rafiqk.app.data.AppStore
import com.rafiqk.app.ui.theme.Gold
import com.rafiqk.app.ui.theme.LocalBackdrop
import kotlin.random.Random

private data class Tab(val label: Int, val icon: ImageVector)

private val TABS = listOf(
    Tab(R.string.tab_home, Icons.Filled.Home),
    Tab(R.string.tab_adhkar, Icons.Filled.Star),
    Tab(R.string.tab_history, Icons.Filled.DateRange),
    Tab(R.string.tab_settings, Icons.Filled.Settings),
)

/** نجوم ثابتة في الخلفية الليلية: نفس التوزيع في كل تشغيل، بلا حساب أثناء الرسم. */
private val STARS: List<Triple<Float, Float, Float>> = run {
    val r = Random(11)
    List(64) { Triple(r.nextFloat(), r.nextFloat() * 0.82f, 0.7f + r.nextFloat() * 1.5f) }
}

@Composable
fun RafiqkRoot(store: AppStore, refreshKey: Int) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val backdrop = LocalBackdrop.current

    Box(
        Modifier
            .fillMaxSize()
            .background(backdrop.brush)
            .drawBehind {
                if (!backdrop.isNight) return@drawBehind
                for (star in STARS) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.04f + star.third * 0.035f),
                        radius = star.third.dp.toPx(),
                        center = Offset(star.first * size.width, star.second * size.height),
                    )
                }
            },
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = { RafiqkBar(tab) { tab = it } },
        ) { inner ->
            Box(Modifier.padding(inner)) {
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (fadeIn(tween(280)) + slideInHorizontally(tween(340)) { dir * it / 12 }) togetherWith
                            (fadeOut(tween(150)) + slideOutHorizontally(tween(260)) { -dir * it / 14 })
                    },
                    label = "tabs",
                ) { current ->
                    when (current) {
                        0 -> HomeScreen(store, refreshKey, onOpenSettings = { tab = 3 }, onOpenAdhkar = { tab = 1 })
                        1 -> AdhkarScreen()
                        2 -> HistoryScreen(store)
                        else -> SettingsScreen(store, refreshKey)
                    }
                }
            }
        }
    }
}

/** شريط سفلي عائم بأربعة عناصر، والأيقونة المختارة داخل دائرة ذهبية خفيفة. */
@Composable
private fun RafiqkBar(current: Int, onSelect: (Int) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = scheme.surface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.7f)),
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                TABS.forEachIndexed { i, tab ->
                    BarItem(tab, i == current) { onSelect(i) }
                }
            }
        }
    }
}

@Composable
private fun RowScope.BarItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val tint = if (selected) Gold else scheme.onSurfaceVariant.copy(alpha = 0.8f)
    Column(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (selected) Gold.copy(alpha = 0.15f) else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(tab.icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text(
            stringResource(tab.label),
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
