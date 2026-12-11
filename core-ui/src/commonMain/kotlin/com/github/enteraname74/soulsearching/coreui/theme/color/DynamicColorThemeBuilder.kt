package com.github.enteraname74.soulsearching.coreui.theme.color

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.github.enteraname74.soulsearching.coreui.ext.blend
import kotlin.math.max
import kotlin.math.min

object DynamicColorThemeBuilder {
    fun buildDynamicTheme(paletteRgb: Int): SoulSearchingPalette {
        val cover = Color(paletteRgb)
        var layers = getLayers(cover = cover, extraDarkening = 0f)
        val useLightText = prefersLightText(backgroundColor = layers.background)

        // The palette has a single set of text colors for every layer. On light covers even white cannot stand out
        // on the lightest surface, so the whole palette is darkened until it can.
        if (useLightText) {
            var extraDarkening = 0f
            while (
                getMinContrast(foregroundColor = Color.White, layers = layers.all) < TEXT_MIN_CONTRAST &&
                extraDarkening < MAX_EXTRA_DARKENING
            ) {
                extraDarkening = min(extraDarkening + EXTRA_DARKENING_STEP, MAX_EXTRA_DARKENING)
                layers = getLayers(cover = cover, extraDarkening = extraDarkening)
            }
        }
        val background = layers.background

        val text = ensureContrast(
            color = getTextColor(
                backgroundColor = background,
                useLightText = useLightText,
                lightBlendRatio = TEXT_LIGHT_BLEND_RATIO,
                lightDimRatio = TEXT_DIM_RATIO,
            ),
            useLightText = useLightText,
            layers = layers.all,
            minContrast = TEXT_MIN_CONTRAST,
        )
        val textSecondary = ensureContrast(
            color = getTextColor(
                backgroundColor = background,
                useLightText = useLightText,
                baseLight = Color.LightGray,
                baseDark = Color.DarkGray,
                lightDimRatio = TEXT_SECONDARY_DIM_RATIO,
            ),
            useLightText = useLightText,
            layers = layers.all,
            minContrast = TEXT_SECONDARY_MIN_CONTRAST,
        )
        val textTertiary = ensureContrast(
            color = textSecondary.blend(
                other = background,
                ratio = TEXT_TERTIARY_RATIO,
            ),
            useLightText = useLightText,
            layers = layers.all,
            minContrast = TEXT_TERTIARY_MIN_CONTRAST,
        )
        val accent = getAccentColor(
            color = cover,
            backgroundColor = background,
        )

        return SoulSearchingPalette(
            background = background,
            surfaceLow = layers.surfaceLow,
            surface = layers.surface,
            surfaceHigh = layers.surfaceHigh,
            outline = text.copy(alpha = OUTLINE_ALPHA),
            text = text,
            textSecondary = textSecondary,
            textTertiary = textTertiary,
            accent = accent,
            // A deep shade of the cover's hue, like the fixed themes, instead of a muddy blend.
            onAccent = background,
            danger = DYNAMIC_DANGER_COLOR,
            onDanger = background,
            warning = DYNAMIC_WARNING_COLOR,
            onWarning = background,
        )
    }

    private data class Layers(
        val background: Color,
        val surfaceLow: Color,
        val surface: Color,
        val surfaceHigh: Color,
    ) {
        val all: List<Color> = listOf(background, surfaceLow, surface, surfaceHigh)
    }

    /**
     * Builds the background and surfaces by mixing the cover with black.
     * [extraDarkening] is added to every ratio, so the layers darken together and keep their spacing.
     */
    private fun getLayers(cover: Color, extraDarkening: Float): Layers {
        fun layer(ratio: Float): Color = getDynamicColor(
            color = cover,
            ratio = min(ratio + extraDarkening, 1f),
        )
        return Layers(
            background = layer(BACKGROUND_COLOR_RATIO),
            surfaceLow = layer(SURFACE_LOW_COLOR_RATIO),
            surface = layer(SURFACE_COLOR_RATIO),
            surfaceHigh = layer(SURFACE_HIGH_COLOR_RATIO),
        )
    }

    /**
     * Moves the color toward white (light text) or black (dark text) until it reaches [minContrast] on every layer.
     */
    private fun ensureContrast(
        color: Color,
        useLightText: Boolean,
        layers: List<Color>,
        minContrast: Float,
    ): Color {
        val extreme = if (useLightText) Color.White else Color.Black
        var ratio = 0f
        var result = color
        while (getMinContrast(foregroundColor = result, layers = layers) < minContrast && ratio < 1f) {
            ratio = min(ratio + TEXT_CONTRAST_STEP, 1f)
            result = color.blend(other = extreme, ratio = ratio)
        }
        return result
    }

    private fun getMinContrast(foregroundColor: Color, layers: List<Color>): Float =
        layers.minOf { getContrast(foregroundColor = foregroundColor, backgroundColor = it) }

    /**
     * Brightens the given color until it stands out on the background.
     *
     * The lightness is raised in HSL rather than by blending with white, so the color keeps its saturation
     * and stays vivid instead of turning pastel.
     */
    private fun getAccentColor(
        color: Color,
        backgroundColor: Color,
    ): Color {
        val (hue, initialSaturation, initialLightness) = color.toHsl()
        // Greys stay greys: only colors with an actual hue get their saturation boosted.
        val saturation = if (initialSaturation < GREY_SATURATION_THRESHOLD) {
            initialSaturation
        } else {
            max(initialSaturation, ACCENT_MIN_SATURATION)
        }
        var lightness = max(initialLightness, ACCENT_MIN_LIGHTNESS)
        var accent = Color.hsl(hue = hue, saturation = saturation, lightness = lightness)

        while (
            getContrast(foregroundColor = accent, backgroundColor = backgroundColor) < ACCENT_CONTRAST_THRESHOLD &&
            lightness < ACCENT_MAX_LIGHTNESS
        ) {
            lightness = min(lightness + ACCENT_LIGHTNESS_STEP, ACCENT_MAX_LIGHTNESS)
            accent = Color.hsl(hue = hue, saturation = saturation, lightness = lightness)
        }
        return accent
    }

