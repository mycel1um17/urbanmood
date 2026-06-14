package com.example.urbanmood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.urbanmood.domain.model.Mood
import com.example.urbanmood.domain.model.Place
import com.example.urbanmood.presentation.UrbanMoodUiState
import com.example.urbanmood.presentation.UrbanMoodViewModel
import com.example.urbanmood.ui.theme.UrbanmoodTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UrbanmoodTheme {
                val viewModel: UrbanMoodViewModel = hiltViewModel()
                val uiState by viewModel.uiState.observeAsState(UrbanMoodUiState())

                UrbanMoodApp(
                    uiState = uiState,
                    onQueryChange = viewModel::updateQuery,
                    onSearch = viewModel::search,
                    onPlaceSelected = viewModel::selectPlace,
                    onSaveSelected = viewModel::saveSelectedPlace,
                    onDeletePlace = viewModel::deletePlace,
                    onVisitedChange = viewModel::setVisited,
                    onFavoriteChange = viewModel::setFavorite,
                )
            }
        }
    }
}

private enum class UrbanMoodSection(val title: String) {
    Search("Search"),
    Saved("My places"),
    Favorites("Favorites"),
    About("About"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UrbanMoodApp(
    uiState: UrbanMoodUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onPlaceSelected: (Place) -> Unit,
    onSaveSelected: () -> Unit,
    onDeletePlace: (Place) -> Unit,
    onVisitedChange: (Place, Boolean) -> Unit,
    onFavoriteChange: (Place, Boolean) -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var section by remember {
        mutableStateOf(UrbanMoodSection.Search)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "UrbanMood",
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                UrbanMoodSection.entries.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.title) },
                        selected = item == section,
                        onClick = {
                            section = item
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(section.title) },
                    navigationIcon = {
                        TextButton(onClick = { scope.launch { drawerState.open() } }) {
                            Text("Menu")
                        }
                    },
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
            ) {
                when (section) {
                    UrbanMoodSection.Search -> SearchContent(
                        uiState = uiState,
                        onQueryChange = onQueryChange,
                        onSearch = onSearch,
                        onPlaceSelected = onPlaceSelected,
                        onSaveSelected = onSaveSelected,
                    )

                    UrbanMoodSection.Saved -> SavedContent(
                        places = uiState.savedPlaces,
                        onPlaceSelected = onPlaceSelected,
                        onDeletePlace = onDeletePlace,
                        onVisitedChange = onVisitedChange,
                        onFavoriteChange = onFavoriteChange,
                    )

                    UrbanMoodSection.Favorites -> SavedContent(
                        places = uiState.favoritePlaces,
                        onPlaceSelected = onPlaceSelected,
                        onDeletePlace = onDeletePlace,
                        onVisitedChange = onVisitedChange,
                        onFavoriteChange = onFavoriteChange,
                    )

                    UrbanMoodSection.About -> AboutContent()
                }
            }
        }
    }
}

