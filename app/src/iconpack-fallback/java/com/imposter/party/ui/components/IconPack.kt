package com.imposter.party.ui.components

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Stand-in for the Jiggicons pack. The pack is licensed per person and can't be shared, so it
 * isn't in this repository: with no pack, every icon in [ImposterIcons] uses the app's own drawing
 * and taps play the plain sounds. Generate the real one with tools/build_icons.py (docs/icons.md).
 */
internal object IconPack {
    @Suppress("UNUSED_PARAMETER", "FunctionOnlyReturningConstant")
    fun rig(key: String): JiggRig? = null

    operator fun get(key: String): ImageVector? = rig(key)?.vector
}
