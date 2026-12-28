package com.android.purebilibili.core.car

import android.content.Context
import android.content.res.Configuration
import android.view.ViewTreeObserver
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import com.android.purebilibili.core.store.SettingsManager
import com.android.purebilibili.core.theme.withDensityScale
import com.android.purebilibili.core.ui.LocalHideGlobalStatusBar
import com.android.purebilibili.core.ui.applyGlobalStatusBarPolicy
import com.android.purebilibili.core.ui.findHostActivity
import com.android.purebilibili.core.util.LocalWindowSizeClass
import com.android.purebilibili.core.util.resolveWindowHeightSizeClass
import com.android.purebilibili.core.util.resolveWindowWidthSizeClass
import kotlin.math.roundToInt

internal class CarPlaybackPane {
    var open by mutableStateOf(true)
    fun toggle() { open = !open }
}

internal class CarDisplay(context: Context) {
    private val prefs = context.getSharedPreferences("car_display", Context.MODE_PRIVATE)
    var right by mutableStateOf(prefs.getBoolean("right", false))
        private set
    var centerFullscreen by mutableStateOf(prefs.getBoolean("center_fullscreen", false))
        private set
    var hideFullscreenDock by mutableStateOf(prefs.getBoolean("hide_fullscreen_dock", false))
        private set
    var scalePercent by mutableStateOf(
        prefs.getInt("scale", DEFAULT_CAR_SCALE).takeIf { it in carScales } ?: DEFAULT_CAR_SCALE
    )
        private set
    var fullscreen by mutableStateOf<Pair<Any, Float>?>(null)
    var videoOwner by mutableStateOf<CarPlaybackPane?>(null)

    fun selectCenterFullscreen(value: Boolean) {
        centerFullscreen = value
        prefs.edit().putBoolean("center_fullscreen", value).apply()
    }

    fun selectHideFullscreenDock(value: Boolean) {
        hideFullscreenDock = value
        prefs.edit().putBoolean("hide_fullscreen_dock", value).apply()
    }

    fun selectRight(value: Boolean) {
        right = value
        prefs.edit().putBoolean("right", value).apply()
    }

    fun selectScale(value: Int) {
        if (value !in carScales) return
        scalePercent = value
        prefs.edit().putInt("scale", value).apply()
    }
}

internal val LocalCarDisplay = staticCompositionLocalOf<CarDisplay?> { null }
internal val LocalTk400SafeArea = staticCompositionLocalOf { false }

// A 980px high window can have less than 360dp on a higher-density head unit.
// First-run screens and the details column have their own density ceiling.
@Composable
internal fun carPanelDensity(): androidx.compose.ui.unit.Density {
    val density = LocalDensity.current
    val car = LocalTk400SafeArea.current
    return remember(density, car) {
        if (car && density.density > 2f) density.withDensityScale(2f / density.density) else density
    }
}

@Composable
internal fun CarBrowsePane(content: @Composable () -> Unit) {
    val display = LocalCarDisplay.current
    if (display == null || !LocalTk400SafeArea.current) {
        content()
        return
    }
    val base = LocalDensity.current
    val target = carBrowseDensity(base.density, display.scalePercent)
    val density = remember(base, target) { base.withDensityScale(target / base.density) }
    val config = LocalConfiguration.current
    val pane = remember(config, base, target) {
        Configuration(config).apply {
            screenWidthDp = (config.screenWidthDp * base.density / target).roundToInt()
            screenHeightDp = (config.screenHeightDp * base.density / target).roundToInt()
            smallestScreenWidthDp = minOf(screenWidthDp, screenHeightDp)
            densityDpi = (target * 160).roundToInt()
        }
    }
    val window = LocalWindowSizeClass.current
    val size = remember(window, pane) {
        window.copy(
            widthDp = pane.screenWidthDp.dp,
            heightDp = pane.screenHeightDp.dp,
            widthSizeClass = resolveWindowWidthSizeClass(pane.screenWidthDp.dp),
            heightSizeClass = resolveWindowHeightSizeClass(pane.screenHeightDp.dp),
        )
    }
    CompositionLocalProvider(
        LocalDensity provides density,
        LocalConfiguration provides pane,
        LocalWindowSizeClass provides size,
        content = content,
    )
}

// During a video transition the outer host can grow to the whole safe area.
// Keep the outgoing/incoming list measured at its original physical width.
private val LocalBrowseWidth = staticCompositionLocalOf { 0 }

