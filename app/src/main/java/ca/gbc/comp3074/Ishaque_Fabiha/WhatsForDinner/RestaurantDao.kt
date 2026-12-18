package ca.gbc.comp3074.Ishaque_Fabiha.WhatsForDinner

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RestaurantDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRestaurant(restaurant: Restaurant): Long

    @Update
    suspend fun updateRestaurant(restaurant: Restaurant)

    @Delete
    suspend fun deleteRestaurant(restaurant: Restaurant)

    @Query("SELECT * FROM restaurants ORDER BY name")
    fun getAllRestaurants(): Flow<List<Restaurant>>

    @Insert
    suspend fun insertPhoto(photo: RestaurantPhoto)

    @Query("SELECT * FROM restaurant_photos ORDER BY photoId")
    fun getAllPhotos(): Flow<List<RestaurantPhoto>>

    @Query("SELECT * FROM restaurant_photos WHERE restaurantId = :restaurantId")
    suspend fun getRestaurantPhotos(restaurantId: Long): List<RestaurantPhoto>

    @Query("DELETE FROM restaurant_photos WHERE restaurantId = :restaurantId")
    suspend fun deletePhotos(restaurantId: Long)
}
