@file:Suppress("unused")
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package dev.lumen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.OverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.SelectableChipElevation
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidatePlacement
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlin.math.PI
import kotlin.concurrent.Volatile
import kotlinx.coroutines.IO
import androidx.compose.material3.LinearProgressIndicator
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.imageResource
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import lumen.res.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// ===== CardGrid/src/main/kotlin/com/movtery/cardgrid/model/CardRect.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 网格卡片的布局矩形。
 * 坐标与尺寸均以网格单元格为单位，锚点为卡片左上角，
 * y 轴向下为正，纵向（行数）不设上限。
 */
data class CardRect(
    val id: String,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int
) {
    val right: Int get() = x + width
    val bottom: Int get() = y + height

    fun positionAt(position: IntOffset): CardRect = copy(x = position.x, y = position.y)

    fun intersects(other: CardRect): Boolean =
        x < other.right && other.x < right && y < other.bottom && other.y < bottom
}

// ===== CardGrid/src/main/kotlin/com/movtery/cardgrid/model/CardSizeClass.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 卡片依据自身跨度推导出的形态分类，供卡片内容按形态切换显示，
 * 高度档位按跨度（格）的绝对数值划分
 */
enum class CardSizeClass(val maxSpan: Int) {
    COMPACT(4),
    SMALL(5),
    MEDIUM(7),
    LARGE(9),
    EXTRA_LARGE(Int.MAX_VALUE);

    companion object {
        /** 依据高度跨度（格）推导所处档位 */
        fun fromSpan(span: Int): CardSizeClass =
            entries.first { span <= it.maxSpan }

        /** 依据宽度占网格宽度的比例推导所处档位 */
        fun fromFraction(width: Int, columns: Int): CardSizeClass {
            val classes = entries
            if (columns <= 0 || width <= 0) return COMPACT
            val fraction = width / columns.toFloat()
            val index = (fraction * classes.size).toInt().coerceIn(0, classes.lastIndex)
            return classes[index]
        }
    }
}

/** 卡片形态记录 */
data class CardSize(
    val width: CardSizeClass,
    val height: CardSizeClass
)

/** 由卡片跨度推导宽、高各自所处的形态档位 */
fun deriveSizeClass(
    width: Int,
    height: Int,
    columns: Int
): CardSize = CardSize(
    width = CardSizeClass.fromFraction(width, columns),
    height = CardSizeClass.fromSpan(height)
)

// ===== CardGrid/src/main/kotlin/com/movtery/cardgrid/model/CardState.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 卡片与用户的交互状态 */
enum class CardInteraction { Idle, Adjusting, Dragging, Resizing }

/**
 * 提供给卡片内容的自身状态，
 * 卡片依据尺寸形态与交互状态切换不同的显示形态。
 */
class CardState(
    val spanWidth: Int,
    val spanHeight: Int,
    val columns: Int,
    val interaction: CardInteraction
) {
    /** 依据跨度推导的形态分类 */
    val sizeClass: CardSize = deriveSizeClass(spanWidth, spanHeight, columns)
}

/** 卡片矩形在单元格内向四边的内缩量 */
val CardSpacing: Dp = 6.dp

// ===== CardGrid/src/main/kotlin/com/movtery/cardgrid/model/GridGeometry.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 网格的最小列数 */
const val MIN_GRID_COLUMNS = 4

/** 单元格边长的设计目标值（dp） */
const val DEFAULT_TARGET_CELL_SIZE = 20f

/**
 * 网格几何信息。
 * [columns] 列数恒为偶数，保证卡片可严格对齐半宽等对称分割；
 * [cellSize] 为单个正方形单元格的边长（dp），
 * 网格首尾两端与容器边缘严格对齐。
 */
data class GridGeometry(
    val columns: Int,
    val cellSize: Float
)

/**
 * 依据容器宽度计算网格：
 * 以 [targetCellSize] 为目标细分出偶数列，宽度余数平摊进每个单元格，
 * 使单元格边长保持在目标值附近、网格边缘与容器边缘对齐。
 */
fun computeGridGeometry(
    widthDp: Float,
    targetCellSize: Float = DEFAULT_TARGET_CELL_SIZE
): GridGeometry {
    if (widthDp <= 0f) return GridGeometry(MIN_GRID_COLUMNS, targetCellSize)
    val evenColumns = (widthDp / targetCellSize / 2f)
        .roundToInt()
        .coerceAtLeast(MIN_GRID_COLUMNS / 2) * 2
    return GridGeometry(columns = evenColumns, cellSize = widthDp / evenColumns)
}

// ===== CardGrid/src/main/kotlin/com/movtery/cardgrid/model/ResizeEdge.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/** 缩放手柄所在的边 */
enum class ResizeEdge { Start, Top, End, Bottom }

// ===== ColorPicker/src/main/kotlin/com/movtery/colorpicker/Utils.kt =====
/**
 * 在颜色渐变中，根据当前X坐标获取对应的颜色
 */
internal fun List<Color>.getGradientColorAtPosition(x: Float, widthPx: Float): Color {
    if (this.isEmpty()) return Color.Black
    if (x <= 0f) return this.first()
    if (x >= widthPx) return this.last()

    val fraction = x / widthPx
    val totalSegments = this.size - 1
    val segmentFraction = fraction * totalSegments
    val segmentIndex = segmentFraction.toInt()
    val t = segmentFraction - segmentIndex

    val startColor = this[segmentIndex]
    val endColor = this[segmentIndex + 1]

    return Color(
        red = startColor.red + (endColor.red - startColor.red) * t,
        green = startColor.green + (endColor.green - startColor.green) * t,
        blue = startColor.blue + (endColor.blue - startColor.blue) * t,
        alpha = startColor.alpha + (endColor.alpha - startColor.alpha) * t
    )
}

// ===== ColorPicker/src/main/kotlin/com/movtery/colorpicker/components/_Gestures.kt =====
/**
 * 进度条手势统一处理
 * @param onChangeFinished 当改变完成时
 */
internal fun Modifier.progressBar(
    widthPx: Float,
    heightPx: Float,
    onOffsetChanged: (Offset) -> Unit,
    onSizeChanged: (IntSize) -> Unit,
    onChangeFinished: () -> Unit
): Modifier = this
    .pointerInput(widthPx, heightPx) {
        detectDragGestures(
            onDragStart = { offset ->
                onOffsetChanged(Offset(offset.x.coerceIn(0f, widthPx), heightPx / 2f))
            },
            onDrag = { change, _ ->
                val x = change.position.x.coerceIn(0f, widthPx)
                onOffsetChanged(Offset(x, heightPx / 2f))
                change.consume()
            },
            onDragEnd = onChangeFinished
        )
    }
    .pointerInput(Unit) {
        detectTapGestures(
            onTap = { offset ->
                val x = offset.x.coerceIn(0f, widthPx)
                onOffsetChanged(Offset(x, heightPx / 2f))
                onChangeFinished()
            }
        )
    }
    .onSizeChanged { size ->
        onSizeChanged(size)
    }


/**
 * 方形拾色器手势统一处理
 * @param onChangeFinished 当改变完成时
 */
internal fun Modifier.squarePicker(
    widthPx: Float,
    heightPx: Float,
    onOffsetChanged: (Offset) -> Unit,
    onSizeChanged: (IntSize) -> Unit,
    onChangeFinished: () -> Unit
): Modifier = this
    .pointerInput(Unit) {
        detectDragGestures(
            onDragStart = { offset ->
                val x = offset.x.coerceIn(0f, widthPx)
                val y = offset.y.coerceIn(0f, heightPx)
                onOffsetChanged(Offset(x, y))
            },
            onDrag = { change, _ ->
                val x = change.position.x.coerceIn(0f, widthPx)
                val y = change.position.y.coerceIn(0f, heightPx)
                onOffsetChanged(Offset(x, y))
                change.consume()
            },
            onDragEnd = onChangeFinished
        )
    }
    .pointerInput(Unit) {
        detectTapGestures(
            onTap = { offset ->
                val x = offset.x.coerceIn(0f, widthPx)
                val y = offset.y.coerceIn(0f, heightPx)
                onOffsetChanged(Offset(x, y))
                onChangeFinished()
            }
        )
    }
    .onSizeChanged { size ->
        onSizeChanged(size)
    }

// ===== ColorPicker/src/main/kotlin/com/movtery/colorpicker/components/_Indicator.kt =====
/**
 * 竖条指示器
 * @param currentColor 当前颜色，函数内部会取反色显示
 * @param xPos 横向位置
 * @param height 竖条高度
 * @param width 竖条宽度
 * @param overshoot 让指示器上下各超出的距离
 */
internal fun DrawScope.drawVerticalIndicator(
    currentColor: Color,
    xPos: Float,
    height: Float,
    width: Dp = 2.dp,
    overshoot: Dp = 2.dp
) {
    //计算反色
    val invertedColor = invertColor(currentColor)
    val overshootPx = overshoot.toPx()

    drawLine(
        color = invertedColor,
        start = Offset(xPos, -overshootPx),
        end = Offset(xPos, height + overshootPx),
        strokeWidth = width.toPx()
    )
}

/**
 * 圆圈指示器
 * @param currentColor 当前颜色，函数内部会取反色显示
 * @param pressOffset 按下位置
 * @param radius 半径
 */
internal fun DrawScope.drawCenterIndicator(
    currentColor: Color,
    pressOffset: Offset,
    radius: Dp = 6.dp,
    width: Dp = 2.dp
) {
    //计算反色
    val invertedColor = invertColor(currentColor)

    drawCircle(
        color = invertedColor,
        radius = radius.toPx(),
        center = pressOffset,
        style = Stroke(width = width.toPx())
    )
}

/**
 * 计算反色，red, green, blue取反
 * 忽略alpha，默认255
 */
private fun invertColor(color: Color): Color {
    val r = 255 - (color.red * 255).toInt()
    val g = 255 - (color.green * 255).toInt()
    val b = 255 - (color.blue * 255).toInt()
    return Color(r, g, b, 255)
}

// ===== ColorPicker/src/main/kotlin/com/movtery/colorpicker/components/_Share.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 公开可用的透明棋格背景
 */
@Composable
fun TransparentChecker(
    modifier: Modifier = Modifier,
    gridSize: Float = 20f,
) {
    Canvas(modifier) {
        transparentCheckerBackground(
            width = size.width,
            height = size.height,
            gridSize = gridSize
        )
    }
}

// ===== ColorPicker/src/main/kotlin/com/movtery/colorpicker/components/_Transparent.kt =====
/**
 * 绘制透明棋盘格背景。
 * @param width 宽度
 * @param height 高度
 * @param gridSize 网格大小 Px
 */
internal fun DrawScope.transparentCheckerBackground(
    width: Float,
    height: Float,
    gridSize: Float = 20f
) {
    val numCols = (width / gridSize).toInt() + 1
    val numRows = (height / gridSize).toInt() + 1

    clipRect(0f, 0f, width, height) {
        for (row in 0 until numRows) {
            for (col in 0 until numCols) {
                val isGray = (row + col) % 2 == 0
                drawRect(
                    color = if (isGray) Color(0xFFE0E0E0) else Color.White,
                    topLeft = Offset(col * gridSize, row * gridSize),
                    size = Size(gridSize, gridSize)
                )
            }
        }
    }
}

// ===== Guide/src/main/kotlin/com/movtery/guide/GuideBuilder.kt =====
/**
 * [rememberGuide] 的步骤收集器
 */
class GuideBuilder internal constructor() {
    internal val entries = mutableListOf<GuideEntry>()

    /**
     * 声明一个引导步骤，声明顺序即步骤顺序
     * @param showNextTip 是否显示下一步提示
     * @param waitForNextNode 门控推进，仅在锚点点击放行模式下默认开启
     * @param overlay 全屏自定义引导层，可通过 [GuideScope.anchors] 精确覆盖锚点
     */
    fun entry(
        key: GuideKey,
        nodeClick: NodeClickMode = NodeClickMode.Intercept,
        waitForNextNode: Boolean = nodeClick == NodeClickMode.PassThrough,
        advanceOnScrimClick: Boolean = true,
        placement: GuidePlacement = GuidePlacement.Auto,
        showNextTip: Boolean = true,
        overlay: (@Composable (GuideScope) -> Unit)? = null,
        content: @Composable (GuideScope) -> Unit
    ) {
        entries += GuideEntry(
            key = key,
            nodeClick = nodeClick,
            waitForNextNode = waitForNextNode,
            advanceOnScrimClick = advanceOnScrimClick,
            placement = placement,
            showNextTip = showNextTip,
            overlay = overlay,
            content = content
        )
    }

    /**
     * 声明一个介绍步骤
     * @param showNextTip 是否显示下一步提示
     */
    fun intro(showNextTip: Boolean = true, content: @Composable (GuideScope) -> Unit) {
        entries += GuideEntry(
            key = object : GuideKey {},
            nodeClick = NodeClickMode.Intercept,
            advanceOnScrimClick = true,
            placement = GuidePlacement.Fixed(Alignment.Center),
            showNextTip = showNextTip,
            overlay = null,
            content = content,
            isIntro = true
        )
    }
}

/**
 * 构建并记住一条引导流
 *
 * @param colors 引导层配色：遮罩、内容默认色
 * @param holeShape 锚点未声明镂空形状时的全局默认值
 * @param holeBorderWidth 锚点未声明镂空描边时的全局默认值，0 表示无边框
 * @param shape 锚点未声明内容裁剪形状时的全局默认值
 */
@Composable
fun rememberGuide(
    colors: GuideColors = GuideDefaults.colors,
    holeShape: Shape = GuideDefaults.holeShape,
    holeBorderWidth: Dp = 0.dp,
    shape: Shape = GuideDefaults.contentShape,
    backBehavior: GuideBack = GuideBack.Block,
    builder: GuideBuilder.() -> Unit
): GuideController = remember(colors, holeShape, holeBorderWidth, shape, backBehavior) {
    val result = GuideBuilder().apply(builder)
    GuideController(result.entries.toList(), colors, holeShape, holeBorderWidth, shape, backBehavior)
}

// ===== Guide/src/main/kotlin/com/movtery/guide/GuideCallout.kt =====
/**
 * 一个标注目标
 * @param target 与引导层同坐标系的部件外轮廓
 * @param label 标注内容
 */
data class GuideCallout(
    val target: Rect,
    val label: @Composable () -> Unit,
)

/**
 * 标注式引导层
 *
 * 在 [content] 上放置任意数量的标注。
 * 引线由目标外轮廓边中点延伸至标注外轮廓边中点，入场时标注沿引线滑出。
 *
 * @param animations 引导动画配置，禁用时直接展示最终布局
 * @param screenPadding 标注与屏幕边缘的最小留白
 * @param targetGap 标注与目标部件的贴邻间距
 * @param labelSpacing 不同标注之间的最小间距
 * @param labelMaxWidth 单个标注的最大测量宽度
 * @param content 可选的演示内容，需要绝对定位时可使用根坐标偏移
 */
@Composable
fun GuideCalloutOverlay(
    callouts: List<GuideCallout>,
    modifier: Modifier = Modifier,
    animations: GuideAnimations = GuideAnimations.Default,
    screenPadding: Dp = GuideDefaults.screenPadding,
    targetGap: Dp = GuideDefaults.calloutGap,
    labelSpacing: Dp = GuideDefaults.calloutLabelSpacing,
    labelMaxWidth: Dp = GuideDefaults.calloutLabelMaxWidth,
    lineColor: Color = Color.White.copy(alpha = 0.9f),
    pointColor: Color = Color.White,
    lineWidth: Dp = GuideDefaults.calloutLineWidth,
    pointRadius: Dp = GuideDefaults.calloutPointRadius,
    content: @Composable () -> Unit = {},
) {
    val density = LocalDensity.current
    val paddingPx = with(density) { screenPadding.toPx() }
    val gapPx = with(density) { targetGap.toPx() }
    val labelSpacingPx = with(density) { labelSpacing.toPx() }
    val labelMaxWidthPx = with(density) { labelMaxWidth.toPx() }
    val lineWidthPx = with(density) { lineWidth.toPx() }
    val pointRadiusPx = with(density) { pointRadius.toPx() }
    var placements by remember { mutableStateOf<List<GuideCalloutPlacement>>(emptyList()) }

    val initialProgress = if (animations.enabled) 0f else 1f
    val calloutProgress = remember(callouts.size, animations.enabled) {
        List(callouts.size) {
            Animatable(initialProgress)
        }
    }
    val progressSpec: FiniteAnimationSpec<Float> = if (animations.enabled) {
        spring(
            dampingRatio = animations.spatialSpring.dampingRatio,
            stiffness = animations.spatialSpring.stiffness,
        )
    } else {
        snap()
    }
    LaunchedEffect(animations, callouts.size) {
        if (!animations.enabled) {
            calloutProgress.forEach { it.snapTo(1f) }
        } else {
            calloutProgress.forEachIndexed { index, progress ->
                launch {
                    delay((index * 60L).milliseconds) // 引导标注点间隔 60ms
                    progress.animateTo(
                        targetValue = 1f,
                        animationSpec = progressSpec
                    )
                }
            }
        }
    }

    Layout(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                if (placements.size == calloutProgress.size) {
                    placements.forEachIndexed { index, placement ->
                        val progress = calloutProgress[index].value
                        val visibleProgress = progress.coerceIn(0f, 1f)
                        val lineEnd = Offset(
                            x = placement.targetPoint.x +
                                    (placement.labelPoint.x - placement.targetPoint.x) * progress,
                            y = placement.targetPoint.y +
                                    (placement.labelPoint.y - placement.targetPoint.y) * progress,
                        )
                        drawLine(
                            color = lineColor.copy(alpha = lineColor.alpha * visibleProgress),
                            start = placement.targetPoint,
                            end = lineEnd,
                            strokeWidth = lineWidthPx,
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = pointColor.copy(alpha = pointColor.alpha * visibleProgress),
                            radius = pointRadiusPx * visibleProgress,
                            center = placement.targetPoint,
                        )
                        drawCircle(
                            color = pointColor.copy(alpha = pointColor.alpha * visibleProgress),
                            radius = pointRadiusPx * visibleProgress,
                            center = lineEnd,
                        )
                    }
                }
            },
        content = {
            Box { content() }
            callouts.forEach { callout ->
                callout.label()
            }
        },
    ) { measurables, constraints ->
        val demo = measurables[0].measure(
            Constraints(maxWidth = constraints.maxWidth, maxHeight = constraints.maxHeight)
        )
        val labelConstraints = Constraints(
            maxWidth = minOf(
                labelMaxWidthPx.roundToInt(),
                (constraints.maxWidth - paddingPx * 2).roundToInt().coerceAtLeast(0),
            ),
            maxHeight = (constraints.maxHeight - paddingPx * 2).roundToInt().coerceAtLeast(0),
        )
        val labels = measurables.drop(1).map { it.measure(labelConstraints) }
        val solved = solveGuideCallouts(
            targets = callouts.map(GuideCallout::target),
            labelSizes = labels.map { IntSize(it.width, it.height) },
            containerSize = IntSize(constraints.maxWidth, constraints.maxHeight),
            paddingPx = paddingPx,
            gapPx = gapPx,
            labelSpacingPx = labelSpacingPx,
        )
        if (placements != solved) placements = solved

        layout(constraints.maxWidth, constraints.maxHeight) {
            demo.place(0, 0)
            labels.forEachIndexed { index, label ->
                val placement = solved[index]
                label.placeWithLayer(
                    x = placement.labelRect.left.roundToInt(),
                    y = placement.labelRect.top.roundToInt(),
                ) {
                    val progress = calloutProgress[index].value
                    val remaining = 1f - progress
                    alpha = progress.coerceIn(0f, 1f)
                    translationX = (placement.targetPoint.x - placement.labelPoint.x) * remaining
                    translationY = (placement.targetPoint.y - placement.labelPoint.y) * remaining
                }
            }
        }
    }
}

// ===== Guide/src/main/kotlin/com/movtery/guide/GuideCalloutSolver.kt =====
internal data class GuideCalloutPlacement(
    val labelRect: Rect,
    val targetPoint: Offset,
    val labelPoint: Offset,
)

private enum class CalloutSide {
    Above, Below, Left, Right
}

private data class CalloutCandidate(
    val labelRect: Rect,
    val side: CalloutSide,
) {
    fun placement(target: Rect): GuideCalloutPlacement {
        val targetPoint: Offset
        val labelPoint: Offset
        when (side) {
            CalloutSide.Above -> {
                targetPoint = Offset(target.center.x, target.top)
                labelPoint = Offset(labelRect.center.x, labelRect.bottom)
            }
            CalloutSide.Below -> {
                targetPoint = Offset(target.center.x, target.bottom)
                labelPoint = Offset(labelRect.center.x, labelRect.top)
            }
            CalloutSide.Left -> {
                targetPoint = Offset(target.left, target.center.y)
                labelPoint = Offset(labelRect.right, labelRect.center.y)
            }
            CalloutSide.Right -> {
                targetPoint = Offset(target.right, target.center.y)
                labelPoint = Offset(labelRect.left, labelRect.center.y)
            }
        }
        return GuideCalloutPlacement(labelRect, targetPoint, labelPoint)
    }
}

internal fun solveGuideCallouts(
    targets: List<Rect>,
    labelSizes: List<IntSize>,
    containerSize: IntSize,
    paddingPx: Float,
    gapPx: Float,
    labelSpacingPx: Float,
): List<GuideCalloutPlacement> {
    require(targets.size == labelSizes.size)
    if (targets.isEmpty()) return emptyList()

    val candidates = targets.mapIndexed { index, target ->
        calloutCandidates(target, labelSizes[index], containerSize, paddingPx, gapPx)
    }
    var best: List<GuideCalloutPlacement>? = null
    var bestDistance = Double.MAX_VALUE

    fun search(index: Int, selected: List<GuideCalloutPlacement>, distance: Double) {
        if (distance >= bestDistance) return
        if (index == targets.size) {
            best = selected
            bestDistance = distance
            return
        }

        candidates[index].forEach { candidate ->
            val placement = candidate.placement(targets[index])
            if (targets.any { target -> placement.labelRect.overlaps(target) }) return@forEach
            if (targets.withIndex().any { (targetIndex, target) ->
                    targetIndex != index &&
                            segmentIntersectsRect(placement.targetPoint, placement.labelPoint, target)
                }
            ) {
                return@forEach
            }
            if (selected.any { other ->
                    placement.labelRect.inflate(labelSpacingPx / 2f).overlaps(other.labelRect) ||
                            segmentsIntersect(
                                placement.targetPoint,
                                placement.labelPoint,
                                other.targetPoint,
                                other.labelPoint,
                            ) ||
                            segmentIntersectsRect(
                                placement.targetPoint,
                                placement.labelPoint,
                                other.labelRect,
                            ) ||
                            segmentIntersectsRect(
                                other.targetPoint,
                                other.labelPoint,
                                placement.labelRect,
                            )
                }
            ) {
                return@forEach
            }
            search(
                index = index + 1,
                selected = selected + placement,
                distance = distance + placement.distanceTo(targets[index]),
            )
        }
    }
    search(0, emptyList(), 0.0)
    best?.let { return it }

    val fallback = mutableListOf<GuideCalloutPlacement>()
    candidates.forEachIndexed { index, candidatesForTarget ->
        val candidate = candidatesForTarget.firstOrNull { candidate0 ->
            fallback.none { other -> candidate0.labelRect.overlaps(other.labelRect) }
        } ?: candidatesForTarget.first()
        fallback += candidate.placement(targets[index])
    }
    return fallback
}

private fun GuideCalloutPlacement.distanceTo(target: Rect): Double = hypot(
    (labelRect.center.x - target.center.x).toDouble(),
    (labelRect.center.y - target.center.y).toDouble(),
)

private fun calloutCandidates(
    target: Rect,
    labelSize: IntSize,
    containerSize: IntSize,
    paddingPx: Float,
    gapPx: Float,
): List<CalloutCandidate> {
    val width = labelSize.width.toFloat()
    val height = labelSize.height.toFloat()
    val minX = paddingPx
    val minY = paddingPx
    val maxX = (containerSize.width - paddingPx - width).coerceAtLeast(minX)
    val maxY = (containerSize.height - paddingPx - height).coerceAtLeast(minY)

    fun rect(x: Float, y: Float): Rect {
        val left = x.coerceIn(minX, maxX)
        val top = y.coerceIn(minY, maxY)
        return Rect(left, top, left + width, top + height)
    }

    val nearby = listOf(
        CalloutSide.Above to rect(target.center.x - width / 2f, target.top - gapPx - height),
        CalloutSide.Below to rect(target.center.x - width / 2f, target.bottom + gapPx),
        CalloutSide.Left to rect(target.left - gapPx - width, target.center.y - height / 2f),
        CalloutSide.Right to rect(target.right + gapPx, target.center.y - height / 2f),
    ).map { (side, labelRect) ->
        CalloutCandidate(labelRect, side)
    }.filter { candidate ->
        !candidate.labelRect.overlaps(target)
    }

    val xPositions = listOf(
        minX,
        minX + (maxX - minX) / 4f,
        minX + (maxX - minX) / 2f,
        minX + (maxX - minX) * 3f / 4f,
        maxX,
        target.center.x - width / 2f,
    ).map { it.coerceIn(minX, maxX) }
    val yPositions = listOf(
        minY,
        minY + (maxY - minY) / 4f,
        minY + (maxY - minY) / 2f,
        minY + (maxY - minY) * 3f / 4f,
        maxY,
        target.center.y - height / 2f,
    ).map { it.coerceIn(minY, maxY) }
    val distributed = xPositions.flatMap { x ->
        yPositions.map { y -> rect(x, y) }
    }.filter { labelRect ->
        !labelRect.overlaps(target)
    }.map { labelRect ->
        CalloutCandidate(labelRect, sideBetween(target, labelRect))
    }

    return (nearby + distributed).distinctBy { candidate ->
        listOf(
            candidate.labelRect.left.roundToInt(),
            candidate.labelRect.top.roundToInt(),
            candidate.side,
        )
    }
}

private fun sideBetween(target: Rect, labelRect: Rect): CalloutSide {
    val candidates = buildList {
        if (labelRect.bottom <= target.top) add(CalloutSide.Above)
        if (labelRect.top >= target.bottom) add(CalloutSide.Below)
        if (labelRect.right <= target.left) add(CalloutSide.Left)
        if (labelRect.left >= target.right) add(CalloutSide.Right)
    }
    return candidates.minByOrNull { side ->
        when (side) {
            CalloutSide.Above -> abs(labelRect.center.x - target.center.x)
            CalloutSide.Below -> abs(labelRect.center.x - target.center.x)
            CalloutSide.Left -> abs(labelRect.center.y - target.center.y)
            CalloutSide.Right -> abs(labelRect.center.y - target.center.y)
        }
    } ?: CalloutSide.Above
}

private fun segmentsIntersect(a: Offset, b: Offset, c: Offset, d: Offset): Boolean {
    if (max(a.x, b.x) < min(c.x, d.x) || max(c.x, d.x) < min(a.x, b.x) ||
        max(a.y, b.y) < min(c.y, d.y) || max(c.y, d.y) < min(a.y, b.y)
    ) {
        return false
    }
    val abC = cross(a, b, c)
    val abD = cross(a, b, d)
    val cdA = cross(c, d, a)
    val cdB = cross(c, d, b)
    return ((abC <= 0f && abD >= 0f) || (abC >= 0f && abD <= 0f)) &&
            ((cdA <= 0f && cdB >= 0f) || (cdA >= 0f && cdB <= 0f))
}

private fun segmentIntersectsRect(start: Offset, end: Offset, rect: Rect): Boolean {
    if (start in rect || end in rect) return true
    val topLeft = rect.topLeft
    val topRight = rect.topRight
    val bottomLeft = rect.bottomLeft
    val bottomRight = rect.bottomRight
    return segmentsIntersect(start, end, topLeft, topRight) ||
            segmentsIntersect(start, end, topRight, bottomRight) ||
            segmentsIntersect(start, end, bottomRight, bottomLeft) ||
            segmentsIntersect(start, end, bottomLeft, topLeft)
}

private fun cross(a: Offset, b: Offset, point: Offset): Float =
    (b.x - a.x) * (point.y - a.y) - (b.y - a.y) * (point.x - a.x)

// ===== Guide/src/main/kotlin/com/movtery/guide/GuideColors.kt =====
/**
 * 引导层配色
 */
@Immutable
data class GuideColors(
    /**
     * 遮罩颜色
     */
    val scrim: Color = Color.Black.copy(alpha = 0.5f),

    /**
     * 引导内容的默认颜色
     * @see LocalContentColor
     */
    val content: Color = Color.White
)

// ===== Guide/src/main/kotlin/com/movtery/guide/GuideController.kt =====
/**
 * 进程内引导流激活仲裁；同一时刻最多一条引导流处于激活态，仅限主线程访问
 */
internal object GuideHub {
    private var active: GuideController? = null

    fun tryActivate(controller: GuideController): Boolean {
        val current = active
        if (current === controller) return true
        // 残留的已结束/未启动控制器不占用激活位（如宿主重建后未正常收尾）
        if (current != null && current.state.value is GuideState.Active) return false
        active = controller
        return true
    }

    fun deactivate(controller: GuideController) {
        if (active === controller) active = null
    }

    fun reset() {
        active = null
    }
}

/**
 * 一条引导流，持有步骤序列与运行状态
 */
class GuideController internal constructor(
    internal val entries: List<GuideEntry>,
    internal val colors: GuideColors,
    internal val holeShape: Shape,
    internal val holeBorderWidth: Dp,
    internal val shape: Shape,
    internal val backBehavior: GuideBack
) {
    private val _state = MutableStateFlow<GuideState>(GuideState.Idle)
    val state: StateFlow<GuideState> = _state.asStateFlow()

    /**
     * 从第一个步骤启动引导流
     * @return 已有其他引导流激活时返回 false
     */
    fun start(): Boolean {
        if (entries.isEmpty()) return false
        if (!GuideHub.tryActivate(this)) return false
        _state.value = GuideState.Active(0, entries.first(), emptyList())
        return true
    }

    /**
     * 推进到下一步骤，已在最后一步时结束引导流
     */
    fun next() {
        val current = _state.value as? GuideState.Active ?: return
        val nextIndex = current.index + 1
        if (nextIndex < entries.size) {
            _state.value = GuideState.Active(nextIndex, entries[nextIndex], emptyList())
        } else {
            finish()
        }
    }

    /**
     * 立即结束引导流
     */
    fun finish() {
        if (_state.value is GuideState.Active) {
            GuideHub.deactivate(this)
            _state.value = GuideState.Finished
        }
    }

    internal fun updateAnchors(index: Int, rects: List<Rect>) {
        val current = _state.value as? GuideState.Active ?: return
        if (current.index == index && current.anchors != rects) {
            _state.value = current.copy(anchors = rects)
        }
    }
}

// ===== Guide/src/main/kotlin/com/movtery/guide/GuideDefaults.kt =====
/**
 * 引导库默认值
 */
object GuideDefaults {
    /**
     * 默认引导层配色
     */
    val colors = GuideColors()
    /**
     * 镂空形状
     */
    val holeShape: Shape = RoundedCornerShape(8.dp)
    /**
     * 镂空描边默认颜色
     */
    val holeBorder: Color = Color.White
    /**
     * 下一步提示与屏幕边缘的留白
     */
    val nextTipPadding: Dp = 24.dp
    /**
     * 下一步提示与障碍物的判定边距
     */
    val nextTipMargin: Dp = 16.dp
    /**
     * 引导内容与锚点的间距
     */
    val contentGap: Dp = 12.dp
    /**
     * 引导内容与屏幕边缘的最小留白
     */
    val screenPadding: Dp = 16.dp
    /**
     * 标注文本与目标部件的间距
     */
    val calloutGap: Dp = 20.dp
    /**
     * 多张标注文本之间的最小间距
     */
    val calloutLabelSpacing: Dp = 12.dp
    /**
     * 标注文本的最大宽度
     */
    val calloutLabelMaxWidth: Dp = 320.dp
    /**
     * 标注引线宽度
     */
    val calloutLineWidth: Dp = 1.5.dp
    /**
     * 标注引线端点半径
     */
    val calloutPointRadius: Dp = 2.5.dp
    /**
     * 引导内容的默认裁剪形状
     */
    val contentShape: Shape = RoundedCornerShape(28.dp)
    /**
     * MD3 Expressive 风格的空间弹性
     */
    val expressiveSpatial = GuideSpring(dampingRatio = 0.9f, stiffness = 380f)
    /**
     * MD3 Expressive 风格的透明度过渡
     */
    val expressiveFade = GuideSpring(dampingRatio = 1f, stiffness = Spring.StiffnessLow)
}

@Immutable
data class GuideSpring(
    /** 阻尼比 */
    val dampingRatio: Float,
    /** 刚度 */
    val stiffness: Float
)

/**
 * 引导层动画配置
 */
@Immutable
class GuideAnimations(
    /**
     * 是否启用动画
     */
    val enabled: Boolean = true,
    /**
     * 空间过渡弹性
     */
    val spatialSpring: GuideSpring = GuideDefaults.expressiveSpatial,
    /**
     * 透明度过渡弹性
     */
    val fadeSpring: GuideSpring = GuideDefaults.expressiveFade
) {
    companion object {
        val Default = GuideAnimations()
        /**
         * 关闭全部动画
         */
        val None = GuideAnimations(enabled = false)
    }
}

// ===== Guide/src/main/kotlin/com/movtery/guide/GuideEntry.kt =====
/**
 * 点击引导锚点（镂空区域）时的处理方式
 */
enum class NodeClickMode {
    /**
     * 事件由引导层消费，仅推进步骤，锚点组件本身不响应
     */
    Intercept,
    /**
     * 事件放行，锚点组件照常响应，点击结束后推进步骤
     */
    PassThrough
}

/**
 * 下一步提示的状态
 */
enum class NextTip {
    /**
     * 点击空白区域进入下一步
     */
    TapBlank,
    /**
     * 点击空白区域完成整条引导
     */
    Finish
}

/**
 * 一个引导步骤：锚点 [key]、推进配置与内容布局
 * @param isIntro 介绍步骤
 */
class GuideEntry internal constructor(
    val key: GuideKey,
    val nodeClick: NodeClickMode,

    /**
     * 门控推进：步骤内的点击不立即推进，仅表达推进意图，
     * 待下一步骤的锚点节点注册就绪后自动推进；
     * 下一步骤不存在或无锚点时，点击照常立即推进
     */
    val waitForNextNode: Boolean = false,
    val advanceOnScrimClick: Boolean,
    val placement: GuidePlacement,
    val showNextTip: Boolean,
    val overlay: (@Composable (GuideScope) -> Unit)? = null,
    val content: @Composable (GuideScope) -> Unit,
    internal val isIntro: Boolean = false
)

// ===== Guide/src/main/kotlin/com/movtery/guide/GuideKey.kt =====
/**
 * 引导步骤的身份标记，一个 [GuideKey] 对应一个引导步骤；
 * 多个组件标记同一个 [GuideKey] 时，作为该步骤的一组锚点一起展示
 */
interface GuideKey

// ===== Guide/src/main/kotlin/com/movtery/guide/GuidePlacement.kt =====
/**
 * 引导内容相对锚点的方位
 */
enum class GuideSide {
    Above, Below, Start, End
}

/**
 * 引导内容相对锚点的摆放策略
 */
sealed class GuidePlacement {
    /**
     * 自动求解：不遮挡锚点、不出屏为硬约束，可行解中取最靠近锚点包围盒中心者
     */
    data object Auto : GuidePlacement()

    /**
     * 完全由对齐方式与偏移决定，不做约束检查
     */
    data class Fixed(
        val alignment: Alignment,
        val offset: IntOffset = IntOffset.Zero
    ) : GuidePlacement()
}

/**
 * 方向偏好：该方向可行时优先采用，否则回落自动求解；
 * 仅由单锚点节点的方向推荐驱动，不对外暴露
 */
internal data class PreferSide(val side: GuideSide) : GuidePlacement()

// ===== Guide/src/main/kotlin/com/movtery/guide/GuidePlacementSolver.kt =====
/**
 * 放置策略求解结果
 */
internal data class PlacementResult(
    val offset: IntOffset,
    val side: GuideSide?
)

/**
 * 全部锚点的包围盒
 */
internal fun List<Rect>.boundsUnion(): Rect {
    if (isEmpty()) return Rect.Zero
    var left = Float.MAX_VALUE
    var top = Float.MAX_VALUE
    var right = -Float.MAX_VALUE
    var bottom = -Float.MAX_VALUE
    forEach { rect ->
        left = min(left, rect.left)
        top = min(top, rect.top)
        right = max(right, rect.right)
        bottom = max(bottom, rect.bottom)
    }
    return Rect(left, top, right, bottom)
}

/**
 * 合成有效摆放策略：显式摆放策略优先，其次单锚点节点的方向推荐（映射为方向偏好），无推荐时自动求解
 */
internal fun resolvePlacement(
    placement: GuidePlacement,
    sideHint: GuideSide?,
    anchors: List<Rect>
): GuidePlacement = when {
    placement !is GuidePlacement.Auto -> placement
    anchors.size == 1 && sideHint != null -> PreferSide(sideHint)
    else -> GuidePlacement.Auto
}

/**
 * 全部锚点是否完全落在视口内
 */
internal fun anchorsVisibleIn(anchors: List<Rect>, containerSize: IntSize): Boolean =
    anchors.isNotEmpty() && anchors.all { anchor ->
        anchor.left >= 0f && anchor.top >= 0f &&
                anchor.right <= containerSize.width && anchor.bottom <= containerSize.height
    }

/**
 * 求解引导内容的摆放位置：
 * 以锚点包围盒的中心（多个锚点时即其中心点）为参照，内容尽可能贴近该点；
 * 不遮挡锚点、不出屏为硬约束，可行解中取内容中心距参照点最近者；
 * 全部不可行时按「锚点交叠面积 → 出屏量 → 距参照点距离」字典序兜底
 */
internal fun solvePlacement(
    placement: GuidePlacement,
    anchors: List<Rect>,
    contentSize: IntSize,
    containerSize: IntSize,
    layoutDirection: LayoutDirection,
    gapPx: Float,
    paddingPx: Float
): PlacementResult {
    if (placement is GuidePlacement.Fixed) {
        val base = placement.alignment.align(contentSize, containerSize, layoutDirection)
        return PlacementResult(base + placement.offset, side = null)
    }

    val width = contentSize.width.toFloat()
    val height = contentSize.height.toFloat()
    val bounds = anchors.boundsUnion()
    val anchorCenterX = bounds.left + bounds.width / 2f
    val anchorCenterY = bounds.top + bounds.height / 2f

    fun clamp(x: Float, y: Float): Pair<Float, Float> {
        val maxX = (containerSize.width - paddingPx - width).coerceAtLeast(paddingPx)
        val maxY = (containerSize.height - paddingPx - height).coerceAtLeast(paddingPx)
        return x.coerceIn(paddingPx, maxX) to y.coerceIn(paddingPx, maxY)
    }

    fun candidate(side: GuideSide): Pair<Float, Float> {
        val centerX = bounds.left + (bounds.width - width) / 2f
        val centerY = bounds.top + (bounds.height - height) / 2f
        val startLeft = layoutDirection == LayoutDirection.Ltr
        return when (side) {
            GuideSide.Above -> centerX to (bounds.top - gapPx - height)
            GuideSide.Below -> centerX to (bounds.bottom + gapPx)
            GuideSide.Start -> {
                val x = if (startLeft) bounds.left - gapPx - width else bounds.right + gapPx
                x to centerY
            }
            GuideSide.End -> {
                val x = if (startLeft) bounds.right + gapPx else bounds.left - gapPx - width
                x to centerY
            }
        }
    }

    val sides = listOf(GuideSide.Below, GuideSide.Above, GuideSide.Start, GuideSide.End)
    val ordered: List<GuideSide> = when (val p = placement) {
        is PreferSide -> listOf(p.side) + (sides - p.side)
        else -> sides
    }

    fun evaluate(side: GuideSide): Evaluated {
        val (x, y) = clamp(candidate(side).first, candidate(side).second)
        val rect = Rect(x, y, x + width, y + height)
        val overlap = anchors.fold(0f) { acc, anchor -> acc + anchor.overlapArea(rect) }
        val out = max(0f, paddingPx - x) + max(0f, x + width - (containerSize.width - paddingPx)) +
                max(0f, paddingPx - y) + max(0f, y + height - (containerSize.height - paddingPx))
        val distance = hypot(rect.center.x - anchorCenterX, rect.center.y - anchorCenterY).toDouble()
        return Evaluated(side, x, y, overlap, out, distance)
    }

    val candidates = ordered.map(::evaluate)
    val feasible = candidates.filter { it.overlap <= 0f && it.out <= 0f }
    val chosen = when {
        placement is PreferSide &&
                candidates.first().overlap <= 0f && candidates.first().out <= 0f -> candidates.first()
        feasible.isNotEmpty() -> feasible.minBy { it.distance }
        else -> candidates.minWith(compareBy({ it.overlap }, { it.out }, { it.distance }))
    }
    return PlacementResult(IntOffset(chosen.x.roundToInt(), chosen.y.roundToInt()), chosen.side)
}

/**
 * 单个候选位置
 */
private data class Evaluated(
    val side: GuideSide,
    val x: Float,
    val y: Float,
    val overlap: Float,
    val out: Float,
    val distance: Double
)

private fun Rect.overlapArea(other: Rect): Float {
    val left = maxOf(left, other.left)
    val top = maxOf(top, other.top)
    val right = minOf(right, other.right)
    val bottom = minOf(bottom, other.bottom)
    if (right <= left || bottom <= top) return 0f
    return (right - left) * (bottom - top)
}

private enum class Corner { BottomStart, BottomEnd, TopEnd, TopStart }

/**
 * 求解下一步提示的位置
 */
internal fun solveNextTip(
    tipSize: IntSize,
    containerSize: IntSize,
    paddingPx: Float,
    marginPx: Float,
    obstacles: List<Rect>
): IntOffset {
    if (tipSize.width <= 0 || tipSize.height <= 0) return IntOffset.Zero
    if (containerSize.width <= 0 || containerSize.height <= 0) return IntOffset.Zero

    fun cornerOffset(corner: Corner): IntOffset {
        val x = when (corner) {
            Corner.BottomStart, Corner.TopStart -> paddingPx
            Corner.BottomEnd, Corner.TopEnd -> containerSize.width - paddingPx - tipSize.width
        }
        val y = when (corner) {
            Corner.BottomStart, Corner.BottomEnd -> containerSize.height - paddingPx - tipSize.height
            Corner.TopEnd, Corner.TopStart -> paddingPx
        }
        return IntOffset(
            x.coerceIn(paddingPx, (containerSize.width - tipSize.width).toFloat().coerceAtLeast(paddingPx)).roundToInt(),
            y.coerceIn(paddingPx, (containerSize.height - tipSize.height).toFloat().coerceAtLeast(paddingPx)).roundToInt()
        )
    }

    fun occupied(offset: IntOffset): Boolean {
        val tipRect = Rect(
            offset.x.toFloat(),
            offset.y.toFloat(),
            (offset.x + tipSize.width).toFloat(),
            (offset.y + tipSize.height).toFloat()
        ).inflate(marginPx)
        return obstacles.any { obstacle -> tipRect.overlapArea(obstacle) > 0f }
    }

    val ordered = listOf(Corner.BottomStart, Corner.BottomEnd, Corner.TopEnd, Corner.TopStart)
    ordered.firstOrNull { !occupied(cornerOffset(it)) }?.let { return cornerOffset(it) }

    // 网格采样：步长为提示尺寸的一半，取中心离屏幕中心最远的空白位置
    val minX = paddingPx.roundToInt()
    val minY = paddingPx.roundToInt()
    val maxX = cornerOffset(Corner.BottomEnd).x
    val maxY = cornerOffset(Corner.BottomStart).y
    val stepX = (tipSize.width / 2).coerceAtLeast(1)
    val stepY = (tipSize.height / 2).coerceAtLeast(1)
    val centerX = containerSize.width / 2f
    val centerY = containerSize.height / 2f

    var best: IntOffset? = null
    var bestDistance = -1.0f
    var y = minY
    while (y <= maxY) {
        var x = minX
        while (x <= maxX) {
            val offset = IntOffset(x, y)
            if (!occupied(offset)) {
                val distance = hypot(
                    x + tipSize.width / 2f - centerX,
                    y + tipSize.height / 2f - centerY
                )
                if (distance > bestDistance) {
                    bestDistance = distance
                    best = offset
                }
            }
            x += stepX
        }
        y += stepY
    }
    return best ?: cornerOffset(Corner.BottomStart)
}

// ===== Guide/src/main/kotlin/com/movtery/guide/GuideScope.kt =====
/**
 * 引导内容布局时可读取的上下文
 */
class GuideScope internal constructor(
    /**
     * 当前步骤全部锚点的边界（根坐标）
     */
    val anchors: List<Rect>,

    /**
     * 引导层容器尺寸
     */
    val containerSize: IntSize,
    private val sideState: State<GuideSide?>,

    /**
     * 所属引导流控制器，可通过 [GuideController.next] 等驱动步骤
     */
    val controller: GuideController,

    /**
     * 引导层动画配置，自定义内容应复用同一组动画参数
     */
    val animations: GuideAnimations,
) {
    /**
     * 全部锚点的包围盒
     */
    val bounds: Rect = anchors.boundsUnion()

    /**
     * 自动求解出的方位；[GuidePlacement.Fixed] 或屏幕居中兜底时为 null
     */
    val side: GuideSide?
        get() = sideState.value
}

// ===== Guide/src/main/kotlin/com/movtery/guide/GuideState.kt =====
/**
 * 引导流的运行状态
 */
sealed interface GuideState {
    /**
     * 未激活
     */
    data object Idle : GuideState

    /**
     * 激活中，[entry] 为当前步骤
     */
    data class Active(
        val index: Int,
        val entry: GuideEntry,

        /**
         * 当前步骤锚点边界（根坐标），由引导画布解析后回写
         */
        val anchors: List<Rect>
    ) : GuideState {
        /**
         * 当前步骤是否已可展示内容：介绍步骤即时就绪，锚点步骤待锚点解析
         */
        val isReady: Boolean
            get() = entry.isIntro || anchors.isNotEmpty()
    }

    /**
     * 已结束，可重新 [GuideController.start]
     */
    data object Finished : GuideState
}

/**
 * 引导流激活期间系统返回键的行为
 */
enum class GuideBack {
    /**
     * 拦截返回键，引导流继续
     */
    Block,

    /**
     * 拦截返回键并结束引导流
     */
    Finish
}

// ===== InputMap/src/main/java/com/movtery/inputmap/keycodes/_MinecraftKeyBindingMapper.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


//W
const val MOVEMENT_FORWARD = "key_key.forward"
const val MOVEMENT_FORWARD_VALUE = "key.keyboard.w"
//A
const val MOVEMENT_LEFT = "key_key.left"
const val MOVEMENT_LEFT_VALUE = "key.keyboard.a"
//S
const val MOVEMENT_BACK = "key_key.back"
const val MOVEMENT_BACK_VALUE = "key.keyboard.s"
//D
const val MOVEMENT_RIGHT = "key_key.right"
const val MOVEMENT_RIGHT_VALUE = "key.keyboard.d"

//Hotbar
const val HOTBAR_1 =        "key_key.hotbar.1"
const val HOTBAR_2 =        "key_key.hotbar.2"
const val HOTBAR_3 =        "key_key.hotbar.3"
const val HOTBAR_4 =        "key_key.hotbar.4"
const val HOTBAR_5 =        "key_key.hotbar.5"
const val HOTBAR_6 =        "key_key.hotbar.6"
const val HOTBAR_7 =        "key_key.hotbar.7"
const val HOTBAR_8 =        "key_key.hotbar.8"
const val HOTBAR_9 =        "key_key.hotbar.9"
const val HOTBAR_1_VALUE =  "key.keyboard.1"
const val HOTBAR_2_VALUE =  "key.keyboard.2"
const val HOTBAR_3_VALUE =  "key.keyboard.3"
const val HOTBAR_4_VALUE =  "key.keyboard.4"
const val HOTBAR_5_VALUE =  "key.keyboard.5"
const val HOTBAR_6_VALUE =  "key.keyboard.6"
const val HOTBAR_7_VALUE =  "key.keyboard.7"
const val HOTBAR_8_VALUE =  "key.keyboard.8"
const val HOTBAR_9_VALUE =  "key.keyboard.9"

const val SWAP_OFFHAND =        "key_key.swapOffhand"
const val SWAP_OFFHAND_VALUE =  "key.keyboard.f"

const val DROP =        "key.drop"
const val DROP_VALUE =  "key.keyboard.q"

//Chat
const val OPEN_CHAT = "key_key.chat"
const val OPEN_CHAT_VALUE = "key.keyboard.t"

//Spring
const val SPRING = "key_key.sprint"
const val SPRING_VALUE = "key.keyboard.left.control"

// ===== PetLib/src/main/java/com/movtery/petlib/ArmModel.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 玩家臂型
 */
enum class ArmModel {
    Classic,
    Slim,
}

// ===== PetLib/src/main/java/com/movtery/petlib/PetAnimation.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/** 循环动画预设 */
enum class PetAnimation(internal val id: Int) {
    /** 待机动画 */
    Idle(0),
    /** 行走动画 */
    Walking(1),
}

// ===== PetLib/src/main/java/com/movtery/petlib/engine/AnimFrames.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 单帧动画姿态。
 * 所有欧拉角为绝对值，弧度 (x, y, z)，XYZ 序，原始 GLTF 基 */
class AnimFrame(
    /** 躯干方块欧拉旋转。 */
    val bodyRot: Vec3,
    /** 头部欧拉旋转。 */
    val headRot: Vec3,
    /** 双臂欧拉旋转 [左, 右]。 */
    val arms: Array<Vec3>,
    /** 双腿欧拉旋转 [左, 右]。 */
    val legs: Array<Vec3>,
    /** 躯干方块位置增量。 */
    val bodyPos: Vec3,
    /** 头部位置增量（仅 y）。 */
    val headPos: Float,
    /** 披风欧拉 x。 */
    val capeX: Float,
    /** 披风欧拉 z；null 表示不触碰骨架当前值。 */
    val capeZ: Float?,
) {
    companion object {
        /** resetJoints 等价的静止姿态 */
        fun rest(): AnimFrame = AnimFrame(
            bodyRot = Vec3.ZERO,
            headRot = Vec3.ZERO,
            arms = arrayOf(Vec3.ZERO, Vec3.ZERO),
            legs = arrayOf(Vec3.ZERO, Vec3.ZERO),
            bodyPos = Vec3.ZERO,
            headPos = 0f,
            capeX = PI.toFloat() * 0.06f,
            capeZ = 0f,
        )
    }
}

/** 行走动画的整周期(秒):头/臂/腿/披风各正弦分量周期的最小公倍数。
 * 累计时间按此回绕,避免长时运行后的 f32 相位精度损失。 */
internal const val WALKING_PERIOD: Float = 15f * PI.toFloat()

/** t 为累计动画时间（秒，已含速度缩放）。 */
internal fun evaluateWalking(t: Float): AnimFrame = walking(t * 8f)

/** 行走动画，移植 skinview3d 的 WalkingAnimation。
 * 欧拉为原始 GLTF 基(x/z 相对 skinview3d 渲染基取反)。 */
private fun walking(t: Float): AnimFrame {
    val armZ = PI.toFloat() * 0.02f
    return AnimFrame(
        bodyRot = Vec3.ZERO,
        headRot = Vec3(
            -sin(t / 5f) * 0.1f,
            sin(t / 4f) * 0.2f,
            0f,
        ),
        arms = arrayOf(
            Vec3(
                -sin(t + PI.toFloat()) * 0.5f,
                0f,
                -(cos(t) * 0.03f + armZ),
            ),
            Vec3(
                -sin(t) * 0.5f,
                0f,
                -(cos(t + PI.toFloat()) * 0.03f - armZ),
            ),
        ),
        legs = arrayOf(
            Vec3(-sin(t) * 0.5f, 0f, 0f),
            Vec3(-sin(t + PI.toFloat()) * 0.5f, 0f, 0f),
        ),
        bodyPos = Vec3.ZERO,
        headPos = 0f,
        capeX = sin(t / 1.5f) * 0.06f + PI.toFloat() * 0.06f,
        capeZ = null,
    )
}

// ===== PetLib/src/main/java/com/movtery/petlib/engine/Lighting.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/** 方向光照参数。角度单位为度，亮度/柔和度为百分比。 */
data class LightingParams(
    val azimuth: Float = 20f,
    val elevation: Float = 35f,
    val brightness: Float = 100f,
    val softness: Float = 50f,
)

internal const val LIGHT_LEVELS: Int = 128
internal const val LIGHT_RANGE: Float = 1.5f
internal const val LIGHT_FLOOR: Float = 0.35f

/** 方向光照，朗伯明暗带 + sRGB 精确的量化查表着色。 */
class Lighting(params: LightingParams) {
    private var signature: IntArray = IntArray(4)

    /** 128 级 × 3 通道 × 256 档灰度映射 */
    private var levels: Array<Array<ByteArray>> = emptyArray()
    private var direction: Vec3 = Vec3(0f, 0f, 1f)
    private var contrast: Float = 1f
    private var brightness: Float = 1f

    init {
        prepare(params)
    }

    /** 参数未变时复用既有查表，避免逐帧重建。 */
    fun prepare(p: LightingParams) {
        val signature = intArrayOf(
            p.azimuth.toBits(),
            p.elevation.toBits(),
            p.brightness.toBits(),
            p.softness.toBits(),
        )
        if (signature.contentEquals(this.signature) && levels.isNotEmpty()) {
            return
        }
        val forward = Vec3(30f, 23f, 70f).normalize()
        val right = Vec3.Y.cross(forward).normalize()
        val up = forward.cross(right)
        val az = p.azimuth.toRadiansF()
        val el = p.elevation.toRadiansF()
        direction = (
            forward * (cos(el) * cos(az)) +
                right * (cos(el) * sin(az)) +
                up * sin(el)
            ).normalize()
        // 柔和度将朗伯明暗带的对比向平灰收敛。
        contrast = 2.6f + (0.6f - 2.6f) * (p.softness / 100f).coerceIn(0f, 1f)
        brightness = p.brightness / 100f
        levels = Array(LIGHT_LEVELS) { level ->
            val shade = level.toFloat() / (LIGHT_LEVELS - 1).toFloat() * LIGHT_RANGE
            val lut = arrayOf(ByteArray(256), ByteArray(256), ByteArray(256))
            for (v in 0 until 256) {
                val c = v / 255f
                val linear = if (c <= 0.04045f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)
                val l = (linear * shade).coerceAtMost(1f)
                val out = if (l <= 0.0031308f) {
                    l * 12.92f
                } else {
                    1.055f * l.pow(1f / 2.4f) - 0.055f
                }
                val value = (out * 255f + 0.5f).toInt().toByte()
                for (ch in 0 until 3) {
                    lut[ch][v] = value
                }
            }
            lut
        }
        this.signature = signature
    }

    /** 世界空间法线 → 明暗系数。 */
    fun shade(worldNormal: Vec3): Float {
        val t = (worldNormal.dot(direction) + 1f) * 0.5f
        val clamped = (0.5f + (t - 0.5f) * contrast).coerceIn(0f, 1f)
        return (LIGHT_FLOOR + (1f - LIGHT_FLOOR) * clamped) * brightness
    }

    /** 按明暗系数取 3×256 量化查表。 */
    fun lut(shade: Float): Array<ByteArray> {
        val level = roundHalfAway((shade / LIGHT_RANGE) * (LIGHT_LEVELS - 1).toFloat())
            .coerceIn(0f, (LIGHT_LEVELS - 1).toFloat()).toInt()
        return levels[level]
    }

    // GPU 路径访问器

    fun signature(): IntArray = signature.copyOf()

    fun levels(): Array<Array<ByteArray>> = levels

    fun direction(): Vec3 = direction

    fun contrast(): Float = contrast

    fun brightness(): Float = brightness

    /** GPU 上传用的平铺 LUT：x = 颜色值，y = level*3 + 通道。 */
    fun flatLevels(): ByteArray {
        val out = ByteArray(LIGHT_LEVELS * 3 * 256)
        for (level in 0 until LIGHT_LEVELS) {
            for (ch in 0 until 3) {
                val src = levels[level][ch]
                val dst = (level * 3 + ch) * 256
                src.copyInto(out, dst)
            }
        }
        return out
    }
}

// ===== PetLib/src/main/java/com/movtery/petlib/engine/Math.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 二维向量（glam Vec2 的精简移植）。 */
data class Vec2(val x: Float, val y: Float) {
    operator fun plus(o: Vec2) = Vec2(x + o.x, y + o.y)
    operator fun minus(o: Vec2) = Vec2(x - o.x, y - o.y)
    operator fun times(s: Float) = Vec2(x * s, y * s)
    fun lerp(o: Vec2, t: Float) = Vec2(x + (o.x - x) * t, y + (o.y - y) * t)
    fun absDiffEq(o: Vec2, eps: Float) = abs(x - o.x) <= eps && abs(y - o.y) <= eps

    companion object {
        val ZERO = Vec2(0f, 0f)
        fun splat(v: Float) = Vec2(v, v)
    }
}

/** 三维向量（glam Vec3 的精简移植）。 */
data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)

    fun dot(o: Vec3) = x * o.x + y * o.y + z * o.z
    fun cross(o: Vec3) = Vec3(
        y * o.z - z * o.y,
        z * o.x - x * o.z,
        x * o.y - y * o.x,
    )
    fun length() = sqrt(dot(this))
    fun normalize(): Vec3 {
        val len = length()
        // glam 对零向量返回 NaN 分量；调用方已保证非零，此处保守归一
        return if (len > 0f) this * (1f / len) else Vec3(Float.NaN, Float.NaN, Float.NaN)
    }
    fun lerp(o: Vec3, t: Float) = this + (o - this) * t
    fun min(o: Vec3) = Vec3(minOf(x, o.x), minOf(y, o.y), minOf(z, o.z))
    fun max(o: Vec3) = Vec3(maxOf(x, o.x), maxOf(y, o.y), maxOf(z, o.z))
    fun absDiffEq(o: Vec3, eps: Float) =
        abs(x - o.x) <= eps && abs(y - o.y) <= eps && abs(z - o.z) <= eps

    companion object {
        val ZERO = Vec3(0f, 0f, 0f)
        val Y = Vec3(0f, 1f, 0f)
        fun splat(v: Float) = Vec3(v, v, v)
    }
}

/** 四维向量，仅用于 Mat4 的列构造。 */
data class Vec4(val x: Float, val y: Float, val z: Float, val w: Float)

/**
 * 四元数（x, y, z, w，glam Quat 的精简移植）。
 */
data class Quat(val x: Float, val y: Float, val z: Float, val w: Float) {
    operator fun times(o: Quat): Quat {
        // Hamilton 积，与 glam 一致
        val (ax, ay, az, aw) = this
        val (bx, by, bz, bw) = o
        return Quat(
            aw * bx + ax * bw + ay * bz - az * by,
            aw * by + ay * bw + az * bx - ax * bz,
            aw * bz + az * bw + ax * by - ay * bx,
            aw * bw - ax * bx - ay * by - az * bz,
        )
    }

    /** 旋转向量（glam Quat * Vec3）：v' = v + w·t + q轴 × t，t = 2·q轴 × v。 */
    fun mulVec3(v: Vec3): Vec3 {
        val tx = 2f * (y * v.z - z * v.y)
        val ty = 2f * (z * v.x - x * v.z)
        val tz = 2f * (x * v.y - y * v.x)
        return Vec3(
            v.x + w * tx + (y * tz - z * ty),
            v.y + w * ty + (z * tx - x * tz),
            v.z + w * tz + (x * ty - y * tx),
        )
    }

    fun dot(o: Quat) = x * o.x + y * o.y + z * o.z + w * o.w

    fun length() = sqrt(dot(this))

    /** glam Quat::inverse：共轭除以模平方。 */
    fun inverse(): Quat {
        val n = dot(this)
        return if (n > 0f) Quat(-x / n, -y / n, -z / n, w / n) else IDENTITY
    }

    fun normalize(): Quat {
        val len = sqrt(dot(this))
        return if (len > 0f) Quat(x / len, y / len, z / len, w / len) else IDENTITY
    }

    /** glam Quat::slerp：负点积翻转，近平行走 lerp 回退。 */
    fun slerp(o: Quat, t: Float): Quat {
        val (s, e) = if (dot(o) < 0f) Quat(-x, -y, -z, -w) to o else this to o
        val d = s.dot(e)
        val (ws, we) = if (d > 0.9995f) {
            (1f - t) to t
        } else {
            val angle = acos(d.coerceIn(-1f, 1f))
            val theta = angle * t
            (sin(angle - theta) / sin(angle)) to (sin(theta) / sin(angle))
        }
        return Quat(
            s.x * ws + e.x * we,
            s.y * ws + e.y * we,
            s.z * ws + e.z * we,
            s.w * ws + e.w * we,
        ).normalize()
    }

    fun absDiffEq(o: Quat, eps: Float) =
        abs(x - o.x) <= eps && abs(y - o.y) <= eps && abs(z - o.z) <= eps && abs(w - o.w) <= eps

    companion object {
        val IDENTITY = Quat(0f, 0f, 0f, 1f)
        fun fromXYZW(x: Float, y: Float, z: Float, w: Float) = Quat(x, y, z, w)

        fun fromRotationX(angle: Float): Quat {
            val h = angle * 0.5f
            return Quat(sin(h), 0f, 0f, kotlin.math.cos(h))
        }

        fun fromRotationY(angle: Float): Quat {
            val h = angle * 0.5f
            return Quat(0f, sin(h), 0f, kotlin.math.cos(h))
        }

        fun fromRotationZ(angle: Float): Quat {
            val h = angle * 0.5f
            return Quat(0f, 0f, sin(h), kotlin.math.cos(h))
        }

        /** glam EulerRot::XYZ：内旋序，构造为 Rx·Ry·Rz。 */
        fun fromEulerXYZ(x: Float, y: Float, z: Float) =
            fromRotationX(x) * fromRotationY(y) * fromRotationZ(z)
    }
}

/**
 * 列主序 4×4 矩阵（glam Mat4 的精简移植）。
 * 存储顺序与 glam to_cols_array 一致：前 4 个元素为第 0 列。
 */
data class Mat4(private val c: FloatArray) {
    val xAxis get() = Vec3(c[0], c[1], c[2])
    val yAxis get() = Vec3(c[4], c[5], c[6])
    val zAxis get() = Vec3(c[8], c[9], c[10])

    operator fun times(o: Mat4) = Mat4(FloatArray(16) { i ->
        val col = i / 4
        val row = i % 4
        c[row] * o.c[col * 4] + c[4 + row] * o.c[col * 4 + 1] +
            c[8 + row] * o.c[col * 4 + 2] + c[12 + row] * o.c[col * 4 + 3]
    })

    fun transformPoint3(v: Vec3): Vec3 = Vec3(
        c[0] * v.x + c[4] * v.y + c[8] * v.z + c[12],
        c[1] * v.x + c[5] * v.y + c[9] * v.z + c[13],
        c[2] * v.x + c[6] * v.y + c[10] * v.z + c[14],
    )

    fun transformVector3(v: Vec3): Vec3 = Vec3(
        c[0] * v.x + c[4] * v.y + c[8] * v.z,
        c[1] * v.x + c[5] * v.y + c[9] * v.z,
        c[2] * v.x + c[6] * v.y + c[10] * v.z,
    )

    fun toColsArray(): FloatArray = c.copyOf()

    fun inverse(): Mat4 {
        val (a00, a01, a02, a03) = floatArrayOf(c[0], c[1], c[2], c[3])
        val (a10, a11, a12, a13) = floatArrayOf(c[4], c[5], c[6], c[7])
        val (a20, a21, a22, a23) = floatArrayOf(c[8], c[9], c[10], c[11])
        val (a30, a31, a32, a33) = floatArrayOf(c[12], c[13], c[14], c[15])

        val b00 = a00 * a11 - a01 * a10
        val b01 = a00 * a12 - a02 * a10
        val b02 = a00 * a13 - a03 * a10
        val b03 = a01 * a12 - a02 * a11
        val b04 = a01 * a13 - a03 * a11
        val b05 = a02 * a13 - a03 * a12
        val b06 = a20 * a31 - a21 * a30
        val b07 = a20 * a32 - a22 * a30
        val b08 = a20 * a33 - a23 * a30
        val b09 = a21 * a32 - a22 * a31
        val b10 = a21 * a33 - a23 * a31
        val b11 = a22 * a33 - a23 * a32

        val inv = FloatArray(16)
        inv[0] = a11 * b11 - a12 * b10 + a13 * b09
        inv[1] = a02 * b10 - a01 * b11 - a03 * b09
        inv[2] = a31 * b05 - a32 * b04 + a33 * b03
        inv[3] = a22 * b04 - a21 * b05 - a23 * b03
        inv[4] = a12 * b08 - a10 * b11 - a13 * b07
        inv[5] = a00 * b11 - a02 * b08 + a03 * b07
        inv[6] = a32 * b02 - a30 * b05 - a33 * b01
        inv[7] = a20 * b05 - a22 * b02 + a23 * b01
        inv[8] = a10 * b10 - a11 * b08 + a13 * b06
        inv[9] = a01 * b08 - a00 * b10 - a03 * b06
        inv[10] = a30 * b04 - a31 * b02 + a33 * b00
        inv[11] = a21 * b02 - a20 * b04 - a23 * b00
        inv[12] = a11 * b07 - a10 * b09 - a12 * b06
        inv[13] = a00 * b09 - a01 * b07 + a02 * b06
        inv[14] = a31 * b01 - a30 * b03 - a32 * b00
        inv[15] = a20 * b03 - a21 * b01 + a22 * b00

        val det = a00 * inv[0] + a01 * inv[4] + a02 * inv[8] + a03 * inv[12]
        if (det == 0f) return Mat4(FloatArray(16))
        val r = 1f / det
        for (i in 0 until 16) inv[i] *= r
        return Mat4(inv)
    }

    override fun equals(other: Any?): Boolean =
        other is Mat4 && c.contentEquals(other.c)

    override fun hashCode(): Int = c.contentHashCode()

    companion object {
        val IDENTITY = Mat4(floatArrayOf(
            1f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f,
        ))

        fun fromTranslation(v: Vec3) = Mat4(floatArrayOf(
            1f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f,
            0f, 0f, 1f, 0f,
            v.x, v.y, v.z, 1f,
        ))

        fun fromScale(v: Vec3) = Mat4(floatArrayOf(
            v.x, 0f, 0f, 0f,
            0f, v.y, 0f, 0f,
            0f, 0f, v.z, 0f,
            0f, 0f, 0f, 1f,
        ))

        fun fromRotationY(angle: Float) = Mat4.fromQuat(Quat.fromRotationY(angle))
        fun fromRotationZ(angle: Float) = Mat4.fromQuat(Quat.fromRotationZ(angle))

        fun fromQuat(q: Quat): Mat4 {
            val (x, y, z, w) = listOf(q.x, q.y, q.z, q.w)
            val x2 = x + x
            val y2 = y + y
            val z2 = z + z
            val xx = x * x2
            val xy = x * y2
            val xz = x * z2
            val yy = y * y2
            val yz = y * z2
            val zz = z * z2
            val wx = w * x2
            val wy = w * y2
            val wz = w * z2
            return Mat4(floatArrayOf(
                1f - (yy + zz), xy + wz, xz - wy, 0f,
                xy - wz, 1f - (xx + zz), yz + wx, 0f,
                xz + wy, yz - wx, 1f - (xx + yy), 0f,
                0f, 0f, 0f, 1f,
            ))
        }

        /** 按列构造（glam Mat4::from_cols）。 */
        fun fromCols(x: Vec4, y: Vec4, z: Vec4, w: Vec4) = Mat4(floatArrayOf(
            x.x, x.y, x.z, x.w,
            y.x, y.y, y.z, y.w,
            z.x, z.y, z.z, z.w,
            w.x, w.y, w.z, w.w,
        ))
    }
}

/**
 * Rust `f32 % f32`（fmod）与 Kotlin 浮点 `%` 语义一致（JVM `frem`：商向零截断，余数同被除数符号），
 * 直接使用 `%` 即可，无需辅助函数。
 */

/** Rust `f64::round`：0.5 远离零取整。Kotlin `round` 是向 +∞，负数半点行为不同。 */
fun roundHalfAway(v: Float): Float = roundHalfAway(v.toDouble()).toFloat()

/** Rust `f64::round`（远离零）的 Double 版。 */
fun roundHalfAway(v: Double): Long {
    val f = kotlin.math.floor(v)
    val diff = v - f
    return when {
        diff < 0.5 -> f.toLong()
        diff > 0.5 -> f.toLong() + 1L
        // 恰为半点：按符号远离零
        f >= 0.0 -> f.toLong() + 1L
        else -> f.toLong()
    }
}

/** Rust `as u32`：负数与 NaN 饱和为 0，超上限取 Int.MAX。 */
fun floatToUInt(v: Float): Int = when {
    v.isNaN() || v < 0f -> 0
    else -> v.toInt()
}

/** 四元数 slerp 直写到数组槽：与 [Quat.slerp] 同规则（负点积翻转、
 * 近平行回退），两个数组槽之间零分配。 */
fun slerpInto(out: FloatArray, outOffset: Int, incoming: FloatArray, inOffset: Int, t: Float) {
    var ax = out[outOffset]
    var ay = out[outOffset + 1]
    var az = out[outOffset + 2]
    var aw = out[outOffset + 3]
    val bx = incoming[inOffset]
    val by = incoming[inOffset + 1]
    val bz = incoming[inOffset + 2]
    val bw = incoming[inOffset + 3]
    var dot = ax * bx + ay * by + az * bz + aw * bw
    if (dot < 0f) {
        ax = -ax
        ay = -ay
        az = -az
        aw = -aw
        dot = -dot
    }
    val (wa, wb) = if (dot > 0.9995f) (1f - t) to t else {
        val angle = acos(dot.coerceIn(-1f, 1f))
        val theta = angle * t
        (sin(angle - theta) / sin(angle)) to (sin(theta) / sin(angle))
    }
    val x = ax * wa + bx * wb
    val y = ay * wa + by * wb
    val z = az * wa + bz * wb
    val w = aw * wa + bw * wb
    val len = sqrt(x * x + y * y + z * z + w * w)
    out[outOffset] = x / len
    out[outOffset + 1] = y / len
    out[outOffset + 2] = z / len
    out[outOffset + 3] = w / len
}

/** 欧拉角（弧度，XYZ 序）转四元数直写到数组槽，零分配。
 * 与 [Quat.fromEulerXYZ] 数值一致。 */
fun rotationInto(x: Float, y: Float, z: Float, out: FloatArray, offset: Int) {
    val sx = sin(x * 0.5f)
    val cx = cos(x * 0.5f)
    val sy = sin(y * 0.5f)
    val cy = cos(y * 0.5f)
    val sz = sin(z * 0.5f)
    val cz = cos(z * 0.5f)
    // (Rx · Ry) · Rz
    val ax2 = sx * cy
    val ay2 = cx * sy
    val az2 = sx * sy
    val aw2 = cx * cy
    out[offset] = ax2 * cz + ay2 * sz
    out[offset + 1] = ay2 * cz - ax2 * sz
    out[offset + 2] = aw2 * sz + az2 * cz
    out[offset + 3] = aw2 * cz - az2 * sz
}

private const val PI_F32 = kotlin.math.PI.toFloat()

/** Rust `f32::to_radians`：self * (π/180)，f32 常量域。 */
fun Float.toRadiansF(): Float = this * (PI_F32 / 180f)

/** Rust `f32::to_degrees`：self * (180/π)，f32 常量域。 */
fun Float.toDegreesF(): Float = this * (180f / PI_F32)

/** Rust `f32::exp` 对齐：双精度 exp 后舍入到 f32（测试断言均为容差制）。 */
fun expf(x: Float): Float = kotlin.math.exp(x.toDouble()).toFloat()

// ===== PetLib/src/main/java/com/movtery/petlib/engine/RenderPlan.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/** 渲染趟拆分结果：不透明趟 + 半透明趟（视深远→近）。 */
internal class RenderPlan<T>(val opaque: List<T>, val translucent: List<T>)

/**
 * 渲染趟模型（两后端共享的唯一规则）：
 * OPAQUE（写深度，按装配/提交序）→ TRANSLUCENT（不写深度，按视深远→近混合）。
 * 公告板（名称牌）不属于几何趟，由调用序保证最后绘制。
 *
 * depthKey 单调于视深（z 小 = 近）；排序为稳定降序，同键保持输入序。
 */
internal fun <T> planPasses(
    items: List<T>,
    translucent: (T) -> Boolean,
    depthKey: (T) -> Float,
): RenderPlan<T> {
    val opaque = ArrayList<T>(items.size)
    val translucent = ArrayList<T>()
    for (item in items) {
        if (translucent(item)) translucent.add(item) else opaque.add(item)
    }
    translucent.sortByDescending(depthKey)
    return RenderPlan(opaque, translucent)
}

// ===== PetLib/src/main/java/com/movtery/petlib/engine/ViewBasis.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/** 视线方向（project 与法线剔除共用）：(30, 23, 70) 的归一化。 */
internal val VIEW_FORWARD: Vec3 = Vec3(
    30f / 79.55501241279521f,
    23f / 79.55501241279521f,
    70f / 79.55501241279521f,
)

/** 旧固定机位的相机-模型距离（(30,23,70) 的模长）。 */
internal const val LEGACY_VIEW_DISTANCE: Float = 79.55501241279521f

/** 视图基：世界坐标 → 屏幕坐标的投影参数。旧固定机位与场景相机
 * 都投影为同一组基，光栅化端只有一条代码路径。 */
class ViewBasis internal constructor(
    internal val right: Vec3,
    internal val up: Vec3,
    internal val dir: Vec3,
    /** 被减去的视点（与顶点同单位） */
    internal val origin: Vec3,
    /** 顶点单位 → 屏幕像素（正交取景系数；透视模式为注视解算用的
     * 目标深度处等效系数） */
    internal val scale: Float,
    internal val width: Float,
    internal val height: Float,
    /** 焦距（像素，垂直 FOV 折算）；正交模式未用 */
    internal val focal: Float,
    /** 相机距离（与顶点同单位）；正交模式未用 */
    internal val distance: Float,
    /** 透视模式：投影带 1/w 除法，深度为 -1/w */
    private val perspective: Boolean,
) {
    fun perspective(): Boolean = perspective
    fun right(): Vec3 = right
    fun up(): Vec3 = up

    /** 视深 w（沿视线到相机的距离，顶点像素单位，未夹取）。 */
    fun rawDepth(v: Vec3): Float = distance - (v - origin).dot(dir)

    /** 投影。返回 (屏幕坐标, 视深 w)；正交模式 w 恒为 0（仿射路径）。 */
    fun projectView(v: Vec3): Pair<Vec3, Float> {
        val rel = v - origin
        if (!perspective) {
            val z = -rel.dot(dir)
            val xy = Vec3(
                width / 2f + rel.dot(right) * scale,
                height / 2f - rel.dot(up) * scale,
                z,
            )
            return xy to 0f
        }
        // 透视：w 为沿视线到相机的距离；z 存 -1/w（屏幕线性插值
        // 自动透视正确）。w 过小视为贴住近平面。
        val w = maxOf(distance - rel.dot(dir), 1e-3f)
        val inv = 1f / w
        val xy = Vec3(
            width / 2f + rel.dot(right) * focal * inv,
            height / 2f - rel.dot(up) * focal * inv,
            -inv,
        )
        return xy to w
    }

    companion object {
        /** 由相机的正交基参数构造（正交模式）。 */
        fun ortho(
            right: Vec3,
            up: Vec3,
            dir: Vec3,
            origin: Vec3,
            scale: Float,
            width: Float,
            height: Float,
        ): ViewBasis = ViewBasis(right, up, dir, origin, scale, width, height, 0f, 0f, false)

        /** 透视模式构造：`focal` 为垂直 FOV 折算的焦距（像素）。 */
        fun perspective(
            right: Vec3,
            up: Vec3,
            dir: Vec3,
            origin: Vec3,
            focal: Float,
            distance: Float,
            width: Float,
            height: Float,
        ): ViewBasis = ViewBasis(
            right, up, dir, origin,
            // 注视解算的屏幕差换算系数：目标深度处的世界单位 → 像素。
            focal / maxOf(distance, 1e-3f),
            width, height, focal, distance, true,
        )
    }
}

/** 旧固定机位基（顶点为模型像素单位）：与 project() 逐位一致。 */
internal fun legacyBasis(view: Vec2): ViewBasis {
    val forward = VIEW_FORWARD
    val right = Vec3.Y.cross(forward).normalize()
    val up = forward.cross(right)
    return ViewBasis.ortho(
        right, up, forward,
        Vec3(0f, 15f, 0f),
        view.x / 44f,
        view.x, view.y,
    )
}

/** 旧固定机位的相对距离缩放：1 保持原取景，值越大模型越小。
 * 正交投影不改变视角，仅按距离比例调整取景系数。 */
internal fun legacyBasisWithDistance(view: Vec2, distance: Float): ViewBasis =
    legacyBasisWithCamera(view, distance, 0f)

/** 旧固定机位叠加竖直注视点偏移；零偏移沿用原始基，保证逐位一致。 */
internal fun legacyBasisWithCamera(view: Vec2, distance: Float, targetYOffset: Float): ViewBasis {
    val basis = legacyBasis(view)
    // 眼位与 lookAt 同步竖直移动，只改变构图中心，不改变视图基或缩放。
    val originY = if (targetYOffset.isFinite()) basis.origin.y + targetYOffset else basis.origin.y
    // 距离只控制正交缩放，不改变视线方向。
    return ViewBasis.ortho(
        basis.right, basis.up, basis.dir,
        Vec3(basis.origin.x, originY, basis.origin.z),
        basis.scale / maxOf(distance, 1e-3f),
        basis.width, basis.height,
    )
}

/** legacy 正交投影矩阵，深度保持 CPU 光栅的“越小越近”约定。 */
internal fun legacyViewProjection(width: Float, height: Float, distance: Float): Mat4 =
    legacyViewProjectionWithCamera(width, height, distance, 0f)

internal fun legacyViewProjectionWithCamera(
    width: Float,
    height: Float,
    distance: Float,
    targetYOffset: Float,
): Mat4 {
    val basis = legacyBasisWithCamera(Vec2(width, height), distance, targetYOffset)
    val sx = 2f * basis.scale / width
    val sy = 2f * basis.scale / height
    // 模型范围远小于 256 个顶点单位，线性映射不会触碰近远裁剪面。
    val depth = 1f / 256f
    val right = basis.right
    val up = basis.up
    val dir = basis.dir
    val origin = basis.origin
    return Mat4.fromCols(
        Vec4(right.x * sx, up.x * sy, -dir.x * depth, 0f),
        Vec4(right.y * sx, up.y * sy, -dir.y * depth, 0f),
        Vec4(right.z * sx, up.z * sy, -dir.z * depth, 0f),
        Vec4(
            -right.dot(origin) * sx,
            -up.dot(origin) * sy,
            dir.dot(origin) * depth,
            1f,
        ),
    )
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/components/AbstractUnpackTask.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



abstract class AbstractUnpackTask {
    private val _taskMessage = MutableStateFlow<String?>(null)
    /** 描述当前解压任务进度的状态 */
    val taskMessage = _taskMessage.asStateFlow()

    fun updateMessage(message: String?) {
        _taskMessage.update { message }
    }

    abstract suspend fun checkState(): InstallableItem.State
    abstract suspend fun run()
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/components/Components.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




enum class Components(
    val component: String,
    val displayName: String,
    val summary: StringResource,
    val assetsDir: String
) {
    AUTH_LIBS(
        "auth_libs", "authlib-injector", Res.string.unpack_screen_authlib_injector,
        assetsDir = "components/auth_libs"
    ),
    CACIOCAVALLO(
        "caciocavallo", "caciocavallo", Res.string.unpack_screen_cacio,
        assetsDir = "components/caciocavallo"
    ),
    CACIOCAVALLO17(
        "caciocavallo17", "caciocavallo 17", Res.string.unpack_screen_cacio,
        assetsDir = "components/caciocavallo17"
    ),
    LWJGL333(
        "lwjgl/3.3.3", "LWJGL 3.3.3", Res.string.unpack_screen_lwjgl,
        assetsDir = "app_runtime/lwjgl/3.3.3"
    ),
    LWJGL341(
        "lwjgl/3.4.1", "LWJGL 3.4.1", Res.string.unpack_screen_lwjgl,
        assetsDir = "app_runtime/lwjgl/3.4.1"
    ),
    LAUNCHER(
        "launcher", "Launcher Components", Res.string.unpack_screen_launcher,
        assetsDir = "components/launcher"
    )
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/components/InstallableItem.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



class InstallableItem(
    val name: String,
    val summary: String?,
    val task: AbstractUnpackTask
) : Comparable<InstallableItem> {
    private val _state = MutableStateFlow(State.NOT_STARTED)
    /** 当前项的安装状态 */
    val state = _state.asStateFlow()

    fun updateState(state: State) {
        this._state.update { state }
    }

    override fun compareTo(other: InstallableItem): Int {
        return name.compareTo(other.name, ignoreCase = true)
    }

    enum class State {
        /** 未安装 */
        NOT_STARTED,
        /** 需要更新或修复 */
        PENDING,
        /** 安装中 */
        RUNNING,
        /** 已完成/已安装 */
        FINISHED,
        /** 校验或安装失败，可重试 */
        FAILED,
        /** 资源不存在，不可安装 */
        NOT_EXISTS
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/components/jre/Jre.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




enum class Jre(val jreName: String, val jrePath: String, val summary: StringResource, val majorVersion: Int) {
    JRE_8("Internal-8", "runtimes/jre-8", Res.string.unpack_screen_jre8, 8),
    JRE_17("Internal-17", "runtimes/jre-17", Res.string.unpack_screen_jre17, 17),
    JRE_21("Internal-21", "runtimes/jre-21", Res.string.unpack_screen_jre21, 21),
    JRE_25("Internal-25", "runtimes/jre-25", Res.string.unpack_screen_jre25, 25)
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/coroutine/DataBridge.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



class DataBridge<T> {
    private val deferred = CompletableDeferred<T>()

    suspend fun awaitData(): T {
        return deferred.await()
    }

    fun provideData(value: T) {
        if (!deferred.isCompleted) {
            deferred.complete(value)
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/coroutine/FlowExtensions.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 支持 6 个参数的强类型 combine 扩展函数
 */
@Suppress("UNCHECKED_CAST")
inline fun <T1, T2, T3, T4, T5, T6, R> combine(
    flow1: Flow<T1>,
    flow2: Flow<T2>,
    flow3: Flow<T3>,
    flow4: Flow<T4>,
    flow5: Flow<T5>,
    flow6: Flow<T6>,
    crossinline transform: suspend (T1, T2, T3, T4, T5, T6) -> R
): Flow<R> {
    return combine(flow1, flow2, flow3, flow4, flow5, flow6) { args: Array<*> ->
        transform(
            args[0] as T1,
            args[1] as T2,
            args[2] as T3,
            args[3] as T4,
            args[4] as T5,
            args[5] as T6
        )
    }
}

/**
 * 支持 11 个参数的强类型 combine 扩展函数
 */
@Suppress("UNCHECKED_CAST")
inline fun <T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, R> combine(
    flow1: Flow<T1>,
    flow2: Flow<T2>,
    flow3: Flow<T3>,
    flow4: Flow<T4>,
    flow5: Flow<T5>,
    flow6: Flow<T6>,
    flow7: Flow<T7>,
    flow8: Flow<T8>,
    flow9: Flow<T9>,
    flow10: Flow<T10>,
    flow11: Flow<T11>,
    crossinline transform: suspend (T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11) -> R
): Flow<R> {
    return combine(
        flow1, flow2, flow3, flow4, flow5, flow6, flow7, flow8, flow9, flow10, flow11
    ) { args: Array<*> ->
        transform(
            args[0] as T1,
            args[1] as T2,
            args[2] as T3,
            args[3] as T4,
            args[4] as T5,
            args[5] as T6,
            args[6] as T7,
            args[7] as T8,
            args[8] as T9,
            args[9] as T10,
            args[10] as T11
        )
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/coroutine/MutableTransitionStateFlow.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 一个扩展型的状态容器，用于在状态更新时同时提供旧值与新值
 * @param initial 初始状态，允许为 `null`，以便在初始化阶段逐步构建状态
 */
class MutableTransitionStateFlow<T>(initial: T?) {
    /**
     * 表示一次状态变化（旧值 → 新值）
     */
    data class Transition<T>(
        val old: T?,
        val new: T
    )

    private val internal = MutableStateFlow(initial)
    private var lastValue: T? = initial

    val value
        get () = internal.value

    /**
     * 面向 UI 层暴露的状态流
     */
    val stateFlow: StateFlow<T?> = internal.asStateFlow()

    /**
     * 状态变化流，包含旧值与新值，
     * 每当调用 [set] 时，都会向该流发送一个 [Transition] 对象
     */
    val changes: Flow<Transition<T>> = internal
        .filterNotNull()
        .map { new ->
            val transition = Transition(lastValue, new)
            lastValue = new
            transition
        }

    /**
     * 设置新的状态值
     * @param value 新的状态值
     */
    fun set(value: T) {
        internal.value = value
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/coroutine/TaskFlowType.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

/**
 * 任务流类型，用于任务流注册表中的身份标识，以及任务流之间的互斥判断
 * @param exclusiveWithSelf 该类型的任务流是否与同类型的其他任务流互斥
 */
enum class TaskFlowType(
    val exclusiveWithSelf: Boolean = false
) {
    /** 安装游戏 */
    GAME_INSTALL(exclusiveWithSelf = true),
    /** 启动游戏 */
    GAME_LAUNCH(exclusiveWithSelf = true),
    /** 导出整合包 */
    PACK_EXPORT(exclusiveWithSelf = true),
    /** 清理游戏资源文件 */
    ASSET_CLEANUP(exclusiveWithSelf = true),
    /** 更新模组 */
    MOD_UPDATE(exclusiveWithSelf = true);

    /**
     * 判断本任务类型是否与 [other] 任务类型互斥：
     * 1. 双方都在互斥池中：与池内其他任何任务类型互斥
     * 2. 同类型且 [exclusiveWithSelf] 为 true：与自己互斥
     */
    fun conflictsWith(other: TaskFlowType): Boolean {
        if (this in MUTUAL_EXCLUSION_POOL && other in MUTUAL_EXCLUSION_POOL) return true
        if (this == other) return exclusiveWithSelf
        return false
    }

    companion object {
        /**
         * 互斥池
         *
         * 池内的任务类型与池内其他任何任务类型互斥
         */
        val MUTUAL_EXCLUSION_POOL: Set<TaskFlowType> = setOf(
            GAME_INSTALL,
            GAME_LAUNCH,
            PACK_EXPORT,
            ASSET_CLEANUP,
            MOD_UPDATE
        )
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/coroutine/TaskStage.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


enum class TaskStage {
    /** 预备 */
    PREPARING,
    /** 运行中 */
    RUNNING,
    /** 已完成 */
    COMPLETED
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/crashlogs/LinkNotFoundException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * API 站点返回的链接不可用、不存在
 */
class LinkNotFoundException : RuntimeException(
    "Unable to find an available link from the data returned by the remote end"
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/logic/FmFilenameException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/** 文件名错误类别 */
enum class FmFilenameError {
    /** 包含非法字符 / 路径穿越序列（如 `..`、开头 `/` 或 `\`） */
    ILLEGAL_CHARACTERS,

    /** 名称过长（超过 255 字符） */
    INVALID_LENGTH,

    /** 以空格开头或结尾 */
    LEADING_OR_TRAILING_SPACE,

    /** 与同目录下已有条目重名 */
    NAME_CONFLICT
}

/**
 * 文件名校验异常
 * @param message 错误描述
 * @param type 错误类别
 * @param invalidLength 非法名称长度（[FmFilenameError.INVALID_LENGTH] 时有效，否则为 -1）
 * @param illegalCharacters 命中的非法字符（[FmFilenameError.ILLEGAL_CHARACTERS] 时有效，否则为 null）
 */
class FmFilenameException(
    message: String,
    val type: FmFilenameError,
    val invalidLength: Int = -1,
    val illegalCharacters: String? = null
) : Exception(message)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/logic/editor/FmTextFormats.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/** 可编辑文件的体积上限，超过则拒绝以文本方式打开 */
const val MAX_EDIT_SIZE: Long = 20L * 1024 * 1024

/**
 * 常见的文本格式扩展名（小写）
 * 覆盖文档、标记、配置文件与常见源代码格式
 */
private val KNOWN_TEXT_EXTENSIONS = setOf(
    // 纯文本 / 文档
    "txt", "text", "md", "markdown", "log", "rtf",
    // 标记 / 序列化
    "json", "yaml", "yml", "toml", "xml", "html", "htm", "css",
    // 配置文件
    "ini", "cfg", "conf", "properties", "env", "editorconfig",
    // 常见源代码
    "js", "mjs", "cjs", "ts", "jsx", "tsx", "kt", "kts", "java",
    "c", "h", "cpp", "hpp", "cc", "cxx", "cs", "py", "sh", "bash",
    "zsh", "bat", "cmd", "ps1", "sql", "gradle", "groovy", "rb",
    "go", "rs", "php", "swift", "scala", "lua", "pl", "r",
    // 数据 / 其他
    "csv", "tsv", "diff", "patch", "gitignore", "gitattributes"
)

/**
 * 判断文件名是否属于已知的常见文本格式
 */
fun isKnownTextFile(name: String): Boolean {
    val ext = name.substringAfterLast('.', "").lowercase()
    return ext.isNotEmpty() && ext in KNOWN_TEXT_EXTENSIONS
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/logic/extract/ArchivePasswordException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 解压过程中检测到压缩包需要密码、或密码错误时抛出的异常
 * @param type 错误类型（需要密码 / 密码错误）
 */
class ArchivePasswordException(
    val type: Type,
    message: String = type.message,
    cause: Throwable? = null
) : Exception(message, cause) {
    /** 密码异常类型 */
    enum class Type(val message: String) {
        /** 压缩包已加密，尚未提供密码 */
        REQUIRED("Archive requires a password"),
        /** 提供的密码错误 */
        WRONG("Archive password is incorrect"),
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/logic/extract/ExtractSpec.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 解压选项。
 * @param independentFolder 是否解压到独立文件夹
 * @param password 解压密码
 */
data class ExtractOptions(
    val independentFolder: Boolean = true,
    val password: String? = null
)

/**
 * 解压结果汇总。
 */
data class ExtractSummary(
    val entryCount: Int
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/logic/task/TaskKind.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/** 任务种类，同一时间仅允许一个任务运行 */
enum class TaskKind {
    LIST,
    SEARCH,
    COPY,
    MOVE,
    DELETE,
    COMPRESS,
    EXTRACT,
    IMPORT,
    TRASH_RESTORE,
    TRASH_PURGE,
    TRASH_CLEAR;

    /** 是否应弹出任务对话框 */
    val shouldShowProgressDialog: Boolean
        get() = this != LIST && this != SEARCH
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/logic/task/TaskManager.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 长任务进度
 */
data class TaskProgress(
    val kind: TaskKind,
    val total: Int = 0,
    val completed: Int = 0,
    val currentName: String? = null,
    val bytesTotal: Long = 0L,
    val bytesDone: Long = 0L,
    val bytesPerSecond: Long = 0L,
    val message: String? = null
) {
    val ratio: Float get() = if (total <= 0) 0f else completed.toFloat() / total
}

/**
 * 任务状态
 */
sealed interface TaskState {
    data object Idle : TaskState
    data class Busy(val kind: TaskKind) : TaskState
}

/**
 * 任务被拒绝的原因
 */
sealed interface TaskReject {
    data object Busy : TaskReject
}

class TaskManager {
    private val mutex = Mutex()
    private val _state = MutableStateFlow<TaskState>(TaskState.Idle)
    val state: StateFlow<TaskState> = _state.asStateFlow()

    private val _progress = MutableStateFlow<TaskProgress?>(null)
    val progress: StateFlow<TaskProgress?> = _progress.asStateFlow()

    @Volatile
    private var currentJob: Job? = null

    /**
     * 尝试运行任务，已有任务进行中时返回 [TaskReject.Busy]
     * @param kind 任务类型
     * @param block 任务体，可在 [TaskProgressScope] 中上报进度
     * @return 任务执行结果
     */
    suspend fun <T> run(
        kind: TaskKind,
        block: suspend TaskProgressScope.() -> T
    ): RunResult<T> {
        if (!mutex.tryLock()) {
            return RunResult.Rejected(TaskReject.Busy)
        }

        try {
            _state.value = TaskState.Busy(kind)
            _progress.value = TaskProgress(kind = kind)
            val scope = TaskProgressScopeImpl(kind, _progress)
            // 使用 coroutineScope + async 创建可独立取消的子任务
            // 任务块强制派发到 Dispatchers.IO，避免阻塞调用线程
            return coroutineScope {
                val deferred = async(Dispatchers.IO) { scope.block() }
                currentJob = deferred
                try {
                    RunResult.Ok(deferred.await())
                } catch (_: CancellationException) {
                    RunResult.Cancelled
                } catch (e: Throwable) {
                    RunResult.Failed(e)
                } finally {
                    currentJob = null
                    _progress.value = null
                    _state.value = TaskState.Idle
                }
            }
        } finally {
            runCatching { mutex.unlock() }
        }
    }

    /**
     * 取消当前正在执行的任务
     */
    fun cancel() {
        runCatching { currentJob?.cancel() }
    }
}

/** [TaskManager.run] 的结果 */
sealed interface RunResult<out T> {
    data class Ok<T>(val value: T) : RunResult<T>
    data class Failed(val error: Throwable) : RunResult<Nothing>
    data object Cancelled : RunResult<Nothing>
    data class Rejected(val reason: TaskReject) : RunResult<Nothing>
}

/** 任务进度上报接口 */
interface TaskProgressScope {
    val kind: TaskKind

    /** 整体进度更新 */
    fun report(
        total: Int? = null,
        completed: Int? = null,
        currentName: String? = null,
        bytesTotal: Long? = null,
        bytesDone: Long? = null,
        bytesPerSecond: Long? = null,
        message: String? = null
    )
}

private class TaskProgressScopeImpl(
    override val kind: TaskKind,
    private val flow: MutableStateFlow<TaskProgress?>
) : TaskProgressScope {
    override fun report(
        total: Int?,
        completed: Int?,
        currentName: String?,
        bytesTotal: Long?,
        bytesDone: Long?,
        bytesPerSecond: Long?,
        message: String?
    ) {
        val cur = flow.value ?: TaskProgress(kind = kind)
        flow.value = cur.copy(
            total = total ?: cur.total,
            completed = completed ?: cur.completed,
            currentName = currentName ?: cur.currentName,
            bytesTotal = bytesTotal ?: cur.bytesTotal,
            bytesDone = bytesDone ?: cur.bytesDone,
            bytesPerSecond = bytesPerSecond ?: cur.bytesPerSecond,
            message = message ?: cur.message
        )
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/ui/components/FmCardPosition.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 卡片在列表组中的方位，记录四个角各自使用大圆角还是小圆角
 */
@ConsistentCopyVisibility
data class FmCardPosition private constructor(
    val outerTopStart: Boolean,
    val outerTopEnd: Boolean,
    val outerBottomStart: Boolean,
    val outerBottomEnd: Boolean
) {
    companion object {
        /**
         * 四角均为大圆角，用于独立卡片
         */
        val Single = FmCardPosition(
            outerTopStart = true,
            outerTopEnd = true,
            outerBottomStart = true,
            outerBottomEnd = true
        )

        /**
         * 根据条目在列表组中的位置推导方位
         * @param index 条目下标
         * @param count 组内条目总数
         * @param columns 列数，单列列表使用默认值
         */
        fun of(index: Int, count: Int, columns: Int = 1): FmCardPosition {
            if (count <= 1) return Single
            val cols = columns.coerceAtLeast(1)
            // 网格只有一行时，条目的上下边缘与组端暴露，邻接边使用小圆角
            if (count <= cols) {
                val start = index == 0
                val end = index == count - 1
                return FmCardPosition(
                    outerTopStart = start,
                    outerTopEnd = end,
                    outerBottomStart = start,
                    outerBottomEnd = end
                )
            }
            val row = index / cols
            val col = index % cols
            val lastRow = (count - 1) / cols
            val lastCol = (count - 1) % cols

            val top = row == 0
            val start = col == 0
            // 末行未占满时，由组内最后一个条目收拢右边缘
            val end = col == cols - 1 || (row == lastRow && col == lastCol)
            // 末行未占满时，超出末行占有列的条目底部暴露在组边缘
            val bottom = row == lastRow || (row == lastRow - 1 && col > lastCol)

            // 角只有在其相邻的两条边都暴露在组边缘时才使用大圆角
            return FmCardPosition(
                outerTopStart = top && start,
                outerTopEnd = top && end,
                outerBottomStart = bottom && start,
                outerBottomEnd = bottom && end
            )
        }
    }
}

/**
 * 根据卡片方位组合四个角的圆角
 */
@Composable
fun rememberFmCardShape(
    position: FmCardPosition,
    outerShape: Dp = 28.dp,
    innerShape: Dp = 4.dp
): Shape {
    return remember(position, outerShape, innerShape) {
        RoundedCornerShape(
            topStart = if (position.outerTopStart) outerShape else innerShape,
            topEnd = if (position.outerTopEnd) outerShape else innerShape,
            bottomStart = if (position.outerBottomStart) outerShape else innerShape,
            bottomEnd = if (position.outerBottomEnd) outerShape else innerShape
        )
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/ui/components/FmNavBars.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/** 竖屏布局的底部导航栏 */
@Composable
fun FmBottomBar(
    multiSelect: Boolean,
    canBack: Boolean,
    canForward: Boolean,
    canParent: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onNew: () -> Unit,
    onParent: () -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onRangeSelectHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = fmCardColor(),
        contentColor = fmOnCardColor(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            if (multiSelect) {
                IconButton(onClick = onSelectAll) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_select_all),
                        contentDescription = stringResource(Res.string.fm_select_all)
                    )
                }
                IconButton(onClick = onClearSelection) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_deselect),
                        contentDescription = stringResource(Res.string.fm_clear_selection)
                    )
                }
                IconButton(onClick = onRangeSelectHelp) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_swipe),
                        contentDescription = stringResource(Res.string.fm_range_select_help)
                    )
                }
            } else {
                IconButton(onClick = onBack, enabled = canBack) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_keyboard_arrow_left),
                        contentDescription = stringResource(Res.string.fm_nav_back)
                    )
                }
                IconButton(onClick = onForward, enabled = canForward) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_keyboard_arrow_right),
                        contentDescription = stringResource(Res.string.fm_nav_forward)
                    )
                }
                IconButton(onClick = onNew) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_add),
                        contentDescription = stringResource(Res.string.control_editor_layers_create)
                    )
                }
                IconButton(onClick = onParent, enabled = canParent) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_upward),
                        contentDescription = stringResource(Res.string.fm_nav_parent)
                    )
                }
            }
        }
    }
}

/** 横屏布局的侧边导航栏 */
@Composable
fun FmNavRail(
    multiSelect: Boolean,
    canBack: Boolean,
    canForward: Boolean,
    canParent: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onNew: () -> Unit,
    onParent: () -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onRangeSelectHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listScroll = rememberScrollState()
    Column(
        modifier
            .fillMaxHeight()
            .padding(vertical = 8.dp)
            .verticalScroll(listScroll),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (multiSelect) {
            RailItem(
                icon = painterResource(Res.drawable.ic_select_all),
                labelRes = Res.string.fm_select_all,
                onClick = onSelectAll
            )
            RailItem(
                icon = painterResource(Res.drawable.ic_deselect),
                labelRes = Res.string.fm_clear_selection,
                onClick = onClearSelection
            )
            RailItem(
                icon = painterResource(Res.drawable.ic_swipe),
                labelRes = Res.string.fm_range_select_help,
                onClick = onRangeSelectHelp
            )
        } else {
            RailItem(
                icon = painterResource(Res.drawable.ic_keyboard_arrow_up),
                labelRes = Res.string.fm_nav_back,
                onClick = onBack,
                enabled = canBack
            )
            RailItem(
                icon = painterResource(Res.drawable.ic_keyboard_arrow_down),
                labelRes = Res.string.fm_nav_forward,
                onClick = onForward,
                enabled = canForward
            )
            RailItem(
                icon = painterResource(Res.drawable.ic_add),
                labelRes = Res.string.control_editor_layers_create,
                onClick = onNew
            )
            RailItem(
                icon = painterResource(Res.drawable.ic_arrow_back),
                labelRes = Res.string.fm_nav_parent,
                onClick = onParent,
                enabled = canParent
            )
        }
    }
}

@Composable
private fun RailItem(
    icon: Painter,
    labelRes: StringResource,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    NavigationRailItem(
        selected = false,
        enabled = enabled,
        onClick = onClick,
        icon = {
            Icon(icon, contentDescription = null)
        },
        label = {
            Text(stringResource(labelRes))
        }
    )
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/ui/components/FmSharedComponents.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 属性-值 行布局 */
@Composable
fun PropertyRow(
    labelRes: StringResource,
    value: String
) {
    Row(
        modifier = Modifier.padding(vertical = 6.dp)
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyMedium,
            color = fmSecondaryTextColor(),
            modifier = Modifier.width(96.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/ui/components/FmSwipeTrigger.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 横向滑动触发手势的状态，记录拖动偏移以联动条目的视觉效果
 * @param triggerPx 触发距离（px）
 */
@Stable
class FmSwipeTriggerState(
    val triggerPx: Float
) {
    val offsetX = Animatable(0f)
    /** 是否正处于拖动手势中，回弹动画结束后复位 */
    var isDragging by mutableStateOf(false)
    /** 当前拖动偏移相对触发距离的比例，随拖动与回弹实时变化，范围 0..1 */
    val dragFraction: Float
        get() = (abs(offsetX.value) / triggerPx).coerceIn(0f, 1f)
}

/** 创建横向滑动触发手势的状态 */
@Composable
fun rememberFmSwipeTriggerState(triggerDistanceDp: Float = 80f): FmSwipeTriggerState {
    val triggerPx = with(LocalDensity.current) { triggerDistanceDp.dp.toPx() }
    return remember(triggerPx) { FmSwipeTriggerState(triggerPx) }
}

/** 为条目添加横向滑动触发手势 */
fun Modifier.fmSwipeTrigger(
    state: FmSwipeTriggerState,
    triggerable: Boolean,
    onTriggered: () -> Unit
): Modifier = composed {
    val maxDragPx = state.triggerPx * 1.5f
    val scope = rememberCoroutineScope()

    this
        .offset { IntOffset(state.offsetX.value.roundToInt(), 0) }
        .pointerInput(state, triggerable) {
            detectHorizontalDragGestures(
                onDragStart = {
                    state.isDragging = true
                    scope.launch { state.offsetX.snapTo(0f) }
                },
                onHorizontalDrag = { _, delta ->
                    scope.launch {
                        val next = (state.offsetX.value + delta).coerceIn(-maxDragPx, maxDragPx)
                        state.offsetX.snapTo(next)
                    }
                },
                onDragEnd = {
                    val reached = abs(state.offsetX.value) >= state.triggerPx
                    scope.launch {
                        if (reached && triggerable) onTriggered()
                        state.offsetX.animateTo(0f, tween(FmAnimations.SWIPE_BACK_MS))
                        state.isDragging = false
                    }
                },
                onDragCancel = {
                    scope.launch {
                        state.offsetX.animateTo(0f, tween(FmAnimations.SWIPE_BACK_MS))
                        state.isDragging = false
                    }
                }
            )
        }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/filemanager/ui/theme/FmPalette.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



@Composable
fun fmBackgroundColor(): Color = MaterialTheme.colorScheme.surfaceContainer
@Composable
fun fmOnBackgroundColor(): Color = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun fmCardColor(): Color = MaterialTheme.colorScheme.surfaceBright
@Composable
fun fmOnCardColor(): Color = MaterialTheme.colorScheme.onSurface

@Composable
fun fmSecondaryTextColor(): Color = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun fmErrorColor(): Color = MaterialTheme.colorScheme.error

@Composable
fun fmSelectionColor(): Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)

@Composable
fun fmTopbarColors(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.Transparent,
    scrolledContainerColor = Color.Transparent,
    navigationIconContentColor = fmOnBackgroundColor(),
    titleContentColor = fmOnBackgroundColor(),
    actionIconContentColor = fmOnBackgroundColor(),
)

object FmAnimations {
    /** 滑动触发回弹动画时长（ms） */
    const val SWIPE_BACK_MS = 220
    /** 定位高亮闪烁停留时长（ms） */
    const val LOCATE_HIGHLIGHT_MS = 1400L
    /** 内容切换淡出时长（ms） */
    const val FADE_OUT_MS = 120
    /** 内容切换淡入时长（ms） */
    const val FADE_IN_MS = 180
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/account/LoginError.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 账号登录失败的结构化报告。
 */
sealed interface LoginError {
    val stage: LoginStage

    /**
     * 认证服务明确返回的 HTTP 错误，包含失败阶段、状态码和服务端响应。
     *
     * 只有资料明确支持的错误码才会映射为特定原因，不能仅凭状态码推测账号或网络状态。
     * 参考：[Microsoft authentication](https://minecraft.wiki/w/Microsoft_authentication)、
     * [Mojang API](https://minecraft.wiki/w/Mojang_API)、
     * [Yggdrasil](https://minecraft.wiki/w/Yggdrasil)。
     */
    data class Api(
        override val stage: LoginStage,
        val httpStatus: Int,
        val response: LoginApiError
    ) : LoginError {
        val reason: LoginFailureReason
            get() = resolveLoginFailureReason(stage, httpStatus, response)
    }

    /**
     * 本地保存的登录凭据已被服务端拒绝，无法通过刷新恢复，必须重新登录。
     *
     * Microsoft OAuth 刷新流程中的 `invalid_grant` 属于此类。
     */
    data class CredentialsExpired(
        override val stage: LoginStage,
        val response: LoginApiError? = null
    ) : LoginError

    /**
     * Minecraft 所有权检查未发现游戏许可。
     *
     * 对应所有权接口返回空 `items` 的情况，不等同于令牌无效或档案尚未创建。
     * 参考：[Checking game ownership](https://minecraft.wiki/w/Microsoft_authentication#Checking_game_ownership)。
     */
    data class GameNotOwned(
        override val stage: LoginStage = LoginStage.MINECRAFT_ENTITLEMENTS
    ) : LoginError

    /**
     * 请求未能取得有效 HTTP 响应的本地网络错误，例如超时、域名解析失败或连接失败。
     *
     * 与 [Api] 分开建模，避免把服务端明确拒绝误报为网络故障。
     */
    data class Network(
        override val stage: LoginStage = LoginStage.UNKNOWN,
        val kind: Kind
    ) : LoginError {
        enum class Kind {
            TIMEOUT,
            HOST_NOT_FOUND,
            CONNECTION_FAILED
        }
    }

    /**
     * 启动器生成的安全本地提示，例如认证服务器未设置或找不到匹配角色。
     *
     * [message] 必须来自可信的本地资源，不能填入原始异常或凭据。
     */
    data class Local(
        override val stage: LoginStage = LoginStage.UNKNOWN,
        val message: String
    ) : LoginError

    /**
     * 未分类的本地异常。
     *
     * 原始异常只写入日志，UI 使用通用本地化提示，避免泄漏响应片段或敏感参数。
     */
    data class Unexpected(
        override val stage: LoginStage = LoginStage.UNKNOWN
    ) : LoginError
}

enum class LoginStage {
    MICROSOFT_DEVICE_CODE,
    MICROSOFT_TOKEN,
    XBOX_LIVE,
    XBOX_SECURITY_TOKEN,
    MINECRAFT_LOGIN,
    MINECRAFT_ENTITLEMENTS,
    MINECRAFT_PROFILE,
    AUTH_SERVER_AUTHENTICATE,
    AUTH_SERVER_REFRESH,
    AUTH_SERVER_VALIDATE,
    UNKNOWN
}

/**
 * 从认证服务响应中按白名单提取的可展示信息，不包含完整响应体或登录凭据。
 *
 * `code` 对应 `error` 或 XSTS `XErr`，`message` 对应 `errorMessage`、
 * `error_description` 或 `Message`；其余字段用于说明原因和辅助官方支持诊断。
 * 字段定义参考：[Mojang API](https://minecraft.wiki/w/Mojang_API)、
 * [Yggdrasil](https://minecraft.wiki/w/Yggdrasil)、
 * [Microsoft 设备码流程](https://learn.microsoft.com/en-us/entra/identity-platform/v2-oauth2-device-code)。
 */
data class LoginApiError(
    val code: String? = null,
    val message: String? = null,
    val cause: String? = null,
    val path: String? = null,
    val detailReason: String? = null,
    val redirect: String? = null,
    val identity: String? = null,
    val suberror: String? = null,
    val errorCodes: List<String> = emptyList(),
    val timestamp: String? = null,
    val traceId: String? = null,
    val correlationId: String? = null,
    val errorUri: String? = null
)

/**
 * 有明确协议依据、可以本地化展示的错误原因；[UNKNOWN] 表示不作额外推测。
 */
enum class LoginFailureReason {
    XBOX_BANNED,
    XBOX_RESTRICTED,
    XBOX_PROFILE_MISSING,
    XBOX_TERMS_NOT_ACCEPTED,
    XBOX_REGION_UNAVAILABLE,
    XBOX_ADULT_VERIFICATION_REQUIRED,
    XBOX_CHILD_ACCOUNT,
    MICROSOFT_AUTHORIZATION_DECLINED,
    MICROSOFT_DEVICE_CODE_INVALID,
    MICROSOFT_DEVICE_CODE_EXPIRED,
    MICROSOFT_CREDENTIALS_EXPIRED,
    MINECRAFT_ACCOUNT_SUSPENDED,
    MINECRAFT_PROFILE_NOT_FOUND,
    YGGDRASIL_ACCOUNT_MIGRATED,
    YGGDRASIL_INVALID_CREDENTIALS,
    YGGDRASIL_INVALID_TOKEN,
    YGGDRASIL_LEGACY_ACCOUNT_WITHOUT_GAME,
    RATE_LIMITED,
    UNKNOWN
}

/**
 * 在请求层与 UI 之间传递 [LoginError] 的异常载体，调用方应读取 [error] 而不是展示异常消息。
 */
class AccountLoginException(
    val error: LoginError,
    cause: Throwable? = null
) : RuntimeException(error.toString(), cause)

internal fun resolveLoginFailureReason(
    stage: LoginStage,
    httpStatus: Int,
    response: LoginApiError
): LoginFailureReason {
    if (stage == LoginStage.XBOX_SECURITY_TOKEN) {
        when (response.code) {
            "2148916227" -> return LoginFailureReason.XBOX_BANNED
            "2148916229" -> return LoginFailureReason.XBOX_RESTRICTED
            "2148916233" -> return LoginFailureReason.XBOX_PROFILE_MISSING
            "2148916234" -> return LoginFailureReason.XBOX_TERMS_NOT_ACCEPTED
            "2148916235" -> return LoginFailureReason.XBOX_REGION_UNAVAILABLE
            "2148916236", "2148916237" -> return LoginFailureReason.XBOX_ADULT_VERIFICATION_REQUIRED
            "2148916238" -> return LoginFailureReason.XBOX_CHILD_ACCOUNT
        }
    }

    if (response.detailReason == "ACCOUNT_SUSPENDED") {
        return LoginFailureReason.MINECRAFT_ACCOUNT_SUSPENDED
    }

    if (stage == LoginStage.MICROSOFT_TOKEN) {
        when (response.code) {
            "authorization_declined" -> return LoginFailureReason.MICROSOFT_AUTHORIZATION_DECLINED
            "bad_verification_code" -> return LoginFailureReason.MICROSOFT_DEVICE_CODE_INVALID
            "expired_token" -> return LoginFailureReason.MICROSOFT_DEVICE_CODE_EXPIRED
            "invalid_grant" -> return LoginFailureReason.MICROSOFT_CREDENTIALS_EXPIRED
        }
    }

    if (stage.isYggdrasil()) {
        val message = response.message.orEmpty()
        when {
            response.code == "GoneException" ||
                    response.cause == "UserMigratedException" ||
                    message == "Migrated" -> return LoginFailureReason.YGGDRASIL_ACCOUNT_MIGRATED
            response.cause == "TooManyRequestsException" ||
                    message.startsWith("Invalid token") -> return LoginFailureReason.YGGDRASIL_INVALID_TOKEN
            message == "Invalid credentials. Invalid username or password." ->
                return LoginFailureReason.YGGDRASIL_INVALID_CREDENTIALS
            message.contains("Legacy account is non-premium account") ->
                return LoginFailureReason.YGGDRASIL_LEGACY_ACCOUNT_WITHOUT_GAME
        }
    }

    if (stage == LoginStage.MINECRAFT_PROFILE && httpStatus == 404) {
        return LoginFailureReason.MINECRAFT_PROFILE_NOT_FOUND
    }
    if (httpStatus == 429) return LoginFailureReason.RATE_LIMITED
    return LoginFailureReason.UNKNOWN
}

private fun LoginStage.isYggdrasil(): Boolean = this == LoginStage.AUTH_SERVER_AUTHENTICATE ||
        this == LoginStage.AUTH_SERVER_REFRESH ||
        this == LoginStage.AUTH_SERVER_VALIDATE

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/account/auth_server/ResponseException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


class ResponseException(
    val responseMessage: String,
    val statusCode: Int? = null
) : RuntimeException(
    responseMessage
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/account/microsoft/AsyncStatus.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


enum class AsyncStatus {
    GETTING_ACCESS_TOKEN,
    GETTING_XBL_TOKEN,
    GETTING_XSTS_TOKEN,
    AUTHENTICATE_MINECRAFT,
    VERIFY_GAME_OWNERSHIP,
    GETTING_PLAYER_PROFILE
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/account/microsoft/AuthType.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


enum class AuthType {
    Access, Refresh
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/account/wardrobe/shared/WardrobeApplyModels.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/** 应用及本地镜像同步的状态。 */
enum class WardrobeApplyStatus {
    /** 已应用，相关本地状态已更新。 */
    APPLIED,
    /** 远端已应用，但本地在线快照尚未同步确认。 */
    REMOTE_APPLIED_LOCAL_SYNC_PENDING
}

/** 应用结果，远端成功与本地同步失败可同时存在。 */
data class WardrobeApplyResult(
    val status: WardrobeApplyStatus,
    /** 非致命或本地同步阶段的错误；无附加错误时为 null。 */
    val error: Throwable? = null
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/account/wardrobe/skin/SkinType.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


enum class SkinType {
    /** 尺寸不合法 */
    Invalid,
    /** 双层皮肤 */
    DualLayer,
    /** 单层皮肤（旧版） */
    Classic
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/addons/mirror/_MirrorPreferences.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 设置折算后的镜像使用策略 */
enum class MirrorPriority {
    /** 只使用官方源 */
    OFFICIAL,
    /** 镜像在前、官方在后 */
    MIRROR_FIRST
}

/**
 * 把三档设置折算成镜像使用策略
 * 自动档依据是否中国大陆静态判定，失败换源由下载引擎在运行时自适应，无需网络探测。
 */
fun resolveMirrorPriority(source: MirrorSourceType, mainland: Boolean): MirrorPriority =
    when {
        source == MirrorSourceType.OFFICIAL -> MirrorPriority.OFFICIAL
        source == MirrorSourceType.MIRROR -> MirrorPriority.MIRROR_FIRST
        mainland -> MirrorPriority.MIRROR_FIRST
        else -> MirrorPriority.OFFICIAL
    }

/** 按生效策略产出候选列表；官方档不注入镜像，镜像链接不存在时仅保留官方源 */
fun orderCandidates(official: String, mirror: String?, priority: MirrorPriority): List<String> =
    when (priority) {
        MirrorPriority.OFFICIAL -> listOfNotNull(official)
        MirrorPriority.MIRROR_FIRST -> listOfNotNull(mirror, official)
    }

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/addons/modloader/AddonVersion.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


abstract class AddonVersion(
    /** Minecraft 版本 */
    open val inherit: String
) {
    /**
     * 获取该组件的版本号
     */
    abstract fun getAddonVersion(): String

    /**
     * 检查组件的版本号是否符合要求
     */
    abstract fun isVersion(versionString: String): Boolean
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/addons/modloader/ModLoader.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 模组加载器/模组类别枚举
 * @param isLoader 该类别是一个模组加载器
 * @param isApiMod 该类别是一个 API 模组
 * @param autoDownloadable 该模组加载器是启动器支持自动安装的加载器
 */
enum class ModLoader(
    val displayName: String,
    val isLoader: Boolean = true,
    val isApiMod: Boolean = false,
    val autoDownloadable: Boolean = true
) {
    UNKNOWN(displayName = "", isLoader = false, autoDownloadable = false),
    OPTIFINE(displayName = "OptiFine", isLoader = false, autoDownloadable = false),
    FORGE(displayName = "Forge"),
    NEOFORGE(displayName = "NeoForge"),

    FABRIC(displayName = "Fabric"),
    FABRIC_API(displayName = "Fabric API", isLoader = false, isApiMod = true, autoDownloadable = false),

    LEGACY_FABRIC(displayName = "Legacy Fabric"),
    LEGACY_FABRIC_API(displayName = "Legacy Fabric API", isLoader = false, isApiMod = true, autoDownloadable = false),

    BABRIC(displayName = "Babric", autoDownloadable = false),
    BABRIC_API(displayName = "Babric API", isLoader = false, isApiMod = true, autoDownloadable = false),

    QUILT(displayName = "Quilt"),
    QUILT_API(displayName = "Quilted Fabric API", isLoader = false, isApiMod = true, autoDownloadable = false),

    LITE_LOADER(displayName = "LiteLoader", autoDownloadable = false),

    PACK(displayName = "Pack", isLoader = false, autoDownloadable = false)
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/addons/modloader/fabriclike/FabricLikeVersion.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



abstract class FabricLikeVersion(
    /** Minecraft 版本 */
    inherit: String,
    /** 加载器名称 */
    val loaderName: String,
    /** 加载器版本 */
    val version: String,
    /** 版本状态: true 为稳定版 (Quilt忽略此值) */
    val stable: Boolean = true
) : AddonVersion(
    inherit = inherit
) {
    abstract val loaderUrl: String

    /**
     * 获取对应版本的版本 Json 下载地址
     */
    val loaderJsonUrl: String =
        "$loaderUrl/${
            inherit.replace("∞", "infinite")
        }/$version/profile/json"

    override fun getAddonVersion(): String = this.version

    override fun isVersion(versionString: String): Boolean {
        return this.version == versionString
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/addons/modloader/optifine/OptiFineVersion.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



class OptiFineVersion(
    /** 显示名称 */
    val displayName: String,
    /** 文件名称 */
    val fileName: String,
    /** 版本名称 */
    val version: String,
    /** Minecraft 版本 */
    inherit: String,
    /** 发布时间，格式为“yyyy/mm/dd” */
    val releaseDate: String,
    /** 最低需求 Forge 版本：null 为不兼容，空字符串为无限制 */
    val forgeVersion: String?,
    /** 是否为预览版本 */
    val isPreview: Boolean
) : AddonVersion(
    inherit = inherit
) {
    /**
     * OptiFine_1.10.2_HD_U_C1 -> C1
     * 1.20.6 J1 pre18 -> J1 pre18
     */
    val realVersion: String
        get() = displayName.removePrefix(inherit).trim()

    override fun getAddonVersion(): String = this.version

    override fun isVersion(versionString: String): Boolean {
        return this.version == versionString
    }

    /**
     * 从 OptiFine 文件名解析出 Maven 版本号
     * OptiFine_1.10.2_HD_U_C1.jar -> 1.10.2_HD_U_C1
     */
    fun mavenVersion(): String {
        return fileName
            .removePrefix("preview_")
            .removePrefix("OptiFine_")
            .removeSuffix(".jar")
    }

    /**
     * 判断是否与已安装信息匹配，兼容以下几种来源：
     * 规范版本串（launchFor 元数据）、Maven 坐标版本（外来安装的 libraries 识别）、旧版元数据的短版本串
     */
    fun matchesInstalledVersion(installedVersion: String): Boolean {
        return installedVersion == version
                || installedVersion == mavenVersion()
                || installedVersion == realVersion
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/download/addon/platform/UnsupportedClassesException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 不受支持的项目类别
 */
class UnsupportedClassesException(classes: Any?): IllegalArgumentException("Unsupported classes: $classes")

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/download/game/optifine/CantFetchingOptiFineUrlException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


class CantFetchingOptiFineUrlException : RuntimeException("Can't fetch OptiFine download url!")

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/download/game/optifine/OptiFineForge17IncompatibleException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * OptiFine 与 Forge 1.17+ 不兼容时抛出（需要 H1 Pre2 之后的 OptiFine）
 */
class OptiFineForge17IncompatibleException(
    /** 当前 OptiFine 的构建号（buildof.txt） */
    val buildof: String
) : RuntimeException(
    "OptiFine (build $buildof) is incompatible with Forge 1.17+, " +
            "OptiFine H1 Pre2 (20210924-190833) or newer is required"
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/download/jvm_server/JvmCrashException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


class JvmCrashException(val code: Int) : RuntimeException("During installation, the JVM exited with exception code $code.")

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/download/modpack/install/PackNotSupportedException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

/**
 * 整合包不受支持，无法导入时，抛出这个异常
 * @param reason 不受支持的原因
 */
class PackNotSupportedException(
    val reason: UnsupportedPackReason
) : RuntimeException(
    reason.reasonText
)

/**
 * 导致启动器判断整合包不受支持的原因
 */
enum class UnsupportedPackReason(
    val reasonText: String
) {
    /**
     * 压缩包损坏或解压失败
     */
    CorruptedArchive("The archive is corrupted or failed to extract."),

    /**
     * 不支持的整合包格式
     */
    UnsupportedFormat("The modpack format is not supported.")
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/download/modpack/install/UsingMobileDataException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 用户拒绝使用移动网络安装整合包
 */
class UsingMobileDataException: RuntimeException(
    "Users do not want to install the modpack using mobile data."
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/download/modpack/platform/PackManifest.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 整合包通用清单接口
 */
interface PackManifest

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/launch/handler/HandlerType.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


enum class HandlerType {
    GAME, JVM
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/plugin/ApkPlugin.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 启用其已识别到的软件插件
 * @param packageName 包名
 * @param appName 软件名称
 * @param appVersion 应用版本
 */
open class ApkPlugin(
    val packageName: String,
    val appName: String,
    val appVersion: String
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/plugin/Plugin.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


interface Plugin {
    fun getIdentifier(): String
    fun getNativeLibPath(): String
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/plugin/driver/Driver.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 内置 Turnip 的驱动库文件名 */
const val DEFAULT_DRIVER_LIB = "libvulkan_freedreno.so"

/**
 * 驱动适配的 GPU 家族，原生侧据此门控自定义驱动加载
 */
enum class DriverGpu(val id: String) {
    ADRENO("adreno"),
    MALI("mali"),
    ANY("any");

    companion object {
        /** 插件未声明或声明了无法识别的家族时按 Adreno 处理 */
        fun fromMeta(value: String?): DriverGpu {
            val id = value?.trim()?.lowercase()
            return entries.find { it.id == id } ?: ADRENO
        }
    }
}

class Driver(
    val id: String,
    appName: String,
    appVersion: String,
    val name: String,
    val summary: String? = null,
    val path: String,
    val isLauncher: Boolean,
    /** 驱动库文件名 */
    val lib: String = DEFAULT_DRIVER_LIB,
    /** 适配的 GPU 家族，与设备不匹配时原生侧回落到系统驱动 */
    val gpu: DriverGpu = DriverGpu.ADRENO,
): ApkPlugin(
    packageName = id,
    appName = appName,
    appVersion = appVersion
), Plugin {
    override fun getIdentifier(): String = id
    override fun getNativeLibPath(): String = path
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/plugin/natives/NativePlugin.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



class NativePlugin(
    packageName: String,
    appName: String,
    appVersion: String,
    val displayName: String,
    val minMCVer: String? = null,
    val maxMCVer: String? = null,
    val path: String,
    val envList: List<String>
): ApkPlugin(
    packageName = packageName,
    appName = appName,
    appVersion = appVersion
), Plugin {
    override fun getIdentifier(): String = packageName
    override fun getNativeLibPath(): String = path
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/renderer/RenderersList.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * @param rendererIdentifier 渲染器唯一标识符
 * @param rendererNames 渲染器名称列表
 */
class RenderersList(val rendererIdentifier: List<String>, val rendererNames: List<String>)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/renderer/SimpleRendererInfo.kt =====
/**
 * 简易渲染器信息，仅记录渲染器名称，和是否属于插件
 * @param name 当前游戏使用的渲染器的名称
 * @param isPlugin 当前使用的渲染器是否为插件
 */
class SimpleRendererInfo(
    val name: String,
    val isPlugin: Boolean,
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/version/download/DownloadFailedException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


class DownloadFailedException(
    message: String? = null,
    cause: Throwable? = null
) : RuntimeException(message, cause)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/version/download/DownloadMode.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


enum class DownloadMode {
    DOWNLOAD, VERIFY_AND_REPAIR
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/version/export/PackType.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 打包的类型
 */
enum class PackType(val options: PackEditOptions, val fileSuffix: String) {
    /**
     * MCBBS 导出格式
     */
    MCBBS(
        options = PackEditOptions.Builder()
            .requireAuthor()
            .requireSummary()
            .requireGameArgs()
            .requireJavaArgs()
            .requireWebsiteUrl()
            .requireMinMemory()
            .build(),
        fileSuffix = "zip"
    ),

    /**
     * Modrinth 标准导出格式
     */
    Modrinth(
        options = PackEditOptions.Builder()
            .requireSummary()
            .requirePackModrinth()
            .requirePackCurseForge()
            .build(),
        fileSuffix = "mrpack"
    ),

    CurseForge(
        options = PackEditOptions.Builder()
            .requireAuthor()
            .requirePackCurseForge()
            .requireMinMemory()
            .build(),
        fileSuffix = "zip"
    ),
}

class PackEditOptions private constructor(
    val requireAuthor: Boolean = false,
    val requireSummary: Boolean = false,
    val requireGameArgs: Boolean = false,
    val requireJavaArgs: Boolean = false,
    val requireWebsiteUrl: Boolean = false,
    val requireMinMemory: Boolean = false,
    val requirePackModrinth: Boolean = false,
    val requirePackCurseForge: Boolean = false
) {
    class Builder {
        private var requireAuthor: Boolean = false
        private var requireSummary: Boolean = false
        private var requireGameArgs: Boolean = false
        private var requireJavaArgs: Boolean = false
        private var requireWebsiteUrl: Boolean = false
        private var requireMinMemory: Boolean = false
        private var requirePackModrinth: Boolean = false
        private var requirePackCurseForge: Boolean = false

        fun requireAuthor() = this.also { requireAuthor = true }
        fun requireSummary() = this.also { requireSummary = true }
        fun requireGameArgs() = this.also { requireGameArgs = true }
        fun requireJavaArgs() = this.also { requireJavaArgs = true }
        fun requireWebsiteUrl() = this.also { requireWebsiteUrl = true }
        fun requireMinMemory() = this.also { requireMinMemory = true }
        fun requirePackModrinth() = this.also { requirePackModrinth = true }
        fun requirePackCurseForge() = this.also { requirePackCurseForge = true }

        fun build() = PackEditOptions(
            requireAuthor = requireAuthor,
            requireSummary = requireSummary,
            requireGameArgs = requireGameArgs,
            requireJavaArgs = requireJavaArgs,
            requireWebsiteUrl = requireWebsiteUrl,
            requireMinMemory = requireMinMemory,
            requirePackModrinth = requirePackModrinth,
            requirePackCurseForge = requirePackCurseForge
        )
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/version/export/data/Selected.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


enum class Selected {
    /** 全选 */
    Selected,
    /** 选择部分 */
    Indeterminate,
    /** 不选择 */
    Unselected
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/version/mod/update/_Exceptions.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 等待用户确认模组更新时，如果用户选择取消，则抛出[ModUpdateCancelledException]异常，终止任务
 */
class ModUpdateCancelledException : RuntimeException("Update cancelled by user")

/**
 * 当所有模组都是最新版本，无需更新时抛出[NoModUpdatesAvailableException]
 */
class NoModUpdatesAvailableException : RuntimeException("All mods are already up to date")

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/version/multiplayer/description/ServerDescription.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 服务器描述文本
 */
interface ServerDescription

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/version/saves/Difficulty.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/**
 * @param levelCode 在 level.dat 中存储的值
 */
enum class Difficulty(val levelCode: Int, val nameRes: StringResource) {
    /** 和平 */
    PEACEFUL(0, Res.string.saves_manage_difficulty_peaceful),
    /** 简单 */
    EASY(1, Res.string.saves_manage_difficulty_easy),
    /** 普通 */
    NORMAL(2, Res.string.saves_manage_difficulty_normal),
    /** 困难 */
    HARD(3, Res.string.saves_manage_difficulty_hard)
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/version/saves/GameMode.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/**
 * @param levelCode 在 level.dat 中存储的值
 */
enum class GameMode(val levelCode: Int, val nameRes: StringResource) {
    /** 生存模式 */
    SURVIVAL(0, Res.string.saves_manage_gamemode_survival),
    /** 创造模式 */
    CREATIVE(1, Res.string.saves_manage_gamemode_creative),
    /** 冒险模式 */
    ADVENTURE(2, Res.string.saves_manage_gamemode_adventure),
    /** 旁观模式 */
    SPECTATOR(3, Res.string.saves_manage_gamemode_spectator)
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/note_weaver/ui/WavyMusicSlider.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



@Composable
fun WavyMusicSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    trackHeight: Dp = 6.dp,
    thumbRadius: Dp = 8.dp,
    activeTrackColor: Color = MaterialTheme.colorScheme.primary,
    inactiveTrackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    thumbColor: Color = MaterialTheme.colorScheme.primary,
    waveAmplitudeWhenPlaying: Dp = 3.dp,
    waveLength: Dp = 80.dp,
    waveAnimationDuration: Int = 2000,
    isPlaying: Boolean = true,
    thumbLineHeightWhenInteracting: Dp = 24.dp,
    semanticsLabel: String? = null,
    semanticsProgressStep: Float = 0.01f
) {
    var isInteracting by remember { mutableStateOf(false) }

    val thumbInteractionFraction by animateFloatAsState(
        targetValue = if (isInteracting) 1f else 0f,
        animationSpec = tween(250, easing = FastOutSlowInEasing),
        label = "ThumbInteractionAnim"
    )
    val shouldShowWave = enabled && isPlaying && !isInteracting
    val animatedWaveAmplitude by animateDpAsState(
        targetValue = if (shouldShowWave) waveAmplitudeWhenPlaying else 0.dp,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "WaveAmplitudeAnim"
    )

    val phaseShiftAnim = remember { Animatable(0f) }
    val phaseShift = phaseShiftAnim.value
    LaunchedEffect(shouldShowWave, waveAnimationDuration) {
        if (shouldShowWave && waveAnimationDuration > 0) {
            val fullRotation = (2 * PI).toFloat()
            while (true) {
                val start = (phaseShiftAnim.value % fullRotation).let {
                    if (it < 0f) it + fullRotation else it
                }
                phaseShiftAnim.snapTo(start)
                phaseShiftAnim.animateTo(
                    targetValue = start + fullRotation,
                    animationSpec = tween(waveAnimationDuration, easing = LinearEasing)
                )
            }
        }
    }

    val trackHeightPx = with(LocalDensity.current) { trackHeight.toPx() }
    val thumbRadiusPx = with(LocalDensity.current) { thumbRadius.toPx() }
    val waveAmplitudePx = with(LocalDensity.current) { animatedWaveAmplitude.toPx() }
    val waveLengthPx = with(LocalDensity.current) { waveLength.toPx() }
    val waveFrequency = if (waveLengthPx > 0f) ((2 * PI) / waveLengthPx).toFloat() else 0f
    val thumbLineHeightPx = with(LocalDensity.current) { thumbLineHeightWhenInteracting.toPx() }
    val thumbGapPx = with(LocalDensity.current) { 4.dp.toPx() }
    val wavePath = remember { Path() }
    val sliderVisualHeight = remember(trackHeight, thumbRadius, thumbLineHeightWhenInteracting) {
        max(trackHeight * 2, max(thumbRadius * 2, thumbLineHeightWhenInteracting) + 8.dp)
    }

    val hapticFeedback = LocalHapticFeedback.current
    val clampedValue = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val range = valueRange.endInclusive - valueRange.start
    val normalizedValue = if (range == 0f) {
        0f
    } else {
        ((clampedValue - valueRange.start) / range).coerceIn(0f, 1f)
    }
    val safeSemanticsStep = semanticsProgressStep.coerceIn(0.005f, 0.25f)
    val semanticNormalizedValue = (normalizedValue / safeSemanticsStep).roundToInt() * safeSemanticsStep
    val semanticSliderValue = valueRange.start + semanticNormalizedValue.coerceIn(0f, 1f) * range

    Box(modifier = modifier.clipToBounds()) {
        val lastHapticStep = remember { mutableIntStateOf(-1) }
        val latestOnValueChange by rememberUpdatedState(onValueChange)
        val latestOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(sliderVisualHeight)
                .clearAndSetSemantics {
                    if (!semanticsLabel.isNullOrBlank()) contentDescription = semanticsLabel
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = semanticSliderValue,
                        range = valueRange.start..valueRange.endInclusive,
                        steps = 0
                    )
                    if (enabled) {
                        setProgress { requested ->
                            latestOnValueChange(requested.coerceIn(valueRange.start, valueRange.endInclusive))
                            latestOnValueChangeFinished?.invoke()
                            true
                        }
                    }
                }
                .pointerInput(enabled, valueRange.start, valueRange.endInclusive, thumbRadiusPx) {
                    if (!enabled) return@pointerInput

                    fun dispatchValue(rawX: Float, forceHaptic: Boolean = false) {
                        val trackWidth = (size.width - thumbRadiusPx * 2f).coerceAtLeast(1f)
                        val normalizedNew = ((rawX - thumbRadiusPx) / trackWidth).coerceIn(0f, 1f)
                        val newValue = valueRange.start + normalizedNew * range
                        latestOnValueChange(newValue)

                        val currentStep = (normalizedNew * 50f).roundToInt()
                        if (forceHaptic || currentStep != lastHapticStep.intValue) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            lastHapticStep.intValue = currentStep
                        }
                    }

                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        isInteracting = true
                        down.consume()
                        dispatchValue(down.position.x, forceHaptic = true)
                        var activePointerId = down.id

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val pointerChange = event.changes.firstOrNull { it.id == activePointerId }
                                    ?: event.changes.firstOrNull { it.pressed }
                                        ?.also { activePointerId = it.id }
                                    ?: break
                                pointerChange.consume()
                                if (!pointerChange.pressed) break
                                if (pointerChange.position.x != pointerChange.previousPosition.x) {
                                    dispatchValue(pointerChange.position.x)
                                }
                            }
                        } finally {
                            isInteracting = false
                            latestOnValueChangeFinished?.invoke()
                        }
                    }
                }
        )

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(sliderVisualHeight)
                .drawWithCache {
                    val canvasWidth = size.width
                    val centerY = size.height / 2f
                    val trackStart = thumbRadiusPx
                    val trackEnd = canvasWidth - thumbRadiusPx
                    val trackWidth = (trackEnd - trackStart).coerceAtLeast(0f)

                    onDrawWithContent {
                        val progressEnd = trackStart + trackWidth * normalizedValue
                        if (progressEnd < trackEnd) {
                            drawLine(
                                color = inactiveTrackColor,
                                start = Offset(progressEnd, centerY),
                                end = Offset(trackEnd, centerY),
                                strokeWidth = trackHeightPx,
                                cap = StrokeCap.Round
                            )
                        }

                        if (normalizedValue > 0f) {
                            val activeTrackEnd = progressEnd - thumbGapPx * thumbInteractionFraction
                            if (waveAmplitudePx > 0.01f && waveFrequency > 0f) {
                                wavePath.reset()
                                val waveEnd = activeTrackEnd.coerceAtLeast(trackStart)
                                if (waveEnd > trackStart) {
                                    val periodPx = ((2 * PI) / waveFrequency).toFloat()
                                    val waveStep = (periodPx / 20f)
                                        .coerceAtLeast(1.2f)
                                        .coerceAtMost(trackHeightPx)

                                    fun yAt(x: Float): Float {
                                        val sine = sin(waveFrequency * x + phaseShift)
                                        return (centerY + waveAmplitudePx * sine).coerceIn(
                                            centerY - waveAmplitudePx - trackHeightPx / 2f,
                                            centerY + waveAmplitudePx + trackHeightPx / 2f
                                        )
                                    }

                                    var previousX = trackStart
                                    var previousY = yAt(previousX)
                                    wavePath.moveTo(previousX, previousY)
                                    var x = previousX + waveStep
                                    while (x < waveEnd) {
                                        val y = yAt(x)
                                        wavePath.quadraticTo(
                                            previousX,
                                            previousY,
                                            (previousX + x) * 0.5f,
                                            (previousY + y) * 0.5f
                                        )
                                        previousX = x
                                        previousY = y
                                        x += waveStep
                                    }
                                    wavePath.quadraticTo(previousX, previousY, waveEnd, yAt(waveEnd))
                                    drawPath(
                                        path = wavePath,
                                        color = activeTrackColor,
                                        style = Stroke(
                                            width = trackHeightPx,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round,
                                            miter = 1f
                                        )
                                    )
                                }
                            } else if (activeTrackEnd > trackStart) {
                                drawLine(
                                    color = activeTrackColor,
                                    start = Offset(trackStart, centerY),
                                    end = Offset(activeTrackEnd, centerY),
                                    strokeWidth = trackHeightPx,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        val thumbWidth = lerp(
                            thumbRadiusPx * 2f,
                            trackHeightPx * 1.2f,
                            thumbInteractionFraction
                        )
                        val thumbHeight = lerp(
                            thumbRadiusPx * 2f,
                            thumbLineHeightPx,
                            thumbInteractionFraction
                        )
                        drawRoundRect(
                            color = thumbColor,
                            topLeft = Offset(progressEnd - thumbWidth / 2f, centerY - thumbHeight / 2f),
                            size = Size(thumbWidth, thumbHeight),
                            cornerRadius = CornerRadius(thumbWidth / 2f)
                        )
                    }
                }
        )
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/notification/_NotificationID.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


const val NOTIFICATION_ID_JVM_SERVICE = 1001
const val NOTIFICATION_ID_GAME_SERVICE = 1002
const val NOTIFICATION_ID_VPN_REQUEST_CODE = 1003
const val NOTIFICATION_ID_TASK_SERVICE = 1004

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/setting/enums/ActionMenuSide.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 主界面操作菜单的停泊侧
 */
enum class ActionMenuSide {
    /** 停泊于阅读方向起始侧 */
    START,
    /** 停泊于阅读方向末尾侧 */
    END
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/setting/enums/BackgroundBlur.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 背景内容模糊效果类型
 */
enum class BackgroundBlur {
    /**
     * 背景模糊
     */
    Background,
    /**
     * 前景毛玻璃模糊
     */
    Foreground;

    fun switch(): BackgroundBlur {
        return when (this) {
            Background -> Foreground
            Foreground -> Background
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/setting/enums/FpsDisplayMode.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/**
 * 游戏内帧率的展示模式
 */
enum class FpsDisplayMode(val nameRes: StringResource) {
    NUMBER(Res.string.game_menu_option_fps_display_mode_number),
    CHART(Res.string.game_menu_option_fps_display_mode_chart)
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/setting/enums/GamepadInputMode.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/**
 * 手柄输入模式
 */
enum class GamepadInputMode(val titleRes: StringResource, val summaryRes: StringResource) {
    /**
     * 映射模式：手柄按键/摇杆映射为虚拟键盘鼠标事件（旧版本游戏、无手柄支持的游戏）
     */
    Mapped(
        titleRes = Res.string.settings_gamepad_input_mode_mapped,
        summaryRes = Res.string.settings_gamepad_input_mode_mapped_summary
    ),

    /**
     * SDL 直通模式：手柄输入原样交给 SDL/GLFW gamepad API（Minecraft 26.3+ 原生手柄）
     */
    SdlDirect(
        titleRes = Res.string.settings_gamepad_input_mode_sdl,
        summaryRes = Res.string.settings_gamepad_input_mode_sdl_summary
    )
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/setting/enums/MirrorSourceType.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




enum class MirrorSourceType(val textRes: StringResource) {
    /**
     * 自动选择下载源
     * 依据当前网络环境判定初始偏好，后续由下载引擎按失败情况自适应换源
     */
    AUTO(Res.string.settings_launcher_mirror_auto),

    /**
     * 尽量使用官方源
     */
    OFFICIAL(Res.string.settings_launcher_mirror_official),

    /**
     * 尽量使用镜像源
     */
    MIRROR(Res.string.settings_launcher_mirror_mirror);

    companion object {
        /** 旧版枚举名到现名的映射，读取历史存档设置时兜底 */
        val LEGACY_NAMES: Map<String, MirrorSourceType> = mapOf(
            "OFFICIAL_FIRST" to OFFICIAL,
            "MIRROR_FIRST" to MIRROR
        )
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/setting/enums/MouseControlMode.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/**
 * 鼠标的两种控制模式：
 * SLIDE = “滑动控制”
 * CLICK = “点击控制”
 */
enum class MouseControlMode(val nameRes: StringResource) {
    SLIDE(Res.string.settings_control_mouse_control_mode_slide),
    CLICK(Res.string.settings_control_mouse_control_mode_click)
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/setting/enums/MouseTouchBlockMode.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/**
 * 虚拟鼠标的半屏触摸阻止模式
 */
enum class MouseTouchBlockMode(val nameRes: StringResource) {
    NONE(Res.string.generic_close),
    /** 阻止左半屏的触摸输入 */
    LEFT(Res.string.settings_control_mouse_block_touch_left),
    /** 阻止右半屏的触摸输入 */
    RIGHT(Res.string.settings_control_mouse_block_touch_right)
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/setting/enums/ResolutionRule.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/**
 * 游戏分辨率的计算规则
 */
enum class ResolutionRule(val nameRes: StringResource) {
    /**
     * 基于屏幕真实宽高按百分比缩放
     */
    PERCENTAGE(Res.string.settings_renderer_resolution_rule_percentage),
    /**
     * 精确指定渲染宽高
     */
    CUSTOM(Res.string.generic_custom)
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/sponsor/SponsorPlanEffect.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


enum class SponsorPlanEffect {
    LAPIS,
    RED_CAT_HAT,
    GOLDEN_TOKEN,
    EMERALD;

    companion object {
        private const val LAPIS_PREFIX = "c1e7e62e"
        private const val RED_CAT_HAT_PREFIX = "c3a32536"
        private const val GOLDEN_TOKEN_PREFIX = "c4b309b8"

        fun of(planId: String): SponsorPlanEffect = when {
            planId.startsWith(LAPIS_PREFIX, ignoreCase = true) -> LAPIS
            planId.startsWith(RED_CAT_HAT_PREFIX, ignoreCase = true) -> RED_CAT_HAT
            planId.startsWith(GOLDEN_TOKEN_PREFIX, ignoreCase = true) -> GOLDEN_TOKEN
            else -> EMERALD
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/CutoutBox.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



private object CutoutContentSlot

private object CutoutOverlaySlot

/**
 * 保存上方覆盖组件相对于 [CutoutBox] 的裁切区域。
 * 在 SubcomposeLayout 的测量阶段写入，绘制阶段读取，因此不需要触发重组。
 */
private class CutoutAreaHolder {
    var area: Rect? = null
}

/**
 * 使用上方覆盖组件的边界反向裁切下方内容：
 * 下方内容保留“整体区域 - 圆角矩形区域”的路径。
 */
private class DeferredCutoutShape(
    private val areaHolder: CutoutAreaHolder,
    private val radius: Dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cutout = areaHolder.area ?: return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))

        val radiusPx = with(density) {
            radius.coerceAtLeast(0.dp).toPx()
        }
        val cornerRadius = CornerRadius(
            radiusPx.coerceAtMost(minOf(cutout.width, cutout.height) / 2f)
        )
        val cutoutPath = Path().apply {
            addRoundRect(RoundRect(rect = cutout, cornerRadius = cornerRadius))
        }
        val contentPath = Path().apply {
            addRect(Rect(0f, 0f, size.width, size.height))
            op(this, cutoutPath, PathOperation.Difference)
        }
        return Outline.Generic(contentPath)
    }
}

/**
 * 自动裁切 Box
 *
 * [content] 是下层组件，会被绘制为底层，并根据 [overlay] 的边界裁切出一个圆角缺口；
 * [overlay] 是上层组件，不会被裁切。两者都可以像普通 [Box] 一样在内部使用
 * `Modifier.align`，[overlayAlignment] 则控制整个覆盖层在当前组件中的位置。
 *
 * @param cutoutRadius 裁切缺口的圆角半径。
 */
@Composable
fun CutoutBox(
    modifier: Modifier = Modifier,
    cutoutRadius: Dp = 16.dp,
    overlayAlignment: Alignment = Alignment.TopCenter,
    overlay: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val areaHolder = remember { CutoutAreaHolder() }
    val shape = remember(areaHolder, cutoutRadius) {
        DeferredCutoutShape(areaHolder, cutoutRadius)
    }

    SubcomposeLayout(modifier = modifier) { constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)

        val measuredOverlay = subcompose(CutoutOverlaySlot) {
            Box(content = overlay)
        }.single().measure(looseConstraints)

        val measuredContent = subcompose(CutoutContentSlot) {
            Box(modifier = Modifier.clip(shape = shape), content = content)
        }.single().measure(constraints)

        val width = maxOf(measuredContent.width, measuredOverlay.width)
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = maxOf(measuredContent.height, measuredOverlay.height)
            .coerceIn(constraints.minHeight, constraints.maxHeight)

        val overlayOffset = overlayAlignment.align(
            size = IntSize(measuredOverlay.width, measuredOverlay.height),
            space = IntSize(width, height),
            layoutDirection = layoutDirection
        )

        areaHolder.area = Rect(
            left = overlayOffset.x.toFloat(),
            top = overlayOffset.y.toFloat(),
            right = (overlayOffset.x + measuredOverlay.width).toFloat(),
            bottom = (overlayOffset.y + measuredOverlay.height).toFloat()
        )

        layout(width = width, height = height) {
            measuredContent.place(IntOffset.Zero)
            measuredOverlay.place(x = overlayOffset.x, y = overlayOffset.y)
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/Draggabble.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



@Composable
fun FloatingBall(
    position: Offset,
    onPositionChanged: (Offset) -> Unit,
    modifier: Modifier = Modifier,
    onSavePos: () -> Unit = {},
    onClick: () -> Unit = {},
    alpha: Float = 1f,
    color: Color = Color.Black.copy(alpha = 0.25f),
    contentColor: Color = Color.White.copy(alpha = 0.95f),
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable () -> Unit
) {
    var ballSize by remember { mutableStateOf(IntSize.Zero) }
    val currentPosition by rememberUpdatedState(position)
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnSavePos by rememberUpdatedState(onSavePos)

    var dragging by remember { mutableStateOf(false) }
    var dragPosition by remember { mutableStateOf(Offset.Zero) }

    //在首次启动时，将悬浮球放到屏幕的 TopCenter
    //确保这个行为只触发一次
    var isInitialized by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { isInitialized = true }

    //检查是否是RTL布局，需要做初始位置适配
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    BoxWithConstraints(
        modifier = Modifier
            .alpha(alpha)
            .fillMaxSize()
            .onSizeChanged { size ->
                if (currentPosition != Offset.Zero) {
                    val maxX = (size.width - ballSize.width).toFloat().coerceAtLeast(0f)
                    val maxY = (size.height - ballSize.height).toFloat().coerceAtLeast(0f)

                    val newX = currentPosition.x.coerceIn(0f, maxX)
                    val newY = currentPosition.y.coerceIn(0f, maxY)

                    if (newX != currentPosition.x || newY != currentPosition.y) {
                        onPositionChanged(Offset(newX, newY))
                    }
                }
            }
    ) {
        val parentWidth by rememberUpdatedState(constraints.maxWidth)
        val parentHeight by rememberUpdatedState(constraints.maxHeight)

        Surface(
            modifier = Modifier
                .onSizeChanged { size ->
                    ballSize = size
                    if (isInitialized || currentPosition != Offset.Zero) return@onSizeChanged
                    val x = ((parentWidth - ballSize.width) / 2f) //默认位置 TopCenter
                    val positionX = x.coerceIn(0f, (parentWidth - ballSize.width).toFloat())
                    val positionY = 0f.coerceIn(0f, (parentHeight - ballSize.height).toFloat())
                    onPositionChanged(Offset(positionX, positionY))
                }
                .offset {
                    val renderPosition = if (dragging) dragPosition else currentPosition
                    val maxX = (parentWidth - ballSize.width).coerceAtLeast(0)
                    val maxY = (parentHeight - ballSize.height).coerceAtLeast(0)
                    IntOffset(
                        renderPosition.x.roundToInt().coerceIn(0, maxX),
                        renderPosition.y.roundToInt().coerceIn(0, maxY)
                    )
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)

                        val startPosition = down.position
                        var isDragging = false

                        val clampedX = currentPosition.x
                            .coerceIn(0f, (parentWidth - ballSize.width).toFloat().coerceAtLeast(0f))
                        val clampedY = currentPosition.y
                            .coerceIn(0f, (parentHeight - ballSize.height).toFloat().coerceAtLeast(0f))
                        if (clampedX != currentPosition.x || clampedY != currentPosition.y) {
                            onPositionChanged(Offset(clampedX, clampedY))
                        }

                        //drag 返回 false 表示手势被取消，此时不触发点击与保存
                        val completed = drag(down.id) { change ->
                            val delta = change.positionChange()
                            val distanceFromStart = (change.position - startPosition).getDistance()

                            if (!isDragging && distanceFromStart > viewConfiguration.touchSlop) {
                                //超出了拖动检测距离，说明是真的在进行拖动
                                //标记当前为拖动，避免松开手指后，判定为点击事件
                                isDragging = true
                                dragging = true
                                dragPosition = Offset(clampedX, clampedY)
                            }

                            if (isDragging) { //只有在拖动的情况下，才会变更位置
                                val deltaX = if (isRtl) -delta.x else delta.x
                                val newX = dragPosition.x + deltaX
                                val newY = dragPosition.y + delta.y
                                dragPosition = Offset(
                                    newX.coerceIn(0f, (parentWidth - ballSize.width).toFloat()),
                                    newY.coerceIn(0f, (parentHeight - ballSize.height).toFloat())
                                )
                            }
                            change.consume()
                        }

                        val upConsumed = if (completed) {
                            //复核抬起事件是否已被上层消费
                            awaitPointerEvent(PointerEventPass.Final)
                                .changes.firstOrNull { it.id == down.id }?.isConsumed ?: true
                        } else {
                            true
                        }
                        if (isDragging) {
                            //拖动结束才一次性同步位置
                            onPositionChanged(dragPosition)
                            if (!upConsumed) {
                                currentOnSavePos()
                            }
                            dragging = false
                        } else if (!upConsumed) {
                            //非拖动事件，判定为一次点击
                            currentOnClick()
                        }
                    }
                }.then(modifier),
            color = color,
            contentColor = contentColor,
            shape = shape
        ) {
            content()
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/Marquee.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 滚动速度 */
private val MarqueeVelocity = 30.dp
/** 每轮滚动结束后的停留时长 */
private const val MarqueeDelayMillis = 1200
/** 淡化边缘长度 */
private val MarqueeFadeEdgeLength = 12.dp

/**
 * 通用跑马灯修饰符
 * @param iterations 剩余滚动次数，正数为次数，负数表示无限循环，0 不滚动
 * @param velocity 滚动速度，必须大于 0
 * @param repeatDelayMillis 每轮滚动结束后的停留时长
 * @param fadingEdges 是否绘制首尾淡化
 */
fun Modifier.marquee(
    iterations: Int = Int.MAX_VALUE,
    velocity: Dp = MarqueeVelocity,
    repeatDelayMillis: Int = MarqueeDelayMillis,
    fadingEdges: Boolean = true
): Modifier {
    require(velocity > 0.dp) { "velocity must be greater than zero." }
    require(repeatDelayMillis >= 0) { "repeatDelayMillis must not be negative." }
    val fadeLayer = if (fadingEdges) {
        Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    } else {
        Modifier
    }
    return this
        .then(fadeLayer)
        .then(MarqueeModifierElement(
            iterations = iterations,
            velocity = velocity,
            repeatDelayMillis = repeatDelayMillis,
            fadingEdges = fadingEdges
        ))
}

private data class MarqueeModifierElement(
    private val iterations: Int,
    private val velocity: Dp,
    private val repeatDelayMillis: Int,
    private val fadingEdges: Boolean
) : ModifierNodeElement<MarqueeModifierNode>() {
    override fun create() =
        MarqueeModifierNode(
            iterations = iterations,
            velocity = velocity,
            repeatDelayMillis = repeatDelayMillis,
            fadingEdges = fadingEdges,
        )
    override fun update(node: MarqueeModifierNode) =
        node.update(
            iterations = iterations,
            velocity = velocity,
            repeatDelayMillis = repeatDelayMillis,
            fadingEdges = fadingEdges,
        )
}

private class MarqueeModifierNode(
    var iterations: Int,
    var velocity: Dp,
    var repeatDelayMillis: Int,
    fadingEdges: Boolean
) : Modifier.Node(), LayoutModifierNode, DrawModifierNode {
    var fadingEdges by mutableStateOf(fadingEdges)

    private var contentWidth by mutableIntStateOf(0)
    private var containerWidth by mutableIntStateOf(0)
    private var isRunning by mutableStateOf(false)
    private var density = 1f

    private val offset = Animatable(0f)
    private var animationJob: Job? = null

    fun update(iterations: Int, velocity: Dp, repeatDelayMillis: Int, fadingEdges: Boolean) {
        this.iterations = iterations
        this.velocity = velocity
        this.repeatDelayMillis = repeatDelayMillis
        this.fadingEdges = fadingEdges
        restartAnimation()
    }

    override fun onAttach() {
        restartAnimation()
    }

    override fun onDetach() {
        animationJob?.cancel()
    }

    private fun restartAnimation() {
        val oldJob = animationJob
        oldJob?.cancel()
        if (isAttached) {
            animationJob = coroutineScope.launch {
                oldJob?.join()
                runMarquee()
            }
        }
    }

    private suspend fun runMarquee() {
        snapshotFlow {
            if (contentWidth <= containerWidth) null
            else contentWidth.toFloat() + containerWidth / 3f
        }.collectLatest { maxScroll ->
            if (maxScroll == null) {
                offset.snapTo(0f)
                isRunning = false
                return@collectLatest
            }
            try {
                isRunning = true
                delay(repeatDelayMillis.milliseconds)
                var remaining = iterations
                while (remaining != 0) {
                    if (remaining > 0) remaining--
                    val velocityPxPerMs = velocity.value * density / 1000f
                    offset.snapTo(0f)
                    offset.animateTo(
                        targetValue = maxScroll,
                        animationSpec = tween(
                            durationMillis = (maxScroll / velocityPxPerMs).roundToInt().coerceAtLeast(1),
                            easing = LinearEasing
                        )
                    )
                    offset.snapTo(0f)
                    if (remaining != 0) delay(repeatDelayMillis.milliseconds)
                }
            } finally {
                offset.snapTo(0f)
                isRunning = false
            }
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints.copy(maxWidth = Constraints.Infinity))
        contentWidth = placeable.width
        this@MarqueeModifierNode.density = this@measure.density
        val container = constraints.constrainWidth(placeable.width)
        containerWidth = container
        return layout(container, placeable.height) {
            placeable.placeRelative(0, 0)
        }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = 0

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = measurable.maxIntrinsicWidth(height)

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurable: IntrinsicMeasurable,
        width: Int
    ): Int = measurable.minIntrinsicHeight(Constraints.Infinity)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurable: IntrinsicMeasurable,
        width: Int
    ): Int = measurable.maxIntrinsicHeight(Constraints.Infinity)

    override fun ContentDrawScope.draw() {
        val contentWidthPx = contentWidth.toFloat()
        val containerWidthPx = containerWidth.toFloat()
        val offsetPx = offset.value
        val direction = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f

        clipRect(0f, 0f, containerWidthPx, size.height) {
            translate(left = -direction * offsetPx) { this@draw.drawContent() }
            val gap = containerWidthPx / 3f
            val ghostStart = contentWidthPx - containerWidthPx + gap
            if (isRunning && offsetPx > ghostStart) {
                val ghostOffset = contentWidthPx + gap
                translate(left = direction * (ghostOffset - offsetPx)) {
                    this@draw.drawContent()
                }
            }
        }

        if (!fadingEdges) return

        val fadeLength = MarqueeFadeEdgeLength.toPx()
        if (fadeLength <= 0f || containerWidthPx <= 0f) return

        val maxLength = containerWidthPx / 2f
        val fadeStop = contentWidthPx + containerWidthPx / 6f

        val leftStrength = if (offsetPx <= fadeStop) (offsetPx / fadeLength).coerceIn(0f, 1f) else 0f
        val rightStrength = if (isRunning) {
            val maxFadeScroll = contentWidthPx - containerWidthPx + containerWidthPx / 3f + 2 * contentWidthPx
            ((maxFadeScroll - offsetPx) / fadeLength).coerceIn(0f, 1f)
        } else {
            ((contentWidthPx - containerWidthPx) / fadeLength).coerceIn(0f, 1f)
        }

        val leftWidth = leftStrength * fadeLength
        if (leftWidth > 1f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Black, Color.Transparent),
                    startX = 0f,
                    endX = leftWidth
                ),
                topLeft = Offset.Zero,
                size = Size(leftWidth.coerceAtMost(maxLength), size.height),
                blendMode = BlendMode.DstOut
            )
        }
        val rightWidth = rightStrength * fadeLength
        if (rightWidth > 1f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color.Black),
                    startX = containerWidthPx - rightWidth,
                    endX = containerWidthPx
                ),
                topLeft = Offset(containerWidthPx - rightWidth.coerceAtMost(maxLength), 0f),
                size = Size(rightWidth.coerceAtMost(maxLength), size.height),
                blendMode = BlendMode.DstOut
            )
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/ScreenTypeLayout.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 根据屏幕宽与高计算的屏幕类型
 */
enum class ScreenType {
    /** 手表 */
    Watch,
    /** 平板 */
    Tablet,
    /** 手机 */
    Phone
}

/**
 * [BoxWithConstraints] 包装函数，便于自动判断当前设备的屏幕类型
 * @param content 包含屏幕类型枚举
 */
@Composable
fun ScreenTypeLayout(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    propagateMinConstraints: Boolean = false,
    content: @Composable BoxWithConstraintsScope.(ScreenType) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = contentAlignment,
        propagateMinConstraints = propagateMinConstraints
    ) {
        val screenType = when {
            maxWidth < 800.dp && maxHeight < 500.dp &&
                    maxWidth / maxHeight in 0.75f..1.6f -> ScreenType.Watch
            maxWidth >= 800.dp && maxHeight >= 500.dp -> ScreenType.Tablet
            else -> ScreenType.Phone
        }
        content(screenType)
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/Shimmer.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



@Composable
fun Modifier.infiniteShimmer(
    initialValue: Float = 0.3f,
    targetValue: Float = 0.6f
): Modifier {
    val infiniteTransition = rememberInfiniteTransition()

    //循环动画
    val animatedAlpha by infiniteTransition.animateFloat(
        initialValue = initialValue,
        targetValue = targetValue,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    return this.then(
        Modifier.alpha(animatedAlpha)
    )
}

/**
 * 无限循环闪烁Box，可用于制作加载时骨架
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    color: Color = Color.Gray,
    shape: Shape = RectangleShape
) {


    Box(
        modifier = modifier
            .infiniteShimmer()
            .background(
                color = color,
                shape = shape
            )
    )
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/SponsorEffects.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




private const val NANOS_PER_SECOND = 1_000_000_000f
private const val TAU = (PI * 2.0).toFloat()

private val LAPIS_FLOW = Color(0xFFADEBFF)
private val HAT_FLOW = Color(0xFFFFD18A)
private val TOKEN_FLOW = Color(0xFFFFEDB0)
private val SOFT_WHITE = Color(0xFFFFFDF4)
private val FEATHER_WHITE = Color(0xFFFFF9EA)

class SponsorEffectClock internal constructor(
    internal val elapsedNanos: State<Long>
)

@Composable
fun rememberSponsorEffectClock(): SponsorEffectClock {
    val elapsedNanos = remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val framePacer = FramePacer()
        var firstFrameNanos = Long.MIN_VALUE
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (firstFrameNanos == Long.MIN_VALUE) firstFrameNanos = frameNanos
                if (framePacer.onVsync(frameNanos) != null) {
                    elapsedNanos.longValue = frameNanos - firstFrameNanos
                }
            }
        }
    }
    return remember { SponsorEffectClock(elapsedNanos) }
}

private data class SponsorEffectPalette(
    val baseStart: Color,
    val baseEnd: Color,
    val flowPrimary: Color,
    val particle: Color
)

@Composable
private fun sponsorEffectPalette(effect: SponsorPlanEffect): SponsorEffectPalette {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return when (effect) {
        SponsorPlanEffect.LAPIS -> SponsorEffectPalette(
            baseStart = if (isDark) Color(0xFF304C85) else Color(0xFF466EB8),
            baseEnd = if (isDark) Color(0xFF152B52) else Color(0xFF263F76),
            flowPrimary = LAPIS_FLOW,
            particle = LAPIS_FLOW
        )
        SponsorPlanEffect.RED_CAT_HAT -> SponsorEffectPalette(
            baseStart = if (isDark) Color(0xFF87343E) else Color(0xFFA83E45),
            baseEnd = if (isDark) Color(0xFF481E32) else Color(0xFF702A39),
            flowPrimary = HAT_FLOW,
            particle = FEATHER_WHITE
        )
        SponsorPlanEffect.GOLDEN_TOKEN -> SponsorEffectPalette(
            baseStart = if (isDark) Color(0xFF725A40) else Color(0xFFC7A567),
            baseEnd = if (isDark) Color(0xFF3F3540) else Color(0xFF917344),
            flowPrimary = TOKEN_FLOW,
            particle = SOFT_WHITE
        )
        SponsorPlanEffect.EMERALD -> SponsorEffectPalette(
            baseStart = if (isDark) Color(0xFF26775C) else Color(0xFF379B73),
            baseEnd = if (isDark) Color(0xFF123E37) else Color(0xFF175B45),
            flowPrimary = Color(0xFFB4F4D4),
            particle = SOFT_WHITE
        )
    }
}

private fun contrastRatio(first: Color, second: Color): Float {
    val firstLuminance = first.luminance()
    val secondLuminance = second.luminance()
    return (maxOf(firstLuminance, secondLuminance) + 0.05f) /
        (minOf(firstLuminance, secondLuminance) + 0.05f)
}

/** 内容色在对比度达标后统一混入的白量，保证文本足够亮眼 */
private const val CONTENT_WHITE_MIX = 0.7f

private fun contentColorFor(baseStart: Color, baseEnd: Color): Color {
    val brightestColor = if (baseStart.luminance() >= baseEnd.luminance()) baseStart else baseEnd
    val darkestColor = if (baseStart.luminance() >= baseEnd.luminance()) baseEnd else baseStart
    val target = if (brightestColor.luminance() < 0.5f) Color.White else Color.Black
    val dominant = if (target == Color.White) brightestColor else darkestColor
    var result = dominant
    var weight = 0f
    while (weight < 1f && contrastRatio(result, brightestColor) < 3f) {
        weight = (weight + 0.1f).coerceAtMost(1f)
        result = lerp(dominant, target, weight)
    }
    return if (target == Color.White) lerp(result, Color.White, CONTENT_WHITE_MIX) else result
}

class SponsorTextEnv(
    val contentColor: Color,
    val outsideColor: Color,
    val cardPath: Path?,
    val outsidePath: Path?,
    val boxCoordinates: State<LayoutCoordinates?>
)

private val LocalSponsorTextEnv = compositionLocalOf { null as SponsorTextEnv? }

@Composable
fun SponsorText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle.Default,
    alpha: Float = 1f
) {
    val env = LocalSponsorTextEnv.current
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    Text(
        text = text,
        style = style,
        color = Color.Transparent,
        onTextLayout = { layout = it },
        modifier = modifier
            .onGloballyPositioned { coordinates = it }
            .drawBehind {
                val result = layout ?: return@drawBehind
                val box = env?.boxCoordinates?.value
                val self = coordinates
                if (env == null || box == null || self == null || env.cardPath == null || env.outsidePath == null) {
                    drawText(result, color = env?.contentColor ?: Color.Black, alpha = alpha)
                    return@drawBehind
                }
                val offset = box.localPositionOf(self, Offset.Zero)
                withTransform({
                    translate(-offset.x, -offset.y)
                    clipPath(env.cardPath)
                }) {
                    drawText(result, color = env.contentColor, alpha = alpha, topLeft = offset)
                }
                withTransform({
                    translate(-offset.x, -offset.y)
                    clipPath(env.outsidePath)
                }) {
                    drawText(result, color = env.outsideColor, alpha = alpha, topLeft = offset)
                }
            }
    )
}

@Composable
fun SponsorText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle.Default,
    alpha: Float = 1f
) {
    SponsorText(AnnotatedString(text), modifier, style, alpha)
}

@Composable
fun SponsorEffectBox(
    effect: SponsorPlanEffect,
    clock: SponsorEffectClock,
    seed: Int,
    outsideColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = sponsorEffectPalette(effect)
    val contentColor = remember(palette) {
        contentColorFor(palette.baseStart, palette.baseEnd)
    }
    val localDensity = LocalDensity.current
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val boxCoordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val textEnv = remember(effect, seed, boxSize, outsideColor, contentColor, localDensity) {
        if (boxSize.width == 0 || boxSize.height == 0) {
            SponsorTextEnv(contentColor, outsideColor, null, null, boxCoordinates)
        } else {
            with(localDensity) {
                val cardPath = createBackgroundPath(
                    effect = effect,
                    width = boxSize.width.toFloat(),
                    height = boxSize.height.toFloat(),
                    cornerRadius = 18.dp.toPx(),
                    biteRadius = 40.dp.toPx(),
                    seed = seed
                )
                val rectPath = Path().apply {
                    addRect(Rect(0f, 0f, boxSize.width.toFloat(), boxSize.height.toFloat()))
                }
                val outsidePath = Path().apply {
                    op(rectPath, cardPath, PathOperation.Difference)
                }
                SponsorTextEnv(contentColor, outsideColor, cardPath, outsidePath, boxCoordinates)
            }
        }
    }
    val tokenPainter = if (effect == SponsorPlanEffect.GOLDEN_TOKEN) {
        painterResource(Res.drawable.ic_launcher_foreground)
    } else {
        null
    }
    val featherImage = if (effect == SponsorPlanEffect.RED_CAT_HAT) {
        imageResource(Res.drawable.img_divine_feather)
    } else {
        null
    }
    val lapisImage = if (effect == SponsorPlanEffect.LAPIS) {
        imageResource(Res.drawable.img_lapis_lazuli)
    } else {
        null
    }

    CompositionLocalProvider(LocalSponsorTextEnv provides textEnv) {
        Box(
            modifier = modifier
                .onGloballyPositioned { boxCoordinates.value = it }
                .onSizeChanged { boxSize = it }
                .drawWithCache {
            val width = size.width
            val height = size.height
            val phaseOffset = (seed and 0x3FF) * 0.013f
            val clipPath = createBackgroundPath(
                effect = effect,
                width = width,
                height = height,
                cornerRadius = 18.dp.toPx(),
                biteRadius = 40.dp.toPx(),
                seed = seed
            )
            val backgroundBrush = Brush.linearGradient(
                colors = listOf(palette.baseStart, palette.baseEnd),
                start = Offset.Zero,
                end = Offset(width, height * 0.7f)
            )
            val feather = featherImage
            val feathers = if (effect == SponsorPlanEffect.RED_CAT_HAT) createFeathers(seed) else emptyList()
            val lapis = lapisImage
            val lapisMeteors = if (effect == SponsorPlanEffect.LAPIS) {
                createLapisMeteors(seed, density)
            } else {
                emptyList()
            }
            val hasStars = effect == SponsorPlanEffect.RED_CAT_HAT || effect == SponsorPlanEffect.EMERALD
            val starPath = if (hasStars) createStarPath() else null
            val stars = if (hasStars) createStars(seed) else emptyList()
            val streaks = if (effect == SponsorPlanEffect.GOLDEN_TOKEN) {
                createStreaks(seed, density)
            } else {
                emptyList()
            }
            val tokenMaxHeight = 44.dp.toPx()
            val tokenTail = if (effect == SponsorPlanEffect.GOLDEN_TOKEN) {
                TokenTailGeometry(width, height, tokenMaxHeight, palette.flowPrimary)
            } else {
                null
            }
            val cameraMargin = 8.dp.toPx()
            val cameraMaxY = 4.dp.toPx()

            onDrawBehind {
                val time = clock.elapsedNanos.value / NANOS_PER_SECOND + phaseOffset
                clipPath(clipPath) {
                    drawRect(brush = backgroundBrush)

                    when (effect) {
                        SponsorPlanEffect.LAPIS -> {
                            lapis?.let {
                                drawLapisMeteors(it, lapisMeteors, palette.flowPrimary, time, phaseOffset)
                            }
                        }
                        SponsorPlanEffect.RED_CAT_HAT -> {
                            starPath?.let { path ->
                                drawStars(path, stars, palette.particle, time, phaseOffset)
                            }
                            feather?.let {
                                drawFeathers(it, feathers, time, phaseOffset)
                            }
                        }
                        SponsorPlanEffect.GOLDEN_TOKEN -> {
                            tokenPainter?.let { painter ->
                                drawGoldenToken(
                                    painter = painter,
                                    streaks = streaks,
                                    tail = tokenTail,
                                    particleColor = palette.particle,
                                    time = time,
                                    phase = phaseOffset,
                                    tokenMaxHeight = tokenMaxHeight,
                                    cameraMargin = cameraMargin,
                                    cameraMaxY = cameraMaxY
                                )
                            }
                        }
                        SponsorPlanEffect.EMERALD -> {
                            starPath?.let { path ->
                                drawStars(path, stars, palette.particle, time, phaseOffset)
                            }
                        }
                    }
                }
            }
        },
        contentAlignment = Alignment.Center
    ) {
            content()
        }
    }
}

private fun createBackgroundPath(
    effect: SponsorPlanEffect,
    width: Float,
    height: Float,
    cornerRadius: Float,
    biteRadius: Float,
    seed: Int
): Path {
    val rounded = Path().apply {
        addRoundRect(RoundRect(0f, 0f, width, height, cornerRadius, cornerRadius))
    }
    if (effect != SponsorPlanEffect.LAPIS) return rounded

    return Path().apply {
        op(rounded, createLapisBitePath(biteRadius, seed), PathOperation.Difference)
    }
}

private fun createLapisBitePath(biteRadius: Float, seed: Int): Path {
    val random = Random(seed xor 0xB17E)
    val mouthRadius = biteRadius * (0.97f + random.nextFloat() * 0.06f)
    val mouthX = biteRadius * (random.nextFloat() - 0.5f) * 0.04f
    val mouthY = biteRadius * (random.nextFloat() - 0.5f) * 0.04f
    val toothCount = 7 + random.nextInt(2)
    val angleStep = TAU * 0.25f / toothCount

    return Path().apply {
        addOval(
            Rect(
                mouthX - mouthRadius,
                mouthY - mouthRadius,
                mouthX + mouthRadius,
                mouthY + mouthRadius
            )
        )
        repeat(toothCount) { index ->
            val angle = (index + 0.5f) * angleStep +
                (random.nextFloat() - 0.5f) * angleStep * 0.20f
            val toothRadius = biteRadius * (0.075f + random.nextFloat() * 0.035f)
            val centerDistance = mouthRadius + toothRadius * (0.02f + random.nextFloat() * 0.12f)
            val toothX = mouthX + cos(angle) * centerDistance
            val toothY = mouthY + sin(angle) * centerDistance
            addOval(
                Rect(
                    toothX - toothRadius,
                    toothY - toothRadius,
                    toothX + toothRadius,
                    toothY + toothRadius
                )
            )
        }
    }
}

private data class LapisMeteorSpec(
    val duration: Float,
    val phase: Float,
    val scale: Float,
    val tailLength: Float,
    val pathOffset: Float
)

private fun createLapisMeteors(seed: Int, density: Float): List<LapisMeteorSpec> {
    val random = Random(seed xor 0x1A915)
    return List(4 + random.nextInt(3)) {
        LapisMeteorSpec(
            duration = 1.25f + random.nextFloat() * 0.95f,
            phase = random.nextFloat(),
            scale = 0.72f + random.nextFloat() * 0.42f,
            tailLength = (20f + random.nextFloat() * 16f) * density,
            pathOffset = random.nextFloat()
        )
    }
}

private fun DrawScope.drawLapisMeteors(
    image: ImageBitmap,
    meteors: List<LapisMeteorSpec>,
    color: Color,
    time: Float,
    seedPhase: Float
) {
    val pixelScale = max(1f, (14.dp.toPx() / image.width).roundToInt().toFloat())
    val side = image.width * pixelScale
    meteors.forEach { spec ->
        val progress = fraction(time / spec.duration + spec.phase + seedPhase * 0.09f)
        val alpha = smoothStep(0f, 0.06f, progress) *
            (1f - smoothStep(0.94f, 1f, progress))
        if (alpha <= 0.01f) return@forEach

        val meteorSide = side * spec.scale
        val startX = meteorSide + spec.pathOffset * (size.width + size.height)
        val travel = startX + meteorSide
        val centerX = startX - progress * travel
        val centerY = -meteorSide + progress * travel
        val tailX = centerX + spec.tailLength
        val tailY = centerY - spec.tailLength
        val tailDx = tailX - centerX
        val tailDy = tailY - centerY
        val tailDistance = sqrt(tailDx * tailDx + tailDy * tailDy)
        val headWidth = meteorSide * (14f / 16f) * 0.24f
        val perpendicularX = -tailDy / tailDistance
        val perpendicularY = tailDx / tailDistance
        val tailPath = Path().apply {
            moveTo(
                centerX + perpendicularX * headWidth,
                centerY + perpendicularY * headWidth
            )
            lineTo(tailX, tailY)
            lineTo(
                centerX - perpendicularX * headWidth,
                centerY - perpendicularY * headWidth
            )
            close()
        }
        val tailBrush = Brush.linearGradient(
            colorStops = arrayOf(
                0f to color.copy(alpha = 0f),
                0.65f to color.copy(alpha = 0.12f),
                1f to color.copy(alpha = 0.58f)
            ),
            start = Offset(tailX, tailY),
            end = Offset(centerX, centerY)
        )
        drawPath(tailPath, tailBrush, alpha = alpha)

        val dstSide = meteorSide.roundToInt()
        drawImage(
            image = image,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(image.width, image.height),
            dstOffset = IntOffset(
                (centerX - dstSide / 2f).roundToInt(),
                (centerY - dstSide / 2f).roundToInt()
            ),
            dstSize = IntSize(dstSide, dstSide),
            alpha = alpha,
            filterQuality = FilterQuality.None
        )
    }
}

private data class FeatherSpec(
    val x: Float,
    val duration: Float,
    val phase: Float,
    val sway: Float,
    val rotation: Float,
    val scale: Float
)

private fun createFeathers(seed: Int): List<FeatherSpec> {
    val random = Random(seed xor 0xFEA7)
    return List(4 + random.nextInt(5)) {
        FeatherSpec(
            x = 0.04f + random.nextFloat() * 0.92f,
            duration = 4.6f + random.nextFloat() * 3.8f,
            phase = random.nextFloat(),
            sway = 4f + random.nextFloat() * 9f,
            rotation = -32f + random.nextFloat() * 64f,
            scale = 0.68f + random.nextFloat() * 0.50f
        )
    }
}

private fun DrawScope.drawFeathers(
    image: ImageBitmap,
    feathers: List<FeatherSpec>,
    time: Float,
    seedPhase: Float
) {
    val scale = max(1f, (14.dp.toPx() / image.width).roundToInt().toFloat())
    val side = image.width * scale
    feathers.forEach { spec ->
        val cycle = fraction(time / spec.duration + spec.phase + seedPhase * 0.07f)
        if (cycle >= 0.76f) return@forEach

        val progress = cycle / 0.76f
        val centerX = size.width * spec.x + sin(time * 1.65f + spec.phase * TAU) * spec.sway.dp.toPx()
        val centerY = -side / 2f + progress * (size.height + side)
        val rotation = spec.rotation + sin(time * 1.30f + spec.phase * TAU) * 24f
        val alpha = smoothStep(0f, 0.10f, progress) *
            (1f - smoothStep(0.82f, 1f, progress)) * 0.90f
        if (alpha <= 0.01f) return@forEach

        val dstSide = (side * spec.scale).roundToInt()
        withTransform({
            rotate(degrees = rotation, pivot = Offset(centerX, centerY))
        }) {
            drawImage(
                image = image,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(image.width, image.height),
                dstOffset = IntOffset(
                    (centerX - dstSide / 2f).roundToInt(),
                    (centerY - dstSide / 2f).roundToInt()
                ),
                dstSize = IntSize(dstSide, dstSide),
                alpha = alpha,
                filterQuality = FilterQuality.None
            )
        }
    }
}

private data class StarSpec(
    val x: Float,
    val y: Float,
    val radius: Float,
    val duration: Float,
    val phase: Float
)

private fun createStars(seed: Int): List<StarSpec> {
    val random = Random(seed xor 0x57A5)
    return List(5 + random.nextInt(5)) {
        StarSpec(
            x = 0.06f + random.nextFloat() * 0.88f,
            y = 0.16f + random.nextFloat() * 0.68f,
            radius = 2.8f + random.nextFloat() * 1.9f,
            duration = 3.4f + random.nextFloat() * 2.8f,
            phase = random.nextFloat()
        )
    }
}

private fun createStarPath(): Path = Path().apply {
    moveTo(0f, -1f)
    cubicTo(0.10f, -0.28f, 0.28f, -0.10f, 1f, 0f)
    cubicTo(0.28f, 0.10f, 0.10f, 0.28f, 0f, 1f)
    cubicTo(-0.10f, 0.28f, -0.28f, 0.10f, -1f, 0f)
    cubicTo(-0.28f, -0.10f, -0.10f, -0.28f, 0f, -1f)
    close()
}

private fun DrawScope.drawStars(
    path: Path,
    stars: List<StarSpec>,
    color: Color,
    time: Float,
    seedPhase: Float
) {
    stars.forEach { spec ->
        val cycle = fraction(time / spec.duration + spec.phase + seedPhase * 0.05f)
        val entrance = smoothStep(0f, 0.18f, cycle)
        val exit = 1f - smoothStep(0.76f, 1f, cycle)
        val breathing = sin(time * 2.1f + spec.phase * TAU)
        val alpha = entrance * exit * (0.85f + breathing * 0.13f)
        if (alpha <= 0.01f) return@forEach

        val scaleY = when {
            cycle < 0.18f -> lerpFloat(0.16f, 1f, entrance)
            cycle > 0.76f -> lerpFloat(1f, 0.16f, smoothStep(0.76f, 1f, cycle))
            else -> 1f + breathing * 0.045f
        }
        val scaleX = 1f + (1f - scaleY) * 0.42f
        val radius = spec.radius.dp.toPx()

        withTransform({
            translate(size.width * spec.x, size.height * spec.y)
            scale(radius * scaleX, radius * scaleY, Offset.Zero)
        }) {
            drawPath(path = path, color = color, alpha = alpha)
        }
    }
}

private data class StreakSpec(
    val y: Float,
    val length: Float,
    val duration: Float,
    val phase: Float,
    val alpha: Float,
    val strokeWidth: Float
)

private fun createStreaks(seed: Int, density: Float): List<StreakSpec> {
    val random = Random(seed xor 0x601D)
    return List(12) { index ->
        StreakSpec(
            y = (index + 0.5f + random.nextFloat() * 0.35f) / 12f,
            length = (10f + random.nextFloat() * 26f) * density,
            duration = 0.5f + random.nextFloat() * 0.45f,
            phase = random.nextFloat(),
            alpha = 0.35f + random.nextFloat() * 0.38f,
            strokeWidth = (0.7f + random.nextFloat() * 0.8f) * density
        )
    }
}

private class TokenTailGeometry(
    width: Float,
    height: Float,
    tokenMaxHeight: Float,
    color: Color
) {
    val tokenHeight = minOf(height * 0.72f, tokenMaxHeight)
    val tokenWidth = tokenHeight * 0.866f
    val path = Path().apply {
        val endX = -width * 0.12f
        val headX = width * 0.50f - tokenWidth * 0.10f
        moveTo(endX, height * 0.50f)
        cubicTo(width * 0.15f, height * 0.40f,
            headX - width * 0.12f, height * 0.50f - tokenHeight * 0.35f,
            headX, height * 0.50f - tokenHeight * 0.22f)
        lineTo(headX, height * 0.50f + tokenHeight * 0.22f)
        cubicTo(headX - width * 0.12f, height * 0.50f + tokenHeight * 0.35f,
            width * 0.15f, height * 0.60f, endX, height * 0.50f)
        close()
    }
    val brush = Brush.horizontalGradient(
        colorStops = arrayOf(
            0f to color.copy(alpha = 0f),
            0.28f to color.copy(alpha = 0.04f),
            0.66f to color.copy(alpha = 0.16f),
            0.90f to color.copy(alpha = 0.36f),
            1f to SOFT_WHITE.copy(alpha = 0.65f)
        ),
        startX = -width * 0.12f,
        endX = width * 0.50f - tokenWidth * 0.10f
    )
    val core = Path().apply {
        moveTo(width * 0.04f, height * 0.50f)
        lineTo(width * 0.50f - tokenWidth * 0.16f, height * 0.50f)
    }
    val coreBrush = Brush.horizontalGradient(
        colors = listOf(Color.Transparent, SOFT_WHITE.copy(alpha = 0.60f)),
        startX = width * 0.04f,
        endX = width * 0.50f - tokenWidth * 0.16f
    )
    val coreStroke = Stroke(width = (height * 0.025f).coerceAtLeast(1f), cap = StrokeCap.Round)
}

private fun DrawScope.drawGoldenToken(
    painter: Painter,
    streaks: List<StreakSpec>,
    tail: TokenTailGeometry?,
    particleColor: Color,
    time: Float,
    phase: Float,
    tokenMaxHeight: Float,
    cameraMargin: Float,
    cameraMaxY: Float
) {
    val visibleHeight = minOf(size.height * 0.72f, tokenMaxHeight)
    val visibleWidth = visibleHeight * 0.866f
    val painterSide = visibleHeight * 2f
    val availableX = ((size.width - visibleWidth) / 2f - cameraMargin).coerceAtLeast(0f)
    // 纵向余量以 cameraMaxY 为保留量，避免安全边距吃掉全部晃动幅度
    val availableY = ((size.height - visibleHeight) / 2f - cameraMaxY).coerceAtLeast(0f)
    val amplitudeX = minOf(size.width * 0.08f, availableX)
    val amplitudeY = minOf(cameraMaxY, availableY)
    val cameraX = sin(time * TAU / 4.1f + phase) * amplitudeX
    val cameraY = sin(time * TAU / 2.9f + phase + 1.3f) * amplitudeY

    withTransform({
        translate(cameraX, cameraY)
    }) {
        streaks.forEach { spec ->
            val progress = fraction(time / spec.duration + spec.phase + phase * 0.03f)
            val margin = spec.length * 1.5f
            val x = size.width + margin - progress * (size.width + margin * 2f)
            val y = size.height * spec.y
            drawLine(
                color = particleColor,
                start = Offset(x, y),
                end = Offset(x + spec.length, y),
                strokeWidth = spec.strokeWidth,
                cap = StrokeCap.Round,
                alpha = spec.alpha
            )
        }

        tail?.let {
            drawPath(it.path, it.brush)
            drawPath(it.core, it.coreBrush, style = it.coreStroke)
        }
        translate(
            left = (size.width - painterSide) / 2f,
            top = (size.height - painterSide) / 2f
        ) {
            with(painter) {
                draw(size = Size(painterSide, painterSide))
            }
        }
    }
}

private fun fraction(value: Float): Float = value - floor(value)

private fun smoothStep(start: Float, end: Float, value: Float): Float {
    val progress = ((value - start) / (end - start)).coerceIn(0f, 1f)
    return progress * progress * (3f - 2f * progress)
}

private fun lerpFloat(start: Float, end: Float, progress: Float): Float {
    return start + (end - start) * progress
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/Switch.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




@Composable
fun DefaultSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource? = null
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        thumbContent = {
            val rotation by animateFloatAsState(
                if (checked) 0.0f else -(180.0f)
            )
            Crossfade(
                modifier = Modifier.rotate(rotation),
                targetState = checked
            ) {
                Icon(
                    modifier = Modifier.size(16.dp),
                    painter = painterResource(
                        if (it) Res.drawable.ic_check else Res.drawable.ic_close
                    ),
                    contentDescription = null,
                    tint = colors.trackColor(enabled, checked)
                )
            }
        },
        colors = colors,
        interactionSource = interactionSource
    )
}

/**
 * Represents the color used for the switch's track, depending on [enabled] and [checked].
 *
 * @param enabled whether the [Switch] is enabled or not
 * @param checked whether the [Switch] is checked or not
 */
@Stable
private fun SwitchColors.trackColor(enabled: Boolean, checked: Boolean): Color =
    if (enabled) {
        if (checked) checkedTrackColor else uncheckedTrackColor
    } else {
        if (checked) disabledCheckedTrackColor else disabledUncheckedTrackColor
    }

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/_Algorithm.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 根据屏幕高度，以特定比例计算最大高度
 */
@Composable
fun rememberMaxHeight(fraction: Float = 3f / 5f): Dp {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val heightPx = windowInfo.containerSize.height
    return remember(heightPx, density, fraction) {
        with(density) {
            (heightPx * fraction).toDp()
        }
    }
}

/**
 * 根据屏幕宽度，以特定比例计算最大宽度
 */
@Composable
fun rememberMaxWidth(fraction: Float = 3f / 4f): Dp {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val widthPx = windowInfo.containerSize.width
    return remember(widthPx, density, fraction) {
        with(density) {
            (widthPx * fraction).toDp()
        }
    }
}

@Composable
fun BoxWithConstraintsScope.rememberBoxSize(): IntSize {
    val density = LocalDensity.current
    return remember(maxWidth, maxHeight) {
        with(density) {
            IntSize(
                width = maxWidth.roundToPx(),
                height = maxHeight.roundToPx()
            )
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/_Chips.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/**
 * A composable that displays a checkable chip, visually similar to a [FilterChip].
 * It allows for a selection state to be toggled.
 */
@Composable
fun CheckChip(
    selected: Boolean,
    label: @Composable (() -> Unit),
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = FilterChipDefaults.shape,
    colors: SelectableChipColors = FilterChipDefaults.filterChipColors(),
    elevation: SelectableChipElevation? = FilterChipDefaults.filterChipElevation(),
    border: BorderStroke? = FilterChipDefaults.filterChipBorder(enabled, selected),
    interactionSource: MutableInteractionSource? = null
) {
    FilterChip(
        modifier = modifier,
        selected = selected,
        onClick = onClick,
        leadingIcon = {
            AnimatedVisibility(
                visible = selected,
                enter = expandIn(
                    animationSpec = spring(),
                    expandFrom = Alignment.CenterStart
                ) + fadeIn(),
                exit = shrinkOut(
                    shrinkTowards = Alignment.CenterStart
                ) + fadeOut()
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        },
        label = label,
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        interactionSource = interactionSource
    )
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/_FakeShadow.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



@Composable
fun FakeShadowUp(
    modifier: Modifier = Modifier,
    height: Dp = 4.dp
) {
    Box(
        modifier = modifier
            .height(height)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x3A000000),
                    )
                )
            )
    )
}

@Composable
fun FakeShadowDown(
    modifier: Modifier = Modifier,
    height: Dp = 4.dp
) {
    Box(
        modifier = modifier
            .height(height)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x3A000000),
                        Color.Transparent,
                    )
                )
            )
    )
}

@Composable
fun FakeShadowLeft(
    modifier: Modifier = Modifier,
    width: Dp = 4.dp
) {
    Box(
        modifier = modifier
            .width(width)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0x1A000000),
                        Color.Transparent,
                    )
                )
            )
    )
}

@Composable
fun FakeShadowRight(
    modifier: Modifier = Modifier,
    width: Dp = 4.dp
) {
    Box(
        modifier = modifier
            .width(width)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x1A000000),
                    )
                )
            )
    )
}

@Composable
private fun PreviewFakeShadows() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FakeShadowUp(
            modifier = Modifier.fillMaxWidth()
        )
        FakeShadowDown(
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            FakeShadowLeft(
                modifier = Modifier.fillMaxHeight()
            )
            FakeShadowRight(
                modifier = Modifier.fillMaxHeight()
            )
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/_ImePan.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



private class ImePanState {
    private var root by mutableStateOf<LayoutCoordinates?>(null)
    private var anchor by mutableStateOf<LayoutCoordinates?>(null)

    fun updateRoot(coordinates: LayoutCoordinates?) {
        root = coordinates
    }

    fun updateAnchor(coordinates: LayoutCoordinates?) {
        anchor = coordinates
    }

    fun isAnchor(coordinates: LayoutCoordinates?): Boolean = anchor === coordinates

    fun panOffsetY(imeHeightPx: Int): Int {
        val root = root ?: return 0
        val anchor = anchor ?: return 0
        val anchorBottom = root.localPositionOf(anchor, Offset(0f, anchor.size.height.toFloat())).y
        val visibleBottom = root.size.height - imeHeightPx
        return (anchorBottom - visibleBottom).coerceAtLeast(0f).roundToInt()
    }
}

private val LocalImePanState = staticCompositionLocalOf { ImePanState() }

@Composable
fun ImePanContainer(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    propagateMinConstraints: Boolean = false,
    content: @Composable BoxWithConstraintsScope.() -> Unit
) {
    val state = remember { ImePanState() }
    CompositionLocalProvider(LocalImePanState provides state) {
        BoxWithConstraints(
            modifier = modifier.imePanRoot(),
            contentAlignment = contentAlignment,
            propagateMinConstraints = propagateMinConstraints,
            content = content
        )
    }
}

@Composable
fun Modifier.imePanRoot(): Modifier = composed {
    val state = LocalImePanState.current
    val density = LocalDensity.current
    val imeHeightPx = WindowInsets.ime.getBottom(density)

    val offsetY by animateFloatAsState(
        targetValue = state.panOffsetY(imeHeightPx).toFloat(),
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "imePanOffset"
    )

    this
        .onGloballyPositioned { state.updateRoot(it) }
        .offset { IntOffset(0, -offsetY.roundToInt()) }
}

@Composable
fun Modifier.imePanAnchor(): Modifier = composed {
    val state = LocalImePanState.current
    var isFocused by remember { mutableStateOf(false) }
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            if (state.isAnchor(coordinates)) state.updateAnchor(null)
        }
    }

    this
        .onGloballyPositioned {
            coordinates = it
            if (isFocused) state.updateAnchor(it)
        }
        .onFocusChanged { focus ->
            isFocused = focus.isFocused
            if (focus.isFocused) {
                state.updateAnchor(coordinates)
            } else if (state.isAnchor(coordinates)) {
                state.updateAnchor(null)
            }
        }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/_PullToRefresh.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



@Composable
fun PullToRefreshLayout(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    state: PullToRefreshState = rememberPullToRefreshState(),
    contentAlignment: Alignment = Alignment.TopStart,
    enabled: Boolean = true,
    threshold: Dp = PullToRefreshDefaults.PositionalThreshold,
    content: @Composable BoxScope.() -> Unit
) {
    val thresholdPx = with(LocalDensity.current) { threshold.toPx() }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            Indicator(
                modifier = Modifier.align(Alignment.TopCenter),
                isRefreshing = isRefreshing,
                state = state
            )
        }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { translationY = state.distanceFraction * thresholdPx },
            contentAlignment = contentAlignment
        ) {
            content()
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/gamepad/DpadDirection.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 方向键方向
 */
enum class DpadDirection {
    Up, Down, Left, Right
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/gamepad/JoystickMode.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/**
 * 摇杆控制模式
 */
enum class JoystickMode(val titleRes: StringResource, val summaryRes: StringResource) {
    /**
     * 使用左摇杆控制移动，右摇杆控制视角
     */
    LeftMovement(
        titleRes = Res.string.settings_gamepad_joystick_mode_left,
        summaryRes = Res.string.settings_gamepad_joystick_mode_left_summary
    ),

    /**
     * 使用右摇杆控制移动，左摇杆控制视角
     */
    RightMovement(
        titleRes = Res.string.settings_gamepad_joystick_mode_right,
        summaryRes = Res.string.settings_gamepad_joystick_mode_right_summary
    )
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/gamepad/JoystickType.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 摇杆类型，用于区分事件来自左摇杆还是右摇杆
 */
enum class JoystickType {
    Left, Right
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/gamepad/package-info.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 部分实现思路参考自 [G-Mapper for Android](https://github.com/Mathias-Boulay/android_gamepad_remapper/)，
 * 该项目采用 GNU Lesser General Public License v3.0（LGPL-3.0）授权。
 *
 * 本项目基于 GNU General Public License v3.0（GPL-3.0）发布。
 *
 * 说明：
 * - 启动器使用 Jetpack Compose 构建 UI，无法直接集成原库，
 *   因此参考其核心逻辑并以 Kotlin 与 Compose 风格重新实现。
 * - 原项目的部分算法与结构在保留设计意图的前提下进行了简化与重构。
 * - 本项目未直接包含或链接原项目的源代码。
 */

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/input/InputListener.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


interface InputListener {
    fun onSend(char: Char)
    fun onBackspace()
    fun onEnter()
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/input/KeyboardListener.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnKeyboardClosed(
    onClosed: () -> Unit
) {
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    var lastImeVisible by remember { mutableStateOf(imeVisible) }

    LaunchedEffect(imeVisible) {
        if (lastImeVisible && !imeVisible) {
            // IME insets 可能先于弹窗的窗口失焦事件变化，延迟确认以避免误关输入模式
            delay(100.milliseconds)
            onClosed()
        }
        lastImeVisible = imeVisible
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/input/TextInputMode.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 当前输入模式
 */
enum class TextInputMode {
    /**
     * 启用
     */
    ENABLE {
        override fun switch() = DISABLE
    },

    /**
     * 禁用
     */
    DISABLE {
        override fun switch() = ENABLE
    };

    abstract fun switch(): TextInputMode
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/joystick/JoystickDirection.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 摇杆、方向键通用方向
 */
enum class JoystickDirection {
    East,
    NorthEast,
    North,
    NorthWest,
    West,
    SouthWest,
    South,
    SouthEast,
    /**
     * 无方向
     */
    None
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/joystick/_Movement.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 摇杆的每个方向代表的移动键键值
 */
val directionMapping = mapOf(
    JoystickDirection.East to listOf(
        MOVEMENT_RIGHT to MOVEMENT_RIGHT_VALUE
    ),
    JoystickDirection.NorthEast to listOf(
        MOVEMENT_FORWARD to MOVEMENT_FORWARD_VALUE,
        MOVEMENT_RIGHT to MOVEMENT_RIGHT_VALUE
    ),
    JoystickDirection.North to listOf(
        MOVEMENT_FORWARD to MOVEMENT_FORWARD_VALUE
    ),
    JoystickDirection.NorthWest to listOf(
        MOVEMENT_FORWARD to MOVEMENT_FORWARD_VALUE,
        MOVEMENT_LEFT to MOVEMENT_LEFT_VALUE
    ),
    JoystickDirection.West to listOf(
        MOVEMENT_LEFT to MOVEMENT_LEFT_VALUE
    ),
    JoystickDirection.SouthWest to listOf(
        MOVEMENT_BACK to MOVEMENT_BACK_VALUE,
        MOVEMENT_LEFT to MOVEMENT_LEFT_VALUE
    ),
    JoystickDirection.South to listOf(
        MOVEMENT_BACK to MOVEMENT_BACK_VALUE
    ),
    JoystickDirection.SouthEast to listOf(
        MOVEMENT_BACK to MOVEMENT_BACK_VALUE,
        MOVEMENT_RIGHT to MOVEMENT_RIGHT_VALUE
    ),
    JoystickDirection.None to emptyList()
)

/**
 * 所有的移动键键值
 */
val allAction = listOf(
    MOVEMENT_FORWARD to MOVEMENT_FORWARD_VALUE,
    MOVEMENT_BACK to MOVEMENT_BACK_VALUE,
    MOVEMENT_LEFT to MOVEMENT_LEFT_VALUE,
    MOVEMENT_RIGHT to MOVEMENT_RIGHT_VALUE
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/joystick/package-info.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 高于控制布局操控层的移动控制组件
 * 由于集成困难，摇杆、方向键等移动控制组件都有启动器直接提供
 */

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/control/mouse/MouseCaptureTransition.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


internal data class MouseCaptureTransition(
    val expectedRelease: Boolean,
    val resetButtons: Boolean,
    val recaptureImmediately: Boolean
)

internal fun resolveMouseCaptureTransition(
    captured: Boolean,
    captureRequested: Boolean,
    enabled: Boolean,
    selfReleasePending: Boolean
): MouseCaptureTransition {
    val expectedRelease = !captured && selfReleasePending
    return MouseCaptureTransition(
        expectedRelease = expectedRelease,
        resetButtons = !captured && captureRequested && !expectedRelease,
        recaptureImmediately = expectedRelease && captureRequested && enabled
    )
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/guide/GuideKeys.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 启动器各类引导 */
sealed interface GuideKeys : GuideKey {
    /** 一组引导（一条引导流的身份），用于跨层启动事件与进度存储 */
    sealed interface Keys {
        /** 该组引导的版本号 */
        val version: Int
    }

    /** 主界面引导 */
    data object Main : Keys {
        override val version = 1

        sealed interface Step : GuideKey {
            /** 添加账号入口 */
            data object Account : Step
            /** 版本列表入口 */
            data object VersionList : Step
            /** 可长按拖动换边的操作菜单卡片 */
            data object CardDrag : Step
            /** 卡片化自定义主界面引导 */
            data object CardTip : Step
        }
    }

    /** 控制布局编辑器的引导 */
    data object Editor : Keys {
        override val version = 2

        sealed interface Step : GuideKey {
            /** 悬浮菜单 */
            data object MenuBall : Step
            /** 控件层列表 */
            data object LayerList : Step
            /** 创建控件层 */
            data object CreateLayer : Step
            /** 创建控件 */
            data object AddButtons : Step
            /** 创建控件样式 */
            data object AddStyles : Step
            /** 样式收藏柜 */
            data object StyleCabinet : Step
            /** 预览控制布局 */
            data object Preview : Step
            /** 保存 */
            data object Save : Step
        }
    }

    /** 控制布局编辑器摇杆方向事件 */
    data object JoystickEvents : Keys {
        override val version = 1

        sealed interface Step : GuideKey {
            /** 摇杆8个方向 */
            data object Direction : Step
            /** 摇杆锁定事件 */
            data object Lock : Step
            /** 摇杆按键事件绑定 */
            data object Events : Step
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/screens/EmptyLoadingScreen.kt =====
@Composable
fun EmptyLoadingScreen(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                modifier = Modifier.size(58.dp),
                painter = painterResource(Res.drawable.img_launcher),
                contentDescription = stringResource(Res.string.generic_loading)
            )
            LinearProgressIndicator(modifier = Modifier.width(128.dp))
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/screens/content/account/WardrobeGrid.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 槽位最小宽，小屏密度的下限 */
const val WARDROBE_SLOT_MIN_WIDTH_DP = 96f
/** 槽位最大宽，大屏槽位顶到此值后转为加列 */
const val WARDROBE_SLOT_MAX_WIDTH_DP = 160f
/** 列数取整的偏好槽位宽 */
const val WARDROBE_SLOT_TARGET_WIDTH_DP = 128f
/** 槽位横向间距 */
const val WARDROBE_SLOT_GAP_DP = 12f

/** 缩略图渲染最小宽，沿用既有出图基准 */
const val WARDROBE_RENDER_MIN_WIDTH_PX = 256
/** 缩略图渲染最大宽，恰好覆盖最大槽位在 3x 密度下的需求 */
const val WARDROBE_RENDER_MAX_WIDTH_PX = 512
/** 渲染宽量化步长，量化档作为缓存键避免布局抖动使缓存整体失效 */
const val WARDROBE_RENDER_WIDTH_STEP_PX = 64
/** 位图宽高比固定 1:2，渲染高恒为渲染宽的 2 倍 */
const val WARDROBE_RENDER_HEIGHT_RATIO = 2

// 位图（0.5 宽高比）在槽位（0.68）内按高度贴合，再经 UI 1.45 倍居中放大：
// 1:1 清晰度所需位图宽 = 槽位高px × 1.45 ÷ 2 = 槽位宽px × 1.45 / (2 × 0.68)
private const val RENDER_WIDTH_PER_SLOT_PX = 1.45f / (2f * 0.68f)

/**
 * 计算衣橱槽位列数：槽位宽约束在 [96, 160]dp 弹性带内，
 * 列数向 128dp 目标取整，大屏上槽位先长大、顶到上限才加列。
 */
fun computeWardrobeColumnCount(availableWidthDp: Float): Int {
    val width = availableWidthDp.coerceAtLeast(WARDROBE_SLOT_MIN_WIDTH_DP)
    val full = width + WARDROBE_SLOT_GAP_DP
    val minColumns = ceil(full / (WARDROBE_SLOT_MAX_WIDTH_DP + WARDROBE_SLOT_GAP_DP)).toInt()
    val maxColumns = (full / (WARDROBE_SLOT_MIN_WIDTH_DP + WARDROBE_SLOT_GAP_DP)).toInt().coerceAtLeast(1)
    // 极窄面板上带宽无解（如可用宽 180dp：1 列超上限、2 列破下限），维持旧行为取少列
    if (maxColumns < minColumns) return maxColumns
    val targetColumns = (full / (WARDROBE_SLOT_TARGET_WIDTH_DP + WARDROBE_SLOT_GAP_DP)).roundToInt()
    return targetColumns.coerceIn(minColumns, maxColumns)
}

/** 按列数均分可用宽后的槽位宽，与行布局的 weight 均分一致 */
fun computeWardrobeSlotWidthDp(availableWidthDp: Float, columnCount: Int): Float {
    val columns = columnCount.coerceAtLeast(1)
    val width = availableWidthDp.coerceAtLeast(WARDROBE_SLOT_MIN_WIDTH_DP)
    return (width - (columns - 1) * WARDROBE_SLOT_GAP_DP) / columns
}

/**
 * 按槽位宽与屏幕密度计算缩略图渲染宽：
 * 满足 1:1 清晰度需求后按 64px 向上量化，并钳制在 [256, 512]px。
 */
fun computeWardrobeRenderWidthPx(slotWidthDp: Float, density: Float): Int {
    val required = slotWidthDp * density * RENDER_WIDTH_PER_SLOT_PX
    val quantized = ceil(required / WARDROBE_RENDER_WIDTH_STEP_PX).toInt() * WARDROBE_RENDER_WIDTH_STEP_PX
    return quantized.coerceIn(WARDROBE_RENDER_MIN_WIDTH_PX, WARDROBE_RENDER_MAX_WIDTH_PX)
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/screens/content/download/addon/elements/FavoriteElements.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */




/**
 * 收藏状态文本
 */
@Composable
fun favoriteStateText(isFavorite: Boolean): String = stringResource(
    if (isFavorite) Res.string.favorite_added else Res.string.favorite_add
)

/**
 * 收藏开关标签，图标与文本跟随收藏状态切换
 */
@Composable
fun FavoriteToggleLabel(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 16.dp,
    style: TextStyle = MaterialTheme.typography.labelSmall,
    shape: Shape = MaterialTheme.shapes.small
) {
    val tint = if (isFavorite) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
    }

    Row(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            modifier = Modifier.size(iconSize),
            painter = painterResource(
                if (isFavorite) Res.drawable.ic_favorite_filled else Res.drawable.ic_favorite_outlined
            ),
            contentDescription = null,
            tint = tint
        )
        Text(
            text = favoriteStateText(isFavorite),
            style = style,
            color = tint
        )
    }
}

/**
 * 收藏状态标识元素
 */
@Composable
fun FavoriteIdentifier(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 12.dp,
    shape: Shape = MaterialTheme.shapes.large,
    textStyle: TextStyle = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
) {
    val color = if (isFavorite) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = if (isFavorite) {
        MaterialTheme.colorScheme.onTertiary
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    CompositionLocalProvider(
        LocalMinimumInteractiveComponentSize provides 0.dp,
    ) {
        Surface(
            modifier = modifier,
            color = color,
            contentColor = contentColor,
            shape = shape,
            onClick = onClick
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    modifier = Modifier.size(iconSize),
                    painter = painterResource(
                        if (isFavorite) Res.drawable.ic_favorite_filled else Res.drawable.ic_favorite_outlined
                    ),
                    contentDescription = favoriteStateText(isFavorite)
                )
                Text(
                    text = favoriteStateText(isFavorite),
                    style = textStyle
                )
            }
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/screens/content/home/ActionMenuDrag.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 提起 ActionMenu 时的放大倍率
 */
private const val PickUpScale = 1.08f

interface ActionMenuDragHandler {
    fun onDragStart(position: Offset)
    fun onDrag(position: Offset)
    fun onDragEnd()
    fun onDragCancel()

    /** 登记自行处理长按的内部区域 */
    fun addExclusion(exclusion: ActionMenuDragExclusion)
    /** 移除已登记的内部区域 */
    fun removeExclusion(exclusion: ActionMenuDragExclusion)
}

/**
 * 自行处理长按的内部区域（根坐标系矩形，随布局更新）
 */
class ActionMenuDragExclusion {
    internal var bounds: Rect? = null
}

/**
 * 当前生效的 ActionMenu 长按拖拽处理器
 */
val LocalActionMenuDrag = staticCompositionLocalOf<ActionMenuDragHandler?> { null }

/**
 * 标记背景板为 ActionMenu 的长按拖拽锚点
 */
@Composable
fun Modifier.actionMenuDragAnchor(): Modifier {
    val handler = LocalActionMenuDrag.current ?: return this
    var anchorCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    return this
        .onGloballyPositioned { anchorCoordinates = it }
        .pointerInput(handler) {
            detectDragGesturesAfterLongPress(
                onDragStart = { position ->
                    anchorCoordinates?.let { coordinates ->
                        handler.onDragStart(coordinates.positionInRoot() + position)
                    }
                },
                onDragEnd = { handler.onDragEnd() },
                onDragCancel = { handler.onDragCancel() },
                onDrag = { change, _ ->
                    anchorCoordinates?.let { coordinates ->
                        handler.onDrag(coordinates.positionInRoot() + change.position)
                    }
                }
            )
        }
}

/**
 * 声明该元素区域自行处理长按
 */
@Composable
fun Modifier.actionMenuDragExclusion(): Modifier {
    val handler = LocalActionMenuDrag.current ?: return this
    val exclusion = remember { ActionMenuDragExclusion() }
    DisposableEffect(handler) {
        handler.addExclusion(exclusion)
        onDispose {
            handler.removeExclusion(exclusion)
        }
    }
    return this.onGloballyPositioned { coordinates ->
        exclusion.bounds = if (coordinates.isAttached) coordinates.boundsInRoot() else null
    }
}

/**
 * 创建 [ActionMenuDragState]
 * @param onCommit 松手后提交最终停泊侧
 */
@Composable
fun rememberActionMenuDragState(
    onCommit: (ActionMenuSide) -> Unit
): ActionMenuDragState {
    val scope = rememberCoroutineScope()
    val settleSpec = spring<Offset>()
    val scaleSpec = spring<Float>()
    val previewSpec = spring<Float>()
    val currentOnCommit by rememberUpdatedState(onCommit)
    return remember {
        ActionMenuDragState(
            scope = scope,
            settleSpec = settleSpec,
            scaleSpec = scaleSpec,
            previewSpec = previewSpec,
            onCommit = { currentOnCommit(it) }
        )
    }
}

/**
 * ActionMenu 长按拖拽的状态持有者
 */
@Stable
class ActionMenuDragState(
    private val scope: CoroutineScope,
    private val settleSpec: AnimationSpec<Offset>,
    private val scaleSpec: AnimationSpec<Float>,
    private val previewSpec: AnimationSpec<Float>,
    private val onCommit: (ActionMenuSide) -> Unit
) : ActionMenuDragHandler {
    /**
     * ActionMenu 是否处于提起状态
     */
    var floating by mutableStateOf(false)
        private set

    /**
     * 拖拽期间预览的停泊侧，null 表示未在拖拽
     */
    var previewSide by mutableStateOf<ActionMenuSide?>(null)
        private set

    /**
     * 提起状态的放大比例
     */
    var scale by mutableFloatStateOf(1f)
        private set

    /**
     * 提起后卡片左上角在父容器坐标系下的位置
     */
    var cardPosition by mutableStateOf(Offset.Zero)
        private set

    /**
     * 松手后的归位动画位移，叠加在停泊位置上
     */
    val settleOffset = Animatable(Offset.Zero, Offset.VectorConverter)

    /**
     * 预览让位时内容区的水平位移（布局方向坐标，向末尾侧为正），
     * 停泊侧切换预览时内容区向停泊侧平移一个槽位
     */
    val previewShift = Animatable(0f, Float.VectorConverter)

    private var settleJob: Job? = null
    private var scaleJob: Job? = null
    private var fingerAtGrab = Offset.Zero
    private var cardPositionAtGrab = Offset.Zero

    private val exclusions = mutableListOf<ActionMenuDragExclusion>()

    /**
     * 已停泊侧（持久化状态）
     */
    var dockedSide = ActionMenuSide.END

    /**
     * 布局方向是否为从右到左
     */
    var isRtl = false

    /**
     * 父容器在根坐标系下的位置，用于把手指位置换算到父容器坐标
     */
    var parentOrigin = Offset.Zero

    /**
     * 父容器宽度（像素），用于换算屏幕中线与停泊位置
     */
    var parentWidthPx = 0f

    /**
     * 停泊槽内容区与屏幕边缘的间距（像素）
     */
    var outerPaddingPx = 0f

    /**
     * 停泊槽宽度（像素），即换边时内容区与卡片的位移量
     */
    var menuSpanPx = 0f

    /**
     * @return 指定侧停泊槽内容区域的位置（父容器坐标）
     */
    fun landingOf(side: ActionMenuSide): Offset {
        val physicallyLeft = if (isRtl) side == ActionMenuSide.END else side == ActionMenuSide.START
        val x = if (physicallyLeft) outerPaddingPx else parentWidthPx - menuSpanPx
        return Offset(x, outerPaddingPx)
    }

    override fun addExclusion(exclusion: ActionMenuDragExclusion) {
        exclusions.add(exclusion)
    }

    override fun removeExclusion(exclusion: ActionMenuDragExclusion) {
        exclusions.remove(exclusion)
    }

    override fun onDragStart(position: Offset) {
        //落点位于自行处理长按的内部区域时不接管，避免与内部长按手势同时触发
        if (exclusions.any { it.bounds?.contains(position) == true }) return

        settleJob?.cancel()
        fingerAtGrab = position - parentOrigin
        //以当前渲染位置（停泊位叠加进行中的归位偏移）为基准，提起瞬间不产生位移
        cardPositionAtGrab = landingOf(dockedSide) + settleOffset.value
        cardPosition = cardPositionAtGrab
        previewSide = dockedSide
        floating = true
        animatePreviewTo(0f)
        animateScaleTo(PickUpScale)
    }

    override fun onDrag(position: Offset) {
        if (!floating) return
        val finger = position - parentOrigin
        cardPosition = cardPositionAtGrab + (finger - fingerAtGrab)
        //以手指位置是否处于屏幕物理左半侧来判断预览停泊侧
        val physicalLeft = finger.x < parentWidthPx / 2f
        val side = if (isRtl) {
            if (physicalLeft) ActionMenuSide.END else ActionMenuSide.START
        } else {
            if (physicalLeft) ActionMenuSide.START else ActionMenuSide.END
        }
        if (side != previewSide) {
            previewSide = side
            animatePreviewTo(previewShiftTargetOf(side))
        }
    }

    override fun onDragEnd() {
        if (!floating) return
        val target = previewSide ?: dockedSide
        settle(target)
    }

    override fun onDragCancel() {
        if (!floating) return
        settle(dockedSide)
    }

    /**
     * 松开卡片，从当前位置动画归位到目标停泊槽
     */
    private fun settle(target: ActionMenuSide) {
        settleJob?.cancel()
        val releasePosition = cardPosition
        settleJob = scope.launch {
            if (target != dockedSide) {
                onCommit(target)
                val shiftTarget = previewShiftTargetOf(target)
                previewShift.snapTo(previewShift.value - shiftTarget)
            }
            launch {
                previewShift.animateTo(0f, previewSpec)
            }
            settleOffset.snapTo(releasePosition - landingOf(target))
            previewSide = null
            floating = false
            launch { animateScaleTo(1f) }
            settleOffset.animateTo(Offset.Zero, settleSpec)
        }
    }

    private fun animateScaleTo(target: Float) {
        scaleJob?.cancel()
        scaleJob = scope.launch {
            animate(
                initialValue = scale,
                targetValue = target,
                animationSpec = scaleSpec
            ) { value, _ -> scale = value }
        }
    }

    /**
     * @return 预览指定侧时内容区需要的水平位移
     */
    private fun previewShiftTargetOf(side: ActionMenuSide): Float = when {
        side == dockedSide -> 0f
        dockedSide == ActionMenuSide.END -> menuSpanPx
        else -> -menuSpanPx
    }

    private fun animatePreviewTo(target: Float) {
        scope.launch {
            previewShift.animateTo(target, previewSpec)
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/screens/game/elements/FpsChart.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 纵轴分割段数 */
private const val FPS_SEGMENTS = 5

/** 纵轴刻度步长的候选"好数" */
private val FPS_AXIS_STEPS = intArrayOf(1, 2, 5, 10, 15, 20, 30, 60, 120, 240)

/**
 * 计算纵轴的"好数"范围
 * 完整覆盖实际帧率范围，两端尽量对称地留出余量，且最低刻度不小于0
 */
private fun niceFpsBounds(fpsMin: Int, fpsMax: Int): Pair<Int, Int> {
    val range = (fpsMax - fpsMin).coerceAtLeast(0)
    for (step in FPS_AXIS_STEPS) {
        val span = step * FPS_SEGMENTS
        if (span < range) continue
        val extra = span - range
        //向下取整到步长网格（余量为负时向负无穷取整）
        val raw = fpsMin - extra / 2
        var axisMin = raw / step * step
        if (raw < 0 && raw % step != 0) axisMin -= step
        var axisMax = axisMin + span
        if (axisMax < fpsMax) {
            axisMax = (fpsMax + step - 1) / step * step
            axisMin = axisMax - span
        }
        if (axisMin < 0) {
            axisMin = 0
            axisMax = span
        }
        return axisMin to axisMax
    }
    return fpsMin to fpsMax
}

/** 纵轴标注字号：尽可能小但可读 */
private val FpsLabelStyle = TextStyle(fontSize = 9.sp)

/** 纵轴标注框高度，数字在其中垂直居中，使中心与对应分割线对齐 */
private val FpsLabelHeight = 12.dp

/**
 * 游戏内帧率历史图表：
 * 纵轴为帧率（范围向外取整为"好数"后分5段标注刻度），
 * 横轴为时间（最多记录15个时间节点，不显示具体时间）；
 * 最后一个点旁标注当前帧率
 */
@Composable
fun FpsChart(
    history: List<Int>,
    fpsMax: Int,
    fpsMin: Int,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density = density.density, fontScale = 1f)
    ) {
        val primaryColor = MaterialTheme.colorScheme.primary
        val lineColor = primaryColor.copy(alpha = 0.3f)
        val labelColor = LocalContentColor.current
        val textMeasurer = rememberTextMeasurer()
        //纵轴刻度数字：范围向外取整为"好数"后均分5段（含两端）
        val bounds = remember(fpsMax, fpsMin) { niceFpsBounds(fpsMin, fpsMax) }
        val ticks = remember(bounds) {
            val step = (bounds.second - bounds.first) / FPS_SEGMENTS
            (0..FPS_SEGMENTS).map { bounds.first + step * it }
        }

        Row(
            modifier = modifier
                .width(170.dp)
                .height(95.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            //纵轴帧率标注：最高帧在上，最低帧在下
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                ticks.reversed().forEach { tick ->
                    Box(
                        modifier = Modifier.height(FpsLabelHeight),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = tick.toString(),
                            style = FpsLabelStyle,
                            color = LocalContentColor.current
                        )
                    }
                }
            }

            //帧率曲线与分割线
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                drawFpsChart(
                    history = history,
                    axisMin = bounds.first,
                    axisMax = bounds.second,
                    curveColor = primaryColor,
                    lineColor = lineColor,
                    labelColor = labelColor,
                    textMeasurer = textMeasurer
                )
            }
        }
    }
}

/**
 * 绘制帧率图表：每个刻度一条水平分割线，坐标区左缘以纵轴分割线与数字分隔，
 * 帧率数值对应的点按纵轴范围（好数边界）映射，相邻点之间用带轻微圆滑度的折线相连，
 * 最后一个点旁标注它所代表的帧率
 */
private fun DrawScope.drawFpsChart(
    history: List<Int>,
    axisMin: Int,
    axisMax: Int,
    curveColor: Color,
    lineColor: Color,
    labelColor: Color,
    textMeasurer: TextMeasurer
) {
    val pointRadius = 1.25.dp.toPx()
    val gridStroke = 1.dp.toPx()
    //横向内缩半个点加半条分割线，避免曲线与点被边缘裁切；
    //纵向内缩半个标注框，使刻度数字中心与分割线对齐
    val insetX = pointRadius + gridStroke / 2f
    val insetY = FpsLabelHeight.toPx() / 2f
    val axisRange = axisMax - axisMin

    //水平分割线：每个刻度一条，从纵轴延伸到右缘
    for (k in 0..FPS_SEGMENTS) {
        val fraction = k / FPS_SEGMENTS.toFloat()
        val y = insetY + fraction * (size.height - insetY * 2)
        drawLine(
            color = lineColor,
            start = Offset(insetX, y),
            end = Offset(size.width, y),
            strokeWidth = gridStroke
        )
    }
    //纵轴分割线：坐标区与数字的交界
    drawLine(
        color = lineColor,
        start = Offset(insetX, insetY),
        end = Offset(insetX, size.height - insetY),
        strokeWidth = gridStroke
    )

    if (history.isEmpty()) return

    //点在全宽范围内均匀分布，帧率映射到纵轴（好数边界为轴范围）
    val points = history.mapIndexed { index, fps ->
        val x = if (history.size == 1) {
            (insetX + size.width) / 2f
        } else {
            insetX + index * (size.width - insetX * 2) / (history.size - 1)
        }
        val y = insetY + (1f - (fps - axisMin).toFloat() / axisRange) * (size.height - insetY * 2)
        Offset(x, y)
    }

    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        //控制点沿水平方向偏移一小段距离，形成轻微圆滑的过渡
        for (i in 1 until points.size) {
            val start = points[i - 1]
            val end = points[i]
            val offset = (end.x - start.x) * 0.25f
            cubicTo(
                x1 = start.x + offset,
                y1 = start.y,
                x2 = end.x - offset,
                y2 = end.y,
                x3 = end.x,
                y3 = end.y
            )
        }
    }
    drawPath(
        path = path,
        color = curveColor,
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
    )
    points.forEach { point ->
        drawCircle(color = curveColor, radius = pointRadius, center = point)
    }

    //当前帧率标注：放在最后一个点的上/下方，避开来向线条，且不越过上下刻度线
    val last = points.last()
    val measured = textMeasurer.measure(text = history.last().toString(), style = FpsLabelStyle)
    val gap = 2.dp.toPx()
    val canBelow = last.y + gap + measured.size.height <= size.height - insetY
    val canAbove = last.y - gap - measured.size.height >= insetY
    val prevY = points.getOrNull(points.size - 2)?.y
    val placeBelow = when {
        canBelow && !canAbove -> true
        !canBelow && canAbove -> false
        prevY != null && prevY < last.y -> true
        prevY != null && prevY > last.y -> false
        else -> last.y <= size.height / 2f
    }
    val topLeft = if (placeBelow) {
        Offset(size.width - measured.size.width, last.y + gap)
    } else {
        Offset(size.width - measured.size.width, last.y - gap - measured.size.height)
    }
    drawText(textLayoutResult = measured, color = labelColor, topLeft = topLeft)
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/screens/game/elements/log_parser/Highlighter.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



class LogHighlighter(
    val defaultColor: Color = Color.White,
    val timeColor: Color = Color(0xFF6E7C83),
    val stringColor: Color = Color(0xFF6AAB73),
    val numberColor: Color = Color(0xFFC67CBA),
    val packageColor: Color = Color(0xFFC67CBA),
    val linkColor: Color = Color(0xFFC67CBA)
) {
    fun highlight(logText: String): AnnotatedString {
        return runCatching {
            highlightInternal(logText)
        }.getOrElse {
            //一旦出现错误，需要使用默认颜色
            AnnotatedString(
                text = logText,
                spanStyles = listOf(
                    AnnotatedString.Range(
                        SpanStyle(color = defaultColor),
                        0,
                        logText.length
                    )
                )
            )
        }
    }

    fun highlightInternal(logText: String): AnnotatedString = buildAnnotatedString {
        var i = 0
        val n = logText.length
        var inStackTrace = false

        while (i < n) {
            //Java 异常堆栈
            if (LogParseCore.isLineStart(logText, i) && LogParseCore.isStackTraceStart(logText, i)) {
                inStackTrace = true
            }

            if (inStackTrace) {
                val lineEnd = logText.indexOf('\n', i).let { if (it == -1) n else it + 1 }
                withStyle(SpanStyle(color = stringColor)) {
                    append(logText.substring(i, lineEnd))
                }

                //判断是否退出堆栈
                if (lineEnd < n && !LogParseCore.isStackTraceLine(logText, lineEnd)) {
                    inStackTrace = false
                }

                i = lineEnd
                continue
            }

            //字符串
            if (logText[i] == '"' || logText[i] == '\'') {
                fun styleString(): Boolean {
                    val quote = logText[i]
                    val end = LogParseCore.findClosingQuote(logText, i, quote)

                    if (end != -1) {
                        withStyle(SpanStyle(color = stringColor)) {
                            append(logText.substring(i, end + 1))
                        }
                        i = end + 1
                        return true
                    }
                    return false
                }

                if (logText[i] == '\'') {
                    //单引号字符串开始前要求必须为空格
                    logText.getOrNull(i - 1)?.let { before ->
                        if (before == ' ' && styleString()) {
                            continue
                        }
                    }
                } else if (styleString()) {
                    continue
                }
            }

            //网站链接
            val linkMatch = LogParseCore.matchWebLink(logText, i)
            if (linkMatch != null) {
                withStyle(SpanStyle(color = linkColor)) {
                    append(linkMatch)
                }
                i += linkMatch.length
                continue
            }

            //时间
            val timeMatch = LogParseCore.matchTime(logText, i)
            if (timeMatch != null) {
                withStyle(SpanStyle(color = timeColor)) {
                    append(timeMatch)
                }
                i += timeMatch.length
                continue
            }

            //日志等级
            if (LogParseCore.isLogLevel(logText, i)) {
                val level = LogParseCore.matchLogLevel(logText, i)
                if (level != null) {
                    val rule = LogParseCore.findLevelRule(level)
                    withStyle(
                        SpanStyle(
                            color = rule?.textColor ?: defaultColor,
                            background = rule?.backgroundColor ?: Color.Unspecified
                        )
                    ) {
                        append(level)
                    }
                    i += level.length
                    continue
                }
            }

            //数字
            if (logText[i].isDigit()) {
                val segment = LogParseCore.scanNumericSegment(logText, i)
                if (segment != null) {
                    if (LogParseCore.isIndependentNumber(logText, i, segment.length)) {
                        withStyle(SpanStyle(color = numberColor)) {
                            append(segment)
                        }
                    } else {
                        append(segment)
                    }
                    i += segment.length
                    continue
                }
            }

            //包名
            val packageName = LogParseCore.scanPackageName(logText, i)
            if (packageName != null) {
                withStyle(SpanStyle(color = packageColor)) {
                    append(packageName)
                }
                i += packageName.length
                continue
            }

            append(logText[i])
            i++
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/screens/game/elements/log_parser/LogLevelRule.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 日志等级识别规则
 * @param identifiers 所有可识别的标识符
 * @param color 文本颜色
 * @param backgroundColor 背景颜色，可不设置
 */
data class LogLevelRule(
    val identifiers: List<String>,
    val textColor: Color,
    val backgroundColor: Color? = null
)

val INFO = LogLevelRule(
    identifiers = listOf("INFO", "Info"),
    textColor = Color.White,
    backgroundColor = Color(0xFF447152)
)

val ERROR = LogLevelRule(
    identifiers = listOf("ERROR", "Error"),
    textColor = Color(0xFF6AAB73),
    backgroundColor = null
)

val DEBUG = LogLevelRule(
    identifiers = listOf("DEBUG", "Debug"),
    textColor = Color.White,
    backgroundColor = Color(0xFF43698D)
)

val WARN = LogLevelRule(
    identifiers = listOf("WARN", "Warn"),
    textColor = Color.White,
    backgroundColor = Color(0xFF656E76)
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/screens/game/elements/log_parser/LogParseCore.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 日志解析的共用逻辑
 */
object LogParseCore {
    private val timePatterns = listOf(
        Regex("""\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?Z"""), // ISO-8601
        Regex("""\d{4}-\d{2}-\d{2} \d{1,2}:\d{2}:\d{2}"""),
        Regex("""\d{1,2}:\d{2}:\d{2}(?:\.\d{1,3})?""")
    )

    private val allLevelRules by lazy {
        listOf(INFO, ERROR, DEBUG, WARN)
    }

    fun matchTime(text: String, start: Int): String? {
        for (r in timePatterns) {
            val m = r.find(text, start)
            if (m != null && m.range.first == start) return m.value
        }
        return null
    }

    fun matchWebLink(text: String, start: Int): String? {
        if (
            !text.startsWith("http://", start) &&
            !text.startsWith("https://", start)
        ) {
            return null
        }

        var i = start
        val n = text.length

        while (i < n) {
            val c = text[i]
            if (
                c.isWhitespace() ||
                c == '"' ||
                c == '\'' ||
                c == '<' ||
                c == '>' ||
                c == '(' ||
                c == ')'
            ) {
                break
            }
            i++
        }

        return if (i > start) {
            text.substring(start, i)
        } else {
            null
        }
    }

    fun findClosingQuote(text: String, start: Int, quote: Char): Int {
        var i = start + 1
        while (i < text.length) {
            when {
                // 防跨行
                text[i] == '\n' -> return -1
                text[i] == quote && text[i - 1] != '\\' -> return i
            }
            i++
        }
        return -1
    }

    fun isLogLevel(text: String, start: Int): Boolean =
        start < text.length && text[start].isLetter() && (start == 0 || isWordBoundary(text[start - 1]))

    fun matchLogLevel(text: String, start: Int): String? {
        for (rule in allLevelRules) {
            for (id in rule.identifiers) {
                if (text.regionMatches(start, id, 0, id.length)) {
                    val end = start + id.length
                    if (end == text.length || isWordBoundary(text[end])) {
                        return id
                    }
                }
            }
        }
        return null
    }

    fun findLevelRule(level: String): LogLevelRule? =
        allLevelRules.firstOrNull {
            it.identifiers.any { id -> id.equals(level, true) }
        }

    fun scanNumericSegment(text: String, start: Int): String? {
        var i = start
        while (i < text.length && text[i].isDigit()) i++
        if (i == start) return null
        return text.substring(start, i)
    }

    fun isIndependentNumber(text: String, start: Int, length: Int): Boolean {
        val end = start + length
        val before = if (start == 0) ' ' else text[start - 1]
        val after = if (end >= text.length) ' ' else text[end]

        return !before.isLetterOrDigit() && !after.isLetterOrDigit()
    }

    fun scanPackageName(text: String, start: Int): String? {
        val n = text.length
        var i = start

        val before = if (start == 0) ' ' else text[start - 1]
        if (before != ' ') return null

        if (i >= n || !text[i].isLetter()) return null

        var lastDotIndex = -1
        var dotCount = 0

        while (i < n) {
            val c = text[i]
            when {
                c.isLetterOrDigit() -> i++
                c == '.' -> {
                    if (lastDotIndex == i - 1) return null
                    dotCount++
                    lastDotIndex = i
                    i++
                    if (i >= n || !text[i].isLetter()) return null
                }
                else -> break
            }
        }

        if (dotCount == 0) return null

        val end = i
        val after = if (end >= n) ' ' else text[end]
        if (after != ' ') return null

        return text.substring(start, end)
    }

    fun isStackTraceStart(text: String, offset: Int = 0): Boolean =
        text.startsWith("Caused by:", offset) ||
        text.startsWith("\tat ", offset) ||
        text.startsWith("    at ", offset) ||
        isExceptionDeclaration(text, offset)

    fun isStackTraceLine(text: String, offset: Int = 0): Boolean =
        text.startsWith("\tat ", offset) ||
        text.startsWith("    at ", offset) ||
        text.startsWith("Caused by:", offset)

    fun isExceptionDeclaration(text: String, start: Int): Boolean {
        var i = start
        while (i < text.length && (text[i].isLetterOrDigit() || text[i] == '.')) i++
        if (i <= start) return false
        val name = text.substring(start, i)
        return name.endsWith("Exception") || name.endsWith("Error")
    }

    fun isWordBoundary(c: Char): Boolean = !(c.isLetterOrDigit() || c == '_')

    fun isLineStart(text: String, i: Int): Boolean =
        i == 0 || text[i - 1] == '\n'
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/screens/main/control_editor/style_cabinet/OpenCabinetSource.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 打开样式收藏柜的来源
 */
enum class OpenCabinetSource {
    /**
     * 通过控制布局菜单打开收藏柜
     */
    Menu,

    /**
     * 通过控件样式对话框打开收藏柜
     */
    ControlStyle,

    /**
     * 通过摇杆样式列表对话框打开收藏柜
     */
    JoystickStyle,
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/Color.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



val primaryLight = ColorTheme(Color(0xFFA63A17), Color(0xFF723D57), Color(0xFF426469), Color(0xFF006684), Color(0xFF676014), Color(0xFF5E5E5F), Color(0xFF004814))
val onPrimaryLight = ColorTheme(Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF))
val primaryContainerLight = ColorTheme(Color(0xFFFE7A52), Color(0xFF9B607C), Color(0xFFB1D5DB), Color(0xFF4CAFD6), Color(0xFFEFE58B), Color(0xFFAEAEAE), Color(0xFF276E31))
val onPrimaryContainerLight = ColorTheme(Color(0xFF2F0700), Color(0xFFFFFFFF), Color(0xFF1E4146), Color(0xFF001B26), Color(0xFF1F1C00), Color(0xFF222324), Color(0xFFFFFFFF))
val secondaryLight = ColorTheme(Color(0xFF894F3D), Color(0xFF725762), Color(0xFF546163), Color(0xFF426372), Color(0xFF635F41), Color(0xFF5F5E5E), Color(0xFF4A6548))
val onSecondaryLight = ColorTheme(Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF))
val secondaryContainerLight = ColorTheme(Color(0xFFFFBBA7), Color(0xFFFFDAE8), Color(0xFFD8E6E9), Color(0xFFCAECFE), Color(0xFFEAE3BE), Color(0xFFE8E6E5), Color(0xFFCFEFCA))
val onSecondaryContainerLight = ColorTheme(Color(0xFF5C2B1C), Color(0xFF5B414D), Color(0xFF3E4B4D), Color(0xFF2E4F5D), Color(0xFF1E1C05), Color(0xFF4A4A4A), Color(0xFF365135))
val tertiaryLight = ColorTheme(Color(0xFF6E5E00), Color(0xFF773F27), Color(0xFF655975), Color(0xFF794C91), Color(0xFF406653), Color(0xFF615D5F), Color(0xFF003C77))
val onTertiaryLight = ColorTheme(Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF))
val tertiaryContainerLight = ColorTheme(Color(0xFFBAA015), Color(0xFFA26247), Color(0xFFD8C9E9), Color(0xFFC390DB), Color(0xFFC1ECD4), Color(0xFFB2ADAF), Color(0xFF2960A6))
val onTertiaryContainerLight = ColorTheme(Color(0xFF1A1500), Color(0xFFFFFFFF), Color(0xFF423751), Color(0xFF2B0041), Color(0xFF002114), Color(0xFF252324), Color(0xFFFFFFFF))
val errorLight = ColorTheme(Color(0xFFBA1A1A), Color(0xFFBA1A1A), Color(0xFFBA1A1A), Color(0xFFBA1A1A), Color(0xFFBA1A1A), Color(0xFFBA1A1A), Color(0xFFBA1A1A))
val onErrorLight = ColorTheme(Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF))
val errorContainerLight = ColorTheme(Color(0xFFFFDAD6), Color(0xFFFFDAD6), Color(0xFFFFDAD6), Color(0xFFFFDAD6), Color(0xFFFFDAD6), Color(0xFFFFDAD6), Color(0xFFFFDAD6))
val onErrorContainerLight = ColorTheme(Color(0xFF410002), Color(0xFF410002), Color(0xFF410002), Color(0xFF410002), Color(0xFF410002), Color(0xFF410002), Color(0xFF410002))
val backgroundLight = ColorTheme(Color(0xFFFFF8F6), Color(0xFFFFF8F8), Color(0xFFFAF9F9), Color(0xFFF6FAFD), Color(0xFFFEF9EB), Color(0xFFFCF8F8), Color(0xFFF7FBF2))
val onBackgroundLight = ColorTheme(Color(0xFF241916), Color(0xFF1F1A1C), Color(0xFF1A1C1C), Color(0xFF181C1F), Color(0xFF1D1C14), Color(0xFF1C1B1B), Color(0xFF181D18))
val surfaceLight = ColorTheme(Color(0xFFFFF8F6), Color(0xFFFFF8F8), Color(0xFFFAF9F9), Color(0xFFF6FAFD), Color(0xFFFEF9EB), Color(0xFFFCF8F8), Color(0xFFF7FBF2))
val onSurfaceLight = ColorTheme(Color(0xFF241916), Color(0xFF1F1A1C), Color(0xFF1A1C1C), Color(0xFF181C1F), Color(0xFF1D1C14), Color(0xFF1C1B1B), Color(0xFF181D18))
val surfaceVariantLight = ColorTheme(Color(0xFFFCDBD3), Color(0xFFF1DEE4), Color(0xFFDDE4E5), Color(0xFFDAE4EA), Color(0xFFE7E3D0), Color(0xFFE0E3E3), Color(0xFFDCE5D7))
val onSurfaceVariantLight = ColorTheme(Color(0xFF58423B), Color(0xFF504348), Color(0xFF414849), Color(0xFF3E484E), Color(0xFF49473A), Color(0xFF444748), Color(0xFF40493E))
val outlineLight = ColorTheme(Color(0xFF8B716A), Color(0xFF827378), Color(0xFF71787A), Color(0xFF6E797E), Color(0xFF7A7768), Color(0xFF747878), Color(0xFF707A6D))
val outlineVariantLight = ColorTheme(Color(0xFFDFC0B7), Color(0xFFD4C2C8), Color(0xFFC1C8C9), Color(0xFFBEC8CE), Color(0xFFCBC7B5), Color(0xFFC4C7C7), Color(0xFFC0C9BB))
val scrimLight = ColorTheme(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000), Color(0xFF000000), Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))
val inverseSurfaceLight = ColorTheme(Color(0xFF3B2D2A), Color(0xFF352F31), Color(0xFF2F3131), Color(0xFF2D3134), Color(0xFF323128), Color(0xFF313030), Color(0xFF2D322C))
val inverseOnSurfaceLight = ColorTheme(Color(0xFFFFEDE8), Color(0xFFF9EEF0), Color(0xFFF1F1F0), Color(0xFFEEF1F4), Color(0xFFF5F0E3), Color(0xFFF4F0EF), Color(0xFFEEF2E9))
val inversePrimaryLight = ColorTheme(Color(0xFFFFB59F), Color(0xFFF9B2D2), Color(0xFFA9CDD3), Color(0xFF73D2FB), Color(0xFFD2C972), Color(0xFFC7C6C6), Color(0xFF8ED88E))
val surfaceDimLight = ColorTheme(Color(0xFFEBD5D0), Color(0xFFE2D7DA), Color(0xFFDADADA), Color(0xFFD7DADE), Color(0xFFDEDACC), Color(0xFFDDD9D9), Color(0xFFD8DBD3))
val surfaceBrightLight = ColorTheme(Color(0xFFFFF8F6), Color(0xFFFFF8F8), Color(0xFFFAF9F9), Color(0xFFF6FAFD), Color(0xFFFEF9EB), Color(0xFFFCF8F8), Color(0xFFF7FBF2))
val surfaceContainerLowestLight = ColorTheme(Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF))
val surfaceContainerLowLight = ColorTheme(Color(0xFFFFF1ED), Color(0xFFFCF1F3), Color(0xFFF4F3F3), Color(0xFFF0F4F7), Color(0xFFF8F3E6), Color(0xFFF7F3F2), Color(0xFFF1F5EC))
val surfaceContainerLight = ColorTheme(Color(0xFFFFE9E4), Color(0xFFF7EBED), Color(0xFFEEEEEE), Color(0xFFEBEEF1), Color(0xFFF2EEE0), Color(0xFFF1EDEC), Color(0xFFECEFE6))
val surfaceContainerHighLight = ColorTheme(Color(0xFFFAE3DD), Color(0xFFF1E5E8), Color(0xFFE8E8E8), Color(0xFFE5E9EC), Color(0xFFEDE8DA), Color(0xFFEBE7E7), Color(0xFFE6E9E1))
val surfaceContainerHighestLight = ColorTheme(Color(0xFFF4DED8), Color(0xFFEBE0E2), Color(0xFFE3E2E2), Color(0xFFDFE3E6), Color(0xFFE7E2D5), Color(0xFFE5E2E1), Color(0xFFE0E4DB))

val primaryDark = ColorTheme(Color(0xFFFFB59F), Color(0xFFF9B2D2), Color(0xFFCEF3F9), Color(0xFF73D2FB), Color(0xFFD2C972), Color(0xFFC7C6C6), Color(0xFF8ED88E))
val onPrimaryDark = ColorTheme(Color(0xFF5F1600), Color(0xFF4F2039), Color(0xFF11353A), Color(0xFF003546), Color(0xFF353100), Color(0xFF2F3131), Color(0xFF00390F))
val primaryContainerDark = ColorTheme(Color(0xFFC4502B), Color(0xFF915873), Color(0xFFA5C9CF), Color(0xFF007EA2), Color(0xFF4E4800), Color(0xFF9B9B9B), Color(0xFF005219))
val onPrimaryContainerDark = ColorTheme(Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFF14383D), Color(0xFFFFFFFF), Color(0xFFEFE58B), Color(0xFF0B0C0D), Color(0xFFA6F2A5))
val secondaryDark = ColorTheme(Color(0xFFFFB59F), Color(0xFFE0BDCB), Color(0xFFBBC9CB), Color(0xFFAACBDD), Color(0xFFCDC7A3), Color(0xFFC8C6C6), Color(0xFFB0CFAB))
val onSecondaryDark = ColorTheme(Color(0xFF512214), Color(0xFF412A34), Color(0xFF263335), Color(0xFF113442), Color(0xFF343117), Color(0xFF303030), Color(0xFF1C361D))
val secondaryContainerDark = ColorTheme(Color(0xFF643122), Color(0xFF4F3641), Color(0xFF333F41), Color(0xFF204250), Color(0xFF4B482C), Color(0xFF3D3D3D), Color(0xFF294329))
val onSecondaryContainerDark = ColorTheme(Color(0xFFFFC8B9), Color(0xFFEBC7D5), Color(0xFFC5D3D6), Color(0xFFB4D6E8), Color(0xFFEAE3BE), Color(0xFFD3D0D0), Color(0xFFB9D9B5))
val tertiaryDark = ColorTheme(Color(0xFFF0D44C), Color(0xFFFFB598), Color(0xFFF5E9FF), Color(0xFFE7B3FF), Color(0xFFA6D0B9), Color(0xFFCBC5C7), Color(0xFFA7C8FF))
val onTertiaryDark = ColorTheme(Color(0xFF393000), Color(0xFF52220C), Color(0xFF362C45), Color(0xFF471C5F), Color(0xFF0F3727), Color(0xFF323031), Color(0xFF003061))
val tertiaryContainerDark = ColorTheme(Color(0xFFC4AA22), Color(0xFF97593F), Color(0xFFCCBDDD), Color(0xFFAF7EC7), Color(0xFF284E3C), Color(0xFFA09B9D), Color(0xFF004688))
val onTertiaryContainerDark = ColorTheme(Color(0xFF272000), Color(0xFFFFFFFF), Color(0xFF392F48), Color(0xFF000000), Color(0xFFC1ECD4), Color(0xFF0F0D0F), Color(0xFFD1E0FF))
val errorDark = ColorTheme(Color(0xFFFFB4AB), Color(0xFFFFB4AB), Color(0xFFFFB4AB), Color(0xFFFFB4AB), Color(0xFFFFB4AB), Color(0xFFFFB4AB), Color(0xFFFFB4AB))
val onErrorDark = ColorTheme(Color(0xFF690005), Color(0xFF690005), Color(0xFF690005), Color(0xFF690005), Color(0xFF690005), Color(0xFF690005), Color(0xFF690005))
val errorContainerDark = ColorTheme(Color(0xFF93000A), Color(0xFF93000A), Color(0xFF93000A), Color(0xFF93000A), Color(0xFF93000A), Color(0xFF93000A), Color(0xFF93000A))
val onErrorContainerDark = ColorTheme(Color(0xFFFFDAD6), Color(0xFFFFDAD6), Color(0xFFFFDAD6), Color(0xFFFFDAD6), Color(0xFFFFDAD6), Color(0xFFFFDAD6), Color(0xFFFFDAD6))
val backgroundDark = ColorTheme(Color(0xFF1C110E), Color(0xFF171214), Color(0xFF121414), Color(0xFF101416), Color(0xFF15140C), Color(0xFF141313), Color(0xFF101410))
val onBackgroundDark = ColorTheme(Color(0xFFF4DED8), Color(0xFFEBE0E2), Color(0xFFE3E2E2), Color(0xFFDFE3E6), Color(0xFFE7E2D5), Color(0xFFE5E2E1), Color(0xFFE0E4DB))
val surfaceDark = ColorTheme(Color(0xFF1C110E), Color(0xFF171214), Color(0xFF121414), Color(0xFF101416), Color(0xFF15140C), Color(0xFF141313), Color(0xFF101410))
val onSurfaceDark = ColorTheme(Color(0xFFF4DED8), Color(0xFFEBE0E2), Color(0xFFE3E2E2), Color(0xFFDFE3E6), Color(0xFFE7E2D5), Color(0xFFE5E2E1), Color(0xFFE0E4DB))
val surfaceVariantDark = ColorTheme(Color(0xFF58423B), Color(0xFF504348), Color(0xFF414849), Color(0xFF3E484E), Color(0xFF49473A), Color(0xFF444748), Color(0xFF40493E))
val onSurfaceVariantDark = ColorTheme(Color(0xFFDFC0B7), Color(0xFFD4C2C8), Color(0xFFC1C8C9), Color(0xFFBEC8CE), Color(0xFFCBC7B5), Color(0xFFC4C7C7), Color(0xFFC0C9BB))
val outlineDark = ColorTheme(Color(0xFFA68B83), Color(0xFF9D8C92), Color(0xFF8B9293), Color(0xFF889298), Color(0xFF949181), Color(0xFF8E9192), Color(0xFF8A9386))
val outlineVariantDark = ColorTheme(Color(0xFF58423B), Color(0xFF504348), Color(0xFF414849), Color(0xFF3E484E), Color(0xFF49473A), Color(0xFF444748), Color(0xFF40493E))
val scrimDark = ColorTheme(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000), Color(0xFF000000), Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))
val inverseSurfaceDark = ColorTheme(Color(0xFFF4DED8), Color(0xFFEBE0E2), Color(0xFFE3E2E2), Color(0xFFDFE3E6), Color(0xFFE7E2D5), Color(0xFFE5E2E1), Color(0xFFE0E4DB))
val inverseOnSurfaceDark = ColorTheme(Color(0xFF3B2D2A), Color(0xFF352F31), Color(0xFF2F3131), Color(0xFF2D3134), Color(0xFF323128), Color(0xFF313030), Color(0xFF2D322C))
val inversePrimaryDark = ColorTheme(Color(0xFFA63A17), Color(0xFF854D68), Color(0xFF426469), Color(0xFF006684), Color(0xFF676014), Color(0xFF5E5E5F), Color(0xFF246C2F))
val surfaceDimDark = ColorTheme(Color(0xFF1C110E), Color(0xFF171214), Color(0xFF121414), Color(0xFF101416), Color(0xFF15140C), Color(0xFF141313), Color(0xFF101410))
val surfaceBrightDark = ColorTheme(Color(0xFF443632), Color(0xFF3E373A), Color(0xFF38393A), Color(0xFF353A3C), Color(0xFF3B3930), Color(0xFF3A3939), Color(0xFF363A34))
val surfaceContainerLowestDark = ColorTheme(Color(0xFF160C09), Color(0xFF120D0F), Color(0xFF0D0E0F), Color(0xFF0A0F11), Color(0xFF0F0E07), Color(0xFF0E0E0E), Color(0xFF0B0F0B))
val surfaceContainerLowDark = ColorTheme(Color(0xFF241916), Color(0xFF1F1A1C), Color(0xFF1A1C1C), Color(0xFF181C1F), Color(0xFF1D1C14), Color(0xFF1C1B1B), Color(0xFF181D18))
val surfaceContainerDark = ColorTheme(Color(0xFF291D19), Color(0xFF241E20), Color(0xFF1E2020), Color(0xFF1C2023), Color(0xFF212017), Color(0xFF201F1F), Color(0xFF1C211B))
val surfaceContainerHighDark = ColorTheme(Color(0xFF342723), Color(0xFF2E282A), Color(0xFF292A2A), Color(0xFF262B2D), Color(0xFF2C2A21), Color(0xFF2A2A2A), Color(0xFF272B26))
val surfaceContainerHighestDark = ColorTheme(Color(0xFF3F322E), Color(0xFF393335), Color(0xFF333535), Color(0xFF313538), Color(0xFF37352C), Color(0xFF353434), Color(0xFF323630))

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/ColorTheme.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



data class ColorTheme(
    val embermire: Color,
    val velvetRose: Color,
    val mistwave: Color,
    val glacier: Color,
    val verdantField: Color,
    val urbanAsh: Color,
    val verdantDawn: Color
)

enum class ColorThemeType {
    DYNAMIC,
    EMBERMIRE,
    VELVET_ROSE,
    MISTWAVE,
    GLACIER,
    VERDANTFIELD,
    URBAN_ASH,
    VERDANT_DAWN,
    CUSTOM
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/Type.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



val AppTypography = Typography()

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/festivals/FestivalPalette.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 各效果在深浅主题下的绘制颜色
 */
object FestivalPalette {
    data class Rain(val streak: Int, val splash: Int)
    data class Snow(val flake: Int)
    data class Firework(
        /** 爆炸光点色彩，槽位数与 [dev.lumen.FireworksSimulator.BURST_COLOR_COUNT] 对应 */
        val bursts: List<Int>,
        /** 爆炸瞬间闪光 */
        val flash: Int,
        /** 火箭尾迹 */
        val rocket: Int,
        val additive: Boolean
    )
    data class Fireflies(
        val core: Int,
        val halo: Int,
        /** 月盘：水印化低透明度，不遮挡下层内容 */
        val moon: Int,
        /** 月晕：比月盘更淡 */
        val moonHalo: Int
    )
    data class Halloween(
        val bat: Int,
        val wispHalo: Int,
        val wispCore: Int
    )
    data class Valentines(val heart: Int)

    fun rain(isDark: Boolean): Rain = if (isDark) {
        Rain(streak = 0x66FFFFFF.toInt(), splash = 0x99FFFFFF.toInt())
    } else {
        Rain(streak = 0x4D5F7186.toInt(), splash = 0x8C5F7186.toInt())
    }

    fun snow(isDark: Boolean): Snow = if (isDark) {
        Snow(flake = 0x99FFFFFF.toInt())
    } else {
        Snow(flake = 0xCCA9B4BD.toInt())
    }

    fun firework(isDark: Boolean): Firework = if (isDark) {
        Firework(
            bursts = listOf(
                0xB3FFD166.toInt(),
                0xB3FF5E7E.toInt(),
                0xB34DE3FF.toInt(),
                0xB3C08BFF.toInt(),
                0xB37BFFC4.toInt()
            ),
            flash = 0xB3FFF8D9.toInt(),
            rocket = 0xFFF7F3E3.toInt(),
            additive = true
        )
    } else {
        Firework(
            bursts = listOf(
                0x99E09F1F.toInt(),
                0x99D6295E.toInt(),
                0x991F8FC9.toInt(),
                0x998C5BE0.toInt(),
                0x991F9E72.toInt()
            ),
            flash = 0x803D4A5C.toInt(),
            rocket = 0xF2E6A623.toInt(),
            additive = false
        )
    }

    /** 国庆限定：红金配色，呼应国旗与庆典 */
    fun fireworkNational(isDark: Boolean): Firework = if (isDark) {
        Firework(
            bursts = listOf(
                0xB3FF5252.toInt(),
                0xB3FFC94D.toInt(),
                0xB3FF8A3D.toInt(),
                0xB3FFE8B0.toInt(),
                0xB3FFB84D.toInt()
            ),
            flash = 0xB3FFE9C4.toInt(),
            rocket = 0xFFF2DCB0.toInt(),
            additive = true
        )
    } else {
        Firework(
            bursts = listOf(
                0x99D22B2B.toInt(),
                0x99C98F1F.toInt(),
                0x99D96A1F.toInt(),
                0x99A82A2A.toInt(),
                0x99B8861F.toInt()
            ),
            flash = 0x808A3A3A.toInt(),
            rocket = 0xF2D9A023.toInt(),
            additive = false
        )
    }

    fun fireflies(isDark: Boolean): Fireflies = if (isDark) {
        Fireflies(
            core = 0xFFFFF3B0.toInt(),
            halo = 0xCCFFD54F.toInt(),
            moon = 0x73F7F2DC.toInt(),
            moonHalo = 0x33F2E8BC.toInt()
        )
    } else {
        Fireflies(
            core = 0xFFC08008.toInt(),
            halo = 0x80B87400.toInt(),
            moon = 0x73E8D29A.toInt(),
            moonHalo = 0x33E0C98C.toInt()
        )
    }

    /** 万圣节 */
    fun halloween(isDark: Boolean): Halloween = if (isDark) {
        Halloween(
            bat = 0x8C5A5184.toInt(),
            wispHalo = 0x8C4DE88F.toInt(),
            wispCore = 0xFF8DFFAB.toInt()
        )
    } else {
        Halloween(
            bat = 0x9940384E.toInt(),
            wispHalo = 0x9935A35C.toInt(),
            wispCore = 0xCC2E9E58.toInt()
        )
    }

    /** 情人节/七夕 */
    fun valentines(isDark: Boolean): Valentines = if (isDark) {
        Valentines(heart = 0xB3FF6E8E.toInt())
    } else {
        Valentines(heart = 0x8CD63366.toInt())
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/festivals/FramePacer.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 帧步进限制器：以 60fps 为上限，决定每个 vsync 是否步进渲染。
 *
 * 在高于 60Hz 的屏幕上跳过多余的 vsync；判定采用余量携带方式，
 * 使 90Hz 等非整数倍刷新率的屏幕也能平均保持 60fps。
 * 纯 Kotlin 实现，可在 JVM 单元测试中运行。
 */
internal class FramePacer(
    private val targetFrameNanos: Long = DEFAULT_TARGET_FRAME_NANOS,
    private val skewNanos: Long = 1_500_000L
) {
    private var lastVsyncNanos = Long.MIN_VALUE
    private var lastStepNanos = Long.MIN_VALUE

    /** 报告一次 vsync；返回本次应步进的间隔（纳秒），返回 null 表示本帧跳过 */
    fun onVsync(frameNanos: Long): Long? {
        if (lastVsyncNanos == Long.MIN_VALUE) {
            lastVsyncNanos = frameNanos
            lastStepNanos = frameNanos
            return 0L
        }

        val elapsed = frameNanos - lastVsyncNanos
        if (elapsed < targetFrameNanos - skewNanos) return null

        // 余量带入下一帧判定，避免非整数倍屏幕上的节奏抖动
        lastVsyncNanos = frameNanos - (elapsed - targetFrameNanos).coerceAtMost(targetFrameNanos)
        val deltaNanos = frameNanos - lastStepNanos
        lastStepNanos = frameNanos
        return deltaNanos
    }

    /** 丢弃累计的余量，从头开始判定（恢复渲染时调用） */
    fun reset() {
        lastVsyncNanos = Long.MIN_VALUE
        lastStepNanos = Long.MIN_VALUE
    }

    companion object {
        const val DEFAULT_TARGET_FRAME_NANOS = 1_000_000_000L / 60L
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/festivals/simulations/BatSwarmSimulator.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 万圣节蝙蝠群与鬼火
 */
class BatSwarmSimulator(
    random: Random
) : ParticleSimulator(random) {

    /** 模拟时间（秒），供绘制层计算起伏姿态与火焰带形状 */
    val clock: Float
        get() = elapsed

    private var emberTimer = 0.8f

    override fun onUpdate(deltaSeconds: Float) {
        ensureBats()
        ensureWisps()
        spawnEmbers(deltaSeconds)

        for (particle in particles) {
            particle.px = particle.x
            particle.py = particle.y

            when (particle.state) {
                STATE_BAT, STATE_STARTLED -> updateBat(particle, deltaSeconds)
                STATE_WISP -> updateWisp(particle, deltaSeconds)
                STATE_TRAIL -> updateTrail(particle, deltaSeconds)
                STATE_SPARK -> updateSparkLike(particle, deltaSeconds)
                STATE_EMBER -> updateEmber(particle, deltaSeconds)
            }
        }
    }

    private fun updateBat(particle: Particle, deltaSeconds: Float) {
        val bob = sin(elapsed * BOB_FREQ + particle.phase) *
            BOB_AMP * density * (0.6f + particle.variant * 0.8f)
        particle.x += particle.vx * deltaSeconds
        particle.y += (particle.vy + bob) * deltaSeconds
        particle.rotation += particle.spin * deltaSeconds

        val margin = BAT_MARGIN * density
        val off = particle.x < -margin || particle.x > width + margin ||
            particle.y < -margin || particle.y > height + margin
        when {
            particle.state == STATE_BAT && off -> spawnEdgeBat(particle)
            // 惊飞的蝙蝠飞出屏幕后直接消亡，环境蝙蝠数量回归常态
            particle.state == STATE_STARTLED && off -> markDead(particle)
        }
    }

    private fun updateWisp(particle: Particle, deltaSeconds: Float) {
        // 窜跑状态机：冷却结束触发短时加速，速度平滑过渡
        particle.data[1] -= deltaSeconds
        val dashing = particle.data[2] > 0f
        if (dashing) {
            particle.data[2] -= deltaSeconds
        } else if (particle.data[1] <= 0f) {
            particle.data[2] = DASH_TIME_MIN + random.nextFloat() * (DASH_TIME_MAX - DASH_TIME_MIN)
            particle.data[1] = DASH_COOLDOWN_MIN + random.nextFloat() * (DASH_COOLDOWN_MAX - DASH_COOLDOWN_MIN)
        }
        val targetSpeed = particle.data[5] * if (dashing) DASH_SPEED_MULT else 1f
        particle.data[3] += (targetSpeed - particle.data[3]) * (deltaSeconds * SPEED_LERP).coerceAtMost(1f)

        // 曲率漂移：曲率值缓慢随机演化并被缓慢振荡的偏置拉回，
        // 转向量正比于速度，轨迹呈连绵变化的 C 形/S 形弧线；窜跑时弧线拉直一些
        var curvature = particle.data[6]
        curvature += (random.nextFloat() - 0.5f) * CURV_DRIFT * deltaSeconds
        val bias = sin(elapsed * CURV_BIAS_FREQ + particle.rotation) * MAX_CURVATURE * 0.6f
        curvature += (bias - curvature) * (deltaSeconds * CURV_BIAS_LERP).coerceAtMost(1f)
        curvature = curvature.coerceIn(-MAX_CURVATURE, MAX_CURVATURE)
        particle.data[6] = curvature

        val turn = curvature * particle.data[3] * if (dashing) DASH_TURN_SCALE else 1f
        var angle = particle.phase + turn * deltaSeconds

        // 靠近边缘时平滑转向屏幕中心，避免冲出边界
        val steerMargin = WISP_STEER_MARGIN * density
        val nearEdge = particle.x < steerMargin || particle.x > width - steerMargin ||
            particle.y < steerMargin || particle.y > height - steerMargin
        if (nearEdge) {
            val toCenter = atan2(height * 0.5f - particle.y, width * 0.5f - particle.x)
            angle = angle + shortestAngle(angle, toCenter) * (deltaSeconds * 4f).coerceAtMost(1f)
        }

        particle.phase = angle
        particle.x += cos(angle) * particle.data[3] * deltaSeconds
        particle.y += sin(angle) * particle.data[3] * deltaSeconds

        particle.life += deltaSeconds
        val blink = sin(elapsed * particle.data[0] + particle.rotation)
        particle.alpha = 0.55f + 0.35f * (if (blink > 0f) blink * blink else 0f)

        // 拖尾粒子：钉在生成位置，仅随寿命渐隐，构成纯粹的历史移动尾迹
        particle.data[4] -= deltaSeconds
        if (particle.data[4] <= 0f) {
            particle.data[4] = TRAIL_INTERVAL
            spawn {
                state = STATE_TRAIL
                x = particle.x - cos(particle.phase) * particle.size * 0.6f
                y = particle.y - sin(particle.phase) * particle.size * 0.6f
                px = x
                py = y
                vx = 0f
                vy = 0f
                size = particle.size * (0.5f + random.nextFloat() * 0.2f)
                alpha = 0.8f
                life = 0f
                maxLife = TRAIL_LIFE_MIN + random.nextFloat() * (TRAIL_LIFE_MAX - TRAIL_LIFE_MIN)
                colorIndex = WISP_COLOR
            }
        }
    }

    private fun updateTrail(particle: Particle, deltaSeconds: Float) {
        particle.life += deltaSeconds
        if (particle.life >= particle.maxLife) return
        particle.alpha = (1f - particle.life / particle.maxLife) * 0.8f
    }

    private fun updateSparkLike(particle: Particle, deltaSeconds: Float) {
        val drag = 1f - SPARK_DRAG * deltaSeconds
        particle.vx *= drag
        particle.vy = particle.vy * drag + SPARK_GRAVITY * density * deltaSeconds
        particle.x += particle.vx * deltaSeconds
        particle.y += particle.vy * deltaSeconds
        particle.life += deltaSeconds
        if (particle.life >= particle.maxLife) return
        val progress = particle.life / particle.maxLife
        // 尾段闪烁渐隐
        val flicker = if (progress > 0.55f) 0.4f + random.nextFloat() * 0.6f else 1f
        particle.alpha = (1f - progress) * flicker
    }

    private fun updateEmber(particle: Particle, deltaSeconds: Float) {
        particle.life += deltaSeconds
        if (particle.life >= particle.maxLife) return

        val progress = particle.life / particle.maxLife
        // 螺旋飘忽：横向速度按正弦摆动，半径随高度增大；上升逐渐减速
        val sway = sin(particle.life * particle.data[0] + particle.phase) *
            particle.data[1] * particle.data[0] * (0.4f + progress)
        particle.x += sway * deltaSeconds
        particle.y -= particle.data[2] * (1f - progress * 0.55f) * deltaSeconds

        particle.size = particle.data[3] * (1f - progress * 0.55f)
        val flicker = 0.7f + 0.3f * sin(particle.life * EMBER_FLICKER_FREQ + particle.rotation)
        particle.alpha = (1f - progress) * flicker.coerceIn(0f, 1f)
    }

    /** 点击交互：惊飞一小群蝙蝠 + 四溅一簇鬼火火花 */
    fun startleAt(x: Float, y: Float) {
        if (width <= 0f || height <= 0f) return
        drainSpawns()

        val startled = particles.count { it.state == STATE_STARTLED }
        if (startled < MAX_STARTLED) {
            val count = (3 + random.nextInt(3)).coerceAtMost(MAX_STARTLED - startled)
            repeat(count) {
                spawn {
                    state = STATE_STARTLED
                    this.x = x + (random.nextFloat() - 0.5f) * dp(24f)
                    this.y = (y + (random.nextFloat() - 0.5f) * dp(24f)).coerceIn(dp(10f), height - dp(10f))
                    px = this.x
                    py = this.y
                    val angle = random.nextFloat() * KT_PI2
                    val speed = dp(190f + random.nextFloat() * 140f)
                    vx = cos(angle) * speed
                    vy = sin(angle) * speed
                    variant = 0.25f + random.nextFloat() * 0.45f
                    size = dp(8f + variant * 8f)
                    spin = FLAP_BASE + random.nextFloat() * FLAP_RANGE
                    rotation = random.nextFloat() * KT_PI2
                    phase = random.nextFloat() * KT_PI2
                    alpha = 1f
                    maxLife = 0f
                }
            }
        }

        val sparks = (8 + random.nextInt(7)).coerceAtMost(MAX_SPARKS - particles.count { it.state == STATE_SPARK })
        repeat(sparks.coerceAtLeast(0)) {
            spawn {
                state = STATE_SPARK
                this.x = x + (random.nextFloat() - 0.5f) * dp(12f)
                this.y = y + (random.nextFloat() - 0.5f) * dp(12f)
                px = this.x
                py = this.y
                val angle = random.nextFloat() * KT_PI2
                val speed = dp(170f + random.nextFloat() * 190f)
                vx = cos(angle) * speed
                vy = sin(angle) * speed
                size = dp(1.4f + random.nextFloat() * 1.2f)
                alpha = 1f
                life = 0f
                maxLife = 0.5f + random.nextFloat() * 0.5f
                colorIndex = WISP_COLOR
            }
        }
        drainSpawns()
    }

    private fun spawnEmbers(deltaSeconds: Float) {
        emberTimer -= deltaSeconds
        if (emberTimer > 0f) return
        emberTimer = EMBER_INTERVAL_MIN + random.nextFloat() * (EMBER_INTERVAL_MAX - EMBER_INTERVAL_MIN)
        if (particles.count { it.state == STATE_EMBER } >= MAX_EMBERS) return

        repeat(1 + random.nextInt(2)) {
            spawn {
                state = STATE_EMBER
                val baseSize = dp(2.6f + random.nextFloat() * 2.8f)
                x = random.nextFloat() * width
                y = height + baseSize
                px = x
                py = y
                phase = random.nextFloat() * KT_PI2
                rotation = random.nextFloat() * KT_PI2
                data = floatArrayOf(
                    EMBER_SPIRAL_FREQ_MIN + random.nextFloat() * (EMBER_SPIRAL_FREQ_MAX - EMBER_SPIRAL_FREQ_MIN),
                    dp(30f + random.nextFloat() * 60f),
                    dp(60f + random.nextFloat() * 70f),
                    baseSize
                )
                size = baseSize
                alpha = 1f
                life = 0f
                maxLife = EMBER_LIFE_MIN + random.nextFloat() * (EMBER_LIFE_MAX - EMBER_LIFE_MIN)
                colorIndex = WISP_COLOR
            }
        }
    }

    private fun ensureBats() {
        if (particles.any { it.state == STATE_BAT }) return
        repeat(scaledCount(7)) {
            spawn {
                initBatBody(this)
                spawnEdgeBat(this)
            }
        }
    }

    private fun spawnEdgeBat(particle: Particle) {
        val margin = BAT_MARGIN * density
        val speed = dp(60f + random.nextFloat() * 90f)
        val angleDeg: Float
        when (random.nextInt(4)) {
            0 -> {
                particle.x = -margin
                particle.y = random.nextFloat() * height
                angleDeg = -35f + random.nextFloat() * 70f
            }

            1 -> {
                particle.x = width + margin
                particle.y = random.nextFloat() * height
                angleDeg = 145f + random.nextFloat() * 70f
            }

            2 -> {
                particle.x = random.nextFloat() * width
                particle.y = -margin
                angleDeg = 55f + random.nextFloat() * 70f
            }

            else -> {
                particle.x = random.nextFloat() * width
                particle.y = height + margin
                angleDeg = 235f + random.nextFloat() * 70f
            }
        }
        val angle = (angleDeg.toDouble() * PI / 180.0).toFloat()
        particle.vx = cos(angle) * speed
        particle.vy = sin(angle) * speed
        particle.px = particle.x
        particle.py = particle.y
        particle.state = STATE_BAT
        particle.maxLife = 0f
        particle.alpha = 1f
    }

    private fun initBatBody(particle: Particle) {
        particle.variant = random.nextFloat()
        particle.size = dp(8f + particle.variant * 8f)
        // 少量大蝙蝠制造前后层次
        if (random.nextFloat() < 0.2f) {
            particle.size = dp(16f + random.nextFloat() * 4f)
        }
        particle.spin = FLAP_BASE + random.nextFloat() * FLAP_RANGE
        particle.rotation = random.nextFloat() * KT_PI2
        particle.phase = random.nextFloat() * KT_PI2
    }

    private fun ensureWisps() {
        if (particles.any { it.state == STATE_WISP }) return
        repeat(scaledCount(9)) {
            spawn {
                state = STATE_WISP
                val margin = WISP_STEER_MARGIN * density
                x = margin + random.nextFloat() * (width - margin * 2f).coerceAtLeast(1f)
                y = margin + random.nextFloat() * (height * 0.8f - margin).coerceAtLeast(1f)
                px = x
                py = y
                size = dp(3f + random.nextFloat() * 2.4f)
                data = floatArrayOf(
                    1.4f + random.nextFloat() * 1.1f,
                    random.nextFloat() * DASH_COOLDOWN_MAX,
                    0f,
                    0f,
                    0f,
                    dp(60f + random.nextFloat() * 50f),
                    0f
                )
                data[3] = data[5]
                phase = random.nextFloat() * KT_PI2
                rotation = random.nextFloat() * KT_PI2
                alpha = 0.7f
                maxLife = 0f
                life = 0f
                colorIndex = WISP_COLOR
            }
        }
    }

    /** [from] 到 [to] 的最短角差（弧度，-π..π） */
    private fun shortestAngle(from: Float, to: Float): Float {
        val diff = (to - from) % KT_PI2
        return when {
            diff > PI.toFloat() -> diff - KT_PI2
            diff < -PI.toFloat() -> diff + KT_PI2
            else -> diff
        }
    }

    companion object {
        const val STATE_BAT = 0
        const val STATE_WISP = 1
        /** 被点击惊飞的蝙蝠：飞出屏幕后消亡而非重生 */
        const val STATE_STARTLED = 2
        /** 鬼火拖尾小光点 */
        const val STATE_TRAIL = 3
        /** 自底部螺旋升起的火焰余烬 */
        const val STATE_EMBER = 4
        /** 点击四溅的鬼火火花 */
        const val STATE_SPARK = 5
        const val WISP_COLOR = 0

        private const val BAT_MARGIN = 30f
        private const val BOB_FREQ = 2.2f
        private const val BOB_AMP = 14f
        private const val FLAP_BASE = 34f
        private const val FLAP_RANGE = 18f
        private const val MAX_STARTLED = 12
        private const val KT_PI2 = (PI * 2.0).toFloat()

        /** 鬼火游走与窜跑：曲率漂移形成连绵弧线路径 */
        private const val MAX_CURVATURE = 0.004f
        private const val CURV_DRIFT = 0.02f
        private const val CURV_BIAS_FREQ = 0.3f
        private const val CURV_BIAS_LERP = 0.6f
        private const val DASH_SPEED_MULT = 3.2f
        private const val DASH_TURN_SCALE = 0.55f
        private const val DASH_TIME_MIN = 0.25f
        private const val DASH_TIME_MAX = 0.55f
        private const val DASH_COOLDOWN_MIN = 0.9f
        private const val DASH_COOLDOWN_MAX = 2.2f
        private const val SPEED_LERP = 6f
        private const val WISP_STEER_MARGIN = 48f

        /** 拖尾 */
        private const val TRAIL_INTERVAL = 0.12f
        private const val TRAIL_LIFE_MIN = 0.28f
        private const val TRAIL_LIFE_MAX = 0.5f

        /** 余烬 */
        private const val EMBER_INTERVAL_MIN = 0.4f
        private const val EMBER_INTERVAL_MAX = 0.85f
        private const val EMBER_LIFE_MIN = 2f
        private const val EMBER_LIFE_MAX = 4f
        private const val EMBER_SPIRAL_FREQ_MIN = 3.5f
        private const val EMBER_SPIRAL_FREQ_MAX = 7f
        private const val EMBER_FLICKER_FREQ = 17f
        private const val MAX_EMBERS = 24

        /** 火花 */
        private const val SPARK_DRAG = 2.2f
        private const val SPARK_GRAVITY = 380f
        private const val MAX_SPARKS = 40

        /** 振翅的瞬时翼尖摆动系数（-1..1），供绘制层计算翼形 */
        fun wingAngle(particle: Particle): Float = sin(particle.rotation)

        /** 蝙蝠纵向瞬时速度（px/s），供绘制层估算俯仰姿态 */
        fun bobVelocity(particle: Particle, elapsed: Float, density: Float): Float {
            return cos(elapsed * BOB_FREQ + particle.phase) * BOB_AMP * density *
                (0.6f + particle.variant * 0.8f)
        }
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/festivals/simulations/FirefliesSimulator.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



class Firefly(
    val centerX: Float,
    val centerY: Float,
    val radiusX: Float,
    val radiusY: Float,
    val freqX: Float,
    val freqY: Float,
    val phase: Float,
    val blinkFreq: Float
) {
    var x = 0f
        private set
    var y = 0f
        private set
    var alpha = 0f
        private set

    fun update(elapsed: Float) {
        x = centerX + sin(elapsed * freqX + phase) * radiusX
        y = centerY + sin(elapsed * freqY + phase * 1.7f) * radiusY
        val blink = sin(elapsed * blinkFreq + phase * 11f)
        alpha = 0.22f + 0.78f * (if (blink > 0f) blink * blink * blink else 0f)
    }
}

class FirefliesSimulator(
    random: Random
) : ParticleSimulator(random) {

    val flies = ArrayList<Firefly>()

    var moonX = 0f
        private set
    var moonY = 0f
        private set
    var moonRadius = 0f
        private set

    /** 满月光晕呼吸系数 */
    val moonGlow: Float
        get() = 0.925f + sin(elapsed * MOON_BREATH_FREQ) * 0.075f

    override fun onUpdate(deltaSeconds: Float) {
        if (width <= 0f || height <= 0f) return

        moonRadius = dp(22f)
        moonX = width * 0.78f
        moonY = height * 0.16f

        if (flies.isEmpty()) {
            repeat(22) {
                val radiusX = dp(50f + random.nextFloat() * 120f)
                val radiusY = dp(30f + random.nextFloat() * 90f)
                flies.add(
                    Firefly(
                        centerX = radiusX + random.nextFloat() * (width - radiusX * 2f).coerceAtLeast(1f),
                        centerY = height * 0.2f + radiusY + random.nextFloat() * (height * 0.65f - radiusY * 2f).coerceAtLeast(1f),
                        radiusX = radiusX,
                        radiusY = radiusY,
                        freqX = 0.06f + random.nextFloat() * 0.11f,
                        freqY = 0.09f + random.nextFloat() * 0.15f,
                        phase = random.nextFloat() * KT_PI2,
                        blinkFreq = 0.7f + random.nextFloat() * 1.1f
                    )
                )
            }
        }

        for (fly in flies) {
            fly.update(elapsed)
        }
    }

    companion object {
        private const val MOON_BREATH_FREQ = 0.45f
        private const val KT_PI2 = (PI * 2.0).toFloat()
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/festivals/simulations/FireworksSimulator.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



class FireworksSimulator(
    random: Random,
    private val grand: Boolean = false
) : ParticleSimulator(random) {
    private var nextLaunch = FIRST_LAUNCH_DELAY
    private var burstHue = 0
    private var salvosLeft = 0
    private var salvoDelay = 0f

    override fun onUpdate(deltaSeconds: Float) {
        nextLaunch -= deltaSeconds
        if (nextLaunch <= 0f) {
            launch(
                x = width * (0.15f + random.nextFloat() * 0.7f),
                targetY = height * (0.12f + random.nextFloat() * 0.3f)
            )
            nextLaunch = if (grand) {
                random.nextFloat() * 2.4f + 2.6f
            } else {
                random.nextFloat() * 2.0f + 1.4f
            }
        }

        // 短时间差内逐枚升空，可链式触发
        if (salvosLeft > 0) {
            salvoDelay -= deltaSeconds
            if (salvoDelay <= 0f) {
                salvosLeft--
                launch(
                    x = width * (0.15f + random.nextFloat() * 0.7f),
                    targetY = height * (0.12f + random.nextFloat() * 0.3f)
                )
                salvoDelay = SALVO_MIN_DELAY + random.nextFloat() * (SALVO_MAX_DELAY - SALVO_MIN_DELAY)
            }
        }

        val dragFactor = exp(-DRAG * deltaSeconds)
        for (particle in particles) {
            particle.px = particle.x
            particle.py = particle.y

            when (particle.state) {
                STATE_ROCKET -> {
                    particle.vy += GRAVITY * density * deltaSeconds
                    // 弯道火箭：横向正弦加速度画出小幅 S 形
                    if (particle.spin != 0f) {
                        particle.vx += particle.spin * sin(particle.life * CURVE_FREQ + particle.phase) * deltaSeconds
                    }
                    particle.x += particle.vx * deltaSeconds
                    particle.y += particle.vy * deltaSeconds
                    particle.life += deltaSeconds
                    if (particle.vy >= -RELEASE_VELOCITY * density || particle.y <= particle.size) {
                        explode(particle)
                    }
                }

                STATE_BURST, STATE_SPLIT, STATE_FLASH -> {
                    particle.vx *= dragFactor
                    particle.vy = particle.vy * dragFactor + GRAVITY * density * deltaSeconds * 0.55f
                    particle.x += particle.vx * deltaSeconds
                    particle.y += particle.vy * deltaSeconds
                    particle.life += deltaSeconds

                    // 分叉烟花
                    // 主光点在存活的某个时刻再次炸开成小光点
                    if (particle.state == STATE_SPLIT && particle.life >= particle.rotation) {
                        splitBurst(particle)
                        continue
                    }
                    if (particle.life >= particle.maxLife) continue

                    val progress = particle.life / particle.maxLife
                    // 尾段随机闪烁
                    val flicker = if (progress > 0.75f) {
                        0.35f + random.nextFloat() * 0.65f
                    } else {
                        1f
                    }
                    particle.alpha = (1f - progress) * flicker
                }
            }
        }
    }

    fun burstAt(x: Float, targetY: Float) {
        if (width <= 0f || height <= 0f) return
        drainSpawns()
        if (particles.count { it.state == STATE_ROCKET } >= MAX_ROCKETS) return
        launchRocket(
            x = x.coerceIn(width * 0.05f, width * 0.95f),
            targetY = targetY.coerceIn(height * 0.08f, height * 0.85f)
        )
        drainSpawns()
    }

    private fun launch(x: Float, targetY: Float) {
        if (width <= 0f || height <= 0f) return
        drainSpawns()
        if (particles.count { it.state == STATE_ROCKET } >= MAX_ROCKETS) return
        launchRocket(x, targetY)
        val salvoChance = if (grand) SALVO_CHANCE_GRAND else SALVO_CHANCE
        if (random.nextFloat() < salvoChance) {
            salvosLeft += 1 + random.nextInt(2)
            if (salvoDelay <= 0f) {
                salvoDelay = SALVO_MIN_DELAY + random.nextFloat() * (SALVO_MAX_DELAY - SALVO_MIN_DELAY)
            }
        }
    }

    private fun launchRocket(x: Float, targetY: Float) {
        spawn {
            state = STATE_ROCKET
            this.x = x
            this.y = height + dp(6f)
            px = x
            py = y
            val rise = this.y - targetY
            vy = -sqrt(2f * GRAVITY * density * rise)

            // 控制轨迹形态
            val trajectory = random.nextFloat()
            val flightTime =
                ((abs(vy) - RELEASE_VELOCITY * density) / (GRAVITY * density)).coerceAtLeast(0.1f)
            // 水平位移不得越过屏幕左右 8% 的安全区
            val minX = width * 0.08f
            val maxX = width * 0.92f
            when {
                // 直线
                trajectory < TRAJECTORY_TILTED_FROM -> {
                    vx = (random.nextFloat() - 0.5f) * dp(30f)
                    val finalX = (x + vx * flightTime).coerceIn(minX, maxX)
                    vx = (finalX - x) / flightTime
                }
                // 斜向
                trajectory < TRAJECTORY_CURVE_FROM -> {
                    val towardCenter = if (x < width * 0.5f) 1f else -1f
                    val tiltFactor = 0.14f + random.nextFloat() * 0.16f
                    val drift = abs(vy) * tiltFactor * flightTime
                    val finalX = if (towardCenter > 0f) {
                        minOf(x + drift, maxX)
                    } else {
                        maxOf(x - drift, minX)
                    }
                    vx = (finalX - x) / flightTime
                }
                // 小幅弯道
                else -> {
                    vx = (random.nextFloat() - 0.5f) * dp(30f)
                    val finalX = (x + vx * flightTime).coerceIn(minX, maxX)
                    vx = (finalX - x) / flightTime
                    // 弯道位移上限为 2·spin/ω²，据此限制强度，漂移不越过安全区
                    val available = minOf(x - minX, maxX - x) * 0.6f
                    val maxSpin = available * CURVE_FREQ * CURVE_FREQ / 2f
                    spin = (if (random.nextBoolean()) 1f else -1f) *
                        minOf(dp(40f + random.nextFloat() * 50f), maxSpin)
                }
            }

            phase = random.nextFloat() * KT_PI2
            rotation = nextBurstStyle().toFloat()
            size = dp(2f)
            alpha = 1f
            life = 0f
            maxLife = 0f
            colorIndex = nextBurstColor()
        }
    }

    private fun explode(rocket: Particle) {
        when (rocket.rotation.toInt()) {
            STYLE_CROSSETTE -> explodeCrossette(rocket)
            STYLE_DOUBLE -> explodeDouble(rocket)
            else -> explodeRing(rocket)
        }

        repeat(FLASH_COUNT) {
            spawn {
                state = STATE_FLASH
                x = rocket.x
                y = rocket.y
                px = x
                py = y
                vx = (random.nextFloat() - 0.5f) * dp(60f)
                vy = (random.nextFloat() - 0.5f) * dp(60f)
                size = dp(3.2f)
                alpha = 1f
                life = 0f
                maxLife = 0.16f + random.nextFloat() * 0.08f
                colorIndex = FLASH_COLOR
            }
        }

        markDead(rocket)
    }

    private fun explodeRing(rocket: Particle) {
        // 粒子量克制，视觉密度由绘制层的光晕补偿
        val count = if (grand) 44 + random.nextInt(20) else 30 + random.nextInt(14)
        repeat(count) {
            spawnBurstParticle(rocket, splitAt = 0f)
        }
    }

    private fun explodeDouble(rocket: Particle) {
        val count = if (grand) 40 + random.nextInt(18) else 28 + random.nextInt(12)
        repeat(count) { index ->
            val outer = index % 5 < 3
            spawnBurstParticle(
                rocket,
                splitAt = 0f,
                speedScale = if (outer) 1f else 0.45f,
                sizeScale = if (outer) 1f else 0.7f,
                lifeScale = if (outer) 1f else 0.75f
            )
        }
    }

    private fun explodeCrossette(rocket: Particle) {
        val primaries = if (grand) 12 + random.nextInt(5) else 10 + random.nextInt(4)
        repeat(primaries) {
            val maxLife = (if (grand) 1.4f else 1.2f) + random.nextFloat() * 0.6f
            spawnBurstParticle(rocket, splitAt = maxLife * (0.45f + random.nextFloat() * 0.25f), lifeOverride = maxLife)
        }
    }

    private fun spawnBurstParticle(
        rocket: Particle,
        splitAt: Float,
        speedScale: Float = 1f,
        sizeScale: Float = 1f,
        lifeScale: Float = 1f,
        lifeOverride: Float = 0f
    ) {
        spawn {
            state = if (splitAt > 0f) STATE_SPLIT else STATE_BURST
            val angle = random.nextFloat() * KT_PI2
            val baseSpeed = if (grand) 190f + random.nextFloat() * 330f else 160f + random.nextFloat() * 280f
            val speed = dp(baseSpeed) * (0.55f + random.nextFloat() * 0.45f) * speedScale
            x = rocket.x
            y = rocket.y
            px = x
            py = y
            vx = cos(angle) * speed
            vy = sin(angle) * speed
            size = dp(2f + random.nextFloat() * 1.6f) * sizeScale
            alpha = 1f
            life = 0f
            maxLife = (if (lifeOverride > 0f) lifeOverride else if (grand) 1.3f + random.nextFloat() * 1.2f else 1.1f + random.nextFloat() * 1.1f) * lifeScale
            colorIndex = rocket.colorIndex
            phase = random.nextFloat() * KT_PI2
            rotation = splitAt
        }
    }

    private fun splitBurst(primary: Particle) {
        val count = 3 + random.nextInt(2)
        repeat(count) {
            val angle = random.nextFloat() * KT_PI2
            val speed = dp(80f + random.nextFloat() * 110f)
            spawn {
                state = STATE_BURST
                x = primary.x
                y = primary.y
                px = x
                py = y
                vx = primary.vx * 0.25f + cos(angle) * speed
                vy = primary.vy * 0.25f + sin(angle) * speed
                size = dp(1.2f + random.nextFloat() * 0.9f)
                alpha = 1f
                life = 0f
                maxLife = 0.5f + random.nextFloat() * 0.4f
                colorIndex = primary.colorIndex
                phase = random.nextFloat() * KT_PI2
            }
        }
        markDead(primary)
    }

    private fun nextBurstColor(): Int {
        burstHue = (burstHue + 1) % BURST_COLOR_COUNT
        return burstHue
    }

    private fun nextBurstStyle(): Int {
        val roll = random.nextFloat()
        val crossette = if (grand) 0.40f else 0.30f
        val double = if (grand) 0.30f else 0.25f
        return when {
            roll < crossette -> STYLE_CROSSETTE
            roll < crossette + double -> STYLE_DOUBLE
            else -> STYLE_RING
        }
    }

    companion object {
        const val STATE_ROCKET = 0
        const val STATE_BURST = 1
        const val STATE_FLASH = 2
        const val STATE_SPLIT = 3
        const val BURST_COLOR_COUNT = 5
        const val FLASH_COLOR = BURST_COLOR_COUNT

        private const val GRAVITY = 420f
        private const val DRAG = 1.7f
        private const val RELEASE_VELOCITY = 55f
        private const val MAX_ROCKETS = 5
        private const val FLASH_COUNT = 2
        private const val KT_PI2 = (PI * 2.0).toFloat()

        const val SALVO_CHANCE = 0.35f
        const val SALVO_CHANCE_GRAND = 0.45f
        private const val SALVO_MIN_DELAY = 0.3f
        private const val SALVO_MAX_DELAY = 0.7f

        private const val TRAJECTORY_TILTED_FROM = 0.40f
        private const val TRAJECTORY_CURVE_FROM = 0.70f
        private const val CURVE_FREQ = 1.6f

        private const val STYLE_RING = 0
        private const val STYLE_CROSSETTE = 1
        private const val STYLE_DOUBLE = 2

        private const val FIRST_LAUNCH_DELAY = 0.9f
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/festivals/simulations/HeartsSimulator.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



class HeartsSimulator(
    random: Random
) : ParticleSimulator(random) {

    override fun onUpdate(deltaSeconds: Float) {
        if (particles.none { it.state == STATE_RISING }) {
            repeat(scaledCount(42)) {
                spawn { initHeart(this, random.nextFloat() * height) }
            }
        }

        val dragFactor = 1f - BURST_DRAG * deltaSeconds
        for (particle in particles) {
            particle.px = particle.x
            particle.py = particle.y

            when (particle.state) {
                STATE_RISING -> {
                    particle.x += sin(elapsed * SWAY_FREQ + particle.phase) * SWAY_AMP * density * deltaSeconds
                    particle.y += particle.vy * deltaSeconds
                    particle.rotation = sin(elapsed * ROCK_FREQ + particle.phase) * ROCK_ANGLE

                    if (particle.y < -particle.size * 2f) {
                        initHeart(particle, height + particle.size * 2f)
                    }
                }

                STATE_BURSTING -> {
                    particle.vx *= dragFactor
                    particle.vy = particle.vy * dragFactor + BURST_GRAVITY * density * deltaSeconds
                    particle.x += particle.vx * deltaSeconds
                    particle.y += particle.vy * deltaSeconds
                    particle.rotation += particle.spin * deltaSeconds
                    particle.life += deltaSeconds
                    if (particle.life >= particle.maxLife) continue
                    particle.alpha = 1f - particle.life / particle.maxLife
                }
            }
        }
    }

    /** 在点击处爆出一簇向上飘散的小爱心 */
    fun burstHearts(x: Float, y: Float) {
        if (width <= 0f || height <= 0f) return
        drainSpawns()
        val count = 6 + random.nextInt(5)
        repeat(count) {
            spawn {
                state = STATE_BURSTING
                this.x = x + (random.nextFloat() - 0.5f) * dp(20f)
                this.y = y + (random.nextFloat() - 0.5f) * dp(16f)
                px = this.x
                py = this.y
                // 扇形向上飘散
                val angle = (-150f + random.nextFloat() * 120f) * DEG_TO_RAD
                val speed = dp(120f + random.nextFloat() * 150f)
                vx = cos(angle) * speed
                vy = sin(angle) * speed
                size = dp(5f + random.nextFloat() * 4f)
                spin = (random.nextFloat() - 0.5f) * 2.4f
                rotation = 0f
                alpha = 1f
                life = 0f
                maxLife = 1.1f + random.nextFloat() * 0.9f
                colorIndex = 0
            }
        }
        drainSpawns()
    }

    /** [startY] 为爱心中心的初始纵坐标 */
    private fun initHeart(particle: Particle, startY: Float) {
        particle.state = STATE_RISING
        particle.variant = random.nextFloat()
        particle.phase = random.nextFloat() * KT_PI2
        // 大颗更淡（近景虚化），小颗略深（远景）
        particle.alpha = 0.55f - particle.variant * 0.25f
        particle.size = dp(8f + particle.variant * 8f)
        particle.vy = -dp(30f + (1f - particle.variant) * 40f)
        particle.rotation = 0f
        particle.spin = 0f
        particle.maxLife = 0f
        particle.life = 0f
        // 两侧留出摆动余量，避免爱心被正弦摆动送出屏幕
        val swayMargin = SWAY_AMP * density + dp(6f)
        particle.x = swayMargin + random.nextFloat() * (width - swayMargin * 2f).coerceAtLeast(1f)
        particle.px = particle.x
        particle.y = startY
        particle.py = particle.y
    }

    companion object {
        const val STATE_RISING = 0
        const val STATE_BURSTING = 1

        private const val SWAY_FREQ = 1.3f
        private const val SWAY_AMP = 20f
        private const val ROCK_FREQ = 0.9f
        private const val ROCK_ANGLE = 0.26f
        private const val BURST_DRAG = 1.4f
        private const val BURST_GRAVITY = 60f
        private const val KT_PI2 = (PI * 2.0).toFloat()
        private const val DEG_TO_RAD = (PI / 180.0).toFloat()
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/festivals/simulations/Particles.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 粒子基础尺寸参考 */
private const val REFERENCE_AREA = 1080f * 2340f

class Particle {
    var x = 0f
    var y = 0f
    var px = 0f
    var py = 0f
    var vx = 0f
    var vy = 0f
    var size = 1f
    var alpha = 1f
    var life = 0f
    var maxLife = 0f
    var rotation = 0f
    var spin = 0f
    var phase = 0f
    var variant = 0f
    var colorIndex = 0
    var state = 0
    var data = FloatArray(0)
}

/**
 * 粒子模拟器
 */
abstract class ParticleSimulator(
    protected val random: Random
) {
    var width = 0f
        private set
    var height = 0f
        private set
    var density = 1f
        private set

    val particles = ArrayList<Particle>()

    /** 模拟累计时间（s） */
    protected var elapsed = 0f
        private set

    private val pool = ArrayDeque<Particle>()
    private val spawnQueue = ArrayDeque<(Particle) -> Unit>()

    /** 粒子数量随屏幕面积缩放 */
    protected val areaFactor: Float
        get() = if (width <= 0f || height <= 0f) 0f else (width * height / REFERENCE_AREA).coerceIn(0.5f, 1.5f)

    fun resize(width: Float, height: Float, density: Float) {
        this.width = width
        this.height = height
        this.density = density
    }

    fun step(deltaSeconds: Float) {
        if (deltaSeconds <= 0f || width <= 0f || height <= 0f) return
        elapsed += deltaSeconds
        onUpdate(deltaSeconds)
        drainSpawns()

        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val particle = iterator.next()
            if (isDead(particle)) {
                iterator.remove()
                pool.addLast(particle)
            }
        }
    }

    protected abstract fun onUpdate(deltaSeconds: Float)

    /**
     * 生成一个粒子
     */
    protected fun spawn(action: Particle.() -> Unit) {
        spawnQueue.addLast(action)
    }

    protected fun drainSpawns() {
        while (spawnQueue.isNotEmpty()) {
            val action = spawnQueue.removeFirst()
            val particle = pool.removeFirstOrNull() ?: Particle()
            resetParticle(particle)
            action(particle)
            particles.add(particle)
        }
    }

    protected open fun isDead(particle: Particle): Boolean {
        return particle.maxLife > 0f && particle.life >= particle.maxLife
    }

    /** 立即标记粒子为待回收 */
    protected fun markDead(particle: Particle) {
        particle.maxLife = 0.001f
        particle.life = 0.001f
    }

    protected fun scaledCount(base: Int): Int {
        return (base * areaFactor).roundToInt().coerceAtLeast(if (base >= 10) 8 else 2)
    }

    protected fun dp(value: Float): Float = value * density

    private fun resetParticle(particle: Particle) {
        particle.x = 0f
        particle.y = 0f
        particle.px = 0f
        particle.py = 0f
        particle.vx = 0f
        particle.vy = 0f
        particle.size = 1f
        particle.alpha = 1f
        particle.life = 0f
        particle.maxLife = 0f
        particle.rotation = 0f
        particle.spin = 0f
        particle.phase = 0f
        particle.variant = 0f
        particle.colorIndex = 0
        particle.state = 0
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/festivals/simulations/RainSimulator.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



class RainSimulator(
    random: Random
) : ParticleSimulator(random) {
    private var wind = 0f
    private var windTarget = 0f
    private var nextGust = 0f
    private var dropCount = 0

    override fun onUpdate(deltaSeconds: Float) {
        updateWind(deltaSeconds)
        ensureDrops()

        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val particle = iterator.next()
            particle.px = particle.x
            particle.py = particle.y

            if (particle.state == STATE_DROP) {
                particle.vx += (wind * particle.vy - particle.vx) * (deltaSeconds * 1.5f).coerceAtMost(1f)
                particle.x += particle.vx * deltaSeconds
                particle.y += particle.vy * deltaSeconds

                if (particle.x < -width * 0.2f) {
                    particle.x += width * 1.4f
                } else if (particle.x > width * 1.2f) {
                    particle.x -= width * 1.4f
                }

                if (particle.y > height + particle.size) {
                    if (random.nextFloat() < 0.55f) {
                        spawnSplash(particle.x, height)
                    }
                    resetDrop(particle)
                }
            } else {
                particle.vy += SPLASH_GRAVITY * density * deltaSeconds
                particle.x += particle.vx * deltaSeconds
                particle.y += particle.vy * deltaSeconds
                particle.life += deltaSeconds
            }
        }
    }

    private fun updateWind(deltaSeconds: Float) {
        nextGust -= deltaSeconds
        if (nextGust <= 0f) {
            windTarget = random.nextFloat() * 0.55f - 0.15f
            nextGust = random.nextFloat() * 5f + 3f
        }
        wind += (windTarget - wind) * (deltaSeconds * 0.8f).coerceAtMost(1f)
    }

    private fun ensureDrops() {
        if (dropCount > 0) return
        val target = scaledCount(110)
        repeat(target) {
            spawn {
                state = STATE_DROP
                initDrop(this)
                y = random.nextFloat() * height
                py = y
            }
        }
        dropCount = target
    }

    private fun resetDrop(particle: Particle) {
        initDrop(particle)
        particle.y = -random.nextFloat() * height * 0.2f
        particle.py = particle.y
    }

    private fun initDrop(particle: Particle) {
        particle.state = STATE_DROP
        particle.life = 0f
        particle.maxLife = 0f
        particle.variant = random.nextFloat()
        val speed = dp(900f + random.nextFloat() * 480f) * (0.75f + particle.variant * 0.45f)
        particle.size = speed * 0.042f
        particle.alpha = 0.3f + particle.variant * 0.3f
        particle.vx = speed * wind
        particle.vy = speed
        particle.x = random.nextFloat() * width * 1.3f - width * 0.15f
    }

    private fun spawnSplash(x: Float, y: Float) {
        val count = 2 + random.nextInt(3)
        repeat(count) {
            spawn {
                state = STATE_SPLASH
                val angle = -PI_HALF + (random.nextFloat() - 0.5f) * 1.6f
                val speed = dp(140f + random.nextFloat() * 180f)
                this.x = x
                this.y = y
                px = x
                py = y
                vx = cos(angle) * speed
                vy = sin(angle) * speed
                size = dp(1.8f)
                alpha = 0.55f
                maxLife = 0.22f + random.nextFloat() * 0.18f
            }
        }
    }

    companion object {
        const val STATE_DROP = 0
        const val STATE_SPLASH = 1
        private const val SPLASH_GRAVITY = 2400f
        private const val PI_HALF = (PI / 2.0).toFloat()
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/theme/festivals/simulations/SnowSimulator.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



class SnowSimulator(
    random: Random
) : ParticleSimulator(random) {
    private var wind = 0f
    private var windTarget = 0f
    private var nextGust = 0f

    override fun onUpdate(deltaSeconds: Float) {
        updateWind(deltaSeconds)

        if (particles.isEmpty()) {
            repeat(scaledCount(95)) {
                spawn {
                    initFlake(this)
                    // 首次生成时铺满整个屏幕高度
                    y = random.nextFloat() * height
                    py = y
                }
            }
        }

        for (particle in particles) {
            particle.px = particle.x
            particle.py = particle.y

            val sway = sin(elapsed * SWAY_FREQ + particle.phase) * SWAY_AMP * density
            particle.x += (sway + wind * particle.size * 8f) * deltaSeconds
            particle.y += particle.vy * deltaSeconds

            if (particle.x < -FLAKE_MARGIN * density) {
                particle.x = width + FLAKE_MARGIN * density
                particle.px = particle.x
            } else if (particle.x > width + FLAKE_MARGIN * density) {
                particle.x = -FLAKE_MARGIN * density
                particle.px = particle.x
            }

            if (particle.y > height + particle.size) {
                initFlake(particle)
                particle.y = -particle.size
                particle.py = particle.y
            }
        }
    }

    private fun updateWind(deltaSeconds: Float) {
        nextGust -= deltaSeconds
        if (nextGust <= 0f) {
            windTarget = random.nextFloat() * 30f - 15f
            nextGust = random.nextFloat() * 6f + 4f
        }
        wind += (windTarget - wind) * (deltaSeconds * 0.5f).coerceAtMost(1f)
    }

    private fun initFlake(particle: Particle) {
        particle.variant = random.nextFloat()
        particle.phase = random.nextFloat() * KT_PI2
        particle.maxLife = 0f
        particle.life = 0f
        particle.colorIndex = when {
            particle.variant < 0.34f -> 0
            particle.variant < 0.67f -> 1
            else -> 2
        }
        particle.size = dp(FLAKE_SIZE_DP[particle.colorIndex]) / 2f
        particle.vy = dp(45f + (1f - particle.variant) * 105f)
        particle.alpha = 0.35f + (1f - particle.variant) * 0.4f
        particle.x = random.nextFloat() * width
        particle.px = particle.x
    }

    companion object {
        private const val SWAY_FREQ = 1.4f
        private const val SWAY_AMP = 22f
        private const val FLAKE_MARGIN = 8f
        private const val KT_PI2 = (PI * 2.0).toFloat()

        /** 三档雪片直径（dp） */
        val FLAKE_SIZE_DP = floatArrayOf(2.4f, 4.4f, 6.6f)
    }
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/upgrade/TooFrequentOperationException.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * 更新检查太频繁
 */
class TooFrequentOperationException : RuntimeException(
    "Update check too frequent"
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/utils/Parcelables.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


fun Boolean.getInt(): Int = if (this) 1 else 0

fun Int.toBoolean(): Boolean = this != 0

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/utils/animation/_Easing.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/**
 * 平滑结束缓动
 */
class EaseOutFluent(private val power: Int) : Easing {
    override fun transform(fraction: Float): Float = 1f - (1f - fraction).coerceIn(0f, 1f).pow(power)
}

/**
 * 回弹结束缓动
 */
class EaseOutBack(power: Int) : Easing {
    private val exponent = 3f - power * 0.5f

    override fun transform(fraction: Float): Float {
        val t = fraction.coerceIn(0f, 1f)
        return 1f - (1f - t).pow(exponent) * cos(1.5f * PI * t).toFloat()
    }
}

/**
 * 进场位移合成曲线
 */
val EnterTranslateEasing = Easing { fraction ->
    //进场位移第一段曲线
    val first = 5f * EaseOutFluent(3).transform((fraction * 350f / 250f).coerceAtMost(1f))
    //进场位移第二段曲线
    val second = 11f * EaseOutBack(3).transform(fraction)
    (first + second) / 16f
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/utils/classes/Quadruple.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/utils/device/VulkanCheckRequest.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/** Vulkan 检测所需的驱动参数 */
data class VulkanCheckRequest(
    val driverId: String,
    val useCustomDriver: Boolean
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/utils/file/ZipEntryBase.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


interface ZipEntryBase {
    val name: String
    val isDirectory: Boolean
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/utils/logging/Level.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * [From HMCL](https://github.com/HMCL-dev/HMCL/blob/57018bef47417108b75e2298ab61f89a7586b1b9/HMCLCore/src/main/java/org/jackhuang/hmcl/util/logging/Level.java)
 */
enum class Level {
    ERROR, WARNING, INFO, DEBUG, TRACE
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/utils/logging/LogMessage.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


/**
 * [Modified from HMCL](https://github.com/HMCL-dev/HMCL/blob/57018be/HMCLCore/src/main/java/org/jackhuang/hmcl/util/logging/LogEvent.java)
 */
data class LogMessage(
    val time: Long,
    val tag: String,
    val level: Level,
    val message: String,
    val throwable: Throwable?
)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/utils/math/RankedValue.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


data class RankedValue<T>(val value: T, val rank: Int)

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/utils/string/ShiftDirection.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


enum class ShiftDirection {
    LEFT, RIGHT
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/viewmodel/BackgroundBlurPolicy.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



internal fun whiteOverlayAlpha(blur: Int): Float {
    val t = (blur / 80f).coerceIn(0f, 1f)
    return 0.25f * sqrt(t)
}

//小半径优先保留纹理；只有大半径才利用高频信息不可见的特性增加降采样。
internal const val DYNAMIC_GPU_BLUR_MAX_DIMENSION = 1024
internal const val DYNAMIC_CPU_BLUR_MAX_DIMENSION = 512
internal const val GPU_MAX_SAMPLED_BLUR_RADIUS = 20f
internal const val CPU_MAX_SAMPLED_BLUR_RADIUS = 16f

/** 背景内容是否会在没有布局/设置变化时自行产生新帧。 */
internal enum class BackgroundContentKind {
    NONE,
    STATIC_IMAGE,
    ANIMATED_IMAGE,
    VIDEO
}

internal data class BackgroundBlurDecision(
    val enabled: Boolean,
    val cacheStaticImage: Boolean,
    val captureFrames: Boolean
)

/**
 * 静态图片只需要在媒体、区域或模糊参数变化时重新生成；GIF/视频才需要连续捕获。
 */
internal fun resolveBackgroundBlur(
    content: BackgroundContentKind,
    blur: Int,
    opacity: Int
): BackgroundBlurDecision {
    val enabled = content != BackgroundContentKind.NONE && blur > 0 && opacity < 100
    return BackgroundBlurDecision(
        enabled = enabled,
        cacheStaticImage = enabled && content == BackgroundContentKind.STATIC_IMAGE,
        captureFrames = enabled && (content == BackgroundContentKind.ANIMATED_IMAGE || content == BackgroundContentKind.VIDEO)
    )
}

internal data class BackgroundMediaConfig(
    val valid: Boolean,
    val isImage: Boolean,
    val isAnimatedImage: Boolean,
    val generation: Boolean,
    val targetWidth: Int,
    val targetHeight: Int
)

internal data class BackgroundBlurConfig(
    val blur: Int,
    val opacity: Int,
    val valid: Boolean,
    val isImage: Boolean,
    val isAnimatedImage: Boolean,
    val generation: Boolean,
    val targetWidth: Int,
    val targetHeight: Int
)

/**
 * 设置项是普通 StateFlow，必须显式合并；放在 snapshotFlow 中读取不会订阅其变化。
 * 媒体和布局状态则由调用方通过 snapshotFlow 提供。
 */
internal fun combineBackgroundBlurConfig(
    blur: Flow<Int>,
    opacity: Flow<Int>,
    media: Flow<BackgroundMediaConfig>
): Flow<BackgroundBlurConfig> = combine(blur, opacity, media) { blurValue, opacityValue, mediaValue ->
    BackgroundBlurConfig(
        blur = blurValue,
        opacity = opacityValue,
        valid = mediaValue.valid,
        isImage = mediaValue.isImage,
        isAnimatedImage = mediaValue.isAnimatedImage,
        generation = mediaValue.generation,
        targetWidth = mediaValue.targetWidth,
        targetHeight = mediaValue.targetHeight
    )
}

/**
 * 模糊采样的尺寸与半径。层先按 [scaleX]/[scaleY] 录制，再以倒数放大显示。
 * 模糊半径随采样一起缩小，避免视觉上改变用户设置的有效模糊范围。
 */
internal data class BlurSamplingPlan(
    val width: Int,
    val height: Int,
    val scaleX: Float,
    val scaleY: Float,
    val blurRadiusPx: Float
)

internal fun calculateBlurSamplingPlan(
    sourceWidth: Int,
    sourceHeight: Int,
    blurRadiusPx: Float,
    maxDimension: Int,
    maxSampledRadius: Float
): BlurSamplingPlan {
    require(sourceWidth > 0 && sourceHeight > 0) { "Source size must be positive" }
    require(maxDimension > 0) { "maxDimension must be positive" }
    require(maxSampledRadius > 0f) { "maxSampledRadius must be positive" }

    val radius = blurRadiusPx.coerceAtLeast(0.5f)
    val scale = min(
        1f,
        min(
            maxDimension.toFloat() / max(sourceWidth, sourceHeight).toFloat(),
            maxSampledRadius / radius
        )
    )
    val width = (sourceWidth * scale).roundToInt().coerceIn(1, sourceWidth)
    val height = (sourceHeight * scale).roundToInt().coerceIn(1, sourceHeight)
    val scaleX = width.toFloat() / sourceWidth.toFloat()
    val scaleY = height.toFloat() / sourceHeight.toFloat()
    val sampledRadius = (radius * min(scaleX, scaleY)).coerceIn(0.5f, maxSampledRadius)
    return BlurSamplingPlan(width, height, scaleX, scaleY, sampledRadius)
}

internal data class CenterCrop(
    val left: Int,
    val top: Int,
    val width: Int,
    val height: Int
)

/** 计算与 ContentScale.Crop 等价的居中裁剪区域。 */
internal fun calculateCenterCrop(
    sourceWidth: Int,
    sourceHeight: Int,
    targetWidth: Int,
    targetHeight: Int
): CenterCrop {
    require(sourceWidth > 0 && sourceHeight > 0 && targetWidth > 0 && targetHeight > 0) {
        "Source and target sizes must be positive"
    }
    val sourceAspect = sourceWidth.toFloat() / sourceHeight.toFloat()
    val targetAspect = targetWidth.toFloat() / targetHeight.toFloat()
    val cropWidth: Int
    val cropHeight: Int
    if (sourceAspect > targetAspect) {
        cropHeight = sourceHeight
        cropWidth = (sourceHeight * targetAspect).roundToInt().coerceIn(1, sourceWidth)
    } else {
        cropWidth = sourceWidth
        cropHeight = (sourceWidth / targetAspect).roundToInt().coerceIn(1, sourceHeight)
    }
    return CenterCrop(
        left = (sourceWidth - cropWidth) / 2,
        top = (sourceHeight - cropHeight) / 2,
        width = cropWidth,
        height = cropHeight
    )
}

// ===== ZalithLauncher/src/main/java/com/movtery/zalithlauncher/viewmodel/TripleBoxBlur.kt =====
/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */



/** 三次盒式模糊近似高斯模糊；直接在调用方复用的像素数组上工作。 */
internal object TripleBoxBlur {
    fun blurInPlace(
        pixels: IntArray,
        temp: IntArray,
        width: Int,
        height: Int,
        radiusPx: Float,
        workspace: IntArray? = null,
        checkpoint: () -> Unit = {}
    ) {
        require(width > 0 && height > 0) { "Image size must be positive" }
        require(pixels.size >= width * height && temp.size >= width * height) {
            "Pixel buffers are smaller than the image"
        }
        val radius = sanitizeRadius(width, height, radiusPx)
        if (radius < 1) return

        val window = radius * 2 + 1
        val divisionOffset = width * 4
        val requiredWorkspace = divisionOffset + window * 255 + 1
        val work = workspace ?: IntArray(requiredWorkspace)
        require(work.size >= requiredWorkspace) { "Workspace is smaller than the blur working set" }

        //同一半径用于全部 6 个 pass，预先消掉每像素 4 次整数除法。
        for (sum in 0..window * 255) {
            work[divisionOffset + sum] = sum / window
        }

        repeat(3) {
            boxBlurHorizontal(pixels, temp, width, height, radius, work, checkpoint)
            boxBlurVertical(temp, pixels, width, height, radius, work, checkpoint)
        }
    }

    /** 长期运行的捕获管线据此复用工作区，避免每帧制造 GC 压力。 */
    fun workspaceSize(width: Int, height: Int, radiusPx: Float): Int {
        val radius = sanitizeRadius(width, height, radiusPx)
        if (radius < 1) return 0
        return width * 4 + (radius * 2 + 1) * 255 + 1
    }

    private fun sanitizeRadius(width: Int, height: Int, radiusPx: Float): Int =
        radiusPx.roundToInt()
            .coerceIn(1, 25)
            .coerceAtMost(minOf(width, height) - 1)

    private fun boxBlurHorizontal(
        src: IntArray,
        dst: IntArray,
        width: Int,
        height: Int,
        radius: Int,
        work: IntArray,
        checkpoint: () -> Unit
    ) {
        val table = width * 4
        for (y in 0 until height) {
            if ((y and 31) == 0) checkpoint()
            val row = y * width
            var sumA = 0
            var sumR = 0
            var sumG = 0
            var sumB = 0
            for (i in -radius..radius) {
                val p = src[row + i.coerceIn(0, width - 1)]
                sumA += p ushr 24 and 0xFF
                sumR += p ushr 16 and 0xFF
                sumG += p ushr 8 and 0xFF
                sumB += p and 0xFF
            }
            for (x in 0 until width) {
                dst[row + x] = (work[table + sumA] shl 24) or
                    (work[table + sumR] shl 16) or
                    (work[table + sumG] shl 8) or
                    work[table + sumB]
                val outP = src[row + (x - radius).coerceIn(0, width - 1)]
                val inP = src[row + (x + radius + 1).coerceIn(0, width - 1)]
                sumA += (inP ushr 24 and 0xFF) - (outP ushr 24 and 0xFF)
                sumR += (inP ushr 16 and 0xFF) - (outP ushr 16 and 0xFF)
                sumG += (inP ushr 8 and 0xFF) - (outP ushr 8 and 0xFF)
                sumB += (inP and 0xFF) - (outP and 0xFF)
            }
        }
    }

    /**
     * 按行输出并维护每列滑动和，源、目标及前缀和都连续访问。
     * 与逐列跨行扫描相比，这种调度对 CPU 缓存和预取更友好。
     */
    private fun boxBlurVertical(
        src: IntArray,
        dst: IntArray,
        width: Int,
        height: Int,
        radius: Int,
        work: IntArray,
        checkpoint: () -> Unit
    ) {
        val alpha = 0
        val red = width
        val green = width * 2
        val blue = width * 3
        val table = width * 4
        work.fill(0, 0, table)

        //初始化也按行读取，避免一开始就对整列做跨行扫描。
        for (i in -radius..radius) {
            val row = i.coerceIn(0, height - 1) * width
            for (x in 0 until width) {
                val p = src[row + x]
                work[alpha + x] += p ushr 24 and 0xFF
                work[red + x] += p ushr 16 and 0xFF
                work[green + x] += p ushr 8 and 0xFF
                work[blue + x] += p and 0xFF
            }
        }

        for (y in 0 until height) {
            if ((y and 31) == 0) checkpoint()
            val dstRow = y * width
            val outRow = (y - radius).coerceIn(0, height - 1) * width
            val inRow = (y + radius + 1).coerceIn(0, height - 1) * width
            for (x in 0 until width) {
                val a = alpha + x
                val r = red + x
                val g = green + x
                val b = blue + x
                dst[dstRow + x] = (work[table + work[a]] shl 24) or
                    (work[table + work[r]] shl 16) or
                    (work[table + work[g]] shl 8) or
                    work[table + work[b]]
                val outP = src[outRow + x]
                val inP = src[inRow + x]
                work[a] += (inP ushr 24 and 0xFF) - (outP ushr 24 and 0xFF)
                work[r] += (inP ushr 16 and 0xFF) - (outP ushr 16 and 0xFF)
                work[g] += (inP ushr 8 and 0xFF) - (outP ushr 8 and 0xFF)
                work[b] += (inP and 0xFF) - (outP and 0xFF)
            }
        }
    }
}

// ===== ZalithLauncher/src/main/java/top/yukonga/miuix/kmp/utils/Overscroll.kt =====
// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0



/**
 * Tracks whether overscroll is active.
 */
class OverScrollState {
    var isOverScrollActive by mutableStateOf(false)
        internal set
}

/**
 * Shared overscroll state for scroll and pull-to-refresh coordination.
 */
val LocalOverScrollState = compositionLocalOf { OverScrollState() }

// ===== ZalithLauncher/src/main/java/top/yukonga/miuix/kmp/utils/OverscrollFactory.kt =====
// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0



object MiuixOverscrollFactory : OverscrollFactory {
    override fun createOverscrollEffect(): OverscrollEffect = MiuixOverscrollEffect()

    override fun equals(other: Any?): Boolean = this === other

    override fun hashCode(): Int = 1
}

class MiuixOverscrollEffect : OverscrollEffect {
    private val offsetThreshold = 1f

    // Placement rounds to pixels, so invalidate only when the rounded offset changes.
    private var lastPlacedOffsetX = 0f
    internal var offsetX = 0f
        private set(value) {
            if (field != value) {
                field = value
                val rounded = round(value)
                if (rounded != lastPlacedOffsetX) {
                    lastPlacedOffsetX = rounded
                    invalidateNodePlacement?.invoke()
                }
            }
        }

    private var lastPlacedOffsetY = 0f
    internal var offsetY = 0f
        private set(value) {
            if (field != value) {
                field = value
                val rounded = round(value)
                if (rounded != lastPlacedOffsetY) {
                    lastPlacedOffsetY = rounded
                    invalidateNodePlacement?.invoke()
                }
            }
        }

    // Injected by MiuixOverscrollEffectNode when attached
    internal var invalidateNodePlacement: (() -> Unit)? = null

    private var rawTouchAccumulationX = 0f
    private var rawTouchAccumulationY = 0f

    internal var scrollRangeV = 0f
    internal var scrollRangeH = 0f

    private val springEngineX = SpringEngine()
    private val springEngineY = SpringEngine()
    private var animationJobX: Job? = null
    private var animationJobY: Job? = null

    // Injected by MiuixOverscrollEffectNode when attached
    internal var launchAnimation: ((suspend CoroutineScope.() -> Unit) -> Job)? = null
//    internal var getPullToRefreshState: (() -> PullToRefreshState?)? = null
    internal var getOverScrollState: (() -> OverScrollState?)? = null

    override val isInProgress: Boolean
        get() = abs(offsetX) > offsetThreshold || abs(offsetY) > offsetThreshold

    override val node: DelegatableNode = MiuixOverscrollEffectNode(this)

    private fun shouldBypassForPullToRefreshY(): Boolean {
//        val pts = getPullToRefreshState?.invoke() ?: return false
//        return pts.refreshState != RefreshState.Idle
        return false
    }

    internal fun resetAll() {
        offsetX = 0f
        offsetY = 0f
        rawTouchAccumulationX = 0f
        rawTouchAccumulationY = 0f
        getOverScrollState?.invoke()?.let { state ->
            if (state.isOverScrollActive) state.isOverScrollActive = false
        }
    }

    private fun resetStateX() {
        offsetX = 0f
        rawTouchAccumulationX = 0f
    }

    private fun resetStateY() {
        offsetY = 0f
        rawTouchAccumulationY = 0f
    }

    private fun applyDragX(delta: Float) {
        if (delta == 0f || scrollRangeH == 0f) return
        rawTouchAccumulationX += delta
        rawTouchAccumulationX = rawTouchAccumulationX.coerceIn(-scrollRangeH, scrollRangeH)
        val normalized = min(abs(rawTouchAccumulationX) / scrollRangeH, 1.0f)
        offsetX = sign(rawTouchAccumulationX) * SpringMath.obtainDampingDistance(normalized, scrollRangeH)
    }

    private fun applyDragY(delta: Float) {
        if (delta == 0f || scrollRangeV == 0f) return
        rawTouchAccumulationY += delta
        rawTouchAccumulationY = rawTouchAccumulationY.coerceIn(-scrollRangeV, scrollRangeV)
        val normalized = min(abs(rawTouchAccumulationY) / scrollRangeV, 1.0f)
        offsetY = sign(rawTouchAccumulationY) * SpringMath.obtainDampingDistance(normalized, scrollRangeV)
    }

    // Invert the damping curve when a drag takes over a spring.
    private fun syncRawAccumulationFromOffsetX() {
        rawTouchAccumulationX = sign(offsetX) * SpringMath.obtainTouchDistance(offsetX, scrollRangeH)
    }

    private fun syncRawAccumulationFromOffsetY() {
        rawTouchAccumulationY = sign(offsetY) * SpringMath.obtainTouchDistance(offsetY, scrollRangeV)
    }

    // Release stale overscroll once the child can scroll again, preserving the next fling.
    private fun unwindStaleOffsetX(consumedDelta: Float) {
        if (abs(offsetX) <= offsetThreshold || consumedDelta == 0f) return
        if (rawTouchAccumulationX == 0f) syncRawAccumulationFromOffsetX()
        if (sign(consumedDelta) != sign(rawTouchAccumulationX)) return
        if (abs(rawTouchAccumulationX) <= abs(consumedDelta)) {
            resetStateX()
        } else {
            applyDragX(-consumedDelta)
        }
    }

    private fun unwindStaleOffsetY(consumedDelta: Float) {
        if (abs(offsetY) <= offsetThreshold || consumedDelta == 0f) return
        if (rawTouchAccumulationY == 0f) syncRawAccumulationFromOffsetY()
        if (sign(consumedDelta) != sign(rawTouchAccumulationY)) return
        if (abs(rawTouchAccumulationY) <= abs(consumedDelta)) {
            resetStateY()
        } else {
            applyDragY(-consumedDelta)
        }
    }

    private fun startSpringAnimationX(initialVelocity: Float = 0f) {
        if (abs(offsetX) <= offsetThreshold && initialVelocity == 0f) {
            resetStateX()
            return
        }
        animationJobX?.cancel()
        animationJobX = launchAnimation?.invoke {
            springEngineX.runSettleAnimation(
                startValue = offsetX,
                initialVelocity = initialVelocity,
                onFrame = { currentPos ->
                    offsetX = currentPos
                },
                onSettle = {
                    if (abs(offsetX) <= offsetThreshold) resetStateX()
                },
            )
        }
    }

    private fun startSpringAnimationY(initialVelocity: Float = 0f) {
        if (abs(offsetY) <= offsetThreshold && initialVelocity == 0f) {
            resetStateY()
            return
        }
        animationJobY?.cancel()
        animationJobY = launchAnimation?.invoke {
            springEngineY.runSettleAnimation(
                startValue = offsetY,
                initialVelocity = initialVelocity,
                onFrame = { currentPos ->
                    offsetY = currentPos
                },
                onSettle = {
                    if (abs(offsetY) <= offsetThreshold) resetStateY()
                },
            )
        }
    }

    private fun updateOverScrollState() {
        val state = getOverScrollState?.invoke() ?: return
        val isActive = isInProgress
        if (state.isOverScrollActive != isActive) {
            state.isOverScrollActive = isActive
        }
    }

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        if (source != NestedScrollSource.UserInput) {
            val consumed = performScroll(delta)
            // A running spring settles to zero on its own; only reclaim when it was interrupted.
            if (animationJobY?.isActive != true) unwindStaleOffsetY(consumed.y)
            if (animationJobX?.isActive != true) unwindStaleOffsetX(consumed.x)
            updateOverScrollState()
            return consumed
        }

        val bypassY = shouldBypassForPullToRefreshY()

        // Resync raw accumulation, then cancel running springs the drag is taking over.
        if (!bypassY && delta.y != 0f) {
            if (animationJobY?.isActive == true) syncRawAccumulationFromOffsetY()
            animationJobY?.cancel()
        }
        if (delta.x != 0f) {
            if (animationJobX?.isActive == true) syncRawAccumulationFromOffsetX()
            animationJobX?.cancel()
        }

        // Reduce vertical overscroll before scrolling back into the content.
        var performScrollDeltaY = delta.y
        var extraConsumedY = 0f
        if (!bypassY && abs(offsetY) > offsetThreshold && delta.y != 0f && sign(delta.y) != sign(rawTouchAccumulationY)) {
            val canConsumeY = if (abs(rawTouchAccumulationY) <= abs(delta.y)) {
                -rawTouchAccumulationY
            } else {
                delta.y
            }
            if (abs(rawTouchAccumulationY) <= abs(delta.y)) {
                resetStateY()
                performScrollDeltaY = delta.y - canConsumeY
                extraConsumedY = canConsumeY
            } else {
                applyDragY(canConsumeY)
                performScrollDeltaY = 0f
                extraConsumedY = delta.y
            }
        }

        // Reduce horizontal overscroll before scrolling back into the content.
        var performScrollDeltaX = delta.x
        var extraConsumedX = 0f
        if (abs(offsetX) > offsetThreshold && delta.x != 0f && sign(delta.x) != sign(rawTouchAccumulationX)) {
            val canConsumeX = if (abs(rawTouchAccumulationX) <= abs(delta.x)) {
                -rawTouchAccumulationX
            } else {
                delta.x
            }
            if (abs(rawTouchAccumulationX) <= abs(delta.x)) {
                resetStateX()
                performScrollDeltaX = delta.x - canConsumeX
                extraConsumedX = canConsumeX
            } else {
                applyDragX(canConsumeX)
                performScrollDeltaX = 0f
                extraConsumedX = delta.x
            }
        }

        // Apply unconsumed scroll to overscroll.
        val adjustedDelta = Offset(performScrollDeltaX, performScrollDeltaY)
        val scrollConsumed = performScroll(adjustedDelta)
        val scrollRemaining = adjustedDelta - scrollConsumed

        if (!bypassY || animationJobY?.isActive != true) unwindStaleOffsetY(scrollConsumed.y)
        unwindStaleOffsetX(scrollConsumed.x)

        if (scrollRemaining.y != 0f && !bypassY) applyDragY(scrollRemaining.y)
        if (scrollRemaining.x != 0f) applyDragX(scrollRemaining.x)

        updateOverScrollState()

        return Offset(
            x = extraConsumedX + scrollConsumed.x + (if (scrollRemaining.x != 0f) scrollRemaining.x else 0f),
            y = extraConsumedY + scrollConsumed.y + (if (scrollRemaining.y != 0f && !bypassY) scrollRemaining.y else 0f),
        )
    }

    override suspend fun applyToFling(
        velocity: Velocity,
        performFling: suspend (Velocity) -> Velocity,
    ) {
        val isActiveY = abs(offsetY) > offsetThreshold
        val isActiveX = abs(offsetX) > offsetThreshold
        val bypassY = shouldBypassForPullToRefreshY() && !isActiveY

        animationJobY?.cancel()
        animationJobX?.cancel()

        var performVelocity = velocity

        // Overscroll absorbs outward velocity and attenuates inward velocity.
        if (!bypassY && isActiveY && velocity.y != 0f) {
            if (sign(velocity.y) == sign(offsetY)) {
                startSpringAnimationY(velocity.y)
                performVelocity = Velocity(performVelocity.x, 0f)
            } else {
                startSpringAnimationY(velocity.y)
                performVelocity = Velocity(performVelocity.x, velocity.y / 2.13333f)
            }
        }

        if (isActiveX && velocity.x != 0f) {
            if (sign(velocity.x) == sign(offsetX)) {
                startSpringAnimationX(velocity.x)
                performVelocity = Velocity(0f, performVelocity.y)
            } else {
                startSpringAnimationX(velocity.x)
                performVelocity = Velocity(velocity.x / 2.13333f, performVelocity.y)
            }
        }

        val consumed = performFling(performVelocity)
        val remaining = performVelocity - consumed

        // Match the modifier's post-fling velocity attenuation.
        if (!bypassY) {
            startSpringAnimationY(remaining.y / 1.53333f)
        }
        startSpringAnimationX(remaining.x / 1.53333f)

        updateOverScrollState()
    }
}

private class MiuixOverscrollEffectNode(
    val effect: MiuixOverscrollEffect,
) : Modifier.Node(),
    CompositionLocalConsumerModifierNode,
    LayoutModifierNode {

    override fun onAttach() {
        super.onAttach()
        updateScrollRange()
        effect.launchAnimation = { block -> coroutineScope.launch(block = block) }
//        effect.getPullToRefreshState = { currentValueOf(LocalPullToRefreshState) }
        effect.getOverScrollState = { currentValueOf(LocalOverScrollState) }
        effect.invalidateNodePlacement = { invalidatePlacement() }
    }

    override fun onDetach() {
        super.onDetach()
        effect.launchAnimation = null
//        effect.getPullToRefreshState = null
        effect.getOverScrollState = null
        effect.invalidateNodePlacement = null
        effect.resetAll()
    }

    private var cachedDensity: Density? = null
    private var cachedWindowInfo: WindowInfo? = null

    private fun updateScrollRange() {
        val density = currentValueOf(LocalDensity)
        val windowInfo = currentValueOf(LocalWindowInfo)
        if (density == cachedDensity && windowInfo == cachedWindowInfo) return
        cachedDensity = density
        cachedWindowInfo = windowInfo
        with(density) {
            effect.scrollRangeV = windowInfo.containerSize.height.toFloat()
            effect.scrollRangeH = windowInfo.containerSize.width.toFloat()
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        updateScrollRange()
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                translationX = round(effect.offsetX)
                translationY = round(effect.offsetY)
                clip = true
            }
        }
    }
}

// ===== ZalithLauncher/src/main/java/top/yukonga/miuix/kmp/utils/SpringUtiles.kt =====
// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0



internal object SpringMath {
    const val MAX_FRAME_DELTA_SECONDS = 0.016f
    const val MIN_FRAME_DELTA_SECONDS = 0.001f
    const val HIGH_VELOCITY_THRESHOLD = 5000.0
    const val CRITICAL_DAMPING_RATIO = 1.0f
    const val STANDARD_SPRING_PERIOD = 0.4f
    const val SLOWER_SPRING_PERIOD_FOR_HIGH_VELOCITY = 0.55f

    /**
     * Obtain the movable distance after converting damping
     *
     * Damping formula: x - x^2 + x^3/3
     * */
    fun obtainDampingDistance(normalizedInput: Float, range: Float): Float {
        val x = max(0.0f, min(normalizedInput, 1.0f)).toDouble()
        val dampedFactor = x - x.pow(2.0) + (x.pow(3.0) / 3.0)
        return (dampedFactor * range).toFloat()
    }

    /**
     * Retrieve the damping distance and restore it to the original movement distance
     *
     * Restore formula: range - (range^(2/3)) * (range - 3 * absPixelOffset)^(1/3)
     * */
    fun obtainTouchDistance(currentPixelOffset: Float, range: Float): Float {
        var absPixelOffset = abs(currentPixelOffset)
        val absMaxOffset = abs(obtainDampingDistance(1.0f, range))

        if (absPixelOffset <= 0f) return 0f
        if (absPixelOffset >= absMaxOffset) {
            absPixelOffset = absMaxOffset
        }

        val base = range - (3.0 * absPixelOffset)
        val part2 = range.toDouble().pow(2.0 / 3.0) * sign(base) * abs(base).pow(1.0 / 3.0)
        return (range - part2).toFloat()
    }
}

private class SpringOperator(dampingRatio: Float, naturalPeriod: Float) {
    private val dampingCoefficient: Double
    private val stiffnessOverMass: Double

    init {
        val angularFrequency = (2.0 * PI) / naturalPeriod
        stiffnessOverMass = angularFrequency * angularFrequency // k/m = ω^2
        dampingCoefficient = 2.0 * dampingRatio * angularFrequency // c/m = 2 * ζ * ω
    }

    /**
     * Calculate the new velocity using Euler's formula
     * */
    fun updateVelocity(
        currentVelocity: Double,
        deltaTime: Float,
        currentPosition: Double,
        targetPosition: Double,
    ): Double {
        val velocityDecayFactor = 1.0 - dampingCoefficient * deltaTime
        val velocityIncreaseFromSpring = stiffnessOverMass * (targetPosition - currentPosition) * deltaTime
        return currentVelocity * velocityDecayFactor + velocityIncreaseFromSpring
    }
}

internal class SpringEngine {
    private var springOperator: SpringOperator? = null
    var velocity: Double = 0.0
    var currentPos: Double = 0.0
    private var targetPos: Double = 0.0
    private var initialPos: Double = 0.0
    private var initialVelocity: Double = 0.0

    private fun isAtEquilibrium(): Boolean {
        if (initialPos < targetPos && currentPos > targetPos) {
            return true
        }
        if (initialPos <= targetPos || currentPos >= targetPos) {
            return (initialPos == targetPos && sign(initialVelocity) != sign(currentPos)) || abs(currentPos - targetPos) < 1.0
        }
        return true
    }

    fun start(startValue: Float, targetValue: Float, initialVel: Float) {
        currentPos = startValue.toDouble()
        initialPos = startValue.toDouble()
        targetPos = targetValue.toDouble()
        velocity = initialVel.toDouble()
        initialVelocity = initialVel.toDouble()

        springOperator = SpringOperator(
            SpringMath.CRITICAL_DAMPING_RATIO,
            if (abs(initialVel) > SpringMath.HIGH_VELOCITY_THRESHOLD) {
                SpringMath.SLOWER_SPRING_PERIOD_FOR_HIGH_VELOCITY
            } else {
                SpringMath.STANDARD_SPRING_PERIOD
            },
        )
    }

    fun step(deltaTime: Float): Boolean {
        val operator = springOperator ?: return false
        val dt = deltaTime.coerceIn(SpringMath.MIN_FRAME_DELTA_SECONDS, SpringMath.MAX_FRAME_DELTA_SECONDS)
        velocity = operator.updateVelocity(velocity, dt, currentPos, targetPos)
        currentPos += dt * velocity

        if (isAtEquilibrium()) {
            currentPos = targetPos
            velocity = 0.0
            return true
        }

        return false
    }
}

/**
 * Drive this spring from [startValue] to [targetValue] with [initialVelocity], calling [onFrame] each
 * frame until it settles (or is cancelled), then [onSettle]. Shared by both overscroll implementations.
 */
internal suspend fun SpringEngine.runSettleAnimation(
    startValue: Float,
    targetValue: Float = 0f,
    initialVelocity: Float,
    onFrame: (currentPos: Float) -> Unit,
    onSettle: () -> Unit,
) {
    start(startValue = startValue, targetValue = targetValue, initialVel = initialVelocity)
    var lastFrameTimeNanos = -1L
    var isFinished = false
    try {
        while (!isFinished && currentCoroutineContext().isActive) {
            isFinished = withFrameNanos { frameTimeNanos ->
                if (lastFrameTimeNanos == -1L) {
                    lastFrameTimeNanos = frameTimeNanos
                    return@withFrameNanos false
                }
                val dt = (frameTimeNanos - lastFrameTimeNanos) / 1_000_000_000f
                lastFrameTimeNanos = frameTimeNanos
                val finished = step(dt)
                onFrame(currentPos.toFloat())
                finished
            }
        }
    } finally {
        onSettle()
    }
}
