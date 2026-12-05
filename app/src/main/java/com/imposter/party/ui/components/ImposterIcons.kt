package com.imposter.party.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * The app's icons (24 × 24), drawn in black and tinted by Icon/Image, so one vector serves every
 * colour. Each one comes from the licensed Jiggicons pack when it has been generated (duotone; see
 * docs/icons.md), and otherwise from the stroke drawing beside it, copied from the mockups.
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
    val PlayFilled = IconPack["play.solid"] ?: filled("play-filled", "M8 5.5l11 6.5-11 6.5z")
    val Edit = icon("edit", 2.4f, "M4 20h4L19 9l-4-4L4 16v4zM13.5 6.5l4 4")
    val Trash = icon("trash", 2.4f, "M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13")
    val Eye = icon("eye", 2.4f, "M3 12c0-2 4-7 9-7s9 5 9 7-4 7-9 7-9-5-9-7z", circle(12f, 12f, 3f))
    val Chevron = icon("chevron", 3f, "M9 5l7 7-7 7")

    val Users = icon("users", 2.2f, "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2", circle(9f, 7f, 4f), "M22 21v-2a4 4 0 0 0-3-3.9M16 3.1a4 4 0 0 1 0 7.8")
    val Mask = icon("mask", 2.2f, "M2 10c0-2 2-3 4-3h12c2 0 4 1 4 3v1c0 3-2 6-5 6-2 0-3-2-5-2s-3 2-5 2c-3 0-5-3-5-6z", "M7 11h3M14 11h3")
    val Grid = icon("grid", 2.2f, roundRect(3f, 3f, 7f, 7f, 1.5f), roundRect(14f, 3f, 7f, 7f, 1.5f), roundRect(3f, 14f, 7f, 7f, 1.5f), roundRect(14f, 14f, 7f, 7f, 1.5f))
    val Gauge = icon("gauge", 2.4f, "M12 14l4-4", "M3.3 19a10 10 0 1 1 17.4 0")
    val Shuffle = icon("shuffle", 2.4f, "M16 3h5v5M4 20L21 3M21 16v5h-5M15 15l6 6M4 4l5 5")
    val Sparkle = icon("sparkle", 2.2f, "M12 3l1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9z", "M19 17v4M17 19h4")
    val Crown = icon("crown", 2.2f, "M2 18l2-11 5 5 3-7 3 7 5-5 2 11z", "M4 21h16")
    val Volume = icon("volume", 2.2f, "M11 5L6 9H2v6h4l5 4V5z", "M15.5 8.5a5 5 0 0 1 0 7M19 5a10 10 0 0 1 0 14")
    val Vibrate = icon("vibrate", 2.2f, roundRect(8f, 4f, 8f, 16f, 2f), "M4 8v8M20 8v8")
    val Waves = icon("waves", 2.2f, "M3 8h11a3 3 0 1 0-3-3M3 16h15a3 3 0 1 1-3 3M3 12h18")
    val Smile = icon("smile", 2.2f, circle(12f, 12f, 9f), "M8 14s1.5 2 4 2 4-2 4-2M9 9.5h.01M15 9.5h.01")
    val Shield = icon("shield", 2.2f, "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z")
    val Chat = icon("chat", 2.2f, "M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z")
    val Ballot = icon("ballot", 2.4f, roundRect(3f, 3f, 18f, 18f, 4f), "M8 12l3 3 5-6")
    val Database = icon("database", 2.2f, "M4 6c0-1.7 3.6-3 8-3s8 1.3 8 3-3.6 3-8 3-8-1.3-8-3z", "M4 6v12c0 1.7 3.6 3 8 3s8-1.3 8-3V6M4 12c0 1.7 3.6 3 8 3s8-1.3 8-3")
    val Star = icon("star", 2.2f, "M12 3l2.8 5.7 6.2.9-4.5 4.4 1 6.2L12 17.3 6.5 20.2l1-6.2L3 9.6l6.2-.9z")
    val Flag = icon("flag", 2.4f, "M4 22V4M4 4h12l-2 4 2 4H4")
    val Hand = icon("hand", 2.2f, "M7 11V5a2 2 0 0 1 4 0v5M11 10V3a2 2 0 0 1 4 0v7M15 10V5a2 2 0 0 1 4 0v9a7 7 0 0 1-7 7h-1a7 7 0 0 1-6-3.4L3 14a2 2 0 0 1 3.4-2L7 13")
    val Phone = icon("phone", 2.2f, roundRect(6f, 2f, 12f, 20f, 3f), "M11 18h2")

    // Solid versions for the selected tab and the imposter tokens; without the pack, the same drawings.
    val HomeSolid = IconPack["home.solid"] ?: Home
    val VaultSolid = IconPack["vault.solid"] ?: Vault
    val ScoresSolid = IconPack["scores.solid"] ?: Scores
    val SettingsSolid = IconPack["settings.solid"] ?: Settings
    val MaskSolid = IconPack["mask.solid"] ?: Mask

    private fun circle(cx: Float, cy: Float, r: Float) =
        "M${cx - r},$cy a$r,$r 0 1,0 ${2 * r},0 a$r,$r 0 1,0 ${-2 * r},0 Z"

    private fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) =
        "M${x + r},$y h${w - 2 * r} a$r,$r 0 0,1 $r,$r v${h - 2 * r} a$r,$r 0 0,1 ${-r},$r " +
            "h${-(w - 2 * r)} a$r,$r 0 0,1 ${-r},${-r} v${-(h - 2 * r)} a$r,$r 0 0,1 $r,${-r} Z"

    /** The pack's icon called [name], or this filled drawing. */
    private fun filled(name: String, d: String): ImageVector = IconPack[name] ?:
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                fill = SolidColor(Color.Black),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineJoin = StrokeJoin.Round,
            )
        }.build()

    /** The pack's icon called [name], or this stroke drawing. */
    private fun icon(name: String, width: Float, vararg paths: String): ImageVector = IconPack[name] ?:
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
