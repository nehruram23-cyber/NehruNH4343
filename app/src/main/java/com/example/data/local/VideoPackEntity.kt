package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.ScriptSection
import com.example.data.YouTubePack
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "video_packs")
data class VideoPackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val topic: String,
    val categoryName: String,
    val formatName: String,
    val styleName: String,
    val toneName: String,
    val titlesJson: String,
    val description: String,
    val scriptSectionsJson: String,
    val tagsJson: String,
    val hashtagsJson: String,
    val keywordsJson: String,
    val thumbnailOverlayText: String,
    val thumbnailPrompt: String,
    val thumbnailPath: String?,
    val estimatedDuration: String,
    val createdAt: Long
)

fun YouTubePack.toEntity(): VideoPackEntity {
    val sectionsArr = JSONArray().apply {
        scriptSections.forEach { sec ->
            put(
                JSONObject().apply {
                    put("heading", sec.heading)
                    put("timestamp", sec.timestamp)
                    put("cue", sec.cue)
                    put("narration", sec.narration)
                }
            )
        }
    }
    return VideoPackEntity(
        id = id,
        topic = topic,
        categoryName = categoryName,
        formatName = formatName,
        styleName = styleName,
        toneName = toneName,
        titlesJson = JSONArray(titles).toString(),
        description = description,
        scriptSectionsJson = sectionsArr.toString(),
        tagsJson = JSONArray(tags).toString(),
        hashtagsJson = JSONArray(hashtags).toString(),
        keywordsJson = JSONArray(keywords).toString(),
        thumbnailOverlayText = thumbnailOverlayText,
        thumbnailPrompt = thumbnailPrompt,
        thumbnailPath = thumbnailPath,
        estimatedDuration = estimatedDuration,
        createdAt = createdAt
    )
}

fun VideoPackEntity.toDomain(): YouTubePack {
    fun parseStringList(raw: String): List<String> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
    }.getOrDefault(emptyList())

    val sections = runCatching {
        val arr = JSONArray(scriptSectionsJson)
        (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            ScriptSection(
                heading = obj.optString("heading"),
                timestamp = obj.optString("timestamp"),
                cue = obj.optString("cue"),
                narration = obj.optString("narration")
            )
        }
    }.getOrDefault(emptyList())

    return YouTubePack(
        id = id,
        topic = topic,
        categoryName = categoryName,
        formatName = formatName,
        styleName = styleName,
        toneName = toneName,
        titles = parseStringList(titlesJson),
        description = description,
        scriptSections = sections,
        tags = parseStringList(tagsJson),
        hashtags = parseStringList(hashtagsJson),
        keywords = parseStringList(keywordsJson),
        thumbnailOverlayText = thumbnailOverlayText,
        thumbnailPrompt = thumbnailPrompt,
        thumbnailPath = thumbnailPath,
        estimatedDuration = estimatedDuration,
        createdAt = createdAt
    )
}
