package com.imposter.party.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.imposter.party.domain.models.Category
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * A category's colours and sticker illustration. [fill] is the tile and folder colour, [edge] its
 * darker bottom edge and folder back, [ink] the text colour on [fill] (same hue, very dark, so it
 * reads like the mini cards on Home), and [soft] a pastel of it for empty states.
 */
@Immutable
class CategoryStyle(val fill: Color, val edge: Color, val ink: Color, val soft: Color, val art: ImageVector)

private class Swatch(val fill: Color, val edge: Color, val ink: Color, val soft: Color)

private val Yellow = Swatch(Color(0xFFFFC94A), Color(0xFFE0A21A), Color(0xFF4A3000), Color(0xFFFFF3CF))
private val Orange = Swatch(Color(0xFFFF9F4F), Color(0xFFE5792C), Color(0xFF4A2000), Color(0xFFFFE6D1))
private val Pink = Swatch(Color(0xFFFF7EB6), Color(0xFFE2568F), Color(0xFF4D0A2C), Color(0xFFFFE3F0))
private val Grape = Swatch(Color(0xFFAE86FF), Color(0xFF8A5CF0), Color(0xFF24123F), Color(0xFFEFE6FF))
private val Blue = Swatch(Color(0xFF6AA6FF), Color(0xFF4382E8), Color(0xFF0B2457), Color(0xFFE1EDFF))
private val Sky = Swatch(Color(0xFF5CD0F2), Color(0xFF2EAAD1), Color(0xFF06344A), Color(0xFFDDF6FD))
private val Teal = Swatch(Color(0xFF45D6BC), Color(0xFF22AE95), Color(0xFF06392F), Color(0xFFD9F8F2))
private val Green = Swatch(Color(0xFF86DE66), Color(0xFF5BB83F), Color(0xFF153A09), Color(0xFFE7F9DF))

/** Custom categories cycle through these, picked by id so a category keeps its colour. */
private val CustomSwatches = listOf(Pink, Blue, Orange, Teal, Grape, Green, Sky, Yellow)

private fun Swatch.with(art: ImageVector) = CategoryStyle(fill, edge, ink, soft, art)

/** Colours and art per built-in category id (assets/word_pairs.json); custom ones get a star. */
fun categoryStyle(category: Category): CategoryStyle = categoryStyle(category.id)

fun categoryStyle(categoryId: String): CategoryStyle = when (categoryId) {
    "animals" -> Yellow.with(CategoryArt.Cat)
    "filipino" -> Blue.with(CategoryArt.Sun)
    "food" -> Orange.with(CategoryArt.Donut)
    "household" -> Teal.with(CategoryArt.Teapot)
    "entertainment" -> Grape.with(CategoryArt.Popcorn)
    "nature" -> Green.with(CategoryArt.Flower)
    "memes" -> Pink.with(CategoryArt.Laugh)
    "places" -> Sky.with(CategoryArt.Pin)
    "professions" -> Blue.with(CategoryArt.Briefcase)
    "mixed" -> Yellow.with(CategoryArt.Dice)
    "school" -> Green.with(CategoryArt.Pencil)
    "sports" -> Grape.with(CategoryArt.Ball)
    "technology" -> Teal.with(CategoryArt.Robot)
    "transportation" -> Pink.with(CategoryArt.Bus)
    else -> CustomSwatches[abs(categoryId.hashCode() % CustomSwatches.size)].with(CategoryArt.Star)
}

// ---- Art ----

private val Ink = Color(0xFF24123F)
private val White = Color.White
private val Blush = Color(0xFFFF8FB8)
private val Sunny = Color(0xFFFFD23F)
private val Bubblegum = Color(0xFFFF8FC0)
private const val LINE = 2.4f

/** Rounds to 2 decimals so generated path strings never use scientific notation. */
private fun n(v: Float): String = ((v * 100f).roundToInt() / 100f).toString()

private fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float) =
    "M${n(cx - rx)},${n(cy)} a${n(rx)},${n(ry)} 0 1,0 ${n(2 * rx)},0 a${n(rx)},${n(ry)} 0 1,0 ${n(-2 * rx)},0 Z"

private fun circle(cx: Float, cy: Float, r: Float) = ellipse(cx, cy, r, r)

private fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) =
    "M${n(x + r)},${n(y)} h${n(w - 2 * r)} a${n(r)},${n(r)} 0 0,1 ${n(r)},${n(r)} v${n(h - 2 * r)} a${n(r)},${n(r)} 0 0,1 ${n(-r)},${n(r)} " +
        "h${n(-(w - 2 * r))} a${n(r)},${n(r)} 0 0,1 ${n(-r)},${n(-r)} v${n(-(h - 2 * r))} a${n(r)},${n(r)} 0 0,1 ${n(r)},${n(-r)} Z"

