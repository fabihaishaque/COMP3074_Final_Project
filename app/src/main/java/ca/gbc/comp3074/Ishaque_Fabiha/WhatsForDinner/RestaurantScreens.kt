package ca.gbc.comp3074.Ishaque_Fabiha.WhatsForDinner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Green = Color(0xFF103F2B)
val Orange = Color(0xFFEE691D)
val Cream = Color(0xFFFFF9ED)
val LightGreen = Color(0xFFDDEBCF)
val LightOrange = Color(0xFFFFDDAC)

@Composable
fun DinnerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green,
            onPrimary = Color.White,
            secondary = Orange,
            onSecondary = Color.White,
            background = Cream,
            onBackground = Green,
            surface = Cream,
            onSurface = Green,
            surfaceVariant = Color(0xFFF1EBDD)
        ),
        content = content
    )
}

@Composable
fun AppLogo(modifier: Modifier = Modifier.size(140.dp)) {
    Image(
        painter = painterResource(R.drawable.wfdlogo),
        contentDescription = "What's For Dinner logo",
        modifier = modifier
    )
}

@Composable
fun SplashScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AppLogo(Modifier.size(175.dp))
            Text("What's For\nDinner?", color = Green, fontSize = 30.sp,
                textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(15.dp))
            Text("Your personal restaurant guide", fontSize = 16.sp)
        }
    }
}

@Composable
fun Header(title: String, onBack: (() -> Unit)? = null, onAbout: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            TextButton(onClick = onBack) { Text("‹ Back") }
        }
        Text(title, modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
            fontSize = 23.sp, color = Green, fontWeight = FontWeight.Bold,
            textAlign = if (onBack != null) TextAlign.Center else TextAlign.Start)
        if (onAbout != null) {
            TextButton(onClick = onAbout) { Text("About") }
        } else if (onBack != null) {
            Spacer(Modifier.width(52.dp))
        }
    }
}

@Composable
fun OrangeButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, modifier = modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Orange),
        shape = RoundedCornerShape(10.dp)) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun RatingStars(rating: Int?, onRate: ((Int) -> Unit)? = null, size: Int = 28) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (star in 1..5) {
            Text(
                text = "★",
                color = if (star <= (rating ?: 0)) Orange else Color(0xFFBDBBB4),
                fontSize = size.sp,
                modifier = if (onRate != null) {
                    Modifier.clickable { onRate(star) }.padding(horizontal = 3.dp, vertical = 5.dp)
                } else Modifier.padding(end = 1.dp)
            )
        }
    }
}

@Composable
fun Tags(tagText: String) {
    if (tagText.isNotBlank()) {
        Surface(shape = RoundedCornerShape(10.dp), color = LightGreen) {
            Text(tagText, modifier = Modifier.padding(8.dp), fontSize = 13.sp)
        }
    }
}

