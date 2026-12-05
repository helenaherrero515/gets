package com.imposter.party.ui.memes

import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.components.DialogSurface
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.feedback.Sfx
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.TextPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** "MALI!" reaction for a wrong vote or a missed final guess. Bounces in; the word shakes its head. */
@Composable
fun MemeDialog(reaction: MemeReaction, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val reduced = LocalReducedMotion.current
    val feedback = LocalFeedback.current
    LaunchedEffect(reaction) { feedback.play(Sfx.WRONG) }
    val image by produceState<ImageBitmap?>(null, reaction.imageAsset) {
        val path = reaction.imageAsset ?: return@produceState
        value = withContext(Dispatchers.IO) {
            runCatching { context.assets.open(path).use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
        }
    }

    DialogSurface(onDismissRequest = onDismiss, playful = true) {
        Sus(mood = SusMood.SHOCK, size = 96.dp)
        val shake = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            if (reduced) return@LaunchedEffect
            delay(140)
            shake.animateTo(0f, keyframes {
                durationMillis = 560
                -9f at 80; 8f at 180; -6f at 280; 4f at 380; -2f at 470
            })
        }
        Text(
            "MALI!",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.graphicsLayer { rotationZ = shake.value },
        )
        image?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).clip(RoundedCornerShape(20.dp)),
            )
        }
        Text(reaction.caption, style = MaterialTheme.typography.titleLarge, color = TextPrimary, textAlign = TextAlign.Center)
        PrimaryButton("Sige na nga", onDismiss, height = 56.dp)
    }
}
