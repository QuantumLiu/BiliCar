package com.android.purebilibili.core.car

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CarViewportPolicyTest {
    @Test fun browsePresetsFitTwoFeedRowsAndSplitProfile() {
        for (scale in carScales) {
            val target = scale / 100f
            for (deviceDensity in listOf(1f, 1.5f, 2f)) {
                val density = carBrowseDensity(deviceDensity * target, scale)
                assertEquals(target, density)
                for (height in listOf(980, 1080)) {
                    val widthDp = carViewport(2736, height, false, statusBarVisible = false).width / density
                    val heightDp = height / density
                    assertTrue(widthDp >= 840 && heightDp >= 480)
                    val lines = carFeedTitleLines(widthDp, heightDp - 62, 18f, 16f)
                    assertEquals(if (height == 980 && scale == 200) 1 else 2, lines)
                    val cover = (widthDp - 32) / 3 * 9 / 16
                    val info = 8 + lines * 18 + 16
                    assertTrue(62 + 2 * (cover + info) + 8 <= heightDp)
                    assertTrue(info / (cover + info) < 0.3f)
                }
            }
        }
    }

    @Test fun largerFontsReduceTitleLinesBeforeCrowdingTheSecondRow() {
        assertEquals(1, carFeedTitleLines(968f, 482f, 22f, 20f))
        assertEquals(2, carFeedTitleLines(1280f, 658f, 22f, 20f))
        assertEquals(1.25f, carBrowseDensity(1.25f, 180))
    }

    @Test fun onePlayerWithOptionalRail() {
        fun layout(r: Float, open: Boolean = true) = carVideoLayout(2736, 980, r, open, 720)
        assertEquals(CarVideoLayout(1394, 784, 720), layout(16f / 9))
        assertEquals(CarVideoLayout(1567, 672, 720), layout(21f / 9))
        assertEquals(CarVideoLayout(2016, 672, 720), layout(3f))
        assertEquals(CarVideoLayout(1742, 980, 0), layout(16f / 9, false))
        assertEquals(CarVideoLayout(2287, 980, 0), layout(21f / 9, false))
        assertEquals(CarVideoLayout(2736, 912, 0), layout(3f, false))
        for (open in listOf(true, false)) {
            val rail = if (open) 720 else 0
            assertEquals(CarVideoLayout(551, 980, rail), layout(9f / 16, open))
            assertEquals(CarVideoLayout(980, 980, rail), layout(1f, open))
        }
    }

    @Test fun immersiveReclaimsExactlyOneBarAndKeepsDock() {
        assertEquals(CarViewport(144, 0, 1920, 1080), carViewport(2880, 1080, false, statusBarVisible = false))
        assertEquals(CarViewport(960, 0, 1920, 1080), carViewport(2880, 1080, true, statusBarVisible = false))
        assertEquals(CarViewport(0, 0, 1920, 1080), carViewport(2736, 1080, false, statusBarVisible = false))
        for (visible in listOf(true, false)) {
            assertEquals(CarViewport(144, 0, 2736, 980), carViewport(2880, 980, true, statusBarVisible = visible, useAllWidth = true))
            assertEquals(CarViewport(0, 0, 2736, 980), carViewport(2736, 980, false, statusBarVisible = visible, useAllWidth = true))
        }
        assertEquals(CarViewport(144, 0, 2736, 1080), carViewport(2880, 1080, false, statusBarVisible = false, useAllWidth = true))
    }

    @Test fun photoRegressionNoZoomWhenClosingDetail() {
        for (scale in carScales) {
            val rail = scale * 4
            assertEquals(CarVideoLayout(1536, 864, rail), carVideoLayout(2736, 1080, 16f / 9, true, rail))
            assertEquals(CarVideoLayout(1920, 1080, 0), carVideoLayout(2736, 1080, 16f / 9, false, rail))
            assertEquals(CarVideoLayout(608, 1080, 0), carVideoLayout(2736, 1080, 9f / 16, false, rail))
        }
    }

    @Test fun everyFrameFitsWithoutStretchingOrClipping() {
        for (h in listOf(980, 1080)) for (rail in listOf(600, 720, 800, 920)) {
            for (r in 25..420) for (open in listOf(false, true)) {
                val ratio = r / 100f
                val layout = carVideoLayout(2736, h, ratio, open, rail)
                assertTrue(layout.width + layout.rail <= 2736 && layout.height <= h)
                assertEquals(if (open) rail else 0, layout.rail)
                assertTrue(kotlin.math.abs(layout.width - ratio * layout.height) <= maxOf(1f, ratio) * 0.501f)
                if (!open) assertTrue(layout.width == 2736 || layout.height == h)
            }
        }
    }

    @Test fun invalidVideoSizeCannotCrashTransitions() {
        for (r in listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY)) {
            assertEquals(CarVideoLayout(1920, 1080, 0), carVideoLayout(2736, 1080, r, false, 720))
        }
        assertEquals(CarVideoLayout(0, 0, 0), carVideoLayout(0, 0, 1f, true, 720))
    }
    @Test fun browsingUsesOneSideAndAvoidsDoubleInsets() {
        assertEquals(CarViewport(144, 100, 1742, 980), carViewport(2880, 1080, false))
        assertEquals(CarViewport(1138, 100, 1742, 980), carViewport(2880, 1080, true))
        assertEquals(CarViewport(0, 0, 1742, 980), carViewport(2736, 980, false))
        assertEquals(CarViewport(0, 100, 1742, 980), carViewport(2736, 1080, false))
        assertEquals(CarViewport(144, 0, 1742, 980), carViewport(2880, 980, false))
    }

    @Test fun fullscreenUsesHeightUntilVideoExceedsAvailableWidth() {
        assertEquals(CarViewport(144, 100, 551, 980), carViewport(2880, 1080, false, 9f / 16))
        assertEquals(CarViewport(2329, 100, 551, 980), carViewport(2880, 1080, true, 9f / 16))
        assertEquals(CarViewport(144, 100, 2287, 980), carViewport(2880, 1080, false, 21f / 9))
        for (right in listOf(true, false)) {
            for (ratio in listOf(2736f / 980, 3f)) {
                assertEquals(CarViewport(144, 100, 2736, 980), carViewport(2880, 1080, right, ratio))
            }
        }
    }

    @Test fun invalidAspectUsesBrowsingWidth() {
        for (ratio in listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY)) {
            assertEquals(carViewport(2880, 1080, false), carViewport(2880, 1080, false, ratio))
        }
    }
}
