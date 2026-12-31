package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class OrbThemeMode(
    val displayName: String,
    val shortCode: String,
) {
    AMBER_MK2("Amber Mk.II", "MK.II"),
    ARC_CYAN("Arc Cyan", "ARC"),
    STEALTH_EMERALD("Stealth Emerald", "STLT"),
    CRIMSON_LOCKDOWN("Crimson Lockdown", "LOCK"),
    TITANIUM_CYBERPUNK("Titanium Cyberpunk", "CYBER"),
    DEEP_SPACE_MIDNIGHT("Deep Space", "SPAC"),
    STUDIO_SLATE("Studio Slate", "SLAT"),
}

@Immutable
data class OrbPalette(
    val mode: OrbThemeMode,
    val primary: Color,
    val hover: Color,
    val mid: Color,
    val deep: Color,
    val accent: Color,
    val coreHot: Color,
    val coreWhite: Color,
    val container: Color,
    val borderSoft: Color,
    val borderMed: Color,
    val borderStrong: Color,
    val accentBorderSoft: Color,
    val accentBorderMed: Color,
    val spriteInnerArgb: Int,
    val spriteMidArgb: Int,
    val spriteOuterArgb: Int,
    val wireAccentRgb: Int,
    val wirePrimaryRgb: Int,
)

val AmberMk2Palette = OrbPalette(
    mode = OrbThemeMode.AMBER_MK2,
    primary = AmberPrimary,
    hover = AmberHover,
    mid = AmberMid,
    deep = AmberDeep,
    accent = GoldAccent,
    coreHot = CoreHot,
    coreWhite = CoreWhite,
    container = AccentUmber,
    borderSoft = Color(0x33FF8C00),
    borderMed = Color(0x66FF8C00),
    borderStrong = Color(0x80FF8C00),
    accentBorderSoft = Color(0x66FFD700),
    accentBorderMed = Color(0x80FFD700),
    spriteInnerArgb = 0xFFFFE873.toInt(),
    spriteMidArgb = 0x8CFFDF40.toInt(),
    spriteOuterArgb = 0x2EFF8C00.toInt(),
    wireAccentRgb = 0xFFD700,
    wirePrimaryRgb = 0xFF8C00,
)

val ArcCyanPalette = OrbPalette(
    mode = OrbThemeMode.ARC_CYAN,
    primary = Color(0xFF00C8FF),
    hover = Color(0xFF33D4FF),
    mid = Color(0xFF00E5FF),
    deep = Color(0xFF0088CC),
    accent = Color(0xFF9BF6FF),
    coreHot = Color(0xFFD6FCFF),
    coreWhite = Color(0xFFF5FFFF),
    container = Color(0xFF002433),
    borderSoft = Color(0x3300C8FF),
    borderMed = Color(0x6600C8FF),
    borderStrong = Color(0x8000C8FF),
    accentBorderSoft = Color(0x669BF6FF),
    accentBorderMed = Color(0x809BF6FF),
    spriteInnerArgb = 0xFFD6FCFF.toInt(),
    spriteMidArgb = 0x8C00E5FF.toInt(),
    spriteOuterArgb = 0x2E0088CC.toInt(),
    wireAccentRgb = 0x9BF6FF,
    wirePrimaryRgb = 0x00C8FF,
)

val StealthEmeraldPalette = OrbPalette(
    mode = OrbThemeMode.STEALTH_EMERALD,
    primary = Color(0xFF10E598),
    hover = Color(0xFF34EBAF),
    mid = Color(0xFF34F5B8),
    deep = Color(0xFF059669),
    accent = Color(0xFFA7F3D0),
    coreHot = Color(0xFFD1FAE5),
    coreWhite = Color(0xFFF2FFF9),
    container = Color(0xFF022C22),
    borderSoft = Color(0x3310E598),
    borderMed = Color(0x6610E598),
    borderStrong = Color(0x8010E598),
    accentBorderSoft = Color(0x66A7F3D0),
    accentBorderMed = Color(0x80A7F3D0),
    spriteInnerArgb = 0xFFD1FAE5.toInt(),
    spriteMidArgb = 0x8C34F5B8.toInt(),
    spriteOuterArgb = 0x2E059669.toInt(),
    wireAccentRgb = 0xA7F3D0,
    wirePrimaryRgb = 0x10E598,
)

