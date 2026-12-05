package com.imposter.party.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import com.imposter.party.ui.theme.LocalReducedMotion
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
import androidx.compose.ui.unit.dp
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
            .background(Brush.verticalGradient(0f to Background.copy(alpha = 0f), 0.5f to Background.copy(alpha = 0.9f), 1f to Background))
            .navigationBarsPadding()
            .height(BottomNavHeight)
            .padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Floating bar.
        Row(
            Modifier
                .fillMaxWidth()
                .height(78.dp)
                .shadow(14.dp, RoundedCornerShape(30.dp), ambientColor = Primary, spotColor = Primary)
                .clip(RoundedCornerShape(30.dp))
                .background(com.imposter.party.ui.theme.Card)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItem("Home", ImposterIcons.Home, current == NavTab.HOME) { onTab(NavTab.HOME) }
            NavItem("Words", ImposterIcons.Vault, current == NavTab.WORDS) { onTab(NavTab.WORDS) }
            Box(Modifier.weight(1f))
            NavItem("Scores", ImposterIcons.Scores, current == NavTab.SCORES) { onTab(NavTab.SCORES) }
            NavItem("Settings", ImposterIcons.Settings, current == NavTab.SETTINGS) { onTab(NavTab.SETTINGS) }
        }
        // Play pops out of the bar.
        Row(Modifier.fillMaxWidth().padding(bottom = 22.dp)) {
            Box(Modifier.weight(2f)); PlayItem(onPlay); Box(Modifier.weight(2f))
        }
    }
}

@Composable
private fun RowScope.NavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val reduced = LocalReducedMotion.current
    val feedback = com.imposter.party.ui.feedback.LocalFeedback.current
    val color by animateColorAsState(if (selected) Primary else NavInactive, tween(220), label = "navColor")
    val lift by animateFloatAsState(
        if (selected && !reduced) 1f else 0f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "navLift",
    )
    val tile by animateColorAsState(if (selected) com.imposter.party.ui.theme.SurfaceRaised else Color.Transparent, tween(220), label = "navTile")
    Column(
        Modifier
            .weight(1f)
            .padding(horizontal = 3.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(tile)
            .selectable(selected = selected, role = Role.Tab) { feedback.select(); onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(26.dp).graphicsLayer {
                val sc = 1f + 0.12f * lift
                scaleX = sc; scaleY = sc
                rotationZ = -6f * lift
            },
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun RowScope.PlayItem(onPlay: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduced = LocalReducedMotion.current
    val feedback = com.imposter.party.ui.feedback.LocalFeedback.current
    val scale by animateFloatAsState(
        if (pressed && !reduced) 0.9f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "playPress",
    )
    Column(
        Modifier.weight(1f).clickable(interaction, indication = null, role = Role.Button, onClickLabel = "Play") { feedback.tap(); onPlay() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .size(70.dp)
                .shadow(12.dp, CircleShape, ambientColor = Primary, spotColor = Primary)
                .clip(CircleShape)
                .background(com.imposter.party.ui.theme.Card)
                .padding(5.dp)
                .clip(CircleShape)
                .background(Primary)
                .drawWithContent {
                    drawContent()
                    val h = (if (pressed) 2.dp else 5.dp).toPx()
                    drawRect(Color.Black.copy(alpha = 0.22f), Offset(0f, size.height - h), Size(size.width, h))
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(ImposterIcons.PlayFilled, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        }
    }
}
