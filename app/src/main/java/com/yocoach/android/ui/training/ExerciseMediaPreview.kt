package com.yocoach.android.ui.training

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.local.entity.ExerciseMediaAssetEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ExerciseMediaPreview(
    exerciseName: String,
    assetId: String?,
    compact: Boolean = false
) {
    if (assetId == null) return
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val assetFlow = remember(assetId) {
        database.exerciseMediaAssetDao().observeApprovedById(assetId)
    }
    val asset by assetFlow.collectAsState(initial = null)
    if (asset == null) return

    ExerciseMediaFrames(exerciseName = exerciseName, asset = asset!!, compact = compact)
}

@Composable
private fun ExerciseMediaFrames(
    exerciseName: String,
    asset: ExerciseMediaAssetEntity,
    compact: Boolean
) {
    val context = LocalContext.current
    var frames by remember(asset.assetId, asset.startAssetPath, asset.endAssetPath, compact) {
        mutableStateOf<Pair<Bitmap?, Bitmap?>>(null to null)
    }
    LaunchedEffect(asset.assetId, asset.startAssetPath, asset.endAssetPath, compact) {
        frames = withContext(Dispatchers.IO) {
            fun decode(path: String?, targetPixels: Int): Bitmap? {
                if (path == null) return null
                return runCatching {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.assets.open(path).use { stream ->
                        BitmapFactory.decodeStream(stream, null, bounds)
                    }
                    var sampleSize = 1
                    val longestSide = maxOf(bounds.outWidth, bounds.outHeight)
                    while (longestSide / sampleSize > targetPixels) sampleSize *= 2
                    val options = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                    }
                    context.assets.open(path).use { stream ->
                        BitmapFactory.decodeStream(stream, null, options)
                    }
                }.getOrNull()
            }
            val targetPixels = if (compact) 160 else 512
            decode(asset.startAssetPath, targetPixels) to
                if (compact) null else decode(asset.endAssetPath, targetPixels)
        }
    }

    val start = frames.first
    val end = frames.second
    if (start == null) {
        Text("Exercise illustration unavailable.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    if (compact) {
        Image(
            bitmap = start.asImageBitmap(),
            contentDescription = "Exercise illustration for $exerciseName",
            modifier = Modifier.size(76.dp),
            contentScale = ContentScale.Fit
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("Movement demonstration", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Image(
                    bitmap = start.asImageBitmap(),
                    contentDescription = "Starting position for $exerciseName",
                    modifier = Modifier.fillMaxWidth().height(132.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    if (end == null) "Position" else "Start",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            if (end != null) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Image(
                        bitmap = end.asImageBitmap(),
                        contentDescription = "Finishing position for $exerciseName",
                        modifier = Modifier.fillMaxWidth().height(132.dp),
                        contentScale = ContentScale.Fit
                    )
                    Text("Finish", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Text(
            "Illustration: Open Exercise Illustrations (CC0). Use the written instructions and safety notes as your guide.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
