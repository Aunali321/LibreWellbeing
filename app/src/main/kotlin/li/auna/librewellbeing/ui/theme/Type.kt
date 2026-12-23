package li.auna.librewellbeing.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import li.auna.librewellbeing.R

private fun flex(weight: Int, width: Float = 100f, roundness: Float = 0f) =
    FontFamily(
        Font(
            R.font.google_sans_flex,
            FontWeight(weight),
            variationSettings =
                FontVariation.Settings(
                    FontVariation.weight(weight),
                    FontVariation.width(width),
                    FontVariation.Setting("ROND", roundness),
                ),
        )
    )

private val display = flex(weight = 760, width = 108f, roundness = 100f)
private val heading = flex(weight = 640, roundness = 100f)
private val label = flex(weight = 580, roundness = 60f)
private val body = flex(weight = 420)

private fun TextStyle.voice(family: FontFamily) =
    copy(fontFamily = family, fontWeight = null, letterSpacing = 0.sp)

private fun TextStyle.numeric() = copy(fontFeatureSettings = "tnum")

internal val typography =
    Typography().run {
        copy(
            displayLarge =
                displayLarge
                    .voice(display)
                    .numeric()
                    .copy(fontSize = 64.sp, lineHeight = 68.sp, letterSpacing = (-1.5).sp),
            displayMedium = displayMedium.voice(display).numeric().copy(letterSpacing = (-1).sp),
            displaySmall = displaySmall.voice(display).numeric().copy(letterSpacing = (-0.5).sp),
            headlineLarge = headlineLarge.voice(display),
            headlineMedium = headlineMedium.voice(display),
            headlineSmall = headlineSmall.voice(heading).numeric(),
            titleLarge = titleLarge.voice(heading).numeric(),
            titleMedium = titleMedium.voice(heading).numeric(),
            titleSmall = titleSmall.voice(heading).numeric(),
            bodyLarge = bodyLarge.voice(body),
            bodyMedium = bodyMedium.voice(body),
            bodySmall = bodySmall.voice(body),
            labelLarge = labelLarge.voice(label).numeric(),
            labelMedium = labelMedium.voice(label).numeric(),
            labelSmall = labelSmall.voice(label).numeric(),
        )
    }
