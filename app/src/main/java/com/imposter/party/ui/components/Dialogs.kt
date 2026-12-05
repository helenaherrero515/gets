package com.imposter.party.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Motion
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary

private val DialogShape = RoundedCornerShape(32.dp)

/**
 * The white rounded card every dialog sits on. It grows in from the centre (modals aren't anchored
 * to a trigger) with a short fade; [playful] adds a bounce for reactions like "MALI!".
 */
@Composable
fun DialogSurface(onDismissRequest: () -> Unit, playful: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = onDismissRequest, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val reduced = LocalReducedMotion.current
        val enter = remember { Animatable(if (reduced) 1f else 0f) }
        LaunchedEffect(Unit) {
            enter.animateTo(1f, if (playful) Motion.bouncy() else tween(Motion.MEDIUM, easing = Motion.EaseOut))
        }
        val from = if (playful) 0.8f else 0.92f
        Column(
            Modifier
                .padding(horizontal = 28.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = (enter.value * 1.5f).coerceIn(0f, 1f)
                    val s = from + (1f - from) * enter.value
                    scaleX = s; scaleY = s
                }
                .shadow(24.dp, DialogShape, ambientColor = Accent, spotColor = Accent)
                .clip(DialogShape)
                .background(Card)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content,
        )
    }
}

/**
 * Confirmation dialog in the app's style: Sus, a title, a line of text, optional [content] (forms,
 * details), then the actions stacked full-width. [destructive] turns the confirm button red.
 * [dismissLabel] = null leaves a single button.
 */
@Composable
fun ImposterDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String? = null,
    text: String? = null,
    mood: SusMood? = SusMood.SHOCK,
    destructive: Boolean = false,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    DialogSurface(onDismissRequest = onDismiss) {
        mood?.let { Sus(mood = it, size = 72.dp) }
        Text(title, style = MaterialTheme.typography.headlineSmall, color = TextPrimary, textAlign = TextAlign.Center)
        text?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center) }
        content?.let { body ->
            Column(
                Modifier.fillMaxWidth().heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = body,
            )
        }
        Column(Modifier.fillMaxWidth().padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (destructive) DangerButton(confirmLabel, onConfirm) else PrimaryButton(confirmLabel, onConfirm, height = 56.dp)
            dismissLabel?.let { SecondaryButton(it, onDismiss, height = 52.dp) }
        }
    }
}
