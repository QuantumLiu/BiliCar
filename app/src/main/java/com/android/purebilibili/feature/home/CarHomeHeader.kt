package com.android.purebilibili.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.purebilibili.feature.home.components.BottomNavItem

@Composable
internal fun carHomeHeaderHeight() = with(LocalDensity.current) { minOf(56.dp, 120.toDp()) }

@Composable
internal fun CarHomeHeader(
    index: Int, select: (Int) -> Unit, refresh: () -> Unit,
    navigate: (BottomNavItem) -> Unit, search: () -> Unit, profile: () -> Unit,
) {
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(carHomeHeaderHeight()).background(Color(0xFF101419))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        // Reserve seven equal slots before measuring labels, including the last one.
        val brand = maxWidth >= 560.dp
        val gap = 6.dp
        val room = maxWidth - (if (brand) 102.dp else 0.dp) - gap * 6 - 12.dp
        val slot = minOf(84.dp, room / 7)
        val font = with(LocalDensity.current) {
            minOf(17.dp, (slot - 8.dp) / 2, maxHeight * 0.55f, 17.sp.toDp()).toSp()
        }
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically) {
            if (brand) {
                Text("BiliCar", Modifier.width(96.dp), color = Color(0xFFFF759F),
                    fontSize = font * 1.2f, maxLines = 1)
            }
            val cell = Modifier.width(slot).fillMaxHeight()
            listOf("推荐", "热门").forEachIndexed { i, label ->
                Tab(label, cell, font, i == index) { if (i == index) refresh() else select(i) }
            }
            Tab("动态", cell, font, index == 2) { navigate(BottomNavItem.DYNAMIC) }
            Tab("收藏", cell, font, index == 3) { navigate(BottomNavItem.FAVORITE) }
            Spacer(Modifier.weight(1f))
            Tab("搜索", cell, font, click = search)
            Tab("设置", cell, font) { navigate(BottomNavItem.SETTINGS) }
            Tab("我的", cell, font, click = profile)
        }
    }
}

@Composable
private fun Tab(label: String, modifier: Modifier, font: TextUnit, selected: Boolean = false, click: () -> Unit) {
    Box(
        modifier.background(if (selected) Color(0xFF442732) else Color.Transparent, RoundedCornerShape(12.dp))
            .clickable(onClick = click),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (selected) Color(0xFFFF759F) else Color.White, fontSize = font, maxLines = 1)
    }
}

internal val CarPopularHeight = 44.dp

@Composable
internal fun CarPopularBar(selected: PopularSubCategory, select: (PopularSubCategory) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(CarPopularHeight).background(Color(0xFF191F27))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        PopularSubCategory.entries.forEach { category ->
            Tab(category.label, Modifier.width(108.dp).fillMaxHeight(), 15.sp, category == selected) {
                select(category)
            }
        }
    }
}
