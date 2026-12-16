package com.yocoach.android.domain.nutrition

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class FoodPhotoPrediction(val label: String)

/** Crops around the image centre before resizing, preserving the dish's aspect ratio. */
object FoodPhotoImagePreprocessor {
    fun centerCropAndResize(source: Bitmap, size: Int): Bitmap {
        require(size > 0) { "The target image size must be positive." }
        require(source.width > 0 && source.height > 0) { "The source image is empty." }
        val side = minOf(source.width, source.height)
        val left = (source.width - side) / 2
        val top = (source.height - side) / 2
        val cropped = Bitmap.createBitmap(source, left, top, side, side)
        val resized = Bitmap.createScaledBitmap(cropped, size, size, true)
        if (resized !== cropped) cropped.recycle()
        return resized
    }
}

/** Pure parser for the model's quantized UINT8 output, kept separate for deterministic tests. */
object FoodPredictionParser {
    fun parse(scores: ByteArray, labels: List<String>, topK: Int = 5): List<FoodPhotoPrediction> {
        require(scores.size == labels.size) { "The score and label counts must match." }
        require(topK in 1..20) { "topK must be between 1 and 20." }
        return scores.indices
            .filterNot { labels[it].contains("background", ignoreCase = true) }
            .sortedByDescending { scores[it].toInt().and(0xff) }
            .take(topK)
            .map { index -> FoodPhotoPrediction(label = labels[index]) }
    }
}

/**
 * Google AIY food-dish classifier. It proposes dish names only. It must never be
 * treated as an ingredient, allergen, portion, calorie or macro estimator.
 */
object AiyFoodClassifier {
    private const val INPUT_SIZE = 192
    private const val OUTPUT_COUNT = 2024
    private const val MODEL_ASSET = "food_model.tflite"
    private const val LABELS_ASSET = "food_labels.txt"

    private data class LoadedModel(val interpreter: Interpreter, val labels: List<String>)

    private val lock = Any()
    @Volatile private var loadedModel: LoadedModel? = null

    suspend fun classify(context: Context, photoPath: String, topK: Int = 5): List<FoodPhotoPrediction> =
        withContext(Dispatchers.Default) {
            val model = getModel(context.applicationContext)
            val source = BitmapFactory.decodeFile(File(photoPath).absolutePath)
                ?: throw IllegalArgumentException("The saved food photo could not be decoded.")
            val resized = FoodPhotoImagePreprocessor.centerCropAndResize(source, INPUT_SIZE)
            if (resized !== source) source.recycle()

            try {
                val input = ByteBuffer.allocateDirect(INPUT_SIZE * INPUT_SIZE * 3)
                    .order(ByteOrder.nativeOrder())
                for (y in 0 until INPUT_SIZE) {
                    for (x in 0 until INPUT_SIZE) {
                        val pixel = resized.getPixel(x, y)
                        input.put((pixel ushr 16).and(0xff).toByte())
                        input.put((pixel ushr 8).and(0xff).toByte())
                        input.put(pixel.and(0xff).toByte())
                    }
                }
                input.rewind()

                val output = ByteBuffer.allocateDirect(OUTPUT_COUNT).order(ByteOrder.nativeOrder())
                synchronized(lock) {
                    model.interpreter.run(input, output)
                }
                output.rewind()
                val scores = ByteArray(OUTPUT_COUNT)
                output.get(scores)
                FoodPredictionParser.parse(scores, model.labels, topK)
            } finally {
                resized.recycle()
            }
        }

    private fun getModel(context: Context): LoadedModel = loadedModel ?: synchronized(lock) {
        loadedModel ?: run {
            val modelBytes = context.assets.open(MODEL_ASSET).use { it.readBytes() }
            val modelBuffer = ByteBuffer.allocateDirect(modelBytes.size).order(ByteOrder.nativeOrder())
            modelBuffer.put(modelBytes)
            modelBuffer.rewind()
            val interpreter = Interpreter(modelBuffer, Interpreter.Options().setNumThreads(2))
            val inputTensor = interpreter.getInputTensor(0)
            val outputTensor = interpreter.getOutputTensor(0)
            check(inputTensor.shape().contentEquals(intArrayOf(1, INPUT_SIZE, INPUT_SIZE, 3))) {
                "Unexpected food model input shape."
            }
            check(inputTensor.dataType() == DataType.UINT8 && outputTensor.dataType() == DataType.UINT8) {
                "Unexpected food model tensor type."
            }
            check(outputTensor.shape().contentEquals(intArrayOf(1, OUTPUT_COUNT))) {
                "Unexpected food model output shape."
            }
            val labels = context.assets.open(LABELS_ASSET).bufferedReader().useLines { lines ->
                lines.map(String::trim).filter(String::isNotEmpty).toList()
            }
            check(labels.size == OUTPUT_COUNT) { "Food model label count does not match its output." }
            LoadedModel(interpreter, labels).also { loadedModel = it }
        }
    }
}
