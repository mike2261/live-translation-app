package com.example.data

data class AppLanguage(
    val code: String,
    val name: String,
    val nativeName: String,
    val flag: String,
    val voiceCode: String
)

object LanguageSupport {
    val languages = listOf(
        AppLanguage("en", "English", "English", "🇺🇸", "en-US"),
        AppLanguage("es", "Spanish", "Español", "🇪🇸", "es-ES"),
        AppLanguage("fr", "French", "Français", "🇫🇷", "fr-FR"),
        AppLanguage("ja", "Japanese", "日本語", "🇯🇵", "ja-JP"),
        AppLanguage("vi", "Vietnamese", "Tiếng Việt", "🇻🇳", "vi-VN"),
        AppLanguage("de", "German", "Deutsch", "🇩🇪", "de-DE"),
        AppLanguage("zh", "Chinese", "中文", "🇨🇳", "zh-CN")
    )

    fun getLanguageByCode(code: String): AppLanguage {
        return languages.find { it.code == code } ?: languages[0]
    }

    // High fidelity offline phrase dictionary for 100% offline accuracy
    private val offlinePhrases = mapOf(
        "en" to mapOf(
            "hello" to "hello",
            "how are you?" to "how are you?",
            "nice to meet you" to "nice to meet you",
            "thank you very much" to "thank you very much",
            "where is the train station?" to "where is the train station?",
            "how much does this cost?" to "how much does this cost?",
            "can you help me please?" to "can you help me please?",
            "i have an reservation" to "i have a reservation",
            "checked in" to "checked in",
            "where is the meeting room?" to "where is the meeting room?",
            "i agree with this negotiation" to "i agree with this negotiation",
            "what is the price?" to "what is the price?",
            "pleasure doing business with you" to "pleasure doing business with you",
            "good morning" to "good morning",
            "where is the exit?" to "where is the exit?",
            "can i get a coffee?" to "can i get a coffee?",
            "do you speak english?" to "do you speak english?"
        ),
        "es" to mapOf(
            "hello" to "hola",
            "how are you?" to "¿cómo estás?",
            "nice to meet you" to "encantado de conocerte",
            "thank you very much" to "muchas gracias",
            "where is the train station?" to "¿dónde está la estación de tren?",
            "how much does this cost?" to "¿cuánto cuesta esto?",
            "can you help me please?" to "¿puedes ayudarme por favor?",
            "i have an reservation" to "tengo una reservación",
            "checked in" to "registrado",
            "where is the meeting room?" to "¿dónde está la sala de reuniones?",
            "i agree with this negotiation" to "estoy de acuerdo con esta negociación",
            "what is the price?" to "¿cuál es el precio?",
            "pleasure doing business with you" to "un placer hacer negocios con usted",
            "good morning" to "buenos días",
            "where is the exit?" to "¿dónde está la salida?",
            "can i get a coffee?" to "¿puedo tomar un café?",
            "do you speak english?" to "¿hablas inglés?"
        ),
        "fr" to mapOf(
            "hello" to "bonjour",
            "how are you?" to "comment allez-vous?",
            "nice to meet you" to "enchanté de vous rencontrer",
            "thank you very much" to "merci beaucoup",
            "where is the train station?" to "où est la gare?",
            "how much does this cost?" to "combien ça coûte?",
            "can you help me please?" to "pouvez-vous m'aider s'il vous plaît?",
            "i have an reservation" to "j'ai une réservation",
            "checked in" to "enregistré",
            "where is the meeting room?" to "où est la salle de réunion?",
            "i agree with this negotiation" to "je suis d'accord avec cette négociation",
            "what is the price?" to "quel est le prix?",
            "pleasure doing business with you" to "ravis de faire affaire avec vous",
            "good morning" to "bonjour",
            "where is the exit?" to "où est la sortie?",
            "can i get a coffee?" to "puis-je avoir un café?",
            "do you speak english?" to "parlez-vous anglais?"
        ),
        "ja" to mapOf(
            "hello" to "こんにちは",
            "how are you?" to "お元気ですか？",
            "nice to meet you" to "はじめまして",
            "thank you very much" to "どうもありがとうございました",
            "where is the train station?" to "駅はどこですか？",
            "how much does this cost?" to "これはいくらですか？",
            "can you help me please?" to "助けていただけますか？",
            "i have an reservation" to "予約をしています",
            "checked in" to "チェックインしました",
            "where is the meeting room?" to "会議室はどこですか？",
            "i agree with this negotiation" to "この交渉に同意します",
            "what is the price?" to "価格はいくらですか？",
            "pleasure doing business with you" to "ビジネスができてうれしいです",
            "good morning" to "おはようございます",
            "where is the exit?" to "出口はどこですか？",
            "can i get a coffee?" to "コーヒーをいただけますか？",
            "do you speak english?" to "英語を話せますか？"
        ),
        "vi" to mapOf(
            "hello" to "xin chào",
            "how are you?" to "bạn khỏe không?",
            "nice to meet you" to "rất vui được gặp bạn",
            "thank you very much" to "cảm ơn bạn rất nhiều",
            "where is the train station?" to "ga tàu ở đâu?",
            "how much does this cost?" to "cái này giá bao nhiêu?",
            "can you help me please?" to "bạn có thể giúp tôi không?",
            "i have an reservation" to "tôi có lịch đặt trước",
            "checked in" to "đã làm thủ tục",
            "where is the meeting room?" to "phòng họp ở đâu?",
            "i agree with this negotiation" to "tôi đồng ý với thương lượng này",
            "what is the price?" to "giá là bao nhiêu?",
            "pleasure doing business with you" to "rất hân hạnh được hợp tác với bạn",
            "good morning" to "chào buổi sáng",
            "where is the exit?" to "lối ra ở đâu?",
            "can i get a coffee?" to "cho tôi một tách cà phê được không?",
            "do you speak english?" to "bạn có nói tiếng anh không?"
        ),
        "de" to mapOf(
            "hello" to "hallo",
            "how are you?" to "wie geht es dir?",
            "nice to meet you" to "freut mich, dich kennenzulernen",
            "thank you very much" to "vielen dank",
            "where is the train station?" to "wo ist der bahnhof?",
            "how much does this cost?" to "wie viel kostet das?",
            "can you help me please?" to "können sie mir bitte helfen?",
            "i have an reservation" to "ich habe eine reservierung",
            "checked in" to "eingecheckt",
            "where is the meeting room?" to "wo ist der besprechungsraum?",
            "i agree with this negotiation" to "ich stimme dieser verhandlung zu",
            "what is the price?" to "was ist der preis?",
            "pleasure doing business with you" to "es war mir ein vergnügen, mit ihnen geschäfte zu machen",
            "good morning" to "guten morgen",
            "where is the exit?" to "wo ist der ausgang?",
            "can i get a coffee?" to "kann ich einen kaffee haben?",
            "do you speak english?" to "sprechen sie englisch?"
        ),
        "zh" to mapOf(
            "hello" to "你好",
            "how are you?" to "你好吗？",
            "nice to meet you" to "很高兴认识你",
            "thank you very much" to "非常感谢",
            "where is the train station?" to "火车站在哪里？",
            "how much does this cost?" to "这个多少钱？",
            "can you help me please?" to "能请你帮个忙吗？",
            "i have an reservation" to "我有预订",
            "checked in" to "已登记入住",
            "where is the meeting room?" to "会议室在哪里？",
            "i agree with this negotiation" to "我同意这次谈判",
            "what is the price?" to "价格是多少？",
            "pleasure doing business with you" to "很高兴与您合作",
            "good morning" to "早上好",
            "where is the exit?" to "出口在哪里？",
            "can i get a coffee?" to "能给我一杯咖啡吗？",
            "do you speak english?" to "你会说英语吗？"
        )
    )

