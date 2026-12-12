package com.material3tim.ui.component.bottombar

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 底栏 tab 长按检测（不拦截短按点击）：
 * - 短按：不消费事件，交给底栏自己的 clickable；
 * - 长按：触发回调，并消费后续 up/移动事件，避免松手时底栏再切一次页。
 */
internal fun Modifier.longPressTab(onLongPress: () -> Unit): Modifier = pointerInput(onLongPress) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        val up = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            waitForUpOrCancellation()
        }
        if (up == null) {
            onLongPress()
            // 吃掉本次手势剩余事件，防止父级 clickable 在 up 时触发切页。
            var pressed = true
            while (pressed) {
                val event = awaitPointerEvent()
                event.changes.forEach { it.consume() }
                pressed = event.changes.any { it.pressed }
            }
        }
    }
}
