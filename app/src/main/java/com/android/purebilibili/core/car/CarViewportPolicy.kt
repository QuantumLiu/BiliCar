package com.android.purebilibili.core.car

import kotlin.math.roundToInt

internal data class CarViewport(val x: Int, val y: Int, val width: Int, val height: Int)

internal data class CarVideoLayout(val width: Int, val height: Int, val rail: Int)

internal const val DEFAULT_CAR_SCALE = 180
internal val carScales = listOf(150, DEFAULT_CAR_SCALE, 200)

// The TK400 presets are calibrated at 160 dpi. Don't multiply them a second
// time on a high-density window with the same physical pixel budget.
internal fun carBrowseDensity(current: Float, scalePercent: Int): Float =
    minOf(current, scalePercent / 100f)

internal const val CAR_FEED_COLUMNS = 3
internal const val CAR_FEED_GAP_DP = 8
internal const val CAR_TITLE_LINE_SP = 18
internal const val CAR_AUTHOR_LINE_SP = 16

// Budget two rows of 16:9 covers below the header. A short pane loses a
// title line before we would have to shrink the type or the menu target.
internal fun carFeedTitleLines(
    widthDp: Float,
    heightBelowHeaderDp: Float,
    titleLineDp: Float,
    authorLineDp: Float,
): Int {
    val coverWidth = (widthDp - (CAR_FEED_COLUMNS + 1) * CAR_FEED_GAP_DP) / CAR_FEED_COLUMNS
    val rowHeight = (heightBelowHeaderDp - CAR_FEED_GAP_DP) / 2
    val twoLineHeight = coverWidth * 9 / 16 + 8 + titleLineDp * 2 + authorLineDp
    return if (twoLineHeight + 1 <= rowHeight) 2 else 1
}

// Keep the picture inside the available rectangle, including unusually wide films.
// Only the optional rail scales with the UI. Decoded video uses physical pixels.
internal fun carVideoLayout(w: Int, h: Int, aspect: Float, open: Boolean, railPx: Int): CarVideoLayout {
    if (w <= 0 || h <= 0) return CarVideoLayout(0, 0, 0)
    val ratio = aspect.takeIf { it.isFinite() && it > 0f } ?: (16f / 9f)
    val natural = (h * ratio).roundToInt().coerceIn(1, w)
    val rail = if (open) railPx.coerceIn(0, w / 2) else 0
    // Leave a 16:9 video 80% of the height when the rail is open. Portrait
    // and square videos can use the full height in both states.
    val standard = (h * 0.8f * 16f / 9f).roundToInt().coerceAtLeast(1)
    val video = minOf(natural, w - rail, maxOf(standard, natural - rail))
    val height = if (h * ratio <= video + 0.5f) h else (video / ratio).roundToInt().coerceIn(1, h)
    return CarVideoLayout(video, height, rail)
}

internal fun isTk400Window(width: Int, height: Int): Boolean =
    (width == 2880 || width == 2736) && (height == 1080 || height == 980)

// Physical pixels. Coffee OS may already have excluded one or both bars.
internal fun carViewport(
    width: Int,
    height: Int,
    right: Boolean,
    fullscreenRatio: Float? = null,
    statusBarVisible: Boolean = true,
    useAllWidth: Boolean = false,
    dockHidden: Boolean = false,
): CarViewport {
    val tk400 = isTk400Window(width, height)
    val left = if (tk400 && width == 2880 && !dockHidden) 144 else 0
    val top = if (tk400 && height == 1080 && statusBarVisible) 100 else 0
    val available = width - left
    val h = height - top
    val ratio = fullscreenRatio?.takeIf { it.isFinite() && it > 0f } ?: (16f / 9f)
    val w = if (useAllWidth) available else (h * ratio).roundToInt().coerceIn(1, available)
    return CarViewport(if (right) width - w else left, top, w, h)
}
