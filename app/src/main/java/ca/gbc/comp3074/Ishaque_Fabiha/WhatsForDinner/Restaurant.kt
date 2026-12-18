package ca.gbc.comp3074.Ishaque_Fabiha.WhatsForDinner

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurants")
data class Restaurant(
    @PrimaryKey(autoGenerate = true)
    val restaurantId: Long = 0,
    val name: String = "",
    val street: String = "",
    val city: String = "",
    val province: String = "",
    val postalCode: String = "",
    val country: String = "Canada",
    val phoneNumber: String = "",
    val description: String = "",
    val tag: String = "",
    val rating: Int? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    val address: String
        get() = listOf(street, city, province, postalCode, country)
            .filter { it.isNotBlank() }.joinToString(", ")

    val destination: String
        get() = if (latitude != null && longitude != null) "$latitude,$longitude" else address
}

@Entity(tableName = "restaurant_photos")
data class RestaurantPhoto(
    @PrimaryKey(autoGenerate = true)
    val photoId: Long = 0,
    val restaurantId: Long,
    val imagePath: String
)
