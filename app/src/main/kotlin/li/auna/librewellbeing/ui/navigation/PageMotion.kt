package li.auna.librewellbeing.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.navigation3.scene.Scene

enum class PageMotion(val enterScale: Float, val exitScale: Float) {
    OPEN(enterScale = 0.94f, exitScale = 1.04f),
    CLOSE(enterScale = 1.04f, exitScale = 0.9f),
}

private const val ENTER_MILLIS = 260
private const val EXIT_MILLIS = 120

fun <T : Any> pageTransition(
    motion: PageMotion
): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform = {
    val enter = tween<Float>(ENTER_MILLIS, easing = FastOutSlowInEasing)
    val exit = tween<Float>(EXIT_MILLIS)
    (fadeIn(enter) + scaleIn(enter, motion.enterScale)) togetherWith
        (fadeOut(exit) + scaleOut(tween(ENTER_MILLIS), motion.exitScale))
}
