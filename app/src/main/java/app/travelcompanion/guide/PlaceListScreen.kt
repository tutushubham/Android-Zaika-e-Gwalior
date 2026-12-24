package app.travelcompanion.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.design.LocalCityTheme
import app.travelcompanion.design.grows
import app.travelcompanion.design.shape

/** The places of one category: picture, name and two lines of the description. */
@Composable
fun PlaceListScreen(
    title: String,
    cityId: String,
    cityName: String,
    places: List<Place>,
    onPlace: (String) -> Unit,
    onBack: () -> Unit,
    headerKey: String? = null,
) {
    val subtitle = pluralStringResource(R.plurals.places_in_city, places.size, cityName, places.size)
    AppScreen(title, onBack, subtitle = subtitle, headerKey = headerKey) { insets ->
        LazyColumn(
            // The rows scroll under the navigation bar and can still be scrolled clear of it.
            Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()),
            contentPadding =
                PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = insets.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            itemsIndexed(places, key = { _, place -> place.id }) { index, place ->
                SegmentedListItem(
                    onClick = { onPlace(place.id) },
                    shapes = ListItemDefaults.segmentedShapes(index, places.size),
                    colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    leadingContent = {
                        Box(Modifier.grows("place/$cityId/${place.id}").size(72.dp).clip(LocalCityTheme.current.shape())) {
                            Photo(photoModel(cityId, place.image), place.id, Modifier.matchParentSize())
                        }
                    },
                    supportingContent = {
                        Text(place.about, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    },
                    content = { Text(place.name, style = MaterialTheme.typography.titleMediumEmphasized) },
                )
            }
        }
    }
}
