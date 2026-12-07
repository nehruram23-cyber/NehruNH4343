package com.example.data

enum class VideoCategory(
    val displayName: String,
    val hindiLabel: String,
    val sampleTopics: List<String>
) {
    TECH(
        displayName = "Tech & Gadgets",
        hindiLabel = "टेक & गैजेट्स",
        sampleTopics = listOf(
            "2026 के Top 5 Budget 5G Smartphones ₹15,000 के अंदर",
            "AI Tools जो आपका रोज़ का 3 घंटे काम बचाएंगे",
            "Phone की Battery 2 गुना ज्यादा कैसे चलाएं"
        )
    ),
    MOTIVATION(
        displayName = "Motivation",
        hindiLabel = "मोटिवेशन",
        sampleTopics = listOf(
            "सुबह 5 बजे उठने के 7 जबरदस्त फायदे जो जिंदगी बदल देंगे",
            "आलस्य और टालमटोल को जड़ से कैसे खत्म करें",
            "असफलता के बाद फिर से शुरुआत कैसे करें"
        )
    ),
    FACTS(
        displayName = "Facts & Mystery",
        hindiLabel = "फैक्ट्स & रहस्य",
        sampleTopics = listOf(
            "भारत के 5 ऐसे रहस्यमयी मंदिर जिनका राज़ आज तक विज्ञान नहीं सुलझा पाया",
            "समुद्र की गहराई में छिपे 7 हैरान करने वाले सच",
            "इंसानी दिमाग से जुड़े 10 चौंकाने वाले Psychology Facts"
        )
    ),
    FINANCE(
        displayName = "Finance & Business",
        hindiLabel = "फाइनेंस & बिज़नेस",
        sampleTopics = listOf(
            "₹500 महीने की SIP से करोड़पति बनने का असली गणित",
            "कम पैसे में शुरू होने वाले 5 High-Profit Small Business Ideas",
            "Salary आते ही पैसा कहां लगाएं: 50-30-20 Rule Explained"
        )
    ),
    GAMING(
        displayName = "Gaming",
        hindiLabel = "गेमिंग",
        sampleTopics = listOf(
            "BGMI में Pro Player बनने के 5 Secret Sensitivity Settings",
            "Low-End Phone में Lag Free Gaming कैसे करें",
            "GTA 6 के 7 सबसे बड़े नए Features जो आपको चौंका देंगे"
        )
    ),
    EDUCATION(
        displayName = "Education & Study",
        hindiLabel = "एजुकेशन & स्टडी",
        sampleTopics = listOf(
            "Exam से 30 दिन पहले Topper की तरह पढ़ाई कैसे करें",
            "पढ़ा हुआ लंबे समय तक याद रखने की वैज्ञानिक तकनीक",
            "12वीं के बाद Best High-Salary Career Options"
        )
    ),
    COOKING(
        displayName = "Cooking & Recipes",
        hindiLabel = "कुकिंग & रेसिपी",
        sampleTopics = listOf(
            "10 मिनट में रेस्टोरेंट जैसा पनीर टिक्का मसाला घर पर",
            "बिना ओवन के सॉफ्ट चॉकलेट केक बनाने का आसान तरीका",
            "सुबह का हेल्दी और टेस्टी High-Protein नाश्ता"
        )
    ),
    VLOG(
        displayName = "Vlog & Travel",
        hindiLabel = "व्लॉग & ट्रैवल",
        sampleTopics = listOf(
            "₹5,000 के बजट में Manali Solo Trip Complete Guide",
            "मेरा एक दिन: Indian Middle-Class Morning to Night Routine",
            "केदारनाथ यात्रा की पूरी जानकारी और जरूरी टिप्स"
        )
    ),
    FITNESS(
        displayName = "Health & Fitness",
        hindiLabel = "हेल्थ & फिटनेस",
        sampleTopics = listOf(
            "घर पर बिना जिम के पेट की चर्बी 30 दिन में कैसे कम करें",
            "देसी डाइट से वजन और मसल्स बढ़ाने का सही तरीका",
            "रोज़ 15 मिनट योग करने से शरीर में क्या बदलाव आते हैं"
        )
    ),
    COMEDY(
        displayName = "Comedy & Roast",
        hindiLabel = "कॉमेडी & रोस्ट",
        sampleTopics = listOf(
            "Indian Parents vs Exam Result: हर घर की असली कहानी",
            "शादी के सीजन में रिश्तेदारों के अजीबोगरीब सवाल",
            "जब दोस्त गोवा ट्रिप का प्लान बनाते हैं"
        )
    ),
    NEWS(
        displayName = "News & Explainer",
        hindiLabel = "न्यूज़ & एक्सप्लेनर",
        sampleTopics = listOf(
            "भारत में UPI का नया नियम: आम आदमी पर क्या असर पड़ेगा",
            "Electric Vehicles का भविष्य: Petrol से कितना सस्ता है EV?",
            "ISRO का अगला बड़ा स्पेस मिशन: पूरी कहानी आसान भाषा में"
        )
    ),
    BHAKTI(
        displayName = "Bhakti & Spiritual",
        hindiLabel = "भक्ति & आध्यात्म",
        sampleTopics = listOf(
            "श्रीमद्भगवद्गीता के 5 श्लोक जो तनाव को तुरंत दूर करते हैं",
            "हनुमान चालीसा की इन चौपाइयों का अद्भुत अर्थ",
            "सुबह की सकारात्मक शुरुआत के लिए आध्यात्मिक नियम"
        )
    ),
    ENTERTAINMENT(
        displayName = "Movies & Cinema",
        hindiLabel = "मूवी & एंटरटेनमेंट",
        sampleTopics = listOf(
            "Bollywood की 5 Underrated Suspense Movies जिन्हें आपको जरूर देखना चाहिए",
            "South Cinema कैसे जीत रहा है पूरे भारत का दिल: Deep Analysis",
            "इस हफ्ते OTT पर रिलीज होने वाली Top 5 Web Series"
        )
    ),
    SHORTS(
        displayName = "Viral Shorts",
        hindiLabel = "वायरल शॉर्ट्स",
        sampleTopics = listOf(
            "60 सेकंड में जानिए दुनिया के सबसे महंगे फल का राज़",
            "यह एक आदत आपकी लाइफ 10x बेहतर बना देगी",
            "Daily Life के 3 Smart Hacks जो 99% लोग नहीं जानते"
        )
    )
}

