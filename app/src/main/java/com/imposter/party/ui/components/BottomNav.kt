package com.imposter.party.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Background
import com.imposter.party.ui.theme.NavInactive
import com.imposter.party.ui.theme.Primary

enum class NavTab { HOME, WORDS, SCORES, SETTINGS }

/** Height content should leave free at the bottom so nothing hides behind the nav. */
val BottomNavHeight = 118.dp

/**
 * Home · Words · (Play) · Scores · Settings, with the raised round Play button in the centre.
 * Content fades out behind it (docs/design-system.md#bottom-navigation).
 */
@Composable
fun BottomNav(current: NavTab?, onTab: (NavTab) -> Unit, onPlay: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(0f to Background.copy(alpha = 0f), 0.32f to Background.copy(alpha = 0.94f), 0.6f to Background))
            .navigationBarsPadding()
            .height(BottomNavHeight)
            .padding(start = 10.dp, end = 10.dp, bottom = 18.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            NavItem("Home", ImposterIcons.Home, current == NavTab.HOME) { onTab(NavTab.HOME) }
            NavItem("Words", ImposterIcons.Vault, current == NavTab.WORDS) { onTab(NavTab.WORDS) }
            PlayItem(onPlay)
            NavItem("Scores", ImposterIcons.Scores, current == NavTab.SCORES) { onTab(NavTab.SCORES) }
            NavItem("Settings", ImposterIcons.Settings, current == NavTab.SETTINGS) { onTab(NavTab.SETTINGS) }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.NavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) Accent else NavInactive
    Column(
        Modifier
            .weight(1f)
            .clip(CircleShape)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.PlayItem(onPlay: () -> Unit) {
    Column(
        Modifier.weight(1f).clickable(role = Role.Button, onClickLabel = "Play", onClick = onPlay),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .size(66.dp)
                .shadow(16.dp, CircleShape, ambientColor = Primary, spotColor = Primary)
                .clip(CircleShape)
                .background(Primary)
                .drawWithContent {
                    drawContent()
                    val h = 5.dp.toPx()
                    drawRect(Color.Black.copy(alpha = 0.22f), Offset(0f, size.height - h), Size(size.width, h))
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(ImposterIcons.PlayFilled, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        }
        Text("Play", style = MaterialTheme.typography.labelSmall, color = Accent)
    }
}
