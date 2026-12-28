package com.captaintorch.vault.parse

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Reads card text from a photo with ML Kit's bundled, on-device recogniser.
 * The model ships inside the APK; nothing is downloaded or uploaded (the app has no INTERNET permission).
 */
object CardScanner {

    suspend fun scan(context: Context, uri: Uri): ScannedCard = CardTextParser.parse(readLines(context, uri))

    /** Every line of text in the photo, top block first. */
    suspend fun readLines(context: Context, uri: Uri): List<String> {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val lines = suspendCancellableCoroutine { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { r -> cont.resume(r.textBlocks.flatMap { b -> b.lines.map { it.text } }) }
                    .addOnFailureListener { e -> cont.resumeWithException(e) }
            }
            return lines
        } finally {
            recognizer.close()
        }
    }
}
