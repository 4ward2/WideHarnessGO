package com.danielealbano.androidremotecontrolmcp.services.speech

import android.content.Context
import com.danielealbano.androidremotecontrolmcp.services.call.TtsEngine
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class ModelDownloadsTest {
    @TempDir
    lateinit var root: File

    private val context =
        mockk<Context> {
            every { getExternalFilesDir(null) } answers { root.resolve("external") }
            every { filesDir } answers { root }
        }

    @Test
    fun `a manually installed voice needs model tokens and lexicon but no rule files`() {
        val tts = TtsEngine(context)
        val dir = root.resolve(TtsEngine.MODEL_SUBDIR).apply { mkdirs() }
        dir.resolve("model.onnx").writeBytes(ByteArray(1_000_001))
        assertFalse(tts.isReady())
        dir.resolve("tokens.txt").writeText("token")
        dir.resolve("lexicon.txt").createNewFile()
        assertFalse(tts.isReady())
        dir.resolve("lexicon.txt").writeText("word")
        assertEquals(dir, tts.modelDir())
    }

    @Test
    fun `recognition needs all four files together and prefers external storage`() {
        val stt = LocalSttModel(context)
        val dir = root.resolve("stt/zipformer-zh-14m").apply { mkdirs() }
        listOf("encoder.onnx", "decoder.onnx", "joiner.onnx").forEach { dir.resolve(it).writeText("data") }
        assertFalse(stt.installed())
        dir.resolve("tokens.txt").writeText("token")
        assertEquals(dir, stt.modelDir())
        val external = root.resolve("external/stt/zipformer-zh-14m")
        dir.copyRecursively(external)
        assertEquals(external, stt.modelDir())
    }

    @Test
    fun `a truncated file is not published and retry skips the completed file`() {
        val requests = mutableListOf<String>()
        val files = listOf(SpeechModelFile("model", "weights", 4), SpeechModelFile("tokens"))
        val downloads =
            ModelDownloads("voice", "mirror", files) { url ->
                requests += url
                if (requests.size == 2) Response("cut", length = 9) else Response("data")
            }
        val dir = root.resolve("external/voice").apply { mkdirs() }
        dir.resolve("model").writeText("x")
        val progress = mutableListOf<Float>()
        assertTrue(downloads.download(context) { progress += it }.isFailure)
        assertNull(downloads.modelDir(context))
        assertFalse(dir.resolve("tokens").exists())
        assertFalse(dir.resolve("tokens.part").exists())
        assertTrue(progress.all { it < 1f })
        assertEquals("data", dir.resolve("model").readText())
        progress.clear()
        downloads.download(context) { progress += it }.getOrThrow()
        assertEquals(listOf("mirror/weights", "mirror/tokens", "mirror/tokens"), requests)
        assertEquals(listOf(0.5f, 1f), progress)
        assertEquals(dir, downloads.modelDir(context))
    }

    @Test
    fun `empty responses and missing required files fail while missing optional rules are skipped`() {
        val files = listOf(SpeechModelFile("tokens"), SpeechModelFile("rule.fst", optional = true))
        var result = Response("", length = -1)
        val downloads = ModelDownloads("voice", "mirror", files) { result }
        assertTrue(downloads.download(context) {}.isFailure)
        result = Response("", code = 404)
        assertTrue(downloads.download(context) {}.isFailure)
        val dir = root.resolve("external/voice")
        assertFalse(dir.resolve("tokens").exists())
        val withRules =
            ModelDownloads("voice", "mirror", files) { url ->
                if (url.endsWith("tokens")) Response("data", length = -1) else Response("", code = 404)
            }
        withRules.download(context) {}.getOrThrow()
        assertEquals(dir, withRules.modelDir(context))
    }

    private class Response(
        private val body: String,
        private val length: Long = body.length.toLong(),
        private val code: Int = 200,
    ) : HttpURLConnection(URL("https://example.invalid/")) {
        override fun getResponseCode(): Int = code

        override fun getContentLengthLong(): Long = length

        override fun getInputStream() = body.byteInputStream()

        override fun connect() = Unit

        override fun disconnect() = Unit

        override fun usingProxy() = false
    }
}