    /**
     * Converts the color to HSL: hue in [0, 360), saturation and lightness in [0, 1].
     */
    private fun Color.toHsl(): Triple<Float, Float, Float> {
        val maxComponent = max(red, max(green, blue))
        val minComponent = min(red, min(green, blue))
        val lightness = (maxComponent + minComponent) / 2f
        val delta = maxComponent - minComponent

        if (delta == 0f) return Triple(0f, 0f, lightness)

        val saturation = if (lightness > 0.5f) {
            delta / (2f - maxComponent - minComponent)
        } else {
            delta / (maxComponent + minComponent)
        }
        val hueSector = when (maxComponent) {
            red -> (green - blue) / delta + (if (green < blue) 6f else 0f)
            green -> (blue - red) / delta + 2f
            else -> (red - green) / delta + 4f
        }
        return Triple((hueSector * 60f) % 360f, saturation, lightness)
    }

    private fun getDynamicColor(
        color: Color,
        ratio: Float,
    ): Color = color.blend(
        other = Color.Black,
        ratio = ratio,
    )

    /**
     * Tells if light text stands out better than dark text on the given background.
     */
    private fun prefersLightText(backgroundColor: Color): Boolean {
        val whiteContrast = getContrast(
            foregroundColor = getLightTextColor(backgroundColor = backgroundColor),
            backgroundColor = backgroundColor,
        )
        val darkContrast = getContrast(
            foregroundColor = getDarkTextColor(backgroundColor = backgroundColor),
            backgroundColor = backgroundColor,
        )
        return whiteContrast >= CONTRASTED_COLOR_THRESHOLD || whiteContrast >= darkContrast
    }

    private fun getTextColor(
        backgroundColor: Color,
        useLightText: Boolean,
        baseLight: Color = Color.White,
        baseDark: Color = Color.Black,
        lightBlendRatio: Float = LIGHT_TEXT_BLEND_RATIO,
        lightDimRatio: Float = 0f,
    ): Color = if (useLightText) {
        getLightTextColor(
            backgroundColor = backgroundColor,
            baseLight = baseLight,
            lightBlendRatio = lightBlendRatio,
            lightDimRatio = lightDimRatio,
        )
    } else {
        getDarkTextColor(
            backgroundColor = backgroundColor,
            baseDark = baseDark,
        )
    }

    // Light text is dimmed a bit so it is less glaring on the dark dynamic backgrounds.
    private fun getLightTextColor(
        backgroundColor: Color,
        baseLight: Color = Color.White,
        lightBlendRatio: Float = LIGHT_TEXT_BLEND_RATIO,
        lightDimRatio: Float = 0f,
    ): Color = baseLight
        .blend(
            other = backgroundColor,
            ratio = lightBlendRatio,
        )
        .blend(
            other = Color.Black,
            ratio = lightDimRatio,
        )

    private fun getDarkTextColor(
        backgroundColor: Color,
        baseDark: Color = Color.Black,
    ): Color = baseDark.blend(
        other = backgroundColor,
        ratio = DARK_TEXT_BLEND_RATIO,
    )

    private fun getContrast(
        foregroundColor: Color,
        backgroundColor: Color,
    ): Float {
        val foregroundLuminance = foregroundColor.luminance()
        val backgroundLuminance = backgroundColor.luminance()

        val brightest = max(foregroundLuminance, backgroundLuminance)
        val darkest = min(foregroundLuminance, backgroundLuminance)

        return (brightest + 0.05f) / (darkest + 0.05f)
    }

    private const val BACKGROUND_COLOR_RATIO = 0.58f
    private const val SURFACE_LOW_COLOR_RATIO = 0.5f
    private const val SURFACE_COLOR_RATIO = 0.38f
    private const val SURFACE_HIGH_COLOR_RATIO = 0.28f
    private const val OUTLINE_ALPHA = 0.08f
    private const val TEXT_TERTIARY_RATIO = 0.25f
    private const val LIGHT_TEXT_BLEND_RATIO = 0.2f
    private const val TEXT_LIGHT_BLEND_RATIO = 0.18f
    private const val TEXT_DIM_RATIO = 0.10f
    private const val TEXT_SECONDARY_DIM_RATIO = 0.08f
    private const val GREY_SATURATION_THRESHOLD = 0.1f
    private const val ACCENT_MIN_SATURATION = 0.6f
    private const val ACCENT_MIN_LIGHTNESS = 0.55f
    private const val ACCENT_MAX_LIGHTNESS = 0.85f
    private const val ACCENT_LIGHTNESS_STEP = 0.03f
    private const val ACCENT_CONTRAST_THRESHOLD = 7f
    private const val CONTRASTED_COLOR_THRESHOLD = 4.5f
    private const val DARK_TEXT_BLEND_RATIO = 0.4f
    private const val TEXT_MIN_CONTRAST = 4.5f
    private const val TEXT_SECONDARY_MIN_CONTRAST = 3f
    private const val TEXT_TERTIARY_MIN_CONTRAST = 2.5f
    private const val TEXT_CONTRAST_STEP = 0.05f
    private const val EXTRA_DARKENING_STEP = 0.02f
    private const val MAX_EXTRA_DARKENING = 0.3f
    private val DYNAMIC_DANGER_COLOR = Color(0xFFFF8A93)
    private val DYNAMIC_WARNING_COLOR = Color(0xFFFFC266)
}
