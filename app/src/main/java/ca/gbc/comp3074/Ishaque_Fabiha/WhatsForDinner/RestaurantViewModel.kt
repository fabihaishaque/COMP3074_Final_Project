package ca.gbc.comp3074.Ishaque_Fabiha.WhatsForDinner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.io.File

class RestaurantViewModel(
    private val restaurantDao: RestaurantDao
) : ViewModel() {
    val restaurants: Flow<List<Restaurant>> = restaurantDao.getAllRestaurants()
    val photos: Flow<List<RestaurantPhoto>> = restaurantDao.getAllPhotos()

    fun save(restaurant: Restaurant, imagePaths: List<String>, onSaved: (Long) -> Unit) {
        viewModelScope.launch {
            val id: Long
            if (restaurant.restaurantId == 0L) {
                id = restaurantDao.insertRestaurant(restaurant)
            } else {
                restaurantDao.updateRestaurant(restaurant)
                id = restaurant.restaurantId
            }

            val oldPhotos = restaurantDao.getRestaurantPhotos(id)
            restaurantDao.deletePhotos(id)

            for (path in imagePaths) {
                restaurantDao.insertPhoto(RestaurantPhoto(restaurantId = id, imagePath = path))
            }

            for (photo in oldPhotos) {
                if (photo.imagePath !in imagePaths) {
                    File(photo.imagePath).delete()
                }
            }
            onSaved(id)
        }
    }

    fun updateRating(restaurant: Restaurant, rating: Int) {
        viewModelScope.launch {
            restaurantDao.updateRestaurant(restaurant.copy(rating = rating))
        }
    }

    fun delete(restaurant: Restaurant) {
        viewModelScope.launch {
            val oldPhotos = restaurantDao.getRestaurantPhotos(restaurant.restaurantId)
            restaurantDao.deletePhotos(restaurant.restaurantId)
            restaurantDao.deleteRestaurant(restaurant)
            for (photo in oldPhotos) {
                File(photo.imagePath).delete()
            }
        }
    }
}

class RestaurantViewModelFactory(
    private val restaurantDao: RestaurantDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RestaurantViewModel::class.java)) {
            return RestaurantViewModel(restaurantDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
