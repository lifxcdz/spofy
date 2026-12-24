package com.soundify.ultra

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Pengganti clickable: mengempis saat ditekan lalu memantul seperti permen kenyal. */
fun Modifier.gummy(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scaleX by animateFloatAsState(
        if (pressed) 0.95f else 1f, spring(dampingRatio = 0.3f, stiffness = 500f), label = "gummyX"
    )
    val scaleY by animateFloatAsState(
        if (pressed) 0.91f else 1f, spring(dampingRatio = 0.25f, stiffness = 320f), label = "gummyY"
    )
    this
        .graphicsLayer {
            this.scaleX = scaleX
            this.scaleY = scaleY
        }
        .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
}

/** Efek karet ketika daftar ditarik melewati ujungnya. */
class Rubber(private val scope: CoroutineScope) : NestedScrollConnection {
    var offset by mutableFloatStateOf(0f)
        private set
    private var release: Job? = null

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput) return Offset.Zero
        release?.cancel()
        val current = offset
        if (current == 0f || current * available.y >= 0f) return Offset.Zero
        val next = current + available.y
        return if (next * current <= 0f) {
            offset = 0f
            Offset(0f, -current)
        } else {
            offset = next
            Offset(0f, available.y)
        }
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || available.y == 0f) return Offset.Zero
        offset = (offset + available.y * 0.3f).coerceIn(-220f, 220f)
        return Offset(0f, available.y)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (offset == 0f) return Velocity.Zero
        bounce(available.y * 0.2f)
        return available
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
        if (available.y != 0f) bounce((available.y * 0.25f).coerceIn(-2500f, 2500f))
        return available
    }

    private fun bounce(velocity: Float) {
        release?.cancel()
        release = scope.launch {
            animate(
                initialValue = offset, targetValue = 0f, initialVelocity = velocity,
                animationSpec = spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessLow)
            ) { value, _ -> offset = value }
            offset = 0f
        }
    }
}

@Composable
fun rememberRubber(): Rubber {
    val scope = rememberCoroutineScope()
    return remember { Rubber(scope) }
}
