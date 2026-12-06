package com.example.model

enum class CropCategory {
    AUTO,
    GRAINS_PULSES,
    VEGETABLES,
    FLOWERS,
    CASH_FRUITS;

    fun label(language: AppLanguage): String = when (this) {
        AUTO -> when (language) {
            AppLanguage.SAMBALPURI -> "ଆପେ ଚିହ୍ନୁନ୍"
            AppLanguage.ODIA -> "ଆପେ ଚିହ୍ନନ୍ତୁ"
            AppLanguage.HINDI -> "स्वतः पहचान"
            AppLanguage.ENGLISH -> "Auto-Detect"
        }
        GRAINS_PULSES -> when (language) {
            AppLanguage.SAMBALPURI -> "ଧାନ୍, ଶସ୍ୟ ଆର୍ ଡାଲି"
            AppLanguage.ODIA -> "ଧାନ, ଶସ୍ୟ ଓ ଡାଲି"
            AppLanguage.HINDI -> "धान, अनाज और दालें"
            AppLanguage.ENGLISH -> "Grains, Millets & Pulses"
        }
        VEGETABLES -> when (language) {
            AppLanguage.SAMBALPURI -> "ପନିପରିବା"
            AppLanguage.ODIA -> "ପନିପରିବା"
            AppLanguage.HINDI -> "सब्जियाँ"
            AppLanguage.ENGLISH -> "Vegetables"
        }
        FLOWERS -> when (language) {
            AppLanguage.SAMBALPURI -> "ଫୁଲ୍ ଗଛ୍"
            AppLanguage.ODIA -> "ଫୁଲ ଗଛ"
            AppLanguage.HINDI -> "फूल के पौधे"
            AppLanguage.ENGLISH -> "Flowers"
        }
        CASH_FRUITS -> when (language) {
            AppLanguage.SAMBALPURI -> "ଅର୍ଥକରୀ ଫସଲ୍ ଆର୍ ଫଲ୍"
            AppLanguage.ODIA -> "ଅର୍ଥକରୀ ଫସଲ ଓ ଫଳ"
            AppLanguage.HINDI -> "नकदी फसलें और फल"
            AppLanguage.ENGLISH -> "Cash Crops & Fruits"
        }
    }
}

data class WesternOdishaCrop(
    val id: String,
    val category: CropCategory,
    val sambalpuri: String,
    val odia: String,
    val hindi: String,
    val english: String,
    val aiHint: String
) {
    fun displayName(language: AppLanguage): String = when (language) {
        AppLanguage.SAMBALPURI -> sambalpuri
        AppLanguage.ODIA -> odia
        AppLanguage.HINDI -> hindi
        AppLanguage.ENGLISH -> english
    }
}

object WesternOdishaCrops {
    val AUTO = WesternOdishaCrop(
        id = "auto",
        category = CropCategory.AUTO,
        sambalpuri = "ଆପେ ଚିହ୍ନୁନ୍ (AI)",
        odia = "ଆପେ ଚିହ୍ନନ୍ତୁ (AI)",
        hindi = "स्वतः पहचान (AI)",
        english = "Auto-Detect (AI)",
        aiHint = ""
    )

