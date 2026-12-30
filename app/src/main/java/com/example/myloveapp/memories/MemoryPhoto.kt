package com.example.myloveapp.memories

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MemoryPhoto(file: File?, description: String, maxSide: Int, modifier: Modifier = Modifier) {
    var bitmap by remember(file, maxSide) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(file, maxSide) {
        bitmap = withContext(Dispatchers.IO) { decode(file, maxSide) }
    }
    if (bitmap == null) {
        Box(modifier) {
            Text("This photo is unavailable.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = description,
            modifier = modifier.fillMaxWidth().heightIn(max = if (maxSide > 600) 420.dp else 160.dp),
            contentScale = ContentScale.Fit
        )
    }
}

private fun decode(file: File?, maxSide: Int): Bitmap? {
    if (file == null || !file.isFile) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    val largest = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
    var sample = 1
    while (largest / sample > maxSide) sample *= 2
    return BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
}
