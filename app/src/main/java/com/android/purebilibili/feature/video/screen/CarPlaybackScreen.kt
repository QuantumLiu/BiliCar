package com.android.purebilibili.feature.video.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.*
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import com.android.purebilibili.core.car.*
import com.android.purebilibili.feature.video.ui.components.VideoAspectRatio
import com.android.purebilibili.feature.video.viewmodel.CommentUiState
import com.android.purebilibili.feature.video.viewmodel.SubReplyUiState
import com.android.purebilibili.feature.video.viewmodel.VideoEngagementUiState
import com.android.purebilibili.feature.video.viewmodel.VideoPlaybackUiState

internal val LocalCarAspect = compositionLocalOf<VideoAspectRatio?> { null }
internal val LocalCarPlaybackPane = compositionLocalOf<CarPlaybackPane?> { null }
private val accent = Color(0xFFFF759F)
private val secondary = Color(0xFFB8C3CF)

@Composable
internal fun CarDetailHandle(pane: CarPlaybackPane, modifier: Modifier) {
    val open = pane.open
    Box(
        modifier.size(40.dp, 52.dp)
            .semantics { contentDescription = if (open) "收起详情和评论" else "展开详情和评论" }
            .clickable { pane.toggle() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(24.dp, 40.dp).background(
            if (open) Color(0x50465569) else Color(0x80101419), RoundedCornerShape(12.dp),
        )) {
            val dx = size.width * if (open) -0.13f else 0.13f
            val tip = center + Offset(dx, 0f)
            val dy = size.height * 0.16f
            drawLine(accent, center + Offset(-dx, -dy), tip, 2.5.dp.toPx(), StrokeCap.Round)
            drawLine(accent, center + Offset(-dx, dy), tip, 2.5.dp.toPx(), StrokeCap.Round)
        }
    }
}

