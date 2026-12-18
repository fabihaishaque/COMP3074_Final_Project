package ca.gbc.comp3074.Ishaque_Fabiha.WhatsForDinner

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File

private fun savePhoto(context: Context, uri: Uri): String? {
    val directory = File(context.filesDir, "restaurant_photos")
    directory.mkdirs()
    val file = File(directory, "photo_" + System.currentTimeMillis() + ".img")

    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return null
        input.use { stream ->
            file.outputStream().use { output -> stream.copyTo(output) }
        }
        file.absolutePath
    } catch (_: Exception) {
        file.delete()
        null
    }
}

@Composable
fun RestaurantImage(path: String, modifier: Modifier = Modifier) {
    val bitmap = remember(path) {
        val options = BitmapFactory.Options().apply { inSampleSize = 2 }
        BitmapFactory.decodeFile(path, options)
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Restaurant photo",
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(8.dp))
        )
    } else {
        Box(modifier.background(LightGreen), contentAlignment = Alignment.Center) {
            Text("Photo unavailable")
        }
    }
}

@Composable
fun PhotoGallery(paths: List<String>, modifier: Modifier = Modifier, height: Int = 160) {
    if (paths.isEmpty()) {
        Box(modifier.height(height.dp).background(LightGreen), contentAlignment = Alignment.Center) {
            Text("No photos")
        }
    } else if (paths.size == 1) {
        RestaurantImage(paths.first(), modifier.height(height.dp))
    } else {
        LazyRow(modifier.height(height.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(paths) { path ->
                RestaurantImage(path, Modifier.width(250.dp).fillMaxHeight())
            }
        }
    }
}

@Composable
fun PhotoEditor(paths: List<String>, onChange: (List<String>) -> Unit) {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val path = savePhoto(context, uri)
            if (path != null) {
                onChange(paths + path)
            } else {
                Toast.makeText(context, "Could not save photo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(paths) { path ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RestaurantImage(path, Modifier.size(110.dp, 85.dp))
                    TextButton(onClick = { onChange(paths.filter { it != path }) }) {
                        Text("Remove")
                    }
                }
            }
        }
        OutlinedButton(
            onClick = { picker.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Add Photo")
        }
    }
}
