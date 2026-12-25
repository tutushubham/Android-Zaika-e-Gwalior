package app.travelcompanion.guide

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.currency.BottomSheet
import app.travelcompanion.design.TileArt
import app.travelcompanion.design.reduceMotion
import app.travelcompanion.design.sealShape

/** One shot as a card, stamped once captured. */
@Composable
fun ShotCard(
    shot: Shot,
    placeName: String,
    done: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = stringResource(if (done) R.string.shot_done else R.string.shot_to_do)
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.fillMaxWidth().semantics { stateDescription = state },
    ) {
        Box {
            TileArt(shot.id)
            Column(
                // The top stays clear for the stamp.
                Modifier.fillMaxWidth().heightIn(min = 148.dp).padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
            ) {
                Text(stringResource(lightOf(shot.light).label()), style = MaterialTheme.typography.labelLargeEmphasized)
                Text(shot.title, style = MaterialTheme.typography.titleMediumEmphasized)
                if (placeName.isNotBlank()) Text(placeName, style = MaterialTheme.typography.bodySmall)
            }
            Seal(done, Modifier.align(Alignment.TopEnd).padding(12.dp))
        }
    }
}

private fun Light.label() =
    when (this) {
        Light.Night -> R.string.light_night
        Light.Sunset -> R.string.light_sunset
        Light.Morning -> R.string.light_morning
        Light.Midday -> R.string.light_midday
        Light.Any -> R.string.light_any
    }

/** The stamp of a captured shot; it springs on unless animations are off. */
@Composable
private fun Seal(
    done: Boolean,
    modifier: Modifier,
) {
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val still = reduceMotion()
    Box(modifier) {
        if (still) {
            if (done) SealMark()
        } else {
            AnimatedVisibility(done, enter = scaleIn(spatial), exit = scaleOut(spatial)) { SealMark() }
        }
    }
}

@Composable
private fun SealMark() {
    Box(Modifier.size(48.dp).background(MaterialTheme.colorScheme.primary, sealShape()), contentAlignment = Alignment.Center) {
        Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
    }
}

/** Everything about one shot, from the bottom, with the button that stamps it. */
@Composable
fun ShotSheet(
    shot: Shot,
    done: Boolean,
    onStamp: (Boolean) -> Unit,
    onOpenSource: (String) -> Unit,
    onDismiss: () -> Unit,
    onOpenPlace: (() -> Unit)? = null,
) {
    BottomSheet(onDismiss) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                shot.title,
                style = MaterialTheme.typography.headlineMediumEmphasized,
                modifier = Modifier.semantics { heading() },
            )
            Labelled(R.string.shot_light, shot.light)
            Labelled(R.string.shot_framing, shot.framing)
            Labelled(R.string.shot_rules, shot.rules)
            SourceLine(shot.source, shot.checked, onOpenSource)
            val button = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            // Closing shows the stamp on the card, and leaves no Undo under a second tap.
            val stamp = { ticked: Boolean ->
                onStamp(ticked)
                onDismiss()
            }
            if (done) {
                OutlinedButton({ stamp(false) }, button) { Text(stringResource(R.string.shot_undo)) }
            } else {
                Button({ stamp(true) }, button) { Text(stringResource(R.string.shot_got_it)) }
            }
            onOpenPlace?.let { OutlinedButton(it, button) { Text(stringResource(R.string.open_place)) } }
            TextButton(onDismiss, button) { Text(stringResource(R.string.close)) }
        }
    }
}

/** A short heading over its text. */
@Composable
fun Labelled(
    label: Int,
    text: String,
) {
    Column {
        Text(stringResource(label), style = MaterialTheme.typography.labelLargeEmphasized)
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
