package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.HindiStyle
import com.example.data.ScriptSection
import com.example.data.ScriptTone
import com.example.data.ThumbnailStyle
import com.example.data.VideoCategory
import com.example.data.VideoFormat
import com.example.data.YouTubePack
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "YouTubeAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class YouTubeAiService {

    private val systemPrompt = content {
        text(
            """
            You are an expert Indian YouTube Strategist, Hindi Scriptwriter, SEO Specialist, and Viral Thumbnail Director.
            You create studio-grade, high-retention Hindi voice-over scripts and complete YouTube metadata packs for Indian creators across all categories.
            Always return valid JSON matching the exact schema requested.
            Make Hindi voice-over scripts natural to speak aloud, engaging from the first 3 seconds (Hook), emotionally resonant, and culturally authentic for Indian audiences.
            """.trimIndent()
        )
    }

    private val youtubePackSchema = Schema.obj(
        properties = mapOf(
            "titles" to Schema.array(
                items = Schema.string(description = "High-CTR YouTube title in Hindi/Hinglish (under 75 chars)"),
                description = "Exactly 5 diverse, viral, click-worthy YouTube video titles"
            ),
            "description" to Schema.string(
                description = "Complete SEO-optimized YouTube description in Hindi/Hinglish with hook, summary, timestamps, and CTA"
            ),
            "estimatedDuration" to Schema.string(
                description = "Estimated voice-over duration like '1 min' or '5 min 30 sec'"
            ),
            "scriptSections" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "heading" to Schema.string(description = "Section title like HOOK, INTRO, POINT 1, CLIMAX, OUTRO & CTA"),
                        "timestamp" to Schema.string(description = "Approximate timestamp range e.g. 0:00 - 0:15"),
                        "cue" to Schema.string(description = "Short Hindi voice delivery direction e.g. जोश और तेज़ी से बोलें"),
                        "narration" to Schema.string(description = "Spoken Hindi voice-over script lines in Devanagari script")
                    )
                ),
                description = "Ordered sections forming the full Hindi voice-over script"
            ),
            "tags" to Schema.array(
                items = Schema.string(description = "YouTube search tag without # symbol"),
                description = "15 to 20 high-ranking YouTube tags (mix of Hindi, Hinglish, and English search terms)"
            ),
            "hashtags" to Schema.array(
                items = Schema.string(description = "Hashtag starting with #"),
                description = "10 to 12 trending relevant YouTube hashtags"
            ),
            "keywords" to Schema.array(
                items = Schema.string(description = "High-volume long-tail YouTube SEO keyword phrase"),
                description = "10 to 12 searchable YouTube SEO keywords for ranking"
            ),
            "thumbnailOverlayText" to Schema.string(
                description = "Short punchy 2-4 word Hindi/Hinglish text to put on the thumbnail for high CTR"
            ),
            "thumbnailPrompt" to Schema.string(
                description = "Detailed English visual prompt for generating a clean, dramatic YouTube thumbnail without garbled text"
            )
        )
    )

    private fun packConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = youtubePackSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryPackModel: GenerativeModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (never MINIMAL)
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = packConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackPackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = packConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private val landscapeThumbnailModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
                imageConfig = ImageConfig.builder()
                    .setAspectRatio(AspectRatio.LANDSCAPE_16x9)
                    .setImageSize(ImageSize.SIZE_1K)
                    .build()
            }
        )
    }

    private val verticalThumbnailModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
                imageConfig = ImageConfig.builder()
                    .setAspectRatio(AspectRatio.PORTRAIT_9x16)
                    .setImageSize(ImageSize.SIZE_1K)
                    .build()
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateYouTubePack(
        topic: String,
        category: VideoCategory,
        format: VideoFormat,
        style: HindiStyle,
        tone: ScriptTone,
        onProgressHint: (String) -> Unit = {}
    ): YouTubePack {
        val sectionCountGuidance = when (format) {
            VideoFormat.SHORTS -> "4 tight punchy sections (HOOK 0:00-0:05, BUILDUP 0:05-0:20, MAIN VALUE 0:20-0:45, CTA 0:45-0:58) totaling ~120-160 Hindi words."
            VideoFormat.MID -> "5 engaging sections (HOOK, INTRO, POINT 1, POINT 2 & 3, OUTRO & CTA) totaling ~300-420 Hindi words."
            VideoFormat.LONG -> "6 detailed high-retention sections (HOOK, INTRO, DEEP DIVE 1, DEEP DIVE 2, BONUS SECRET, OUTRO & CTA) totaling ~550-750 Hindi words."
        }

        val prompt = """
            Create a complete YouTube video content pack for an Indian creator.
            
            Topic: $topic
            Category: ${category.displayName} (${category.hindiLabel})
            Format: ${format.label} (${format.durationHint})
            Language & Style: ${style.promptInstruction}
            Tone: ${tone.label}
            
            Requirements:
            1. Voice-Over Script (Hindi Devanagari): $sectionCountGuidance Make every line smooth and natural to read into a microphone.
            2. Titles: 5 viral, curiosity-driven YouTube titles suited for Indian viewers.
            3. Description: Ready-to-paste YouTube description with a compelling 2-line opening, video highlights, timestamps, subscribe CTA, and 3-5 hashtags at the bottom.
            4. Tags: 15-20 SEO tags (mix of English, Hinglish, and Hindi search phrases) totaling under 480 characters.
            5. Hashtags: 10-12 relevant hashtags starting with #.
            6. Keywords: 10-12 high-intent YouTube search keywords.
            7. Thumbnail Overlay Text: Short 2-4 word viral thumbnail hook text.
            8. Thumbnail Prompt: Rich English visual description for an eye-catching YouTube thumbnail (vivid lighting, strong central subject, clean composition, leave slight space for overlay text, no random text inside the image).
        """.trimIndent()

        val jsonString = runWithFallback(
            primary = primaryPackModel,
            fallback = fallbackPackModel
        ) { model ->
            val buffer = StringBuilder()
            var receivedChars = 0
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    receivedChars += delta.length
                    when {
                        receivedChars < 400 -> onProgressHint("Hindi voice-over script likha ja raha hai...")
                        receivedChars < 1200 -> onProgressHint("Viral titles aur SEO description ban raha hai...")
                        else -> onProgressHint("Tags, hashtags, keywords & thumbnail plan ready ho raha hai...")
                    }
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }

        return parsePackJson(
            jsonString = jsonString,
            topic = topic,
            category = category,
            format = format,
            style = style,
            tone = tone
        )
    }

    suspend fun generateThumbnailBitmap(
        visualPrompt: String,
        style: ThumbnailStyle,
        isVertical: Boolean
    ): Bitmap {
        val model = if (isVertical) verticalThumbnailModel else landscapeThumbnailModel
        val aspectLabel = if (isVertical) "9:16 vertical YouTube Shorts cover" else "16:9 widescreen YouTube thumbnail"
        val fullPrompt = """
            Create a professional $aspectLabel image.
            Subject & Scene: $visualPrompt
            Art Direction: ${style.promptStyle}.
            Composition rules: crisp focal subject, dramatic studio lighting, vivid contrast that pops on mobile screens, zero watermarks, no garbled or misspelled text.
        """.trimIndent()

        val response = withTimeout(IMAGE_TIMEOUT_MS) {
            model.generateContent(fullPrompt)
        }

        val imagePart = response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<ImagePart>()
            ?.firstOrNull()

        return imagePart?.image
            ?: throw IllegalStateException("Thumbnail model did not return an image. Please retry.")
    }

    private fun parsePackJson(
        jsonString: String,
        topic: String,
        category: VideoCategory,
        format: VideoFormat,
        style: HindiStyle,
        tone: ScriptTone
    ): YouTubePack {
        val json = JSONObject(jsonString)

        val titles = json.optJSONArray("titles")?.let { arr ->
            (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.isNotBlank() } }
        }.orEmpty()

        val description = json.optString("description", "")
        val estimatedDuration = json.optString("estimatedDuration", format.durationHint)

        val sections = json.optJSONArray("scriptSections")?.let { arr ->
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val narration = obj.optString("narration", "").trim()
                if (narration.isBlank()) return@mapNotNull null
                ScriptSection(
                    heading = obj.optString("heading", "SECTION ${i + 1}").trim(),
                    timestamp = obj.optString("timestamp", "").trim(),
                    cue = obj.optString("cue", "").trim(),
                    narration = narration
                )
            }
        }.orEmpty()

        val tags = json.optJSONArray("tags")?.let { arr ->
            (0 until arr.length()).mapNotNull { i -> arr.optString(i).trim().takeIf { it.isNotBlank() } }
        }.orEmpty()

        val hashtags = json.optJSONArray("hashtags")?.let { arr ->
            (0 until arr.length()).mapNotNull { i -> arr.optString(i).trim().takeIf { it.isNotBlank() } }
        }.orEmpty()

        val keywords = json.optJSONArray("keywords")?.let { arr ->
            (0 until arr.length()).mapNotNull { i -> arr.optString(i).trim().takeIf { it.isNotBlank() } }
        }.orEmpty()

        val overlayText = json.optString("thumbnailOverlayText", topic.take(28))
        val thumbnailPrompt = json.optString("thumbnailPrompt", "Dramatic YouTube thumbnail about $topic")

        return YouTubePack(
            topic = topic,
            categoryName = category.displayName,
            formatName = format.label,
            styleName = style.label,
            toneName = tone.label,
            titles = titles,
            description = description,
            scriptSections = sections,
            tags = tags,
            hashtags = hashtags,
            keywords = keywords,
            thumbnailOverlayText = overlayText,
            thumbnailPrompt = thumbnailPrompt,
            estimatedDuration = estimatedDuration
        )
    }
}
