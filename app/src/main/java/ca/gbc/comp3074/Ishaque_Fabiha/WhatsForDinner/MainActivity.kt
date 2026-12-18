package ca.gbc.comp3074.Ishaque_Fabiha.WhatsForDinner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = AppDatabase.getDatabase(applicationContext)
        setContent {
            DinnerTheme {
                val model: RestaurantViewModel = viewModel(
                    factory = RestaurantViewModelFactory(database.restaurantDao())
                )
                DinnerApp(model)
            }
        }
    }
}

@Composable
fun DinnerApp(model: RestaurantViewModel) {
    var screen by remember { mutableStateOf("splash") }
    var selectedId by remember { mutableStateOf(0L) }
    var draft by remember { mutableStateOf(Restaurant()) }
    var draftPhotos by remember { mutableStateOf(emptyList<String>()) }
    var choosingLocation by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    val restaurants by model.restaurants.collectAsStateWithLifecycle(initialValue = emptyList())
    val photos by model.photos.collectAsStateWithLifecycle(initialValue = emptyList())
    val selected = restaurants.find { it.restaurantId == selectedId }

    fun back() {
        screen = when (screen) {
            "map" -> if (choosingLocation) "form" else "details"
            "form" -> if (draft.restaurantId == 0L) "list" else "details"
            else -> "list"
        }
    }

    BackHandler(enabled = screen != "list" && screen != "splash") { back() }

    Scaffold(containerColor = Cream) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when (screen) {
                "splash" -> {
                    SplashScreen()
                    LaunchedEffect(Unit) {
                        delay(1400)
                        screen = "list"
                    }
                }
                "list" -> RestaurantListScreen(
                    restaurants = restaurants,
                    photos = photos,
                    search = search,
                    onSearch = { search = it },
                    onSelect = { selectedId = it; screen = "details" },
                    onAdd = { draft = Restaurant(); draftPhotos = emptyList(); screen = "form" },
                    onAbout = { screen = "about" }
                )
                "form" -> RestaurantFormScreen(
                    restaurant = draft,
                    photos = draftPhotos,
                    onPhotosChange = { draftPhotos = it },
                    onChange = { draft = it },
                    onBack = { back() },
                    onChooseLocation = { choosingLocation = true; screen = "map" },
                    onSave = {
                        model.save(it, draftPhotos) { id ->
                            selectedId = id
                            screen = "details"
                        }
                    }
                )
                "details" -> if (selected != null) {
                    RestaurantDetailsScreen(
                        restaurant = selected,
                        photos = photos.filter { it.restaurantId == selectedId }.map { it.imagePath },
                        onBack = { back() },
                        onRate = { model.updateRating(selected, it) },
                        onEdit = {
                            draft = selected
                            draftPhotos = photos.filter { it.restaurantId == selectedId }.map { it.imagePath }
                            screen = "form"
                        },
                        onDelete = { model.delete(selected); screen = "list" },
                        onMap = { choosingLocation = false; screen = "map" }
                    )
                } else {
                    Text("Loading restaurant...", modifier = Modifier.padding(16.dp))
                    TextButton(onClick = { screen = "list" }) { Text("Back to restaurants") }
                }
                "map" -> RestaurantMapScreen(
                    restaurant = if (choosingLocation) draft else selected ?: Restaurant(),
                    choosingLocation = choosingLocation,
                    onBack = { back() },
                    onConfirm = { latitude, longitude ->
                        draft = draft.copy(latitude = latitude, longitude = longitude)
                        screen = "form"
                    }
                )
                "about" -> AboutScreen { back() }
            }
        }
    }
}

