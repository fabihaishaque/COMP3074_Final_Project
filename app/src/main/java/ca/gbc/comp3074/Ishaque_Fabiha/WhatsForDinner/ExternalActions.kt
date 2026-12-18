package ca.gbc.comp3074.Ishaque_Fabiha.WhatsForDinner

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

fun openDirections(context: Context, restaurant: Restaurant) {
    val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" +
        Uri.encode(restaurant.destination))
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: Exception) {
        Toast.makeText(context, "No maps app is available.", Toast.LENGTH_LONG).show()
    }
}

fun openMap(context: Context, restaurant: Restaurant) {
    val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" +
        Uri.encode(restaurant.destination))
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: Exception) {
        Toast.makeText(context, "No maps app is available.", Toast.LENGTH_LONG).show()
    }
}

fun shareRestaurant(context: Context, restaurant: Restaurant) {
    val link = "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(restaurant.destination)
    val body = "${restaurant.name}\n${restaurant.address}\n${restaurant.phoneNumber}\n${restaurant.description}\n$link"
    val uri = Uri.parse("mailto:?subject=" + Uri.encode(restaurant.name) +
        "&body=" + Uri.encode(body))

    try {
        context.startActivity(Intent(Intent.ACTION_SENDTO, uri))
    } catch (_: Exception) {
        Toast.makeText(context, "No email app is available.", Toast.LENGTH_LONG).show()
    }
}