@Composable
private fun SearchContent(
    uiState: UrbanMoodUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onPlaceSelected: (Place) -> Unit,
    onSaveSelected: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscapeLayout = maxWidth > 700.dp
        if (isLandscapeLayout) {
            Row(modifier = Modifier.fillMaxSize()) {
                SearchPanel(
                    uiState = uiState,
                    onQueryChange = onQueryChange,
                    onSearch = onSearch,
                    onPlaceSelected = onPlaceSelected,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                VerticalDivider(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp),
                )
                PlaceDetails(
                    place = uiState.selectedPlace,
                    onSaveSelected = onSaveSelected,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    SearchHeader(
                        query = uiState.query,
                        isLoading = uiState.isLoading,
                        resultCount = uiState.searchResults.size,
                        errorMessage = uiState.errorMessage,
                        onQueryChange = onQueryChange,
                        onSearch = onSearch,
                    )
                }
                if (!uiState.isLoading && uiState.searchResults.isEmpty()) {
                    item {
                        InlineMessage("Search for parks, cafes, museums or viewpoints.")
                    }
                }
                items(uiState.searchResults, key = { it.id }) { place ->
                    PlaceCard(
                        place = place,
                        isSelected = uiState.selectedPlace?.id == place.id,
                        onClick = { onPlaceSelected(place) },
                        onSaveSelected = onSaveSelected,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchPanel(
    uiState: UrbanMoodUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onPlaceSelected: (Place) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SearchHeader(
                query = uiState.query,
                isLoading = uiState.isLoading,
                resultCount = uiState.searchResults.size,
                errorMessage = uiState.errorMessage,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
            )
        }
        if (!uiState.isLoading && uiState.searchResults.isEmpty()) {
            item {
                InlineMessage("Search for parks, cafes, museums or viewpoints.")
            }
        }
        items(uiState.searchResults, key = { it.id }) { place ->
            PlaceCard(
                place = place,
                isSelected = uiState.selectedPlace?.id == place.id,
                onClick = { onPlaceSelected(place) },
                onSaveSelected = null,
            )
        }
    }
}

@Composable
private fun SearchHeader(
    query: String,
    isLoading: Boolean,
    resultCount: Int,
    errorMessage: String?,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("City, place, mood") },
            singleLine = true,
        )
        Button(
            onClick = onSearch,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (isLoading) "Searching..." else "Search places")
        }
        if (!isLoading && resultCount > 0) {
            Text(
                text = "$resultCount places found",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun InlineMessage(message: String) {
    Text(
        text = message,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun SavedContent(
    places: List<Place>,
    onPlaceSelected: (Place) -> Unit,
    onDeletePlace: (Place) -> Unit,
    onVisitedChange: (Place, Boolean) -> Unit,
    onFavoriteChange: (Place, Boolean) -> Unit,
) {
    if (places.isEmpty()) {
        EmptyMessage("No saved places yet")
        return
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(places, key = { it.id }) { place ->
            SavedPlaceCard(
                place = place,
                onClick = { onPlaceSelected(place) },
                onDelete = { onDeletePlace(place) },
                onVisitedChange = { onVisitedChange(place, it) },
                onFavoriteChange = { onFavoriteChange(place, it) },
            )
        }
    }
}

@Composable
private fun PlaceCard(
    place: Place,
    isSelected: Boolean,
    onClick: () -> Unit,
    onSaveSelected: (() -> Unit)?,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(place.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(place.category, style = MaterialTheme.typography.labelLarge)
            Text(
                place.address,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (isSelected && onSaveSelected != null) {
                PlaceInlineDetails(
                    place = place,
                    onSaveSelected = onSaveSelected,
                )
            }
        }
    }
}

@Composable
private fun SavedPlaceCard(
    place: Place,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onVisitedChange: (Boolean) -> Unit,
    onFavoriteChange: (Boolean) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(place.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Mood: ${place.mood.label}", style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onFavoriteChange(!place.isFavorite) }) {
                    Text(if (place.isFavorite) "★" else "☆")
                }
                Checkbox(checked = place.isVisited, onCheckedChange = onVisitedChange)
                Text("Visited")
                Spacer(modifier = Modifier.weight(1f))
                OutlinedButton(onClick = onDelete) {
                    Text("Delete")
                }
            }
        }
    }
}

@Composable
private fun PlaceInlineDetails(
    place: Place,
    onSaveSelected: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = place.address,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = "Mood idea: ${Mood.entries.joinToString { it.label }}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "Coordinates: ${place.latitude}, ${place.longitude}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = onSaveSelected,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Save to my places")
        }
    }
}

@Composable
private fun PlaceDetails(
    place: Place?,
    onSaveSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (place == null) {
        EmptyMessage("Select a place to see details", modifier = modifier)
        return
    }
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(place.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text(place.category, style = MaterialTheme.typography.titleSmall)
        Text(place.address, style = MaterialTheme.typography.bodyMedium)
        Text("Mood idea: ${Mood.entries.joinToString { it.label }}")
        Text("Coordinates: ${place.latitude}, ${place.longitude}", style = MaterialTheme.typography.bodySmall)
        Button(onClick = onSaveSelected, modifier = Modifier.fillMaxWidth()) {
            Text("Save to my places")
        }
    }
}

@Composable
private fun AboutContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("UrbanMood", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Text("A coursework app for searching city places and saving a personal mood map.")
        Text("Stack: Kotlin, Jetpack Compose, Hilt, Retrofit, JSON, Room, ViewModel, LiveData.")
    }
}

@Composable
private fun EmptyMessage(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(24.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun UrbanMoodPreview() {
    UrbanmoodTheme {
        UrbanMoodApp(
            uiState = UrbanMoodUiState(
                searchResults = listOf(
                    Place(
                        id = "1",
                        name = "Central Park",
                        address = "Central Park, city center",
                        category = "Park",
                        latitude = 0.0,
                        longitude = 0.0,
                    ),
                ),
            ),
            onQueryChange = {},
            onSearch = {},
            onPlaceSelected = {},
            onSaveSelected = {},
            onDeletePlace = {},
            onVisitedChange = { _, _ -> },
            onFavoriteChange = { _, _ -> },
        )
    }
}
