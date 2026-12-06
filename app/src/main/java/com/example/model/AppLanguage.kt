package com.example.model

import java.util.Locale

enum class AppLanguage(
    val buttonLabel: String,
    val shortCode: String,
    val promptInstruction: String,
    val ttsLocale: Locale
) {
    SAMBALPURI(
        buttonLabel = "ସମ୍ବଲପୁରୀ (Sambalpuri)",
        shortCode = "Sambalpuri",
        promptInstruction = "Warm, natural, everyday Sambalpuri (Kosli) of Western Odisha (Sambalpur, Bargarh, Balangir, Sonepur) written in Odia script, as spoken warmly by a local village crop advisor. Use authentic Sambalpuri grammar and verb/case endings (-ସି, -ଛେ, -ଛନ୍, -ବେ, -ନ୍, -ଲା, -ବା, -ଥି, -ନୁ, -କେ, -ର୍) and natural regional phrases like 'ଜୁହାର୍ ଚାଷୀ ଭାଇ/ଭଉଣୀ', 'ପତର', 'ରୋଗ୍', 'କାରନ୍', 'ଉପାୟ ଆର୍ ଦବା', 'ମାପ୍', 'ପାଣି', 'ଖେତ୍', 'ଦାଗ୍', 'ଶୁଖି ଯାଉଛେ', 'ଭଲ୍ ଅଛେ', 'ଚିନ୍ତା ନାଇଁ କର୍‌ବେ', 'ଆଗ୍‌ରୁ ସାବ୍‌ଧାନ୍'. Keep sentences short, clear, and conversational so they sound fluent when spoken aloud; avoid stiff textbook Standard Odia.",
        ttsLocale = Locale.forLanguageTag("or-IN")
    ),
    ODIA(
        buttonLabel = "ଓଡ଼ିଆ (Odia)",
        shortCode = "Odia",
        promptInstruction = "Standard Odia written in Odia script using respectful, clear agricultural language (e.g., 'କୃଷକ ଭାଇ/ଭଉଣୀ', 'ପତ୍ର', 'ରୋଗର ନାମ', 'କାରଣ', 'ଉପାୟ ଓ ଔଷଧ', 'ପ୍ରତିଷେଧକ ବ୍ୟବସ୍ଥା').",
        ttsLocale = Locale.forLanguageTag("or-IN")
    ),
    HINDI(
        buttonLabel = "हिन्दी (Hindi)",
        shortCode = "Hindi",
        promptInstruction = "Simple, clear Hindi written in Devanagari script suitable for Indian farmers and school science exhibition visitors (e.g., 'किसान भाई/बहन', 'पत्ता', 'रोग का नाम', 'कारण', 'उपचार और दवा').",
        ttsLocale = Locale.forLanguageTag("hi-IN")
    ),
    ENGLISH(
        buttonLabel = "English",
        shortCode = "English",
        promptInstruction = "Clear, simple, practical Indian English suitable for farmers, students, and science exhibition judges.",
        ttsLocale = Locale.forLanguageTag("en-IN")
    )
}
