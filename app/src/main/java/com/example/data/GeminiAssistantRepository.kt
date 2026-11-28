package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.model.GeminiMessage
import com.example.model.GeminiModelTier
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAssistantRepo"

class GeminiAssistantRepository(private val context: Context) {

  private val flashModel by lazy {
    Firebase.ai.generativeModel(
      modelName = GeminiModelTier.FLASH.modelName,
      systemInstruction =
        content {
          text(
            "You are Gemini integrated directly into Raster, a minimalist Swiss Brutalist Android Launcher. " +
              "Respond concisely, clearly, and cleanly using short structured paragraphs or bullet points. " +
              "Reply in the same language as the user's message (Russian if asked in Russian, English if asked in English)."
          )
        },
    )
  }

  private val liteModel by lazy {
    Firebase.ai.generativeModel(
      modelName = GeminiModelTier.LITE.modelName,
      systemInstruction =
        content {
          text(
            "You are Gemini integrated into Raster Launcher. Be ultra-concise, direct, and helpful. " +
              "Match the user's language (Russian or English)."
          )
        },
    )
  }

  fun streamReply(
    prompt: String,
    history: List<GeminiMessage>,
    imageUri: String?,
    tier: GeminiModelTier,
  ): Flow<String> = flow {
    val model = if (tier == GeminiModelTier.FLASH) flashModel else liteModel
    val bitmap = imageUri?.let { loadScaledBitmap(it) }

    val chatHistory =
      history.takeLast(12).map { msg ->
        content(if (msg.isUser) "user" else "model") { text(msg.text) }
      }

    val requestContent =
      content("user") {
        if (bitmap != null) {
          image(bitmap)
        }
        text(prompt)
      }

    val accumulated = StringBuilder()
    try {
      withTimeout(60_000L) {
        val chat = model.startChat(history = chatHistory)
        chat.sendMessageStream(requestContent).collect { chunk ->
          val part = chunk.text.orEmpty()
          if (part.isNotEmpty()) {
            accumulated.append(part)
            emit(accumulated.toString())
          }
        }
      }
      if (accumulated.isBlank()) {
        throw IllegalStateException("Gemini returned an empty response.")
      }
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Gemini stream timed out after 60s", e)
      throw IllegalStateException("Request timed out after 60 seconds.", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Gemini generation failed", e)
      throw e
    }
  }

  private suspend fun loadScaledBitmap(uriString: String): Bitmap? =
    withContext(Dispatchers.IO) {
      runCatching {
          val uri = Uri.parse(uriString)
          val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
          context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
          }
          val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
          var sample = 1
          while (maxDim / sample > 1280) {
            sample *= 2
          }
          val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
          context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
          }
        }
        .getOrNull()
    }
}
