package org.proven.examenollamammc

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class OllamaClient(
    // Con 'adb reverse tcp:11434 tcp:11434' en el emulador o dispositivo, 127.0.0.1 conecta directamente al Ollama del host
    private val baseUrl: String = "http://127.0.0.1:11434",
    private val model: String = "qwen2.5:latest"
) {
    suspend fun generarResposta(prompt: String): String = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl/api/generate")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 60_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }

        try {
            val payload = JSONObject().apply {
                put("model", model)
                put("prompt", prompt)
                put("stream", false)
            }

            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val responseText = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                reader.readText()
            }

            if (code !in 200..299) {
                throw Exception("Error HTTP $code: $responseText")
            }

            val jsonResponse = JSONObject(responseText)
            jsonResponse.optString("response", "")
        } finally {
            connection.disconnect()
        }
    }
}