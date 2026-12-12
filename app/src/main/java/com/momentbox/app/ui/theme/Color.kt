package com.momentbox.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 品牌色令牌。
 *
 * 刻意不使用 Material 3 的动态取色：品牌色不能被用户壁纸冲掉，
 * 否则同一款 App 在不同手机上会变成不同的产品。
 */
@Immutable
data class MomentColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val dangerText: Color,
    val scrim: Color,
)

val LightMomentColors = MomentColors(
    primary = Color(0xFF7A9CC6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDF3FA),
    onPrimaryContainer = Color(0xFF3D5A7A),
    background = Color(0xFFFBFBFC),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFF4F6F8),
    hairline = Color(0xFFE8EAED),
    textPrimary = Color(0xFF1E2226),
    textSecondary = Color(0xFF6B7280),
    textTertiary = Color(0xFF9CA3AF),
    success = Color(0xFF6BA885),
    successContainer = Color(0xFFEAF4EF),
    warning = Color(0xFFD3A05F),
    warningContainer = Color(0xFFFBF2E7),
    danger = Color(0xFFC97C76),
    dangerContainer = Color(0xFFFAECEA),
    dangerText = Color(0xFFB25E58),
    scrim = Color(0x66202626),
)

val DarkMomentColors = MomentColors(
    primary = Color(0xFF9CB9DA),
    onPrimary = Color(0xFF1B2836),
    primaryContainer = Color(0xFF243140),
    onPrimaryContainer = Color(0xFFC9DCF2),
    background = Color(0xFF111315),
    surface = Color(0xFF191C1F),
    surfaceAlt = Color(0xFF22262A),
    hairline = Color(0xFF2C3136),
    textPrimary = Color(0xFFE9EBEE),
    textSecondary = Color(0xFF9BA3AD),
    textTertiary = Color(0xFF767E88),
    success = Color(0xFF7FB79A),
    successContainer = Color(0xFF1E2B25),
    warning = Color(0xFFDDB07A),
    warningContainer = Color(0xFF2E2620),
    danger = Color(0xFFD08C86),
    dangerContainer = Color(0xFF322322),
    dangerText = Color(0xFFE0A29D),
    scrim = Color(0x99000000),
)

val LocalMomentColors = staticCompositionLocalOf { LightMomentColors }