enum class VideoFormat(val label: String, val durationHint: String, val isVertical: Boolean) {
    SHORTS("Shorts", "45-60 sec", true),
    MID("Mid Video", "2-4 min", false),
    LONG("Long Video", "5-8 min", false)
}

enum class HindiStyle(val label: String, val promptInstruction: String) {
    HINGLISH(
        label = "Hinglish (Natural)",
        promptInstruction = "Natural conversational Indian Hindi written in Devanagari script with common everyday English words mixed in where Indian YouTubers naturally use them (e.g., स्मार्टफोन, टिप्स, सेटिंग्स, सब्सक्राइब)."
    ),
    PURE_HINDI(
        label = "शुद्ध हिंदी",
        promptInstruction = "Rich, expressive, clear Shuddh Hindi in Devanagari script with impactful vocabulary and rhythmic narration."
    ),
    STORYTELLING(
        label = "कहानी स्टाइल",
        promptInstruction = "Dramatic, gripping Hindi storytelling narration in Devanagari script with curiosity hooks, cliffhangers, and emotional pacing."
    )
}

enum class ScriptTone(val label: String) {
    ENERGETIC("Energetic"),
    INFORMATIVE("Informative"),
    SUSPENSE("Suspense"),
    EMOTIONAL("Emotional"),
    FUNNY("Funny")
}

