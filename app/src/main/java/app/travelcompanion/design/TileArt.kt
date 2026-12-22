package app.travelcompanion.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp

/**
 * The stand-in for a missing photo: the city's shape, cut by the top end edge.
 * [id] decides how it is turned and placed, so items differ and never change. Decorative.
 */
@Composable
fun BoxScope.TileArt(id: String) {
    val hash = id.hashCode().mod(1000)
    val colors = MaterialTheme.colorScheme
    Box(Modifier.matchParentSize().background(colors.primaryContainer).clipToBounds()) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = (24 + hash % 24).dp, y = -(24 + hash / 24 % 24).dp)
                .size(140.dp)
                .rotate((hash % 360).toFloat())
                .background(colors.primary.copy(alpha = 0.24f), LocalCityTheme.current.shape()),
        )
    }
}