private fun nodes(d: String): List<PathNode> = PathParser().parsePathString(d).toNodes()

/** Point at [radius] and [angle] (radians, 0 = right, clockwise on screen) from (cx, cy). */
private fun pt(cx: Float, cy: Float, radius: Float, angle: Float) = (cx + radius * cos(angle)) to (cy + radius * sin(angle))

/**
 * Tiny drawing kit for the 48 × 48 sticker art: flat fills with a chunky ink outline (rounded
 * joins, so corners come out soft), plus a kawaii face that matches Sus's blush.
 */
private class Art(private val b: ImageVector.Builder) {
    fun shape(d: String, fill: Color, line: Float = LINE, evenOdd: Boolean = false) = shape(nodes(d), fill, line, evenOdd)

    fun shape(path: List<PathNode>, fill: Color, line: Float = LINE, evenOdd: Boolean = false) {
        b.addPath(
            pathData = path,
            pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            fill = SolidColor(fill),
            stroke = if (line > 0f) SolidColor(Ink) else null,
            strokeLineWidth = line,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }

    fun fill(d: String, color: Color, alpha: Float = 1f) {
        b.addPath(pathData = nodes(d), fill = SolidColor(color), fillAlpha = alpha)
    }

    fun line(d: String, color: Color = Ink, width: Float = LINE, alpha: Float = 1f) {
        b.addPath(
            pathData = nodes(d),
            stroke = SolidColor(color),
            strokeAlpha = alpha,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }

    /** Two shiny dot eyes, a small smile and blush, centred on (cx, cy). */
    fun face(cx: Float, cy: Float, s: Float = 1f) {
        fill(circle(cx - 4.2f * s, cy, 1.6f * s), Ink)
        fill(circle(cx + 4.2f * s, cy, 1.6f * s), Ink)
        fill(circle(cx - 3.7f * s, cy - 0.6f * s, 0.55f * s), White)
        fill(circle(cx + 4.7f * s, cy - 0.6f * s, 0.55f * s), White)
        line("M${n(cx - 1.7f * s)},${n(cy + 1.7f * s)} Q${n(cx)},${n(cy + 3.5f * s)} ${n(cx + 1.7f * s)},${n(cy + 1.7f * s)}", Ink, 1.3f * s)
        fill(ellipse(cx - 6.8f * s, cy + 2.4f * s, 1.9f * s, 1.1f * s), Blush, 0.8f)
        fill(ellipse(cx + 6.8f * s, cy + 2.4f * s, 1.9f * s, 1.1f * s), Blush, 0.8f)
    }

    fun group(rotate: Float, pivotX: Float, pivotY: Float, block: Art.() -> Unit) {
        b.addGroup(rotate = rotate, pivotX = pivotX, pivotY = pivotY)
        block()
        b.clearGroup()
    }
}

private fun art(name: String, block: Art.() -> Unit): ImageVector =
    ImageVector.Builder(name, 48.dp, 48.dp, 48f, 48f).apply { Art(this).block() }.build()

/** Sticker illustrations for the Word Vault, one per built-in category. Built on first use. */
object CategoryArt {
    val Cat by lazy {
        art("cat") {
            val fur = Color(0xFFFFFBF5)
            shape("M9.5 23 L11.5 6.5 L22 15 Z", fur)
            shape("M38.5 23 L36.5 6.5 L26 15 Z", fur)
            fill("M13 18.5 L14 10.5 L19 14.6 Z", Bubblegum, 0.9f)
            fill("M35 18.5 L34 10.5 L29 14.6 Z", Bubblegum, 0.9f)
            shape(ellipse(24f, 28f, 16.5f, 13.5f), fur)
            line("M24 16.4 L24 19.6 M20.4 17 L21 19.4 M27.6 17 L27 19.4", Color(0xFFFF9F4F), 1.7f)
            fill(circle(18.2f, 27.5f, 2.1f), Ink)
            fill(circle(29.8f, 27.5f, 2.1f), Ink)
            fill(circle(18.9f, 26.7f, 0.7f), White)
            fill(circle(30.5f, 26.7f, 0.7f), White)
            shape("M22.4 30.6 L25.6 30.6 L24 32.3 Z", Bubblegum, 1f)
            line("M24 32.3 Q22.8 34.6 20.9 33.5 M24 32.3 Q25.2 34.6 27.1 33.5", Ink, 1.3f)
            line("M6.5 29.5 L14 30.6 M7 34 L14 32.6 M41.5 29.5 L34 30.6 M41 34 L34 32.6", Ink, 1.2f)
            fill(ellipse(14.8f, 32.6f, 2.3f, 1.3f), Blush, 0.75f)
            fill(ellipse(33.2f, 32.6f, 2.3f, 1.3f), Blush, 0.75f)
        }
    }

    /** The sun of the Philippine flag, with a face. */
    val Sun by lazy {
        art("sun") {
            for (i in 0 until 8) {
                val a = i * PI.toFloat() / 4f - PI.toFloat() / 2f
                val (tx, ty) = pt(24f, 24f, 22.5f, a)
                val (lx, ly) = pt(24f, 24f, 12f, a - 0.32f)
                val (rx, ry) = pt(24f, 24f, 12f, a + 0.32f)
                shape("M${n(lx)},${n(ly)} L${n(tx)},${n(ty)} L${n(rx)},${n(ry)} Z", Sunny, 2.2f)
            }
            shape(circle(24f, 24f, 11.5f), Sunny)
            face(24f, 25f, 1.05f)
        }
    }

    val Donut by lazy {
        art("donut") {
            val dough = PathBuilder().apply {
                ring(24f, 25f, 18f)
                ring(24f, 25f, 5.4f)
            }.nodes
            shape(dough, Color(0xFFF3B266), evenOdd = true)
            val icing = PathBuilder().apply {
                val bumps = 10
                val step = 2f * PI.toFloat() / bumps
                val (sx, sy) = pt(24f, 25f, 13.6f, 0f)
                moveTo(sx, sy)
                for (i in 0 until bumps) {
                    val (cx, cy) = pt(24f, 25f, 17.4f, i * step + step / 2f)
                    val (ex, ey) = pt(24f, 25f, 13.6f, (i + 1) * step)
                    quadTo(cx, cy, ex, ey)
                }
                close()
                ring(24f, 25f, 7.2f)
            }.nodes
            shape(icing, Bubblegum, 2f, evenOdd = true)
            val sprinkles = listOf(Sunny, Color(0xFF5CD0F2), White, Color(0xFF7BDB5C), Color(0xFF8B5CF6))
            listOf(20f, 62f, 101f, 146f, 186f, 226f, 266f, 306f, 342f).forEachIndexed { i, deg ->
                val a = deg / 180f * PI.toFloat()
                val (x, y) = pt(24f, 25f, if (i % 2 == 0) 10.6f else 12.2f, a)
                val (dx, dy) = pt(0f, 0f, 1.7f, a + 1.2f)
                line("M${n(x - dx)},${n(y - dy)} L${n(x + dx)},${n(y + dy)}", sprinkles[i % sprinkles.size], 1.7f)
            }
        }
    }

    val Teapot by lazy {
        art("teapot") {
            val porcelain = Color(0xFFFFFDF8)
            line("M10.5 23.5 Q3.5 24 4.5 30.5 Q5.5 35.5 11.5 35", Ink, 5.4f)
            line("M10.5 23.5 Q3.5 24 4.5 30.5 Q5.5 35.5 11.5 35", porcelain, 2.2f)
            shape("M35 28 Q40.5 26.5 41.8 19.5 Q44.6 18.6 44.6 21.5 Q43.5 31 36.5 35 Z", porcelain)
            shape("M9 30 Q9 18.5 23 18.5 Q37 18.5 37 30 Q37 40.5 30 41.5 L16 41.5 Q9 40.5 9 30 Z", porcelain)
            line("M9.8 33.4 Q23 38 36.2 33.4", Bubblegum, 2.8f)
            shape("M14.5 19.5 Q23 9.5 31.5 19.5 Z", Bubblegum)
            shape(circle(23f, 11.4f, 2.4f), Bubblegum, 2f)
            face(23f, 27f)
            line("M42.5 14 Q40.6 11.6 42.5 9.2 Q44.4 6.8 42.5 4.4", White, 1.8f, 0.9f)
        }
    }

    val Popcorn by lazy {
        art("popcorn") {
            val butter = Color(0xFFFFF1C1)
            val red = Color(0xFFFF5A5F)
            listOf(
                Triple(24f, 8.8f, 4.6f), Triple(19.5f, 13.8f, 5.2f), Triple(28.5f, 13.2f, 5.2f),
                Triple(13.8f, 19.4f, 4.6f), Triple(34.2f, 19.4f, 4.6f), Triple(24f, 18f, 5f),
            ).forEach { (x, y, r) -> shape(circle(x, y, r), butter, 2f) }
            fill("M11.5 21 L36.5 21 L33 44 L15 44 Z", White)
            fill("M16.5 21 L21.5 21 L22.2 44 L18.6 44 Z", red)
            fill("M26.5 21 L31.5 21 L29.4 44 L25.8 44 Z", red)
            line("M11.5 21 L36.5 21 L33 44 L15 44 Z")
            shape("M10 19.2 L38 19.2 L37.5 23.4 L10.5 23.4 Z", red, 2.2f)
            face(24f, 32f)
        }
    }

    val Flower by lazy {
        art("flower") {
            val leaf = Color(0xFF2FAE5A)
            line("M24 26 L24 45", Ink, 5.4f)
            line("M24 26 L24 45", leaf, 2.4f)
            shape("M24 37 Q14.5 30.5 10.5 35.5 Q15 42.5 24 40.5 Z", leaf, 2f)
            shape("M24 37 Q33.5 30.5 37.5 35.5 Q33 42.5 24 40.5 Z", leaf, 2f)
            for (i in 0 until 5) {
                val (x, y) = pt(24f, 19f, 8f, i * 2f * PI.toFloat() / 5f - PI.toFloat() / 2f)
                shape(circle(x, y, 6.4f), Bubblegum, 2.2f)
            }
            shape(circle(24f, 19f, 5.8f), Sunny, 2.2f)
            face(24f, 19.4f, 0.72f)
        }
    }

    /** Crying-laughing face: the meme category. */
    val Laugh by lazy {
        art("laugh") {
            val tear = Color(0xFF5CC8F5)
            shape("M9.5 20.5 Q3.8 28.5 7 32.6 Q10.8 35.2 13.2 30.6 Q14 26 9.5 20.5 Z", tear, 2f)
            shape("M38.5 20.5 Q44.2 28.5 41 32.6 Q37.2 35.2 34.8 30.6 Q34 26 38.5 20.5 Z", tear, 2f)
            shape(circle(24f, 24f, 17f), Sunny)
            line("M14 16.4 L19.6 19.8 L14 23.2")
            line("M34 16.4 L28.4 19.8 L34 23.2")
            shape("M13.5 26 Q24 25 34.5 26 Q33.5 39 24 39 Q14.5 39 13.5 26 Z", Color(0xFF6B1E2E), 2.2f)
            fill("M14.8 26.7 Q24 26 33.2 26.7 L32.9 29.2 Q24 28.6 15.1 29.2 Z", White)
            fill("M18.6 35.3 Q24 31.2 29.4 35.3 Q27.4 38.4 24 38.4 Q20.6 38.4 18.6 35.3 Z", Color(0xFFFF6F91))
        }
    }

    /** Map pin with a heart. */
    val Pin by lazy {
        art("pin") {
            fill(ellipse(24f, 44.4f, 7.5f, 1.8f), Ink, 0.22f)
            shape("M24 43 Q12 30.5 12 20 Q12 8 24 8 Q36 8 36 20 Q36 30.5 24 43 Z", Color(0xFFFF6B6B))
            shape("M24 24.6 Q16.8 20 18.6 16 Q20.8 12.6 24 16.2 Q27.2 12.6 29.4 16 Q31.2 20 24 24.6 Z", White, 2f)
            line("M15.8 16 Q16.8 12.2 20.2 10.6", White, 1.8f, 0.85f)
        }
    }

    val Briefcase by lazy {
        art("briefcase") {
            line("M18.5 14 L18.5 11.5 Q18.5 8.5 21.5 8.5 L26.5 8.5 Q29.5 8.5 29.5 11.5 L29.5 14", Ink, 3f)
            shape(roundRect(6.5f, 13.5f, 35f, 27f, 5.5f), Color(0xFFE0A060))
            line("M6.8 22.5 L41.2 22.5", Ink, 2f)
            shape(roundRect(20.5f, 19.5f, 7f, 6f, 1.6f), Sunny, 1.8f)
            face(24f, 31.6f)
        }
    }

    /** Two dice for "random mixed words". */
    val Dice by lazy {
        art("dice") {
            group(16f, 31f, 17f) {
                shape(roundRect(21f, 7f, 20f, 20f, 5f), Bubblegum)
                fill(circle(26.4f, 12.4f, 2f), Ink)
                fill(circle(35.6f, 21.6f, 2f), Ink)
            }
            group(-10f, 19f, 30f) {
                shape(roundRect(6f, 17f, 26f, 26f, 6.5f), White)
                listOf(12.5f to 23.5f, 25.5f to 23.5f, 19f to 30f, 12.5f to 36.5f, 25.5f to 36.5f)
                    .forEach { (x, y) -> fill(circle(x, y, 2.4f), Ink) }
            }
        }
    }

    val Pencil by lazy {
        art("pencil") {
            group(-40f, 24f, 24f) {
                shape("M9 19 L33 19 L33 29 L9 29 Z", Sunny)
                line("M9.6 22.4 L32.4 22.4 M9.6 25.6 L32.4 25.6", Color(0xFFF0A915), 1.2f)
                shape("M33 19 L37 19 L37 29 L33 29 Z", Color(0xFFCBD2E1), 2f)
                shape("M37 19 L40.5 19 Q43 19 43 21.5 L43 26.5 Q43 29 40.5 29 L37 29 Z", Bubblegum)
                shape("M9 19 L2.5 24 L9 29 Z", Color(0xFFF6D3A3), 2f)
                fill("M4.4 22.5 L2.5 24 L4.4 25.5 Z", Ink)
                face(21f, 23.6f, 0.72f)
            }
        }
    }

    val Ball by lazy {
        art("ball") {
            shape(circle(24f, 24f, 17.5f), Color(0xFFFF8A3D))
            line("M24 6.5 L24 41.5 M6.5 24 L41.5 24 M12 11.8 Q19.5 24 12 36.2 M36 11.8 Q28.5 24 36 36.2", Ink, 2f)
            line("M15.4 13.6 Q17.4 11 20.4 9.9", White, 2f, 0.75f)
        }
    }

    val Robot by lazy {
        art("robot") {
            val glow = Color(0xFF5EF2C2)
            line("M24 12 L24 7")
            shape(circle(24f, 5.6f, 2.6f), Color(0xFFFF6B9A), 2f)
            shape(roundRect(3.5f, 21f, 5f, 10f, 2f), Color(0xFFA9B6D3), 2f)
            shape(roundRect(39.5f, 21f, 5f, 10f, 2f), Color(0xFFA9B6D3), 2f)
            shape(roundRect(7.5f, 12f, 33f, 28f, 8.5f), Color(0xFFE6EBF8))
            shape(roundRect(12f, 17f, 24f, 15.5f, 5f), Color(0xFF2A2350), 2f)
            fill(circle(18.7f, 23.6f, 2.5f), glow)
            fill(circle(29.3f, 23.6f, 2.5f), glow)
            line("M21.3 27.4 Q24 30 26.7 27.4", glow, 1.6f)
            fill(ellipse(12.3f, 35.6f, 2.1f, 1.2f), Blush, 0.8f)
            fill(ellipse(35.7f, 35.6f, 2.1f, 1.2f), Blush, 0.8f)
        }
    }

    val Bus by lazy {
        art("bus") {
            line("M8.5 15.5 L5.2 15.5 L5.2 20", Ink, 2f)
            line("M39.5 15.5 L42.8 15.5 L42.8 20", Ink, 2f)
            fill(roundRect(11f, 38f, 7f, 7f, 2.2f), Ink)
            fill(roundRect(30f, 38f, 7f, 7f, 2.2f), Ink)
            shape(roundRect(8f, 6f, 32f, 35f, 7f), Sunny)
            shape(roundRect(16.5f, 8.5f, 15f, 3.6f, 1.8f), White, 1.6f)
            shape(roundRect(11.5f, 14.5f, 25f, 12.5f, 3.4f), Color(0xFFC9F0FF), 2f)
            face(24f, 20.3f, 0.95f)
            shape(circle(14.8f, 32.4f, 2.6f), White, 1.8f)
            shape(circle(33.2f, 32.4f, 2.6f), White, 1.8f)
            line("M20.5 31.4 L27.5 31.4 M20.5 34.2 L27.5 34.2", Ink, 1.5f, 0.55f)
            shape(roundRect(9.5f, 36.6f, 29f, 4.2f, 2.1f), Color(0xFF9AA5BE), 1.8f)
        }
    }

    /** Custom categories: a smiling star. */
    val Star by lazy {
        art("star") {
            val star = PathBuilder().apply {
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) 19.5f else 9.4f
                    val (x, y) = pt(24f, 25.5f, r, i * PI.toFloat() / 5f - PI.toFloat() / 2f)
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }.nodes
            shape(star, Sunny, 2.6f)
            face(24f, 27f)
        }
    }
}

/** Adds a full circle as its own sub-path (for rings drawn with an even-odd fill). */
private fun PathBuilder.ring(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = cx + r, y1 = cy)
    arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = cx - r, y1 = cy)
    close()
}
