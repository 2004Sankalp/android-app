package com.civicaction.app.ml

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.custom.CustomImageLabelerOptions
import com.google.mlkit.common.model.LocalModel
import kotlinx.coroutines.tasks.await

class ImageAnalyzer(private val context: Context) {

    private val localModel = LocalModel.Builder()
        .setAssetFilePath("civic_action_model.tflite")
        .build()

    private val customImageLabelerOptions = CustomImageLabelerOptions.Builder(localModel)
        .setConfidenceThreshold(0.5f)
        .setMaxResultCount(5)
        .build()

    private val labeler = ImageLabeling.getClient(customImageLabelerOptions)

    // Match the exact classes from your friend's classifier.py
    private val classNames = listOf(
        "Domestic_trash",                   // 0
        "Infrastructure_Damage_Concrete",   // 1
        "Parking_Issues_Illegal_Parking",   // 2
        "Road_Issues_Damaged_Sign",         // 3
        "Road_Issues_Pothole",              // 4
        "Vandalism_Graffiti"                // 5
    )

    suspend fun analyzeImage(imageUri: Uri): List<String> {
        return try {
            val image = InputImage.fromFilePath(context, imageUri)
            val labels = labeler.process(image).await()
            
            val categories = mutableListOf<String>()
            for (label in labels) {
                // Try to get text if metadata exists, otherwise fallback to index mapping
                var text = label.text
                if (text.isEmpty() || text.toIntOrNull() != null) {
                    if (label.index in classNames.indices) {
                        text = classNames[label.index]
                    }
                }
                
                // Format nicely for UI
                text = text.replace("_", " ")
                categories.add(text)
            }
            
            if (categories.isEmpty()) {
                listOf("Other")
            } else {
                categories
            }
        } catch (e: Exception) {
            e.printStackTrace()
            listOf("Other (Model Placeholder Active)")
        }
    }
}