val CrimsonLockdownPalette = OrbPalette(
    mode = OrbThemeMode.CRIMSON_LOCKDOWN,
    primary = Color(0xFFFF3B3B),
    hover = Color(0xFFFF5C5C),
    mid = Color(0xFFFF6B4A),
    deep = Color(0xFFDC2626),
    accent = Color(0xFFFFB4A2),
    coreHot = Color(0xFFFFD6CE),
    coreWhite = Color(0xFFFFF5F5),
    container = Color(0xFF330808),
    borderSoft = Color(0x33FF3B3B),
    borderMed = Color(0x66FF3B3B),
    borderStrong = Color(0x80FF3B3B),
    accentBorderSoft = Color(0x66FFB4A2),
    accentBorderMed = Color(0x80FFB4A2),
    spriteInnerArgb = 0xFFFFD6CE.toInt(),
    spriteMidArgb = 0x8CFF4D4D.toInt(),
    spriteOuterArgb = 0x2EDC2626.toInt(),
    wireAccentRgb = 0xFFB4A2,
    wirePrimaryRgb = 0xFF3B3B,
)

val TitaniumCyberpunkPalette = OrbPalette(
    mode = OrbThemeMode.TITANIUM_CYBERPUNK,
    primary = Color(0xFF00F0FF),
    hover = Color(0xFF38F4FF),
    mid = Color(0xFF00C8E5),
    deep = Color(0xFF007A99),
    accent = Color(0xFF50FFF5),
    coreHot = Color(0xFFE0FFFF),
    coreWhite = Color(0xFFFAFFFF),
    container = Color(0xFF131722),
    borderSoft = Color(0x3300F0FF),
    borderMed = Color(0x6600F0FF),
    borderStrong = Color(0x8000F0FF),
    accentBorderSoft = Color(0x6650FFF5),
    accentBorderMed = Color(0x8050FFF5),
    spriteInnerArgb = 0xFFE0FFFF.toInt(),
    spriteMidArgb = 0x8C00F0FF.toInt(),
    spriteOuterArgb = 0x2E007A99.toInt(),
    wireAccentRgb = 0x50FFF5,
    wirePrimaryRgb = 0x00F0FF,
)

val DeepSpaceMidnightPalette = OrbPalette(
    mode = OrbThemeMode.DEEP_SPACE_MIDNIGHT,
    primary = Color(0xFF6366F1),
    hover = Color(0xFF818CF8),
    mid = Color(0xFF4F46E5),
    deep = Color(0xFF3730A3),
    accent = Color(0xFFF59E0B),
    coreHot = Color(0xFFFDE68A),
    coreWhite = Color(0xFFFFFBEB),
    container = Color(0xFF0A0F24),
    borderSoft = Color(0x336366F1),
    borderMed = Color(0x666366F1),
    borderStrong = Color(0x806366F1),
    accentBorderSoft = Color(0x66F59E0B),
    accentBorderMed = Color(0x80F59E0B),
    spriteInnerArgb = 0xFFFDE68A.toInt(),
    spriteMidArgb = 0x8C6366F1.toInt(),
    spriteOuterArgb = 0x2E3730A3.toInt(),
    wireAccentRgb = 0xF59E0B,
    wirePrimaryRgb = 0x6366F1,
)

val StudioSlatePalette = OrbPalette(
    mode = OrbThemeMode.STUDIO_SLATE,
    primary = Color(0xFFE2E8F0),
    hover = Color(0xFFF1F5F9),
    mid = Color(0xFF94A3B8),
    deep = Color(0xFF475569),
    accent = Color(0xFFFFFFFF),
    coreHot = Color(0xFFFFFFFF),
    coreWhite = Color(0xFFF8FAFC),
    container = Color(0xFF1E293B),
    borderSoft = Color(0x3394A3B8),
    borderMed = Color(0x6694A3B8),
    borderStrong = Color(0x8094A3B8),
    accentBorderSoft = Color(0x66FFFFFF),
    accentBorderMed = Color(0x80FFFFFF),
    spriteInnerArgb = 0xFFFFFFFF.toInt(),
    spriteMidArgb = 0x8CE2E8F0.toInt(),
    spriteOuterArgb = 0x2E475569.toInt(),
    wireAccentRgb = 0xFFFFFF,
    wirePrimaryRgb = 0xE2E8F0,
)

fun OrbThemeMode.toPalette(): OrbPalette = when (this) {
    OrbThemeMode.AMBER_MK2 -> AmberMk2Palette
    OrbThemeMode.ARC_CYAN -> ArcCyanPalette
    OrbThemeMode.STEALTH_EMERALD -> StealthEmeraldPalette
    OrbThemeMode.CRIMSON_LOCKDOWN -> CrimsonLockdownPalette
    OrbThemeMode.TITANIUM_CYBERPUNK -> TitaniumCyberpunkPalette
    OrbThemeMode.DEEP_SPACE_MIDNIGHT -> DeepSpaceMidnightPalette
    OrbThemeMode.STUDIO_SLATE -> StudioSlatePalette
}

val LocalOrbPalette = staticCompositionLocalOf { AmberMk2Palette }