enum class ThumbnailStyle(val label: String, val promptStyle: String) {
    VIRAL_BOLD(
        label = "Viral Bold",
        promptStyle = "Ultra high-CTR YouTube thumbnail style, dramatic studio lighting, bold vivid contrast, dynamic foreground subject with glowing rim light, expressive energy, rich saturated colors, crisp commercial photography"
    ),
    CINEMATIC(
        label = "Cinematic",
        promptStyle = "Cinematic blockbuster film still aesthetic, dramatic volumetric golden and crimson lighting, deep shadows, shallow depth of field, movie poster visual impact, 8K ultra detailed"
    ),
    CLEAN_TECH(
        label = "Clean Tech",
        promptStyle = "Sleek modern MKBHD-inspired tech YouTube thumbnail, crisp matte dark studio backdrop, neon rim highlights, sharp product focus, clean minimal composition with high visual clarity"
    ),
    MYSTERY_DARK(
        label = "Mystery Dark",
        promptStyle = "Atmospheric mysterious dark documentary thumbnail, eerie glowing amber and teal accents, fog and dramatic spotlight, intriguing focal point, suspenseful mood"
    ),
    VIBRANT_DESI(
        label = "Vibrant Desi",
        promptStyle = "Warm vibrant Indian cultural visual palette with saffron gold, royal crimson, and teal accents, festive rich lighting, inviting high-energy composition"
    )
}

data class ScriptSection(
    val heading: String,
    val timestamp: String,
    val cue: String,
    val narration: String
)

data class YouTubePack(
    val id: Long = 0L,
    val topic: String,
    val categoryName: String,
    val formatName: String,
    val styleName: String,
    val toneName: String,
    val titles: List<String>,
    val description: String,
    val scriptSections: List<ScriptSection>,
    val tags: List<String>,
    val hashtags: List<String>,
    val keywords: List<String>,
    val thumbnailOverlayText: String,
    val thumbnailPrompt: String,
    val thumbnailPath: String? = null,
    val estimatedDuration: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val fullVoiceOverScript: String
        get() = scriptSections.joinToString("\n\n") { section ->
            buildString {
                append("[${section.heading}")
                if (section.timestamp.isNotBlank()) append(" • ${section.timestamp}")
                append("]")
                if (section.cue.isNotBlank()) append("\n(${section.cue})")
                append("\n${section.narration}")
            }
        }

    val totalWordCount: Int
        get() = scriptSections.sumOf { section ->
            section.narration.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        }

    val tagsCommaSeparated: String
        get() = tags.joinToString(", ")

    val hashtagsFormatted: String
        get() = hashtags.joinToString(" ") { tag ->
            val cleaned = tag.trim().removePrefix("#").replace(" ", "")
            "#$cleaned"
        }

    fun formatCompleteExport(): String = buildString {
        appendLine("🎬 YOUTUBE VIDEO PACK — $topic")
        appendLine("Category: $categoryName | Format: $formatName | Style: $styleName")
        appendLine()
        appendLine("━━━ VIRAL TITLES ━━━")
        titles.forEachIndexed { i, title -> appendLine("${i + 1}. $title") }
        appendLine()
        appendLine("━━━ HINDI VOICE-OVER SCRIPT ━━━")
        appendLine(fullVoiceOverScript)
        appendLine()
        appendLine("━━━ DESCRIPTION ━━━")
        appendLine(description)
        appendLine()
        appendLine("━━━ TAGS ━━━")
        appendLine(tagsCommaSeparated)
        appendLine()
        appendLine("━━━ HASHTAGS ━━━")
        appendLine(hashtagsFormatted)
        appendLine()
        appendLine("━━━ SEO KEYWORDS ━━━")
        appendLine(keywords.joinToString(", "))
        appendLine()
        appendLine("━━━ THUMBNAIL IDEA ━━━")
        appendLine("Text on Thumbnail: $thumbnailOverlayText")
        appendLine("Visual Prompt: $thumbnailPrompt")
    }
}
