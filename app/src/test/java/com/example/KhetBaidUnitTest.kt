package com.example

import com.example.model.AppLanguage
import com.example.model.CropCategory
import com.example.model.LocalizedStrings
import com.example.model.WesternOdishaCrops
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KhetBaidUnitTest {

    @Test
    fun allLanguagesHaveNonBlankRequiredLabels() {
        AppLanguage.entries.forEach { language ->
            val strings = LocalizedStrings.get(language)
            assertTrue("Missing appTitle for $language", strings.appTitle.isNotBlank())
            assertTrue("Missing navHome for $language", strings.navHome.isNotBlank())
            assertTrue("Missing navCrops for $language", strings.navCrops.isNotBlank())
            assertTrue("Missing navGuide for $language", strings.navGuide.isNotBlank())
            assertTrue("Missing backBtn for $language", strings.backBtn.isNotBlank())
            assertTrue("Missing homeBtn for $language", strings.homeBtn.isNotBlank())
            assertTrue("Missing shareBtn for $language", strings.shareBtn.isNotBlank())
            assertTrue("Missing cropSelectorTitle for $language", strings.cropSelectorTitle.isNotBlank())
            assertTrue("Missing highDemandError for $language", strings.highDemandError.isNotBlank())
            assertTrue("Missing openCameraBtn for $language", strings.openCameraBtn.isNotBlank())
            assertTrue("Missing uploadImageBtn for $language", strings.uploadImageBtn.isNotBlank())
            assertTrue("Missing sampleHealthyBtn for $language", strings.sampleHealthyBtn.isNotBlank())
            assertTrue("Missing sampleDiseasedBtn for $language", strings.sampleDiseasedBtn.isNotBlank())
            assertTrue("Missing analyzeBtn for $language", strings.analyzeBtn.isNotBlank())
            assertTrue("Missing listenBtn for $language", strings.listenBtn.isNotBlank())
            assertTrue("Missing resetBtn for $language", strings.resetBtn.isNotBlank())
            assertTrue("Missing printBtn for $language", strings.printBtn.isNotBlank())
            assertTrue("Missing diseaseNameHeader for $language", strings.diseaseNameHeader.isNotBlank())
            assertTrue("Missing causeHeader for $language", strings.causeHeader.isNotBlank())
            assertTrue("Missing solutionHeader for $language", strings.solutionHeader.isNotBlank())
            assertTrue("Missing preventionHeader for $language", strings.preventionHeader.isNotBlank())
            assertTrue("Missing schoolNameLine for $language", strings.schoolNameLine.contains("Bapuji HS Kharmunda"))
            assertTrue("Missing creatorsCreditLine for $language", strings.creatorsCreditLine.contains("Koshali"))
            assertTrue("Missing AI for Better Life motive for $language", strings.motiveBadgeText.contains("AI for Better Life"))
            assertTrue("Home footer should keep Koshali for $language", strings.homeFooterNote.contains("Koshali"))
            assertTrue(
                "Home footer must omit Ajit name for $language",
                !strings.homeFooterNote.contains("Ajit", ignoreCase = true) &&
                    !strings.homeFooterNote.contains("ଅଜିତ୍") &&
                    !strings.homeFooterNote.contains("अजीत")
            )
        }
    }

    @Test
    fun sambalpuriUsesDistinctRegionalTerminologyFromStandardOdia() {
        val sambalpuri = LocalizedStrings.get(AppLanguage.SAMBALPURI)
        val odia = LocalizedStrings.get(AppLanguage.ODIA)
        assertNotEquals(sambalpuri.diseaseNameHeader, odia.diseaseNameHeader)
        assertNotEquals(sambalpuri.causeHeader, odia.causeHeader)
        assertTrue(sambalpuri.diseaseNameHeader.contains("ରୋଗର୍"))
        assertTrue(sambalpuri.causeHeader.contains("କାରନ୍"))
        assertEquals(4, AppLanguage.entries.size)
    }

    @Test
    fun westernOdishaCropsIncludeGrainsVegetablesFlowersAndCashCrops() {
        val ids = WesternOdishaCrops.all.map { it.id }.toSet()
        assertTrue(ids.contains("paddy"))
        assertTrue(ids.contains("brinjal"))
        assertTrue(ids.contains("tomato"))
        assertTrue(ids.contains("marigold"))
        assertTrue(ids.contains("rose"))
        assertTrue(ids.contains("moong"))
        assertTrue(ids.contains("groundnut"))
        assertTrue(ids.contains("cotton"))
        assertTrue(WesternOdishaCrops.all.size >= 30)

        CropCategory.entries.forEach { category ->
            assertTrue(WesternOdishaCrops.all.any { it.category == category })
            AppLanguage.entries.forEach { language ->
                assertTrue(category.label(language).isNotBlank())
            }
        }
    }

    @Test
    fun odiaToDevanagariPhoneticTransliterationPreservesSambalpuriPronunciation() {
        val sample = "ଚାଷୀ ଭାଇ ଯେନ୍ତା ଲକ୍ଷଣ୍ ରୋଗ୍\u200Cଧରା କାରନ୍ ଉପାୟ"
        val phonetic = com.example.util.TtsManager.transliterateOdiaToDevanagariPhonetic(
            input = sample,
            sambalpuriTone = true
        )
        assertEquals("चासी भाइ जेन्ता लख्यण् रोग्धरा कारन् उपाय", phonetic)

        val standardOdia = com.example.util.TtsManager.transliterateOdiaToDevanagariPhonetic(
            input = "ଚାଷୀ ଯଦି ବ୍ୟବହାର",
            sambalpuriTone = false
        )
        assertEquals("चाषी जदि ब्यबहार", standardOdia)
    }

    @Test
    fun spokenSegmentsSplitDiagnosisIntoConciseFastChunks() {
        val diagnosis = com.example.model.LeafDiagnosis(
            language = AppLanguage.SAMBALPURI,
            healthStatus = com.example.model.LeafHealthStatus.DISEASED,
            healthBadgeLabel = "ରୋଗ୍‌ଧରା",
            visualObservation = "ପତରଥି ମାଟିଆ ଦାଗ୍ ଦିଶୁଛେ।",
            cropOrPlantName = "ଧାନ୍",
            diseaseName = "ବ୍ଲାଷ୍ଟ୍ ରୋଗ୍",
            visibleSymptoms = "ମାଟିଆ ଦାଗ୍",
            cause = "ଅଧିକ୍ କାକର୍ ଆର୍ ଫଙ୍ଗସ୍ କାରନ୍‌ନୁ ହଉଛେ।",
            remedyName = "Tricyclazole 75% WP",
            dosageAndQuantity = "ଲିଟର୍ ପାଣିଥି 0.6 ଗ୍ରାମ୍ ମିଶେଇ ଛାଟୁନ୍।",
            organicAlternative = "ନିମ୍ବ ତେଲ୍ 3 ml/L",
            preventionTips = listOf("ସଫା ବିହନ୍ ବାଛୁନ୍", "ଜମିଥି ପାଣି ଜମ୍‌ବାର୍ ନାଇଁ ଦେବେ", "ସଖାଲେ ଦବା ଛାଟୁନ୍"),
            farmerGreeting = "ଚାଷୀ ଭାଇ ଜୁହାର୍"
        )
        val (part1, part2) = com.example.util.TtsManager.buildSpokenSegmentsForDiagnosis(diagnosis)
        assertTrue(part1.contains("Tricyclazole"))
        assertTrue(part1.contains("ଧାନ୍"))
        assertTrue(part2.contains("ଫଙ୍ଗସ୍"))
        assertTrue(part2.contains("ନିମ୍ବ ତେଲ୍"))
        assertTrue(!part2.contains("ସଖାଲେ ଦବା ଛାଟୁନ୍")) // limited to top 2 tips for fast playback
    }
}
