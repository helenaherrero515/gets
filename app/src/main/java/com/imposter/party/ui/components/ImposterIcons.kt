package com.imposter.party.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Stroke icons copied from the mockups' inline SVGs (24 × 24). Drawn in black and tinted by
 * Icon/Image, so one vector serves every colour. Kept here to avoid the large icons library.
 */
object ImposterIcons {
    val Back = icon("back", 3f, "M15 5l-7 7 7 7")
    val Plus = icon("plus", 3f, "M12 5v14M5 12h14")
    val Minus = icon("minus", 3f, "M5 12h14")
    val Close = icon("close", 3.5f, "M6 6l12 12M18 6L6 18")
    val ArrowRight = icon("arrow-right", 3f, "M5 12h14M13 6l6 6-6 6")
    val Lock = icon("lock", 2.6f, "M9 11V7a3 3 0 0 1 6 0v4", roundRect(5f, 11f, 14f, 10f, 2.5f))
    val EyeOff = icon(
        "eye-off", 2.4f,
        "M3 3l18 18M10.6 5.1A9.8 9.8 0 0 1 12 5c5 0 9 5 9 7a9 9 0 0 1-2.3 3.3M6.3 6.3C4.2 7.8 3 10.4 3 12c0 2 4 7 9 7a9.4 9.4 0 0 0 4.7-1.3M9.9 9.9a3 3 0 0 0 4.2 4.2",
    )
    val Info = icon("info", 2.4f, circle(12f, 12f, 9f), "M12 8h0M11 12h1v5h1")
    val Check = icon("check", 4f, "M5 12.5l4.5 4.5L19 7.5")
    val Trophy = icon("trophy", 2.4f, "M8 21h8M12 17v4M7 4h10v5a5 5 0 0 1-10 0V4zM7 6H4v2a3 3 0 0 0 3 3M17 6h3v2a3 3 0 0 1-3 3")
    val Play = icon("play", 2f, "M8 5.5l11 6.5-11 6.5z")
    val Pause = icon("pause", 3f, "M8 5v14M16 5v14")
    val Reset = icon("reset", 2.6f, "M4 12a8 8 0 1 0 2.4-5.7M4 4v5h5")
    val Timer = icon("timer", 2.4f, circle(12f, 13f, 8f), "M12 9v4l2.5 2.5M9 2h6")
    val Vault = icon("vault", 2.2f, roundRect(3f, 7f, 13f, 14f, 2.5f), "M8 3h10.5A2.5 2.5 0 0 1 21 5.5V17")
    val Scores = icon("scores", 2.6f, "M5 20v-8M12 20V5M19 20v-5")
    val Settings = icon(
        "settings", 2.2f,
        "M4 6h9M19 6h1M4 12h3M13 12h7M4 18h11", circle(16f, 6f, 2.5f), circle(10f, 12f, 2.5f), circle(17.5f, 18f, 2.5f),
    )

    val Home = filled("home", "M3 11l9-7 9 7v9a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z")
    val PlayFilled = filled("play-filled", "M8 5.5l11 6.5-11 6.5z")
    val Edit = icon("edit", 2.4f, "M4 20h4L19 9l-4-4L4 16v4zM13.5 6.5l4 4")
    val Trash = icon("trash", 2.4f, "M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13")
    val Eye = icon("eye", 2.4f, "M3 12c0-2 4-7 9-7s9 5 9 7-4 7-9 7-9-5-9-7z", circle(12f, 12f, 3f))
    val Chevron = icon("chevron", 3f, "M9 5l7 7-7 7")

    private fun circle(cx: Float, cy: Float, r: Float) =
        "M${cx - r},$cy a$r,$r 0 1,0 ${2 * r},0 a$r,$r 0 1,0 ${-2 * r},0 Z"

    private fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) =
        "M${x + r},$y h${w - 2 * r} a$r,$r 0 0,1 $r,$r v${h - 2 * r} a$r,$r 0 0,1 ${-r},$r " +
            "h${-(w - 2 * r)} a$r,$r 0 0,1 ${-r},${-r} v${-(h - 2 * r)} a$r,$r 0 0,1 $r,${-r} Z"

    private fun filled(name: String, d: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                fill = SolidColor(Color.Black),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineJoin = StrokeJoin.Round,
            )
        }.build()

    private fun icon(name: String, width: Float, vararg paths: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach { d ->
                addPath(
                    pathData = PathParser().parsePathString(d).toNodes(),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = width,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}
