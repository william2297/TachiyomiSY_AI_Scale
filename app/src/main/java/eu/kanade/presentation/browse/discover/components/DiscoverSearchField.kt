package eu.kanade.presentation.browse.discover.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.bold.MagnifyingGlass
import mihon.icons.phosphor.bold.X
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

/**
 * Entry point to the global search from Discover: typing a title and pressing search opens the per-source results
 * for the pinned sources. The field only collects the query; results live on the global search screen.
 */
@Composable
fun DiscoverSearchField(
    pinnedCount: Int,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fieldState = rememberTextFieldState()
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val container by animateColorAsState(
        targetValue = if (focused) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(durationMillis = 150),
        label = "discoverSearchContainer",
    )
    // Keep the text after leaving, so coming back shows what was searched
    val submit: () -> Unit = submit@{
        val query = fieldState.text.toString().trim()
        if (query.isEmpty()) return@submit
        focusManager.clearFocus()
        keyboard?.hide()
        onSearch(query)
    }
    val placeholder = if (pinnedCount > 0) {
        stringResource(MR.strings.discover_search_pinned, pinnedCount)
    } else {
        stringResource(MR.strings.discover_search_all)
    }

    Surface(
        modifier = modifier
            // Cap first: after fillMaxWidth the incoming minimum would override the cap
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .height(56.dp),
        shape = CircleShape,
        color = container,
    ) {
        BasicTextField(
            state = fieldState,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { submit() },
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            interactionSource = interactionSource,
            decorator = TextFieldDecorator { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(start = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = submit) {
                        Icon(
                            imageVector = Phosphor.Bold.MagnifyingGlass,
                            contentDescription = stringResource(MR.strings.action_search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (fieldState.text.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                    if (fieldState.text.isNotEmpty()) {
                        IconButton(onClick = { fieldState.clearText() }) {
                            Icon(
                                imageVector = Phosphor.Bold.X,
                                contentDescription = stringResource(MR.strings.discover_search_clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            },
        )
    }
}
