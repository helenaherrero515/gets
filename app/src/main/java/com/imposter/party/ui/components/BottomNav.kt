package com.imposter.party.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.theme.Background
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Motion
import com.imposter.party.ui.theme.NavInactive
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.SurfaceRaised

enum class NavTab { HOME, WORDS, SCORES, SETTINGS }

/** Height content should leave free at the bottom so nothing hides behind the nav. */
val BottomNavHeight = 118.dp

/** Five equal slots; Play owns the middle one. */
private fun NavTab.slot() = when (this) {
    NavTab.HOME -> 0
    NavTab.WORDS -> 1
    NavTab.SCORES -> 3
    NavTab.SETTINGS -> 4
}

/**
 * Home · Words · (Play) · Scores · Settings, with the raised round Play button in the centre.
 * One selection tile slides between tabs (under Play when it has to cross it). Content fades out
 * above the bar and is fully covered beside and below it (docs/design-system.md#bottom-navigation).
 */
@Composable
fun BottomNav(current: NavTab?, onTab: (NavTab) -> Unit, onPlay: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = LocalReducedMotion.current
    val slot = current?.slot() ?: -1
    val indicator by animateFloatAsState(slot.coerceAtLeast(0).toFloat(), if (reduced) snap() else Motion.snappy(), label = "navTile")
    Box(
        modifier
            .fillMaxWidth()
            .drawBehind {
                // Transparent at the top edge, opaque by the time it reaches the bar.
                drawRect(Brush.verticalGradient(0f to Background.copy(alpha = 0f), 1f to Background, startY = 0f, endY = 34.dp.toPx()))
            }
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
                .background(Card)
                .padding(horizontal = 6.dp)
                .drawBehind {
                    if (slot < 0) return@drawBehind
                    val w = size.width / 5f
                    val inset = 3.dp.toPx()
                    val h = 62.dp.toPx()
                    drawRoundRect(
                        SurfaceRaised,
                        topLeft = Offset(indicator * w + inset, (size.height - h) / 2f),
                        size = Size(w - 2 * inset, h),
                        cornerRadius = CornerRadius(20.dp.toPx()),
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItem("Home", ImposterIcons.Home, ImposterIcons.HomeSolid, current == NavTab.HOME) { onTab(NavTab.HOME) }
            NavItem("Words", ImposterIcons.Vault, ImposterIcons.VaultSolid, current == NavTab.WORDS) { onTab(NavTab.WORDS) }
            Box(Modifier.weight(1f))
            NavItem("Scores", ImposterIcons.Scores, ImposterIcons.ScoresSolid, current == NavTab.SCORES) { onTab(NavTab.SCORES) }
            NavItem("Settings", ImposterIcons.Settings, ImposterIcons.SettingsSolid, current == NavTab.SETTINGS) { onTab(NavTab.SETTINGS) }
        }
        // Play pops out of the bar.
        Row(Modifier.fillMaxWidth().padding(bottom = 22.dp)) {
            Box(Modifier.weight(2f)); PlayItem(onPlay); Box(Modifier.weight(2f))
        }
    }
}

@Composable
/**
 * One tab. Selecting it lifts and tilts the icon and fades it from the light [icon] to the solid
 * [selectedIcon], which plays its Jiggicons motion and sound when the pack is built in.
 */
private fun RowScope.NavItem(label: String, icon: ImageVector, selectedIcon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val reduced = LocalReducedMotion.current
    val feedback = LocalFeedback.current
    val player = rememberJiggPlayer()
    val color by animateColorAsState(if (selected) Primary else NavInactive, Motion.fade(), label = "navColor")
    val lift by animateFloatAsState(if (selected && !reduced) 1f else 0f, Motion.snappy(), label = "navLift")
    val solid by animateFloatAsState(if (selected) 1f else 0f, Motion.fade(), label = "navSolid")
    Column(
        Modifier
            .weight(1f)
            .padding(horizontal = 3.dp)
            .clip(RoundedCornerShape(20.dp))
            .selectable(selected = selected, role = Role.Tab) { if (selected) feedback.select() else feedback.tapIcon(selectedIcon, player) { select() }; onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            Modifier.size(26.dp).graphicsLayer {
                val sc = 1f + 0.1f * lift
                scaleX = sc; scaleY = sc
                translationY = -2.dp.toPx() * lift
                rotationZ = -6f * lift
            },
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.matchParentSize().graphicsLayer { alpha = 1f - solid })
            AppIcon(selectedIcon, color, Modifier.matchParentSize().graphicsLayer { alpha = solid }, player)
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun RowScope.PlayItem(onPlay: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduced = LocalReducedMotion.current
    val feedback = LocalFeedback.current
    val player = rememberJiggPlayer()
    val press by animateFloatAsState(if (pressed) 1f else 0f, Motion.press(), label = "playPress")
    Column(
        Modifier.weight(1f).clickable(interaction, indication = null, role = Role.Button, onClickLabel = "Play") { feedback.tapIcon(ImposterIcons.PlayFilled, player); onPlay() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .graphicsLayer {
                    if (!reduced) {
                        val s = 1f - 0.08f * press
                        scaleX = s; scaleY = s
                    }
                }
                .size(70.dp)
                .shadow(12.dp, CircleShape, ambientColor = Primary, spotColor = Primary)
                .clip(CircleShape)
                .background(Card)
                .padding(5.dp)
                .clip(CircleShape)
                .background(Primary)
                .drawWithContent {
                    drawContent()
                    val h = (5f - 3f * press).dp.toPx()
                    drawRect(Color.Black.copy(alpha = 0.22f), Offset(0f, size.height - h), Size(size.width, h))
                },
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(ImposterIcons.PlayFilled, Color.White, Modifier.size(30.dp).graphicsLayer { translationY = press * 1.5.dp.toPx() }, player)
        }
    }
}
