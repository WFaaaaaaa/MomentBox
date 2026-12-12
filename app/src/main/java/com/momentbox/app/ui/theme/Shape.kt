package com.momentbox.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object Spacing {
    /** 页面左右边距 */
    val page = 20.dp
    /** 区块间距 */
    val section = 24.dp
    /** 列表项间距 */
    val item = 12.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
}

object Radius {
    val card = 16.dp
    val field = 14.dp
    val button = 12.dp
    val chip = 12.dp
    val sheet = 24.dp
    val dialog = 20.dp
    val thumb = 12.dp
}

object Sizes {
    val primaryButtonHeight = 50.dp
    val secondaryButtonHeight = 44.dp
    val touchTarget = 48.dp
    val thumbnail = 64.dp
    val chipHeight = 32.dp
}

val MomentShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(Radius.button),
    medium = RoundedCornerShape(Radius.field),
    large = RoundedCornerShape(Radius.card),
    extraLarge = RoundedCornerShape(Radius.sheet),
)