@Composable
internal fun CarPlaybackScreen(
    pane: CarPlaybackPane,
    visible: Boolean,
    player: Player,
    detail: VideoPlaybackUiState.Success?,
    engagement: VideoEngagementUiState,
    actions: VideoDetailEngagementActions,
    playback: VideoDetailPlaybackActions,
    comments: State<CommentUiState>,
    replies: VideoDetailCommentActions,
    thread: State<SubReplyUiState>,
    surface: @Composable (Dp) -> Unit,
) {
    val display = LocalCarDisplay.current ?: return
    val list = key(pane) { rememberLazyListState() }
    var measured by remember(player, pane) { mutableFloatStateOf(0f) }
    DisposableEffect(display, visible, player, pane) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    measured = videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height
                }
            }
        }
        if (visible) {
            display.videoOwner = pane
            player.addListener(listener)
            listener.onVideoSizeChanged(player.videoSize)
        }
        onDispose {
            if (visible) player.removeListener(listener)
            if (display.videoOwner === pane) display.videoOwner = null
        }
    }
    BackHandler(visible && !pane.open) { pane.open = true }
    val ratio = measured.takeIf { it > 0f } ?: detail?.info?.dimension?.takeIf { it.width > 0 && it.height > 0 }?.let {
        if (it.rotate == 1 || kotlin.math.abs(it.rotate % 180) == 90) it.height.toFloat() / it.width
        else it.width.toFloat() / it.height
    } ?: (16f / 9f)
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val density = LocalDensity.current
        val detailDensity = carPanelDensity()
        val layout = carVideoLayout(
            constraints.maxWidth, constraints.maxHeight, ratio, pane.open,
            railPx = with(detailDensity) { 400.dp.roundToPx() },
        )
        val width = with(density) { layout.width.toDp() }
        val height = with(density) { layout.height.toDp() }
        Row(
            Modifier.align(when {
                !pane.open && display.centerFullscreen -> Alignment.Center
                display.right -> Alignment.CenterEnd
                else -> Alignment.CenterStart
            }),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(width, height).clipToBounds()) {
                CompositionLocalProvider(
                    LocalCarAspect provides VideoAspectRatio.FIT,
                    LocalCarPlaybackPane provides pane,
                ) { surface(width) }
            }
            if (pane.open) {
                val state = comments.value
                val nested = thread.value
                val root = nested.rootReply?.takeIf { nested.visible }
                BackHandler(visible && root != null) { replies.closeSubReply() }
                val nestedList = key(root?.rpid) { rememberLazyListState() }
                var fullTitle by remember(pane) { mutableStateOf(false) }
                CompositionLocalProvider(LocalDensity provides detailDensity) {
                    Box(
                        Modifier.width(with(detailDensity) { layout.rail.toDp() }).fillMaxHeight()
                            .background(Color(0xFF101419)),
                    ) {
                        CarDetailHandle(pane, Modifier.align(Alignment.CenterStart))
                        LazyColumn(
                            Modifier.fillMaxSize().padding(start = 40.dp),
                            state = if (root == null) list else nestedList,
                            contentPadding = PaddingValues(start = 4.dp, top = 14.dp, end = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            val info = detail?.info
                            if (root != null) {
                                item { CarAction("‹  返回评论", replies.closeSubReply) }
                                item { Text(root.content.message, color = Color.White, fontSize = 21.sp) }
                                items(nested.items.size) { i ->
                                    val response = nested.items[i]
                                    Column {
                                        Text(response.member.uname, color = secondary, fontSize = 17.sp)
                                        Text(response.content.message, color = Color.White, fontSize = 19.sp)
                                        CarAction("回复") { playback.replyTo(response) }
                                    }
                                }
                                item {
                                    if (nested.isLoading) Text("加载中…", color = secondary)
                                    else if (!nested.isEnd) CarAction("加载更多回复", replies.loadMoreSubReplies)
                                }
                                return@LazyColumn
                            }
                            if (info == null) {
                                item { CarAction("重新加载详情", playback.reloadVideo) }
                                return@LazyColumn
                            }
                            item {
                                Text(
                                    info.title,
                                    Modifier.fillMaxWidth().clickable(
                                        onClickLabel = if (fullTitle) "收起标题" else "展开标题",
                                    ) { fullTitle = !fullTitle },
                                    color = Color.White, fontSize = 18.sp, lineHeight = 24.sp,
                                    maxLines = if (fullTitle) Int.MAX_VALUE else 2,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                )
                            }
                            item { Text("${info.stat.view} 次播放   ·   ${info.stat.reply} 条评论", color = secondary, fontSize = 17.sp) }
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(info.owner.name, Modifier.weight(1f), color = accent, fontSize = 18.sp)
                                    CarAction(if (engagement.isFollowing) "已关注" else "关注", actions.toggleFollow)
                                }
                            }
                            item {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CarAction(if (engagement.isLiked) "已点赞" else "点赞", actions.toggleLike)
                                    CarAction(if (engagement.isFavorited) "已收藏" else "收藏", actions.toggleFavorite)
                                    CarAction(if (engagement.isInWatchLater) "已添加" else "稍后再看", actions.toggleWatchLater)
                                }
                            }
                            if (info.desc.isNotBlank()) item { Text(info.desc, color = secondary, fontSize = 18.sp, lineHeight = 27.sp) }
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("评论", Modifier.weight(1f), color = Color.White, fontSize = 20.sp)
                                    CarAction("写评论", playback.openRootCommentComposer)
                                }
                            }
                            items(state.replies.size) { index ->
                                val reply = state.replies[index]
                                Column(Modifier.fillMaxWidth().background(Color(0xFF181E26), RoundedCornerShape(14.dp)).padding(16.dp)) {
                                    Text(reply.member.uname, color = secondary, fontSize = 17.sp)
                                    Text(reply.content.message, Modifier.padding(vertical = 10.dp), color = Color.White, fontSize = 19.sp, lineHeight = 28.sp)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CarAction("赞 ${reply.like}") { replies.likeComment(reply.rpid) }
                                        CarAction("回复") { playback.replyTo(reply) }
                                        if (reply.rcount > 0) CarAction("查看回复") { replies.openSubReply(reply, 0L) }
                                    }
                                }
                            }
                            item {
                                when {
                                    state.commentReadBlocked -> Text("暂时无法查看评论", color = secondary)
                                    state.repliesError != null -> CarAction("重新加载评论", replies.loadComments)
                                    state.isRepliesEnd -> Text("没有更多评论了", color = secondary)
                                    state.isRepliesLoading || state.isRepliesRefreshing -> Text("正在加载评论…", color = secondary)
                                    else -> LaunchedEffect(info.bvid, state.nextPage) { replies.loadComments() }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CarAction(label: String, action: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xEE29313C))
            .clickable(onClick = action).heightIn(min = 48.dp).padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = Color.White, fontSize = 18.sp) }
}
