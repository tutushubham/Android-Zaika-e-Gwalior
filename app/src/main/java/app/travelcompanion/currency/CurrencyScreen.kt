package app.travelcompanion.currency

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.design.LocalCityTheme
import app.travelcompanion.design.reduceMotion
import app.travelcompanion.design.shapeToCircle
import app.travelcompanion.guide.AppScreen
import app.travelcompanion.guide.Loading
import kotlinx.coroutines.delay

/** How long typing has to rest before a screen reader is told the result. */
private const val ANNOUNCE_AFTER_MILLIS = 1000L

/** The widest the keypad and what goes with it get. */
private val CONTENT_WIDTH = 480.dp

@Composable
fun CurrencyScreen(
    state: CurrencyState,
    onBack: () -> Unit,
    onKey: (AmountKey) -> Unit,
    onSwap: () -> Unit,
    onChoose: (String) -> Unit,
    onRetry: () -> Unit,
    onAttribution: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    var choosing by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    // Without a rate and with none to be had there is nothing to type for.
    val typing = !(state.rateDate == null && state.offline)
    val press: (AmountKey) -> Unit = {
        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        onKey(it)
    }
    // Focus on the screen lets a physical keyboard type into the amount straight away.
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    AppScreen(stringResource(R.string.tool_currency), onBack, snackbar) { insets ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .padding(insets)
                .onKeyEvent { event ->
                    val typed =
                        when (event.key) {
                            Key.Backspace, Key.Delete -> AmountKey.Delete
                            else -> keyOf(event.utf16CodePoint.toChar())
                        }
                    if (typed == null || !typing) {
                        false
                    } else {
                        if (event.type == KeyEventType.KeyDown) onKey(typed)
                        true
                    }
                }.focusRequester(focus)
                .focusable(),
        ) {
            val height = maxHeight
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // At least the window high, so the keypad sits in thumb reach; taller content scrolls.
                Column(
                    Modifier
                        .widthIn(max = CONTENT_WIDTH)
                        .fillMaxWidth()
                        .heightIn(min = height)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Conversion(state, onSwap = onSwap, onChooser = { choosing = true }, onRetry = onRetry)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (state.from == "VND") Notes(state.from, typing, press)
                        Keypad(wholeUnits = hasNoDecimals(state.from), enabled = typing, onKey = press)
                        TextButton(onClick = onAttribution) { Text(stringResource(R.string.currency_attribution)) }
                    }
                }
            }
        }
    }
    if (choosing) {
        BottomSheet(onDismiss = { choosing = false }) {
            CurrencyPicker(state.options, state.second, onClose = { choosing = false }) {
                choosing = false
                onChoose(it)
            }
        }
    }
}

/** The amount, the swap button, the result and what is known about the rate. */
@Composable
private fun Conversion(
    state: CurrencyState,
    onSwap: () -> Unit,
    onChooser: () -> Unit,
    onRetry: () -> Unit,
) {
    val date = state.rateDate
    val amount = groupAmount(state.amount)
    val spokenAmount = stringResource(R.string.currency_result, amount, state.from)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                amount,
                Modifier.weight(1f, fill = false).semantics { contentDescription = spokenAmount },
                color =
                    if (state.amount.isEmpty()) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                style = MaterialTheme.typography.headlineLargeEmphasized,
            )
            CurrencyCode(state, top = true, onChooser)
        }
        SwapButton(state.swapped, onSwap)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (date != null) Result(state, date, Modifier.weight(1f, fill = false))
            CurrencyCode(state, top = false, onChooser)
        }
        RateState(state, onRetry)
    }
}

