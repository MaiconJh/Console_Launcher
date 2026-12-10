package com.consolelauncher.ui

import android.view.KeyEvent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type

/**
 * Modificador base de itens do console: responde a toque, a D-Pad Central/Enter
 * (tratados nativamente por clickable) e ao botão A de gamepad (KEYCODE_BUTTON_A,
 * que o clickable do Compose não interpreta).
 */
fun Modifier.consoleClickable(
    enabled: Boolean = true,
    onFocused: (Boolean) -> Unit = {},
    onClick: () -> Unit
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    this
        .onFocusChanged { onFocused(it.isFocused) }
        .onKeyEvent { keyEvent ->
            if (!enabled || keyEvent.type != KeyEventType.KeyDown) return@onKeyEvent false
            when (keyEvent.nativeKeyEvent.keyCode) {
                KeyEvent.KEYCODE_BUTTON_A,
                KeyEvent.KEYCODE_BUTTON_1 -> {
                    onClick()
                    true
                }

                else -> false
            }
        }
        .clickable(
            enabled = enabled,
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = onClick
        )
}

/**
 * Fundo escuro dos overlays: fecha ao toque, sem ripple (o ripple em tela cheia
 * ficaria visualmente errado).
 */
fun Modifier.consoleScrim(onClick: () -> Unit): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    this.clickable(
        interactionSource = interaction,
        indication = null,
        onClick = onClick
    )
}

/**
 * Item com ação secundária (botão X / toque longo): usado nos cards da estante
 * para abrir as opções do aplicativo.
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.consoleClickableWithSecondary(
    enabled: Boolean = true,
    onFocused: (Boolean) -> Unit = {},
    onClick: () -> Unit,
    onSecondary: () -> Unit
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    this
        .onFocusChanged { onFocused(it.isFocused) }
        .onKeyEvent { keyEvent ->
            if (!enabled || keyEvent.type != KeyEventType.KeyDown) return@onKeyEvent false
            when (keyEvent.nativeKeyEvent.keyCode) {
                KeyEvent.KEYCODE_BUTTON_A,
                KeyEvent.KEYCODE_BUTTON_1 -> {
                    onClick()
                    true
                }

                KeyEvent.KEYCODE_BUTTON_X,
                KeyEvent.KEYCODE_BUTTON_2 -> {
                    onSecondary()
                    true
                }

                else -> false
            }
        }
        .combinedClickable(
            enabled = enabled,
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = onClick,
            onLongClick = onSecondary
        )
}
