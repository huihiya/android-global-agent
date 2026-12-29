package com.itos.coui.topappbar

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.itos.coui.theme.CouiTheme
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.LocalCouiBackdrop
import com.itos.coui.search.CouiSearchBarState
import com.itos.coui.search.rememberCouiSearchBarState
import com.itos.coui.text.couiTextStyle
import kotlin.math.roundToInt

private val NoRetainScrollShadow: () -> Boolean = { false }

/**
 * 大标题与可选常驻搜索槽；省略搜索槽时，标题缩小后固定在顶栏，不淡出。
 * state 的连接须挂在实际内容滚动容器的祖先。
 * dark 只控制本顶栏，搜索槽由宿主传入相同模式或使用共同的局部主题；标题色 alpha 与动画相乘。
 * useCouiBlur 在 Android 13 及以上选择 COUI 渐进模糊；默认使用 Compose，可由作用域覆盖。
 */
@Composable
fun CollapsingTopAppBar(
    modifier: Modifier = Modifier,
    state: CouiCollapsingAppBarState,
    searchState: CouiSearchBarState = rememberCouiSearchBarState(false),
    title: String,
    color: Color = Color.Unspecified,
    backdrop: CouiBackdrop = checkNotNull(LocalCouiBackdrop.current) {
        "顶栏需要显式 backdrop 或 ProvideCouiBackdrop 作用域"
    },
    backgroundColor: Color = Color.Unspecified,
    dark: Boolean = CouiTheme.isDark,
    useCouiBlur: Boolean = LocalUseCouiTopAppBarBlur.current,
    searchBar: (@Composable () -> Unit)? = null,
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val compactLandscape = LocalConfiguration.current.screenHeightDp < 480
    val hasSearchBar = searchBar != null
    val searchActive = hasSearchBar && searchState.active
    val titleColor = if (color == Color.Unspecified) CouiTheme.colorSchemeFor(dark).onSurface else color
    val searchTitleHeightDp = if (compactLandscape) 46.dp else CouiCollapsingAppBarDefaults.titleHeight
    val titleOnlyHeightDp = if (compactLandscape) 46.dp else CouiCollapsingAppBarDefaults.titleOnlyHeight
    val collapsedHeightDp = if (compactLandscape) 46.dp else CouiCollapsingAppBarDefaults.collapsedTitleHeight
    val expandedOnlySizeDp = if (compactLandscape) 24.dp else CouiCollapsingAppBarDefaults.expandedTitleSize
    val collapsedOnlySizeDp = if (compactLandscape) 24.dp else CouiCollapsingAppBarDefaults.collapsedTitleSize
    val titleStyle = if (hasSearchBar) {
        if (compactLandscape) remember(density) {
            val typeface = Typeface.create(Typeface.create("sans-serif-semibold", Typeface.NORMAL), 700, false)
            couiTextStyle(typeface, 700, with(density) { 24.dp.toPx() }, 1f, includeFontPadding = false, density = density)
        } else CouiTopAppBarDefaults.expandedTitleTextStyle()
    } else remember(density, expandedOnlySizeDp) {
        val typeface = Typeface.create(Typeface.create("sans-serif-semibold", Typeface.NORMAL), 700, false)
        couiTextStyle(typeface, 700, with(density) { expandedOnlySizeDp.toPx() },
            1f, includeFontPadding = false, density = density)
    }
    val descent = remember(titleStyle, density) { Paint().apply {
        typeface = Typeface.create(Typeface.create("sans-serif-semibold", Typeface.NORMAL),
            titleStyle.fontWeight?.weight ?: 700, false)
        textSize = with(density) { titleStyle.fontSize.toPx() }
    }.fontMetrics.descent }
    val titleHeight = with(density) {
        (if (hasSearchBar) searchTitleHeightDp else titleOnlyHeightDp)
            .roundToPx().toFloat()
    }
    val collapsedHeight = with(density) { collapsedHeightDp.roundToPx().toFloat() }
    val titleBottom = with(density) { (if (compactLandscape) 8.dp else CouiCollapsingAppBarDefaults.titleBottom).toPx().toInt().toFloat() }
    val start = with(density) {
        (when {
            compactLandscape -> CouiCollapsingAppBarDefaults.titleOnlyStart
            hasSearchBar -> CouiCollapsingAppBarDefaults.titleStart
            else -> CouiCollapsingAppBarDefaults.titleOnlyStart
        }).toPx().toInt().toFloat()
    }
    val maxOffset = if (hasSearchBar) titleHeight else (titleHeight - collapsedHeight).coerceAtLeast(0f)
    val offset = state.offsetPx.coerceIn(0f, maxOffset)
    val f = when {
        hasSearchBar && compactLandscape -> (offset / titleHeight.coerceAtLeast(1f)).coerceIn(0f, 1f)
        titleHeight > collapsedHeight -> (offset / (titleHeight - collapsedHeight)).coerceIn(0f, 1f)
        else -> 0f
    }
    val titleFraction = if (hasSearchBar) f else CouiCollapsingAppBarDefaults.titleEasing.transform(f)
    val collapsedScale = if (hasSearchBar) .7f else
        collapsedOnlySizeDp / expandedOnlySizeDp
    val p = if (hasSearchBar) searchState.pageProgress.coerceIn(0f, 1f) else 0f
    val retainScrollShadow: () -> Boolean = remember(state) { { state.keepCollapsedOnSearchExit } }
    SideEffect {
        state.updateRange(density, hasSearchBar, titleOnlyHeightDp, collapsedHeightDp, searchTitleHeightDp)
        state.updateSearch(hasSearchBar && searchState.expanded, searchActive)
        searchState.retainScrollShadow = if (hasSearchBar) retainScrollShadow else NoRetainScrollShadow
    }
    TopAppBarSurface(modifier.fillMaxWidth(), backdrop,
        referenceBlurRadius = with(density) { CouiTopAppBarDefaults.systemBlurRadiusPx.toDp() },
        bottomExtension = if (hasSearchBar) CouiCollapsingAppBarDefaults.searchBlurExtension
            else CouiCollapsingAppBarDefaults.titleOnlyBlurExtension,
        gradientSpeed = CouiTopAppBarDefaults.systemGradientSpeed, gradientColor = backgroundColor, dark = dark,
        // 正文直接跟随已接受的滚动，标题保留弹簧跟随；搜索退场时与页面进度取大以连续淡出，避免解锁瞬间跳变。
        backgroundAlpha = if (!hasSearchBar) 1f else
            maxOf((state.contentOffsetPx / (30 * density.density)).coerceIn(0f, 1f), p),
        topExtension = { with(density) { offset.toDp() } }, useCouiBlur = useCouiBlur) {
        Layout(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars.withMultiWindowStatusBar()), content = {
            BasicText(title, Modifier.semantics { heading() }.graphicsLayer {
                alpha = if (hasSearchBar) (1f - f) * searchState.contentAlpha else 1f
                scaleX = (1f - (1f - collapsedScale) * titleFraction) *
                    (if (hasSearchBar) .8f + .2f * searchState.contentAlpha else 1f)
                scaleY = scaleX
                translationY = -200f * p
                transformOrigin = TransformOrigin(if (layoutDirection == LayoutDirection.Rtl) 1f else 0f, 0f)
            }, style = titleStyle.copy(color = titleColor),
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (searchBar != null) Box(propagateMinConstraints = true) { searchBar() }
        }) { children, constraints ->
            val titleNode = children[0].measure(constraints.copy(minWidth = 0, minHeight = 0,
                maxWidth = (constraints.maxWidth - 2 * start.roundToInt()).coerceAtLeast(0)))
            val search = children.getOrNull(1)?.measure(constraints.copy(minWidth = constraints.maxWidth, minHeight = 0))
            val remainingTitle = (titleHeight - offset).coerceAtLeast(if (hasSearchBar) 0f else collapsedHeight)
            val searchY = remainingTitle
            layout(constraints.maxWidth, (searchY + (search?.height ?: 0)).roundToInt()) {
                val expandedY = when {
                    compactLandscape -> (titleHeight - titleNode.height) / 2f
                    hasSearchBar -> titleHeight - titleBottom - titleNode.height + descent
                    else -> with(density) { CouiCollapsingAppBarDefaults.titleOnlyTop.toPx() }
                }
                val collapsedY = if (compactLandscape) {
                    (titleHeight - titleNode.height) / 2f
                } else {
                    titleHeight - collapsedHeight +
                        (collapsedHeight - titleNode.height * (if (hasSearchBar) 1f else collapsedScale)) / 2
                }
                val titleY = expandedY + (collapsedY - expandedY) * titleFraction - offset
                val titleX = if (compactLandscape) start
                    else start - if (hasSearchBar) (8 * density.density) * f else 0f
                titleNode.placeRelative(titleX.roundToInt(), titleY.roundToInt())
                search?.placeRelative(0, searchY.roundToInt())
            }
        }
    }
}
