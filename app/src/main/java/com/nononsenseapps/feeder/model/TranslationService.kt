package com.nononsenseapps.feeder.model

import android.util.Log
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val LOG_TAG = "CRYPTO_TRANSLATION"
private const val CACHE_MAX_SIZE = 2000

/**
 * Translates article text to Spanish.
 *
 * Designed to be swappable: replace [MlKitTranslationService] with an
 * OpenAI or DeepL implementation without touching call sites.
 */
interface TranslationService {
    /**
     * Translates [text] to Spanish.
     * Returns the original [text] unchanged if translation fails or is unavailable.
     * Results are cached in memory — repeated calls with the same text are instant.
     */
    suspend fun translateToSpanish(text: String): String

    /**
     * Triggers model download in background. Safe to call multiple times — no-op
     * if the model is already present. Should be called once on app start.
     */
    suspend fun warmUp()
}

/**
 * On-device implementation using Google ML Kit Translate.
 *
 * - No API key required.
 * - ~30 MB EN→ES model downloaded once over WiFi, then works fully offline.
 * - Translations take ~5–30 ms after the model is loaded.
 */
class MlKitTranslationService : TranslationService {

    private val translator: Translator by lazy {
        val options =
            TranslatorOptions
                .Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(TranslateLanguage.SPANISH)
                .build()
        Translation.getClient(options)
    }

    /** Tracks whether the model is confirmed available. */
    @Volatile
    private var modelReady = false

    /**
     * In-memory LRU cache: original text → translated text.
     * Avoids re-translating the same titles/snippets on every scroll.
     */
    private val cache: LinkedHashMap<String, String> =
        object : LinkedHashMap<String, String>(CACHE_MAX_SIZE, 0.75f, true) {
            override fun removeEldestEntry(eldest: Map.Entry<String, String>) = size > CACHE_MAX_SIZE
        }

    override suspend fun warmUp() {
        if (modelReady) return
        try {
            downloadModel()
        } catch (e: Exception) {
            // Model download failed (no WiFi, no internet). Translation will be
            // attempted again on next sync. Articles remain in English meanwhile.
            Log.w(LOG_TAG, "Model download failed — will retry next sync: ${e.message}")
        }
    }

    override suspend fun translateToSpanish(text: String): String {
        if (text.isBlank()) return text
        cache[text]?.let { return it }
        return try {
            if (!modelReady) downloadModel()
            val translated = suspendCancellableCoroutine { cont ->
                translator
                    .translate(text)
                    .addOnSuccessListener { cont.resume(it) }
                    .addOnFailureListener { e -> cont.resumeWithException(e) }
            }
            cache[text] = translated
            translated
        } catch (e: Exception) {
            Log.w(LOG_TAG, "Translation failed, keeping original: ${e.message}")
            text // graceful fallback: keep English
        }
    }

    private suspend fun downloadModel() {
        // No WiFi restriction — model is ~30 MB, downloaded once and cached on device
        val conditions = DownloadConditions.Builder().build()
        suspendCancellableCoroutine { cont ->
            translator
                .downloadModelIfNeeded(conditions)
                .addOnSuccessListener {
                    modelReady = true
                    Log.i(LOG_TAG, "EN→ES translation model ready")
                    cont.resume(Unit)
                }.addOnFailureListener { e ->
                    cont.resumeWithException(e)
                }
        }
    }
}