@Composable
fun RestaurantListScreen(
    restaurants: List<Restaurant>,
    photos: List<RestaurantPhoto>,
    search: String,
    onSearch: (String) -> Unit,
    onSelect: (Long) -> Unit,
    onAdd: () -> Unit,
    onAbout: () -> Unit
) {
    val filtered = restaurants.filter {
        it.name.contains(search, ignoreCase = true) ||
            it.tag.contains(search, ignoreCase = true)
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Header("My Restaurants", onAbout = onAbout)
        OutlinedTextField(
            value = search,
            onValueChange = onSearch,
            label = { Text("Search by name or tag") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (search.isBlank()) AppLogo(Modifier.size(80.dp))
                    Text(if (search.isBlank()) "No restaurants yet" else "No matching restaurants",
                        fontWeight = FontWeight.SemiBold)
                    if (search.isBlank()) Text("Add a restaurant to get started.", fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filtered, key = { it.restaurantId }) { restaurant ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(restaurant.restaurantId) },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        PhotoGallery(photos.filter { it.restaurantId == restaurant.restaurantId }.map { it.imagePath }.take(1),
                            Modifier.fillMaxWidth(), 140)
                        Column(Modifier.padding(12.dp)) {
                            Text(restaurant.name, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            RatingStars(restaurant.rating, size = 21)
                            Text(restaurant.address, fontSize = 13.sp)
                            Spacer(Modifier.height(6.dp))
                            Tags(restaurant.tag)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        OrangeButton("+ Add Restaurant", onAdd, Modifier.fillMaxWidth())
    }
}

@Composable
fun FormField(label: String, value: String, onChange: (String) -> Unit,
              modifier: Modifier = Modifier.fillMaxWidth(), singleLine: Boolean = true) {
    OutlinedTextField(value = value, onValueChange = onChange,
        label = { Text(label) }, modifier = modifier,
        singleLine = singleLine, minLines = if (singleLine) 1 else 3,
        shape = RoundedCornerShape(8.dp))
}

@Composable
fun RestaurantFormScreen(
    restaurant: Restaurant,
    photos: List<String>,
    onPhotosChange: (List<String>) -> Unit,
    onChange: (Restaurant) -> Unit,
    onBack: () -> Unit,
    onChooseLocation: () -> Unit,
    onSave: (Restaurant) -> Unit
) {
    var error by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        Header(if (restaurant.restaurantId == 0L) "Add Restaurant" else "Edit Restaurant", onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            FormField("Name", restaurant.name, { onChange(restaurant.copy(name = it)) })
            FormField("Street address", restaurant.street, { onChange(restaurant.copy(street = it)) })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FormField("City", restaurant.city, { onChange(restaurant.copy(city = it)) }, Modifier.weight(1f))
                FormField("Province", restaurant.province, { onChange(restaurant.copy(province = it)) }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FormField("Postal code", restaurant.postalCode, { onChange(restaurant.copy(postalCode = it)) }, Modifier.weight(1f))
                FormField("Country", restaurant.country, { onChange(restaurant.copy(country = it)) }, Modifier.weight(1f))
            }
            FormField("Phone numbers (comma separated)", restaurant.phoneNumber,
                { onChange(restaurant.copy(phoneNumber = it)) })
            FormField("Description", restaurant.description,
                { onChange(restaurant.copy(description = it)) }, singleLine = false)
            FormField("Tags (comma separated)", restaurant.tag,
                { onChange(restaurant.copy(tag = it)) })
            Text("My rating", fontWeight = FontWeight.SemiBold)
            RatingStars(restaurant.rating, { onChange(restaurant.copy(rating = it)) })
            Text("Photos", fontWeight = FontWeight.SemiBold)
            PhotoEditor(photos, onPhotosChange)
            OutlinedButton(onClick = onChooseLocation, modifier = Modifier.fillMaxWidth()) {
                Text(if (restaurant.latitude == null) "Choose Location" else "Change Selected Location")
            }
            if (restaurant.latitude != null && restaurant.longitude != null) {
                Text("Location selected", fontSize = 13.sp, color = Green)
            }
            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }
        OrangeButton("Save Restaurant", {
            if (restaurant.name.isBlank() || restaurant.street.isBlank() || restaurant.city.isBlank()) {
                error = "Enter a name, street address and city."
            } else {
                onSave(restaurant.copy(
                    name = restaurant.name.trim(),
                    phoneNumber = restaurant.phoneNumber.trim(),
                    tag = restaurant.tag.trim()
                ))
            }
        }, Modifier.fillMaxWidth().padding(16.dp))
    }
}

@Composable
fun RestaurantDetailsScreen(
    restaurant: Restaurant,
    photos: List<String>,
    onBack: () -> Unit,
    onRate: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMap: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Header(restaurant.name, onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PhotoGallery(photos, Modifier.fillMaxWidth(), 200)
            Text(restaurant.address, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            if (restaurant.phoneNumber.isNotBlank()) Text("Phone: " + restaurant.phoneNumber)
            Tags(restaurant.tag)
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF1EBDD)) {
                Text(restaurant.description.ifBlank { "No description" }, Modifier.fillMaxWidth().padding(12.dp))
            }
            Text("My Rating", fontWeight = FontWeight.Bold)
            RatingStars(restaurant.rating, onRate)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onEdit, modifier = Modifier.weight(1f)) { Text("Edit") }
                OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.weight(1f)) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onMap, modifier = Modifier.weight(1f)) { Text("Map") }
                Button(onClick = { openDirections(context, restaurant) }, modifier = Modifier.weight(1f)) { Text("Directions") }
            }
            OrangeButton("Share by Email", { shareRestaurant(context, restaurant) }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
        }
    }
    if (confirmDelete) {
        AlertDialog(onDismissRequest = { confirmDelete = false },
            title = { Text("Delete restaurant?") },
            text = { Text("This will remove the saved restaurant.") },
            confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } })
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Header("About", onBack)
        Column(
            Modifier.fillMaxSize().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AppLogo(Modifier.size(170.dp))
            Text("What's For Dinner?", fontWeight = FontWeight.Bold,
                fontSize = 29.sp, textAlign = TextAlign.Center, color = Green)
            Text("Your personal restaurant guide", fontSize = 16.sp)
            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(24.dp))
            Text("COMP3074 — Mobile Application Development I", textAlign = TextAlign.Center)
            Text("Team ID: P55")
            Spacer(Modifier.height(12.dp))
            Text("Developer: Fabiha Ishaque")
            Text("Student ID: 101445115")
        }
    }
}
