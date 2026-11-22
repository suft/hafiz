package suft.android.hafiz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import suft.android.hafiz.ui.i18n.LocalStrings
import suft.android.hafiz.ui.icons.HafizIcons

/**
 * Swallows what the options list cannot scroll any further, so a fast fling to the top does not hand its leftover
 * drag and velocity to the sheet, which would dip, spring back or dismiss. The sheet still drags from its handle,
 * title and buttons.
 */
private object KeepScrollInList : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) = available

    override suspend fun onPostFling(consumed: Velocity, available: Velocity) = available
}

/**
 * A single-choice bottom sheet. Tapping an option only marks it (highlighted row with a check); Save applies the
 * mark through [onConfirm] when it differs from [selected], and Cancel, back, a swipe down or a tap outside closes
 * the sheet without a change. The list scrolls, and opens scrolled to [selected].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ChoiceSheet(
    title: String,
    options: List<T>,
    selected: T,
    onConfirm: (T) -> Unit,
    onDismiss: () -> Unit,
    option: @Composable (T) -> Unit,
) {
    var marked by remember(selected) { mutableStateOf(selected) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val scroll = rememberScrollState()
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(Unit) { requester.bringIntoView() }

    // Animate the sheet out before it leaves composition.
    fun close() {
        scope.launch { sheetState.hide() }.invokeOnCompletion { if (!sheetState.isVisible) onDismiss() }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = scheme.background) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onSurface,
                modifier = Modifier.padding(start = 8.dp, bottom = 12.dp).semantics { heading() },
            )
            Surface(
                Modifier.fillMaxWidth().weight(1f, fill = false).nestedScroll(KeepScrollInList),
                shape = RoundedCornerShape(16.dp),
                color = scheme.surfaceContainerLow,
            ) {
                Column(Modifier.selectableGroup().indicatedVerticalScroll(scroll, inset = 8.dp).padding(4.dp)) {
                    options.forEach {
                        val isMarked = it == marked
                        Row(
                            Modifier
                                .then(if (it == selected) Modifier.bringIntoViewRequester(requester) else Modifier)
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isMarked) scheme.primaryContainer else Color.Transparent)
                                .selectable(selected = isMarked, role = Role.RadioButton, onClick = { marked = it })
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.weight(1f)) {
                                CompositionLocalProvider(
                                    LocalContentColor provides if (isMarked) scheme.primary else scheme.onSurface,
                                ) { option(it) }
                            }
                            if (isMarked) {
                                Spacer(Modifier.width(12.dp))
                                Icon(
                                    HafizIcons.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = scheme.primary,
                                )
                            }
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(onClick = ::close, modifier = Modifier.weight(1f)) { Text(strings.cancel) }
                Button(onClick = { if (marked != selected) onConfirm(marked); close() }, modifier = Modifier.weight(1f)) {
                    Text(strings.save)
                }
            }
        }
    }
}
