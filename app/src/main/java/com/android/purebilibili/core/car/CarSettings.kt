package com.android.purebilibili.core.car

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.purebilibili.core.store.PlaybackCompletionBehavior
import com.android.purebilibili.core.store.SettingsManager
import com.android.purebilibili.core.ui.LocalHideGlobalStatusBar
import com.android.purebilibili.core.ui.rememberAppBackIcon
import kotlinx.coroutines.launch

private val pink = Color(0xFFFF759F)
private val card = Color(0xFF202833)
private val radius = RoundedCornerShape(12.dp)
private val selectedCard = Color(0xFF442732)
private val secondary = Color(0xFFB8C3D0)

@Composable
internal fun CarSettings(back: () -> Unit, appearance: () -> Unit, playback: () -> Unit, licenses: () -> Unit) {
    val display = LocalCarDisplay.current ?: return
    var tab by rememberSaveable { mutableIntStateOf(1) }
    val tabs = listOf("通用", "显示", "播放", "关于")
    CarBrowsePane {
        Row(
            Modifier.fillMaxSize().background(Color(0xFF101419)).padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(
                Modifier.width(152.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().clip(radius).clickable(onClick = back)
                        .heightIn(min = 48.dp).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(rememberAppBackIcon(), contentDescription = "返回", tint = Color.White, modifier = Modifier.size(20.dp))
                    Text("设置", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Medium)
                }
                tabs.forEachIndexed { index, label ->
                    Choice(label, index == tab, Modifier.fillMaxWidth(), Role.Tab) { tab = index }
                }
            }
            key(tab) {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(Modifier.heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(tabs[tab], color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                    }
                    when (tab) {
                        0 -> {
                            Option("界面与语言", "›", appearance)
                            Option("更多播放设置", "›", playback)
                        }
                        1 -> DisplayOptions(display)
                        2 -> PlaybackOptions()
                        3 -> {
                            Text("BiliCar    ·    TK400    /    V0.9.2", color = secondary, fontSize = 16.sp)
                            Option("开源许可", "›", licenses)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisplayOptions(display: CarDisplay) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val autoHide = LocalHideGlobalStatusBar.current
    Text("界面大小", color = secondary, fontSize = 15.sp, lineHeight = 20.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        carScales.forEach { percent ->
            Choice("$percent%", display.scalePercent == percent, Modifier.weight(1f)) {
                display.selectScale(percent)
            }
        }
    }
    Toggle("自动隐藏顶部状态栏", autoHide) {
        scope.launch { SettingsManager.setHideGlobalStatusBar(context, !autoHide) }
    }
    Text("内容位置", color = secondary, fontSize = 15.sp, lineHeight = 20.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (right in listOf(false, true)) {
            val selected = display.right == right
            Row(
                Modifier.weight(1f).clip(radius).background(if (selected) selectedCard else card)
                    .selectable(selected, role = Role.RadioButton) { display.selectRight(right) }
                    .heightIn(min = 64.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(Modifier.size(90.dp, 32.dp).background(Color.Black, RoundedCornerShape(5.dp))) {
                    Box(Modifier.align(if (right) Alignment.CenterEnd else Alignment.CenterStart)
                        .fillMaxHeight().fillMaxWidth(if (autoHide) 0.70f else 0.637f)
                        .background(if (selected) pink else Color.Gray, RoundedCornerShape(5.dp)))
                }
                Text(if (right) "靠右" else "靠左", color = if (selected) pink else Color.White, fontSize = 16.sp)
            }
        }
    }
    Text("从顶部下滑可临时查看状态栏。", color = secondary, fontSize = 14.sp, lineHeight = 20.sp)
    Toggle("全屏居中播放", display.centerFullscreen) {
        display.selectCenterFullscreen(!display.centerFullscreen)
    }
    Text("收起详情和评论后，视频按原比例居中。展开后恢复靠左或靠右。", color = secondary, fontSize = 14.sp, lineHeight = 20.sp)
    Toggle("全屏隐藏 Dock 栏（实验）", display.hideFullscreenDock) {
        display.selectHideFullscreenDock(!display.hideFullscreenDock)
    }
    Text("仅在全屏时尝试隐藏系统导航栏。部分车机不支持。", color = secondary, fontSize = 14.sp, lineHeight = 20.sp)
}

@Composable
private fun Choice(label: String, selected: Boolean, modifier: Modifier, role: Role = Role.RadioButton, click: () -> Unit) {
    Box(
        modifier.clip(radius).background(if (selected) selectedCard else card)
            .selectable(selected, role = role, onClick = click).heightIn(min = 48.dp).padding(6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (selected) pink else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PlaybackOptions() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val quality by remember(context) { SettingsManager.getWifiQuality(context) }.collectAsState(64)
    val background by remember(context) { SettingsManager.getBackgroundPlaybackEnabled(context) }.collectAsState(true)
    val stop by remember(context) { SettingsManager.getStopPlaybackOnExit(context) }.collectAsState(false)
    val mode by remember(context) { SettingsManager.getPlaybackCompletionBehavior(context) }.collectAsState(PlaybackCompletionBehavior.STOP_AFTER_CURRENT)
    val danmaku by remember(context) { SettingsManager.getDanmakuEnabled(context) }.collectAsState(false)
    var picking by remember { mutableStateOf(false) }
    val options = mapOf(32 to "480P", 64 to "720P", 80 to "1080P")
    BackHandler(picking) { picking = false }
    Option("默认画质", options[quality] ?: "自定义") { picking = !picking }
    if (picking) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (id, label) ->
                Choice(label, id == quality, Modifier.weight(1f)) {
                    picking = false
                    scope.launch {
                        SettingsManager.setWifiQuality(context, id)
                        SettingsManager.setMobileQuality(context, id)
                    }
                }
            }
        }
    }
    Toggle("后台播放", background) { scope.launch { SettingsManager.setBackgroundPlaybackEnabled(context, !background) } }
    Toggle("退出时停止播放", stop) { scope.launch { SettingsManager.setStopPlaybackOnExit(context, !stop) } }
    val auto = mode != PlaybackCompletionBehavior.STOP_AFTER_CURRENT
    Toggle("自动连播", auto) {
        scope.launch {
            SettingsManager.setAutoPlay(context, !auto)
            SettingsManager.setPlaybackCompletionBehavior(context, if (auto) PlaybackCompletionBehavior.STOP_AFTER_CURRENT else PlaybackCompletionBehavior.CONTINUE_CURRENT_LOGIC)
        }
    }
    Toggle("弹幕", danmaku) { scope.launch { SettingsManager.setDanmakuEnabled(context, !danmaku) } }
}

@Composable
private fun Toggle(label: String, on: Boolean, click: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(radius).background(card)
            .toggleable(on, role = Role.Switch) { click() }
            .heightIn(min = 52.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), color = Color.White, fontSize = 16.sp)
        Switch(
            checked = on, onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = pink, checkedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFF414C5B), uncheckedThumbColor = secondary,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun Option(label: String, value: String, click: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(radius).background(card).clickable(onClick = click)
            .heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), color = Color.White, fontSize = 16.sp)
        Text(value, color = pink, fontSize = 16.sp)
    }
}
