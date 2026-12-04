package com.imposter.party.ui.mascot

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.theme.MascotBody

enum class SusMood { SUS, HAPPY, SHOCK, WINK }

/**
 * Sus, the Imposter mascot. Rebuilt from docs/design/Sus.svg (120 × 120 viewBox); each mood swaps
 * only the face layer (docs/design/mockups/Sus.dc.html). Decorative: no content description.
 */
@Composable
fun Sus(
    modifier: Modifier = Modifier,
    mood: SusMood = SusMood.SUS,
    bodyColor: Color = MascotBody,
    size: Dp = 120.dp,
) {
    val vector = remember(mood, bodyColor) { susVector(mood, bodyColor) }
    Image(imageVector = vector, contentDescription = null, modifier = modifier.size(size))
}

private val Ink = Color(0xFF1B1433)
private val White = Color.White
private val Amber = Color(0xFFFBBF24)
private val Blush = Color(0xFFF472B6)

private fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float) =
    "M${cx - rx},$cy a$rx,$ry 0 1,0 ${2 * rx},0 a$rx,$ry 0 1,0 ${-2 * rx},0 Z"

private fun circle(cx: Float, cy: Float, r: Float) = ellipse(cx, cy, r, r)

private fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) =
    "M${x + r},$y h${w - 2 * r} a$r,$r 0 0,1 $r,$r v${h - 2 * r} a$r,$r 0 0,1 ${-r},$r " +
        "h${-(w - 2 * r)} a$r,$r 0 0,1 ${-r},${-r} v${-(h - 2 * r)} a$r,$r 0 0,1 $r,${-r} Z"

private fun rect(x: Float, y: Float, w: Float, h: Float) = "M$x,$y h$w v$h h${-w} Z"

private fun ImageVector.Builder.fill(d: String, color: Color, alpha: Float = 1f) =
    addPath(pathData = PathParser().parsePathString(d).toNodes(), fill = SolidColor(color), fillAlpha = alpha)

private fun ImageVector.Builder.stroke(d: String, color: Color, width: Float) = addPath(
    pathData = PathParser().parsePathString(d).toNodes(),
    stroke = SolidColor(color),
    strokeLineWidth = width,
    strokeLineCap = StrokeCap.Round,
    strokeLineJoin = StrokeJoin.Round,
)

internal fun susVector(mood: SusMood, body: Color): ImageVector =
    ImageVector.Builder("Sus", 120.dp, 120.dp, 120f, 120f).apply {
        // Shared body.
        fill(ellipse(60f, 113f, 32f, 4.5f), Color.Black, 0.35f)
        fill(
            "M60 16 C88 16 102 38 102 64 L102 98 Q102 107 94 104 Q88 101 84 105 Q78 111 72 105 Q66 100 60 105 " +
                "Q54 111 48 105 Q42 100 36 105 Q30 111 26 104 Q18 107 18 98 L18 64 C18 38 32 16 60 16 Z",
            body,
        )
        fill(
            "M102 64 L102 98 Q102 107 94 104 Q88 101 84 105 Q78 111 72 105 Q80 96 86 80 Q92 60 86 30 Q102 42 102 64 Z",
            Color.Black, 0.16f,
        )
        addGroup(rotate = -35f, pivotX = 38f, pivotY = 38f)
        fill(ellipse(38f, 38f, 9f, 5f), White, 0.35f)
        clearGroup()
        addGroup(rotate = -9f, pivotX = 60f, pivotY = 20f) // hat
        fill("M38 22 Q39 3 60 5 Q81 3 82 22 Z", Ink)
        fill(rect(38.5f, 15f, 43f, 6f), Amber)
        fill(ellipse(60f, 22.5f, 35f, 6f), Ink)
        clearGroup()
        fill("M98 50 L112 43 L109 52 L113 60 L98 58 Z", Ink) // mask tail
        fill(roundRect(19f, 44f, 82f, 25f, 12.5f), Ink) // mask
        fill(ellipse(32f, 80f, 6f, 3.5f), Blush, 0.6f)
        fill(ellipse(88f, 80f, 6f, 3.5f), Blush, 0.6f)

        when (mood) {
            SusMood.SUS -> {
                fill(ellipse(44f, 57f, 9f, 8f), White)
                fill(ellipse(76f, 57f, 9f, 8f), White)
                fill(circle(49f, 59f, 4.2f), Ink)
                fill(circle(81f, 59f, 4.2f), Ink)
                fill(rect(34f, 47f, 21f, 6f), Ink)
                fill(rect(66f, 47f, 21f, 6f), Ink)
                stroke("M49 85 Q61 91 72 80", Ink, 4f)
            }
            SusMood.HAPPY -> {
                stroke("M37 60 Q44 50 51 60", White, 4.5f)
                stroke("M69 60 Q76 50 83 60", White, 4.5f)
                fill("M47 80 Q60 96 73 80 Z", Ink)
                stroke("M47 80 Q60 96 73 80 Z", Ink, 3f)
                fill("M54 88 Q60 84 66 88 Q60 92 54 88 Z", Blush)
            }
            SusMood.SHOCK -> {
                fill(circle(44f, 56f, 10f), White)
                fill(circle(76f, 56f, 10f), White)
                fill(circle(44f, 56f, 3.6f), Ink)
                fill(circle(76f, 56f, 3.6f), Ink)
                fill(ellipse(60f, 87f, 6f, 8f), Ink)
            }
            SusMood.WINK -> {
                stroke("M37 58 Q44 52 51 58", White, 4.5f)
                fill(ellipse(76f, 57f, 9f, 8f), White)
                fill(circle(78f, 57f, 4.2f), Ink)
                stroke("M48 82 Q60 92 72 82", Ink, 4f)
            }
        }
    }.build()

@Preview(backgroundColor = 0xFF0B0A14, showBackground = true)
@Composable
private fun SusMoodsPreview() {
    androidx.compose.foundation.layout.Row {
        SusMood.entries.forEach { Sus(mood = it, size = 80.dp) }
        Sus(mood = SusMood.HAPPY, bodyColor = Color(0xFF34D399), size = 80.dp)
    }
}
