package dev.lumen

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.animateValueAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

// ===== LayerController/src/main/java/com/movtery/layer_controller/data/HideLayerWhen.kt =====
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


enum class HideLayerWhen {
    /**
     * 实体鼠标操作时
     */
    WhenMouse,

    /**
     * 手柄操作时
     */
    WhenGamepad,

    /**
     * 触摸操作时不隐藏
     */
    None
}

// ===== LayerController/src/main/java/com/movtery/layer_controller/data/TextAlignment.kt =====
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
 * 文本对准方向
 */
enum class TextAlignment(val textAlign: TextAlign) {
    Left(TextAlign.Left),
    Center(TextAlign.Center),
    Right(TextAlign.Right)
}

// ===== LayerController/src/main/java/com/movtery/layer_controller/layout/Texts.kt =====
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
fun RtLText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current
) {
    val layoutDirection = LocalLayoutDirection.current
    val textDirection = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) {
        TextDirection.Rtl
    } else {
        TextDirection.Ltr
    }

    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style.copy(
            textDirection = textDirection
        )
    )
}

// ===== LayerController/src/main/java/com/movtery/layer_controller/observable/InteractionBehavior.kt =====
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
 * 控件的交互行为模型
 */
sealed class InteractionBehavior {
    /**
     * 手指移出控件边界时是否自动释放
     */
    abstract val releaseOnOutOfBounds: Boolean

    /**
     * 是否允许其他控件的指针滑动进入本控件
     */
    abstract val canBeSwipedTo: Boolean

    /**
     * 当本控件处于活跃状态时，是否阻止滑动链向其他控件传播
     */
    abstract val blocksSwipeChain: Boolean



    /**
     * 普通按钮
     * 按下保持，松开释放，不参与滑动联动
     */
    data object Press : InteractionBehavior() {
        override val releaseOnOutOfBounds: Boolean get() = false
        override val canBeSwipedTo: Boolean get() = false
        override val blocksSwipeChain: Boolean get() = false
    }

    /**
     * 可滑动按钮
     * 移出边界自动释放，支持滑动联动
     */
    data object Swipable : InteractionBehavior() {
        override val releaseOnOutOfBounds: Boolean get() = true
        override val canBeSwipedTo: Boolean get() = true
        override val blocksSwipeChain: Boolean get() = false
    }

    /**
     * 可切换按钮：
     * 点击切换开/关，不可滑动联动,活跃时阻止滑动链传播
     */
    data object Toggle : InteractionBehavior() {
        override val releaseOnOutOfBounds: Boolean get() = false
        override val canBeSwipedTo: Boolean get() = false
        override val blocksSwipeChain: Boolean get() = true
    }

    companion object {
        fun from(isSwipple: Boolean, isToggleable: Boolean): InteractionBehavior = when {
            isToggleable -> Toggle
            isSwipple -> Swipable
            else -> Press
        }
    }
}

// ===== LayerController/src/main/java/com/movtery/layer_controller/observable/Modifiable.kt =====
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


interface Modifiable<E> {
    /**
     * @return 对象自上次检查以来是否被修改过，否则为`false`
     */
    fun isModified(other: E): Boolean
}

fun <E> List<E>.isModified(
    others: List<E>
): Boolean where E : Modifiable<E> {
    if (this.size != others.size) return true

    for (i in this.indices) {
        val current = this[i]
        val other = others[i]

        if (current.isModified(other)) {
            return true
        }
    }

    return false
}

// ===== LayerController/src/main/java/com/movtery/layer_controller/observable/Packable.kt =====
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


interface Packable<E> {
    /**
     * @return 打包后的对象，类型为 [E]
     */
    fun pack(): E

    /**
     * @return 对象自上次检查以来是否被修改过，否则为`false`
     */
    fun isModified(): Boolean
}