@Composable
internal fun CarListViewport(content: @Composable () -> Unit) {
    val right = LocalCarDisplay.current?.right == true
    val width = with(LocalDensity.current) { LocalBrowseWidth.current.toDp() }
    Box(Modifier.fillMaxSize(), contentAlignment = if (right) AbsoluteAlignment.TopRight else AbsoluteAlignment.TopLeft) {
        Box(Modifier.widthIn(max = width).fillMaxSize().clipToBounds(), propagateMinConstraints = true) {
            content()
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun CarViewportHost(pip: Boolean, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val display = remember(context) { CarDisplay(context.applicationContext) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        val active = !pip && w > 0 && h > 0 && w > h * (16f / 9f)
        val tk = active && isTk400Window(w, h)
        val hideStatus by remember(context, tk) {
            SettingsManager.getHideGlobalStatusBar(context, defaultHidden = tk)
        }.collectAsStateWithLifecycle(initialValue = remember(context) {
            SettingsManager.getHideGlobalStatusBarSync(context)
        })
        if (tk && hideStatus) RestoreCarImmersiveOnFocus()
        val config = LocalConfiguration.current
        val density = LocalDensity.current
        // Coffee OS can decline immersive mode. Honour the actual top inset in
        // that case, and never charge it twice on a pre-inset 980px window.
        val statusVisible = !hideStatus || WindowInsets.statusBars.getTop(density) > 0
        // Some OEM docks never report insets. Only reclaim the left gutter if
        // Android identifies a left navigation bar and reports it hidden.
        val dockHidden = tk && display.hideFullscreenDock && display.videoOwner?.open == false &&
            WindowInsets.navigationBarsIgnoringVisibility.getLeft(density, LayoutDirection.Ltr) > 0 &&
            WindowInsets.navigationBars.getLeft(density, LayoutDirection.Ltr) == 0
        val bounds = if (active) carViewport(
            w, h, display.right, display.fullscreen?.second, statusVisible,
            useAllWidth = display.videoOwner != null,
            dockHidden = dockHidden,
        ) else CarViewport(0, 0, w, h)
        val scale = if (tk) display.scalePercent / 100f else 1f
        val uiDensity = remember(density, scale) { density.withDensityScale(scale) }
        // Keep navigation and orientation stable when a portrait video enters fullscreen.
        val paneConfig = remember(config, uiDensity, active, w, h, statusVisible) {
            if (!active) config else Configuration(config).apply {
                val pane = carViewport(w, h, false, statusBarVisible = statusVisible)
                screenWidthDp = (pane.width / uiDensity.density).roundToInt()
                screenHeightDp = (pane.height / uiDensity.density).roundToInt()
                if (tk) {
                    smallestScreenWidthDp = minOf(screenWidthDp, screenHeightDp)
                    densityDpi = (uiDensity.density * 160).roundToInt()
                }
            }
        }
        val reserved = with(density) {
            PaddingValues(
                start = bounds.x.toDp(),
                top = bounds.y.toDp(),
                end = (w - bounds.x - bounds.width).toDp(),
            )
        }
        Box(
            Modifier.absoluteOffset { IntOffset(bounds.x, bounds.y) }
                .requiredSize(with(density) { bounds.width.toDp() }, with(density) { bounds.height.toDp() })
                .clipToBounds().consumeWindowInsets(reserved),
            propagateMinConstraints = true,
        ) {
            CompositionLocalProvider(
                LocalCarDisplay provides display,
                LocalTk400SafeArea provides tk,
                LocalBrowseWidth provides if (tk) carViewport(w, h, false, statusBarVisible = statusVisible).width else 0,
                LocalHideGlobalStatusBar provides hideStatus,
                LocalDensity provides uiDensity,
                LocalConfiguration provides paneConfig,
                content = content,
            )
        }
    }
}

// Android 9 occasionally clears the immersive flags when leaving a dialog or
// the launcher. Don't react to every inset change: a swipe must still work.
@Composable
private fun RestoreCarImmersiveOnFocus() {
    val view = LocalView.current
    val window = LocalContext.current.findHostActivity()?.window ?: return
    DisposableEffect(view, window) {
        val observer = view.viewTreeObserver
        val listener = ViewTreeObserver.OnWindowFocusChangeListener { focused ->
            if (focused) applyGlobalStatusBarPolicy(
                WindowCompat.getInsetsController(window, window.decorView),
                hideGlobalStatusBar = true,
            )
        }
        observer.addOnWindowFocusChangeListener(listener)
        onDispose {
            if (observer.isAlive) observer.removeOnWindowFocusChangeListener(listener)
        }
    }
}

@Composable
internal fun CarFullscreenVideo(player: Player?, active: Boolean) {
    val display = LocalCarDisplay.current ?: return
    if (!active || player == null) return
    DisposableEffect(display, player) {
        val owner = Any()
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width <= 0 || videoSize.height <= 0) return
                display.fullscreen = owner to
                    (videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height)
            }
        }
        player.addListener(listener)
        listener.onVideoSizeChanged(player.videoSize)
        onDispose {
            player.removeListener(listener)
            if (display.fullscreen?.first === owner) display.fullscreen = null
        }
    }
}