/** The result with the day of its rate, read as one, and announced once typing rests. */
@Composable
private fun Result(
    state: CurrencyState,
    date: String,
    modifier: Modifier = Modifier,
) {
    val dated = stringResource(R.string.currency_rate_of, date)
    val result = state.result?.let { stringResource(R.string.currency_result, it, state.to) }
    val current = listOfNotNull(result, dated).joinToString()
    var spoken by remember { mutableStateOf(current) }
    LaunchedEffect(current) {
        delay(ANNOUNCE_AFTER_MILLIS)
        spoken = current
    }
    Column(
        modifier.clearAndSetSemantics {
            contentDescription = spoken
            liveRegion = LiveRegionMode.Polite
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        state.result?.let { RollingNumber(it, MaterialTheme.typography.displayLargeEmphasized) }
        // Offline, the strip below shows the date.
        if (!state.offline) Text(dated, style = MaterialTheme.typography.bodyLarge)
    }
}

/** The currency of the amount or, not [top], of the result. The second one opens the list; on a swap they trade places. */
@Composable
private fun CurrencyCode(
    state: CurrencyState,
    top: Boolean,
    onChooser: () -> Unit,
) {
    val still = reduceMotion()
    val spatial = if (still) snap() else MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effects = if (still) snap() else MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val from = if (top) 1 else -1
    AnimatedContent(
        targetState = if (top) state.from else state.to,
        transitionSpec = {
            slideInVertically(spatial) { it * from } + fadeIn(effects) togetherWith
                slideOutVertically(spatial) { it * from } + fadeOut(effects)
        },
        label = "currency",
    ) { code ->
        if (code == state.base) {
            // The amount and the result are read with their currency, so this word is silent.
            Text(code, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLargeEmphasized)
        } else {
            val label = stringResource(R.string.currency_choose)
            val enabled = state.options.isNotEmpty()
            OutlinedButton(
                onClick = onChooser,
                enabled = enabled,
                modifier = Modifier.heightIn(min = 48.dp).semantics { if (enabled) onClick(label, action = null) },
            ) { Text(code, style = MaterialTheme.typography.titleLargeEmphasized) }
        }
    }
}

/** The city's shape; swapped, it has turned half round into a circle. */
@Composable
private fun SwapButton(
    swapped: Boolean,
    onSwap: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val spec = if (reduceMotion()) snap() else MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val turn by animateFloatAsState(if (swapped) 1f else 0f, spec, label = "swap")
    Box(
        Modifier
            .size(56.dp)
            .rotate(180f * turn)
            .clip(LocalCityTheme.current.shapeToCircle(turn))
            .background(MaterialTheme.colorScheme.primary)
            .clickable(role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onSwap()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_swap),
            contentDescription = stringResource(R.string.currency_swap),
            tint = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

/** Refreshing, offline, no rate yet or loading; nothing while the rate is fresh. */
@Composable
private fun RateState(
    state: CurrencyState,
    onRetry: () -> Unit,
) {
    val hasRate = state.rateDate != null
    if (hasRate && state.refreshing) {
        // Without motion, and in a preview which has no clock, the wave stands still.
        if (reduceMotion() || LocalInspectionMode.current) {
            LinearWavyProgressIndicator(progress = { 0.5f }, modifier = Modifier.fillMaxWidth())
        } else {
            LinearWavyProgressIndicator(Modifier.fillMaxWidth())
        }
    }
    if (state.offline) {
        val text =
            state.rateDate?.let { stringResource(R.string.currency_offline, it) }
                ?: stringResource(R.string.currency_no_rate)
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_offline), contentDescription = null)
                    Text(text, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
                TextButton(
                    onClick = onRetry,
                    enabled = !state.refreshing,
                    modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp),
                ) { Text(stringResource(R.string.currency_retry)) }
            }
        }
    } else if (!hasRate && state.refreshing) {
        Loading(Modifier.heightIn(min = 96.dp))
    }
}

/** The common notes of [code]; a tap enters that amount. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Notes(
    code: String,
    enabled: Boolean,
    onKey: (AmountKey) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        dongNotes.forEach { note ->
            val spoken = stringResource(R.string.currency_note, groupAmount(note.toString()), code)
            SuggestionChip(
                onClick = { onKey(AmountKey.Note(note)) },
                enabled = enabled,
                label = {
                    Text(
                        stringResource(R.string.currency_note_short, note / 1000),
                        Modifier.semantics { contentDescription = spoken },
                        style = MaterialTheme.typography.labelLargeEmphasized,
                    )
                },
            )
        }
    }
}

/** Digits with "000" for a currency without decimals, or the decimal key otherwise, and delete. */
@Composable
private fun Keypad(
    wholeUnits: Boolean,
    enabled: Boolean,
    onKey: (AmountKey) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf("123", "456", "789").forEach { row ->
            KeyRow {
                row.forEach { digit ->
                    NumberKey(digit.toString(), enabled, Modifier.weight(1f)) { onKey(AmountKey.Digit(digit)) }
                }
            }
        }
        KeyRow {
            if (wholeUnits) {
                NumberKey("000", enabled, Modifier.weight(1f), stringResource(R.string.key_three_zeros)) {
                    onKey(AmountKey.ThreeZeros)
                }
            } else {
                NumberKey(decimalSeparator().toString(), enabled, Modifier.weight(1f), stringResource(R.string.key_point)) {
                    onKey(AmountKey.Point)
                }
            }
            NumberKey("0", enabled, Modifier.weight(1f)) { onKey(AmountKey.Digit('0')) }
            DeleteKey(enabled, Modifier.weight(1f), onKey)
        }
    }
}

@Composable
private fun KeyRow(content: @Composable RowScope.() -> Unit) {
    // As high as its tallest key, so Delete grows with the text of the others.
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun NumberKey(
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    spoken: String? = null,
    onClick: () -> Unit,
) {
    FilledTonalButton(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        enabled = enabled,
        modifier = modifier.heightIn(min = 52.dp),
    ) {
        Text(
            label,
            if (spoken == null) Modifier else Modifier.semantics { contentDescription = spoken },
            style = MaterialTheme.typography.titleLargeEmphasized,
        )
    }
}

/** A tap deletes one character, holding clears. */
@Composable
private fun DeleteKey(
    enabled: Boolean,
    modifier: Modifier,
    onKey: (AmountKey) -> Unit,
) {
    val colors = ButtonDefaults.filledTonalButtonColors()
    Box(
        modifier
            .fillMaxHeight()
            .heightIn(min = 52.dp)
            .clip(CircleShape)
            .background(if (enabled) colors.containerColor else colors.disabledContainerColor)
            .combinedClickable(
                enabled = enabled,
                role = Role.Button,
                onLongClickLabel = stringResource(R.string.key_clear),
                onLongClick = { onKey(AmountKey.Clear) },
                onClick = { onKey(AmountKey.Delete) },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_delete),
            contentDescription = stringResource(R.string.key_delete),
            tint = if (enabled) colors.contentColor else colors.disabledContentColor,
        )
    }
}