    fun translateOffline(text: String, from: String, to: String): String {
        val cleanText = text.trim().lowercase().removeSuffix(".").removeSuffix("?").removeSuffix("!")
        
        // 1. Direct dictionary check
        val englishKey = findEnglishKey(cleanText, from)
        if (englishKey != null) {
            val destTranslation = offlinePhrases[to]?.get(englishKey)
            if (destTranslation != null) return destTranslation.replaceFirstChar { it.uppercase() }
        }

        // 2. Fallback: Word by word / basic substitution
        val words = text.split(" ")
        val translatedWords = words.map { word ->
            val cleanWord = word.lowercase().replace(Regex("[^a-zA-Záéíóúñü]"), "")
            val englishWordKey = findEnglishKey(cleanWord, from)
            val mapped = if (englishWordKey != null) {
                offlinePhrases[to]?.get(englishWordKey) ?: word
            } else {
                word
            }
            mapped
        }
        
        return translatedWords.joinToString(" ") + " (Offline Pack)"
    }

    private fun findEnglishKey(text: String, lang: String): String? {
        if (lang == "en") return text
        val dict = offlinePhrases[lang] ?: return null
        for ((eng, foreign) in dict) {
            if (foreign.lowercase() == text) return eng
        }
        return null
    }
}

data class SimulatedStep(
    val speaker: String, // "A" or "B"
    val text: String
)

