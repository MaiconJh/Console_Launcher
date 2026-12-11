// ComponentTemplate.kt — copy-paste skeleton for a reusable component.
//
// Place in ui/components/. Replace MeuComponente.
// Keep: parameter order, modifier at root, token-only styling, focus ownership.

package com.consolelauncher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.consolelauncher.ui.consoleClickable
import com.consolelauncher.ui.theme.ConsoleType
import com.consolelauncher.ui.theme.LocalConsolePalette

/**
 * MeuComponente — uma linha interativa com rótulo, detalhe e indicador de avanço.
 *
 * @param label texto principal
 * @param detail metadado secundário (opcional)
 * @param modifier modificador externo, aplicado no nó raiz
 * @param enabled desabilita interação mantendo a leitura
 * @param onClick ação de confirmação
 */
@Composable
fun MeuComponente(
    label: String,
    detail: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val palette = LocalConsolePalette.current

    // Focus is owned by the component, not the caller.
    var focused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (focused) 1.0f else 0.98f,
        animationSpec = tween(durationMillis = 140),
        label = "meuComponenteScale"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(13.dp))
            .background(
                when {
                    !enabled -> Color.Transparent
                    focused -> palette.primary.copy(alpha = 0.18f)
                    else -> Color.Transparent
                }
            )
            .then(
                if (focused) {
                    Modifier.border(1.dp, palette.primarySoft, RoundedCornerShape(13.dp))
                } else {
                    Modifier
                }
            )
            .consoleClickable(
                enabled = enabled,
                onFocused = { focused = it },
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                color = if (enabled) palette.onSurface else palette.muted,
                style = ConsoleType.body
            )
            if (detail != null) {
                Text(
                    text = detail,
                    color = palette.muted,
                    style = ConsoleType.micro,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = if (focused) palette.primarySoft else palette.muted.copy(alpha = 0.45f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
