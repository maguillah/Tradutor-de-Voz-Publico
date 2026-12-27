package com.example.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

sealed class TranslationOutcome {
    data class Success(val translatedText: String, val provider: String) : TranslationOutcome()
    data class Error(val isOffline: Boolean, val messagePt: String) : TranslationOutcome()
}

/**
 * Serviço real de tradução usando provedores públicos gratuitos (sem chave paga obrigatória):
 * 1) MyMemory Translated API (principal)
 * 2) Lingva Translate (reserva automática caso o primeiro falhe ou limite requisições)
 * 3) Espelho público Lingva (terceira tentativa)
 */
class TranslationService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    fun isOnline(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } catch (_: Exception) {
            false
        }
    }

    suspend fun translate(
        text: String,
        sourceCode: String,
        targetCode: String
    ): TranslationOutcome = withContext(Dispatchers.IO) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) {
            return@withContext TranslationOutcome.Error(
                isOffline = false,
                messagePt = "Digite ou fale alguma frase para traduzir."
            )
        }
        if (sourceCode.equals(targetCode, ignoreCase = true)) {
            return@withContext TranslationOutcome.Success(cleanText, "mesmo idioma")
        }
        if (!isOnline()) {
            return@withContext TranslationOutcome.Error(
                isOffline = true,
                messagePt = "Sem internet para traduzir frases livres. Use as frases de viagem ou seus favoritos salvos."
            )
        }

        // Provedor 1: MyMemory
        tryMyMemory(cleanText, sourceCode, targetCode)?.let {
            return@withContext TranslationOutcome.Success(it, "MyMemory")
        }

        // Provedor 2: Lingva Translate
        tryLingva(
            baseUrl = "https://lingva.ml",
            text = cleanText,
            sourceCode = sourceCode,
            targetCode = targetCode
        )?.let {
            return@withContext TranslationOutcome.Success(it, "Lingva")
        }

        // Provedor 3: Espelho público Lingva
        tryLingva(
            baseUrl = "https://translate.plausibility.cloud",
            text = cleanText,
            sourceCode = sourceCode,
            targetCode = targetCode
        )?.let {
            return@withContext TranslationOutcome.Success(it, "Lingva Mirror")
        }

        if (!isOnline()) {
            TranslationOutcome.Error(
                isOffline = true,
                messagePt = "A conexão caiu durante a tradução. Tente novamente ou use as frases salvas."
            )
        } else {
            TranslationOutcome.Error(
                isOffline = false,
                messagePt = "Os serviços gratuitos de tradução não responderam agora. Tente novamente em instantes."
            )
        }
    }

    private fun tryMyMemory(text: String, sourceCode: String, targetCode: String): String? {
        return try {
            val encodedText = URLEncoder.encode(text, "UTF-8")
            val langPair = URLEncoder.encode("${normalizeCode(sourceCode)}|${normalizeCode(targetCode)}", "UTF-8")
            val url = "https://api.mymemory.translated.net/get?q=$encodedText&langpair=$langPair"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "TradutorDeVozAndroid/1.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string() ?: return null
                val json = JSONObject(body)
                val status = json.optInt("responseStatus", 200)
                if (status != 200) return null
                val responseData = json.optJSONObject("responseData") ?: return null
                val translated = responseData.optString("translatedText", "").trim()
                if (translated.isBlank()) return null
                if (translated.contains("MYMEMORY WARNING", ignoreCase = true)) return null
                decodeHtmlEntities(translated)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun tryLingva(
        baseUrl: String,
        text: String,
        sourceCode: String,
        targetCode: String
    ): String? {
        return try {
            val encodedPath = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
            val src = normalizeCode(sourceCode)
            val dst = normalizeCode(targetCode)
            val url = "$baseUrl/api/v1/$src/$dst/$encodedPath"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "TradutorDeVozAndroid/1.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string() ?: return null
                val json = JSONObject(body)
                val translated = json.optString("translation", "").trim()
                if (translated.isBlank()) null else decodeHtmlEntities(translated)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun normalizeCode(code: String): String = when (code.lowercase()) {
        "zh" -> "zh-CN"
        else -> code.lowercase()
    }

    private fun decodeHtmlEntities(input: String): String = input
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
}