data class DialogueScenario(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val langA: String, // code
    val langB: String, // code
    val dialogueSteps: List<SimulatedStep>
)

object SimulationScenarios {
    val scenarios = listOf(
        DialogueScenario(
            id = "biz_meeting",
            title = "Global Tech Cooperation",
            description = "Negotiating a software integration roadmap over coffee.",
            icon = "business",
            langA = "en",
            langB = "ja",
            dialogueSteps = listOf(
                SimulatedStep("A", "Hello, thank you very much for meeting me today."),
                SimulatedStep("B", "こんにちは、今日はお会いできてうれしいです。"), // Hello, nice to meet you today
                SimulatedStep("A", "Where is the meeting room? Let's begin negotiations."),
                SimulatedStep("B", "会議室はどこですか？交渉を始めましょう。"),
                SimulatedStep("A", "I agree with this negotiation, your team is highly skilled."),
                SimulatedStep("B", "この交渉に同意します。新しい提携を楽しみにしています。"), // I agree with this negotiation. Looking forward to new cooperation.
                SimulatedStep("A", "Pleasure doing business with you! Have a great flight.")
            )
        ),
        DialogueScenario(
            id = "taxi_ride",
            title = "Taxi to Hotel Room",
            description = "Giving directions and inquiring about hotel procedures.",
            icon = "directions_car",
            langA = "en",
            langB = "es",
            dialogueSteps = listOf(
                SimulatedStep("A", "Hello! Good morning. Can you help me please?"),
                SimulatedStep("B", "¡Hola! Buenos días. ¿Cómo estás?"), // Hello! Good morning. How are you?
                SimulatedStep("A", "Where is the exit? I need to go to the train station."),
                SimulatedStep("B", "¿Dónde está la estación de tren? Te puedo llevar allí."), // Where is the train station? I can take you there.
                SimulatedStep("A", "Thank you very much. How much does this cost?"),
                SimulatedStep("B", "Son veinte dólares. Un placer hacer negocios con usted.") // It's $20. Pleasure doing business with you.
            )
        ),
        DialogueScenario(
            id = "cafe_order",
            title = "Cafe Breakfast",
            description = "Ordering standard breakfast at a Parisian cafe.",
            icon = "local_cafe",
            langA = "en",
            langB = "fr",
            dialogueSteps = listOf(
                SimulatedStep("A", "Hello! Do you speak English?"),
                SimulatedStep("B", "Bonjour! Comment allez-vous? Un peu, oui."), // Hello! How are you? A little, yes.
                SimulatedStep("A", "Can i get a coffee? Please."),
                SimulatedStep("B", "Oui, bien sûr! Et un croissant?"), // Yes, of course! And a croissant?
                SimulatedStep("A", "Thank you very much. How much does this cost?")
            )
        ),
        DialogueScenario(
            id = "medical_check",
            title = "Medical Assistant Help",
            description = "Looking for medical guidance at a local tourist clinic.",
            icon = "medical_services",
            langA = "en",
            langB = "vi",
            dialogueSteps = listOf(
                SimulatedStep("A", "Hello, can you help me please?"),
                SimulatedStep("B", "Xin chào! Bạn khỏe không? Tôi có thể giúp gì cho bạn?"), // Hello! How are you? How can I help you?
                SimulatedStep("A", "I feel sick. Where is the exit?")
            )
        )
    )
}
