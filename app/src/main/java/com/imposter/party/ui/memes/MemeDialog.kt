package com.imposter.party.ui.memes

import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.LocalReducedMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MemeDialog(reaction: MemeReaction, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val reduced = LocalReducedMotion.current
    val feedback = com.imposter.party.ui.feedback.LocalFeedback.current
    LaunchedEffect(reaction) { feedback.play(com.imposter.party.ui.feedback.Sfx.WRONG) }
    val image by produceState<ImageBitmap?>(null, reaction.imageAsset) {
        val path = reaction.imageAsset ?: return@produceState
        value = withContext(Dispatchers.IO) {
            runCatching { context.assets.open(path).use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        val pop = remember { Animatable(if (reduced) 1f else 0.6f) }
        LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)) }
        Card(shape = MaterialTheme.shapes.large, modifier = Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }) {
            Column(
                Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Sus(mood = SusMood.SHOCK, size = 96.dp)
                Text("MALI!", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.error)
                image?.let {
                    Image(
                        bitmap = it,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                    )
                }
                Text(reaction.caption, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                PrimaryButton("Sige na nga", onDismiss)
            }
        }
    }
}