// ===== LayerController/src/main/java/com/movtery/layer_controller/utils/Animations.kt =====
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
 * 在RoundedCornerShape之间创建动画
 */
@Composable
fun animateShapeAsState(
    targetShape: RoundedCornerShape,
    animationSpec: AnimationSpec<RoundedCornerShape> = spring(),
    label: String = "RoundedCornerShapeAnimation"
): State<RoundedCornerShape> {
    val density = LocalDensity.current
    val converter = remember(density) {
        RoundedCornerShapeConverter(density)
    }

    return animateValueAsState(
        targetValue = targetShape,
        typeConverter = converter,
        animationSpec = animationSpec,
        label = label
    )
}

/**
 * 简化的动画函数，支持从当前值到目标圆角的动画
 */
@Composable
fun animateShapeAsState(
    targetCornerSize: Dp,
    animationSpec: AnimationSpec<RoundedCornerShape> = spring(),
    label: String = "RoundedCornerShapeAnimation"
): State<RoundedCornerShape> {
    val targetShape = remember(targetCornerSize) {
        RoundedCornerShape(targetCornerSize)
    }
    return animateShapeAsState(targetShape, animationSpec, label)
}

/**
 * 简化的动画函数，支持独立控制四个角的圆角动画
 */
@Composable
fun animateShapeAsState(
    topStart: Dp = 0.dp,
    topEnd: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    bottomStart: Dp = 0.dp,
    animationSpec: AnimationSpec<RoundedCornerShape> = spring(),
    label: String = "RoundedCornerShapeAnimation"
): State<RoundedCornerShape> {
    val targetShape = remember(topStart, topEnd, bottomEnd, bottomStart) {
        RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)
    }
    return animateShapeAsState(targetShape, animationSpec, label)
}

private class RoundedCornerShapeConverter(
    private val density: Density,
) : TwoWayConverter<RoundedCornerShape, AnimationVector4D> {
    override val convertFromVector: (AnimationVector4D) -> RoundedCornerShape = { vector ->
        RoundedCornerShape(
            topStart = vector.v1.pxToDp(density),
            topEnd = vector.v2.pxToDp(density),
            bottomEnd = vector.v3.pxToDp(density),
            bottomStart = vector.v4.pxToDp(density)
        )
    }

    override val convertToVector: (RoundedCornerShape) -> AnimationVector4D = { shape ->
        AnimationVector4D(
            v1 = shape.topStart.toPx(Size.Zero, density),
            v2 = shape.topEnd.toPx(Size.Zero, density),
            v3 = shape.bottomEnd.toPx(Size.Zero, density),
            v4 = shape.bottomStart.toPx(Size.Zero, density)
        )
    }
}

private fun Float.pxToDp(density: Density): Dp {
    return with(density) { this@pxToDp.toDp() }
}

// ===== LayerController/src/main/java/com/movtery/layer_controller/utils/LayoutInfoCheck.kt =====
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
 * 控制布局名称长度限制
 */
const val NAME_LENGTH = 64

/**
 * 作者名称长度限制
 */
const val AUTHOR_NAME_LENGTH = 128

/**
 * 控制布局版本名称长度限制
 */
const val VERSION_NAME_LENGTH = 32

// ===== LayerController/src/main/java/com/movtery/layer_controller/utils/snap/GuideLine.kt =====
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
 * 吸附参考线数据
 */
internal data class GuideLine(
    val direction: LineDirection,
    val coordinate: Float
)

// ===== LayerController/src/main/java/com/movtery/layer_controller/utils/snap/LineDirection.kt =====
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
 * 线条朝向
 */
internal enum class LineDirection {
    Vertical,
    Horizontal
}

// ===== LayerController/src/main/java/com/movtery/layer_controller/utils/snap/SnapMode.kt =====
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
 * 吸附模式
 */
enum class SnapMode {
    /** 全屏查找吸附 */
    FullScreen,
    /** 小范围查找吸附 */
    Local
}