    val all: List<WesternOdishaCrop> = listOf(
        AUTO,
        // Grains, Millets, Pulses & Oilseeds of Western Odisha
        WesternOdishaCrop("paddy", CropCategory.GRAINS_PULSES, "ଧାନ୍ (Paddy)", "ଧାନ (Paddy)", "धान (Paddy)", "Paddy / Rice", "Paddy / Rice (Oryza sativa)"),
        WesternOdishaCrop("maize", CropCategory.GRAINS_PULSES, "ମକା (Maize)", "ମକା (Maize)", "मक्का (Maize)", "Maize / Corn", "Maize / Corn (Zea mays)"),
        WesternOdishaCrop("ragi", CropCategory.GRAINS_PULSES, "ମାଣ୍ଡିଆ (Ragi)", "ମାଣ୍ଡିଆ (Ragi)", "रागी / मंडुआ", "Finger Millet (Ragi)", "Finger Millet / Ragi (Eleusine coracana)"),
        WesternOdishaCrop("moong", CropCategory.GRAINS_PULSES, "ମୁଗ (Moong)", "ମୁଗ (Moong)", "मूंग (Moong)", "Green Gram (Moong)", "Green Gram / Moong bean"),
        WesternOdishaCrop("biri", CropCategory.GRAINS_PULSES, "ବିରି (Urad)", "ବିରି (Urad)", "उड़द (Urad)", "Black Gram (Urad)", "Black Gram / Urad bean"),
        WesternOdishaCrop("arhar", CropCategory.GRAINS_PULSES, "ହରଡ଼ (Arhar)", "ହରଡ଼ (Arhar)", "अरहर / तुअर", "Pigeon Pea (Arhar)", "Pigeon Pea / Arhar"),
        WesternOdishaCrop("groundnut", CropCategory.GRAINS_PULSES, "ଚିନାବାଦାମ୍", "ଚିନାବାଦାମ", "मूंगफली", "Groundnut", "Groundnut / Peanut"),
        WesternOdishaCrop("mustard", CropCategory.GRAINS_PULSES, "ସୋରିଷ (Mustard)", "ସୋରିଷ (Mustard)", "सरसों (Mustard)", "Mustard", "Mustard (Brassica)"),
        WesternOdishaCrop("sesame", CropCategory.GRAINS_PULSES, "ରାଶି (Sesame)", "ରାଶି (Sesame)", "तिल (Sesame)", "Sesame", "Sesame / Til"),

        // Vegetables of Western Odisha
        WesternOdishaCrop("brinjal", CropCategory.VEGETABLES, "ବାଇଗଣ୍ (Brinjal)", "ବାଇଗଣ (Brinjal)", "बैंगन (Brinjal)", "Brinjal / Eggplant", "Brinjal / Eggplant (Solanum melongena)"),
        WesternOdishaCrop("tomato", CropCategory.VEGETABLES, "ଟମାଟୋ / ବିଲାତି", "ଟମାଟୋ / ବିଲାତି", "टमाटर (Tomato)", "Tomato", "Tomato (Solanum lycopersicum)"),
        WesternOdishaCrop("chili", CropCategory.VEGETABLES, "ମରିଚ୍ / ଲଙ୍କା", "ଲଙ୍କା (Chili)", "मिर्च (Chili)", "Chili Pepper", "Chili Pepper (Capsicum annuum)"),
        WesternOdishaCrop("okra", CropCategory.VEGETABLES, "ଭେଣ୍ଡି (Okra)", "ଭେଣ୍ଡି (Okra)", "भिंडी (Okra)", "Okra / Lady's Finger", "Okra / Lady's Finger"),
        WesternOdishaCrop("parwal", CropCategory.VEGETABLES, "ପୋଟଳ (Parwal)", "ପୋଟଳ (Parwal)", "परवल (Parwal)", "Pointed Gourd (Parwal)", "Pointed Gourd / Parwal"),
        WesternOdishaCrop("bittergourd", CropCategory.VEGETABLES, "କଲରା (Bitter Gourd)", "କଲରା (Bitter Gourd)", "करेला (Bitter Gourd)", "Bitter Gourd", "Bitter Gourd / Karela"),
        WesternOdishaCrop("ridgegourd", CropCategory.VEGETABLES, "ଜହ୍ନି (Ridge Gourd)", "ଜହ୍ନି (Ridge Gourd)", "तोरई (Ridge Gourd)", "Ridge Gourd", "Ridge Gourd"),
        WesternOdishaCrop("cabbage", CropCategory.VEGETABLES, "କୋବି (Cabbage)", "କୋବି (Cabbage)", "गोभी (Cabbage)", "Cabbage / Cauliflower", "Cabbage / Cauliflower"),
        WesternOdishaCrop("potato", CropCategory.VEGETABLES, "ଆଲୁ (Potato)", "ଆଳୁ (Potato)", "आलू (Potato)", "Potato", "Potato"),
        WesternOdishaCrop("onion", CropCategory.VEGETABLES, "ପିଆଜ୍ (Onion)", "ପିଆଜ (Onion)", "प्याज (Onion)", "Onion", "Onion"),
        WesternOdishaCrop("pumpkin", CropCategory.VEGETABLES, "କଖାରୁ (Pumpkin)", "କଖାରୁ (Pumpkin)", "कद्दू (Pumpkin)", "Pumpkin", "Pumpkin / Cucurbita"),

        // Flowers of Western Odisha
        WesternOdishaCrop("marigold", CropCategory.FLOWERS, "ଗେଣ୍ଡୁ ଫୁଲ୍", "ଗେଣ୍ଡୁ ଫୁଲ", "गेंदा फूल", "Marigold Flower", "Marigold Flower (Tagetes)"),
        WesternOdishaCrop("rose", CropCategory.FLOWERS, "ଗୋଲାପ୍ ଫୁଲ୍", "ଗୋଲାପ ଫୁଲ", "गुलाब (Rose)", "Rose", "Rose plant (Rosa)"),
        WesternOdishaCrop("hibiscus", CropCategory.FLOWERS, "ମନ୍ଦାର ଫୁଲ୍", "ମନ୍ଦାର ଫୁଲ", "गुड़हल (Hibiscus)", "Hibiscus", "Hibiscus plant"),
        WesternOdishaCrop("jasmine", CropCategory.FLOWERS, "ମଲ୍ଲି ଫୁଲ୍", "ମଲ୍ଲି ଫୁଲ", "चमेली / मोगरा", "Jasmine", "Jasmine plant"),
        WesternOdishaCrop("chrysanthemum", CropCategory.FLOWERS, "ସେବତୀ ଫୁଲ୍", "ସେବତୀ ଫୁଲ", "गुलदाउदी", "Chrysanthemum", "Chrysanthemum flower plant"),

        // Cash Crops & Fruits of Western Odisha
        WesternOdishaCrop("cotton", CropCategory.CASH_FRUITS, "କପା (Cotton)", "କପା (Cotton)", "कपास (Cotton)", "Cotton", "Cotton (Gossypium)"),
        WesternOdishaCrop("turmeric", CropCategory.CASH_FRUITS, "ହଳଦୀ (Turmeric)", "ହଳଦୀ (Turmeric)", "हल्दी (Turmeric)", "Turmeric", "Turmeric (Curcuma longa)"),
        WesternOdishaCrop("sugarcane", CropCategory.CASH_FRUITS, "ଆଖୁ (Sugarcane)", "ଆଖୁ (Sugarcane)", "गन्ना (Sugarcane)", "Sugarcane", "Sugarcane"),
        WesternOdishaCrop("banana", CropCategory.CASH_FRUITS, "କଦଳୀ (Banana)", "କଦଳୀ (Banana)", "केला (Banana)", "Banana", "Banana plant"),
        WesternOdishaCrop("mango", CropCategory.CASH_FRUITS, "ଆମ୍ବ (Mango)", "ଆମ୍ବ (Mango)", "आम (Mango)", "Mango", "Mango tree"),
        WesternOdishaCrop("papaya", CropCategory.CASH_FRUITS, "ଅମୃତଭଣ୍ଡା (Papaya)", "ଅମୃତଭଣ୍ଡା (Papaya)", "पपीता (Papaya)", "Papaya", "Papaya")
    )

    val quickChips: List<WesternOdishaCrop> = listOf(
        AUTO,
        all.first { it.id == "paddy" },
        all.first { it.id == "brinjal" },
        all.first { it.id == "tomato" },
        all.first { it.id == "marigold" },
        all.first { it.id == "rose" },
        all.first { it.id == "chili" },
        all.first { it.id == "maize" },
        all.first { it.id == "moong" },
        all.first { it.id == "cotton" }
    )
}
