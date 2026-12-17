package io.github.nix18.wardrobe.core.ai

import io.github.nix18.wardrobe.core.model.AiTask
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WizardBundlesTest {

    @Test
    fun `every bundle role maps to an existing ProviderPreset`() {
        for (bundle in WizardBundles.all) {
            assertTrue(bundle.roles.isNotEmpty(), "Bundle ${bundle.id} should have roles")
            for (role in bundle.roles) {
                val preset = ProviderPresets.byId(role.presetId)
                assertNotNull(preset, "Missing preset ${role.presetId} for bundle ${bundle.id}")
            }
        }
    }

    @Test
    fun `all-in-one bundles cover both recognition and image generation tasks`() {
        val allInOne = WizardBundles.all.filter { it.capability == BundleCapability.ALL_IN_ONE }
        assertEquals(3, allInOne.size)
        for (bundle in allInOne) {
            val coveredTasks = bundle.roles.flatMap { it.routeTasks }.toSet()
            assertEquals(AiTask.entries.toSet(), coveredTasks, "Bundle ${bundle.id} should route all AI tasks")
        }
    }

    @Test
    fun `SmartKeyExtractor strips surrounding noise and detects mismatched provider keys`() {
        val doubao = requireNotNull(WizardBundles.byId("doubao_all"))
        val uuidOutcome = SmartKeyExtractor.parse("  API Key: \"3f8a12bc-4567-89ab-cdef-0123456789ab\" \n", doubao)
        assertEquals("3f8a12bc-4567-89ab-cdef-0123456789ab", uuidOutcome.extractedKey)
        assertTrue(uuidOutcome.matchesCurrentBundle)

        val geminiKey = "AIzaSy" + "A".repeat(33)
        val crossOutcome = SmartKeyExtractor.parse("Bearer $geminiKey", doubao)
        assertEquals(geminiKey, crossOutcome.extractedKey)
        assertFalse(crossOutcome.matchesCurrentBundle)
        assertEquals("gemini_all", crossOutcome.suggestedBundle?.id)

        val zhipuKey = "1234567890abcdef12345678.abcdef1234567890"
        val zhipuCross = SmartKeyExtractor.parse(zhipuKey, doubao)
        assertFalse(zhipuCross.matchesCurrentBundle)
        assertEquals("zhipu_free", zhipuCross.suggestedBundle?.id)
    }

    @Test
    fun `every bundle uses verified https console and documentation URLs`() {
        for (bundle in WizardBundles.all) {
            assertTrue(bundle.apiKeyUrl.startsWith("https://"), "apiKeyUrl must be https for ${bundle.id}")
            assertFalse(bundle.apiKeyUrl.contains("/usercenter/apikeys"), "Legacy 404 Zhipu route must not be used")
            bundle.activationUrl?.let {
                assertTrue(it.startsWith("https://"), "activationUrl must be https for ${bundle.id}")
            }
            bundle.planUrl?.let {
                assertTrue(it.startsWith("https://"), "planUrl must be https for ${bundle.id}")
            }
            bundle.docUrl?.let {
                assertTrue(it.startsWith("https://"), "docUrl must be https for ${bundle.id}")
            }
        }
        assertEquals("https://open.bigmodel.cn/apikey/platform", WizardBundles.byId("zhipu_free")?.apiKeyUrl)
        assertEquals("https://bailian.console.aliyun.com/?tab=model#/api-key", WizardBundles.byId("qwen_all")?.apiKeyUrl)
        assertEquals("https://cloud.siliconflow.cn/me/account/ak", WizardBundles.byId("siliconflow_starter")?.apiKeyUrl)
    }

    @Test
    fun `token plan bundles expose verified subscription endpoints and isolate sk-sp keys`() {
        assertEquals(5, WizardBundles.standard.size)
        assertEquals(5, WizardBundles.tokenPlans.size)
        for (plan in WizardBundles.tokenPlans) {
            assertEquals(BundleCapability.RECOGNITION_ONLY, plan.capability)
            val covered = plan.roles.flatMap { it.routeTasks }.toSet()
            assertTrue(AiTask.ANALYZE in covered, "${plan.id} must route ANALYZE")
            assertTrue(AiTask.COMPARE in covered, "${plan.id} must route COMPARE")
            assertTrue(AiTask.PARSE_QUERY in covered, "${plan.id} must route PARSE_QUERY")
            assertFalse(AiTask.TRY_ON in covered, "${plan.id} should not claim image generation")
        }

        val qwenStandard = requireNotNull(WizardBundles.byId("qwen_all"))
        val qwenCoding = requireNotNull(WizardBundles.byId("qwen_coding_plan"))
        val tencentPlan = requireNotNull(WizardBundles.byId("tencent_token_plan"))

        // Pasting a Coding Plan sk-sp- key into standard Qwen should gently suggest Qwen Coding Plan
        val codingKey = "sk-sp-" + "a".repeat(24)
        val codingKeyInStandard = SmartKeyExtractor.parse(codingKey, qwenStandard)
        assertFalse(codingKeyInStandard.matchesCurrentBundle)
        assertEquals("qwen_coding_plan", codingKeyInStandard.suggestedBundle?.id)

        // Pasting a standard sk- key into Qwen Coding Plan should suggest Qwen Standard
        val standardKey = "sk-" + "b".repeat(30)
        val standardKeyInCoding = SmartKeyExtractor.parse(standardKey, qwenCoding)
        assertFalse(standardKeyInCoding.matchesCurrentBundle)
        assertEquals("qwen_all", standardKeyInCoding.suggestedBundle?.id)

        // Pasting a Tencent sk-tp- key into standard Qwen should suggest Tencent Token Plan
        val tencentKey = "sk-tp-" + "c".repeat(24)
        val tencentKeyInStandard = SmartKeyExtractor.parse(tencentKey, qwenStandard)
        assertFalse(tencentKeyInStandard.matchesCurrentBundle)
        assertEquals("tencent_token_plan", tencentKeyInStandard.suggestedBundle?.id)
        assertTrue(SmartKeyExtractor.parse(tencentKey, tencentPlan).matchesCurrentBundle)

        // Short 20-char JWT header (e.g. {"alg":"RS256"}) must match MiniMax intact and never truncate as Zhipu
        val minimaxPlan = requireNotNull(WizardBundles.byId("minimax_token_plan"))
        val minimaxJwt = listOf("eyJ" + "d".repeat(17), "eyJ" + "e".repeat(17), "f".repeat(24)).joinToString(".")
        val jwtInMinimax = SmartKeyExtractor.parse("Bearer $minimaxJwt", minimaxPlan)
        assertEquals(minimaxJwt, jwtInMinimax.extractedKey)
        assertTrue(jwtInMinimax.matchesCurrentBundle)
        val jwtInQwen = SmartKeyExtractor.parse(minimaxJwt, qwenStandard)
        assertEquals(minimaxJwt, jwtInQwen.extractedKey)
        assertEquals("minimax_token_plan", jwtInQwen.suggestedBundle?.id)

        // Pasting text with URL hostnames before an sk- key must extract the sk- key, not the domain
        val pastedWithUrl = "Endpoint: https://generativelanguage.googleapis.com Key: $standardKey"
        val extracted = SmartKeyExtractor.parse(pastedWithUrl, qwenStandard)
        assertEquals(standardKey, extracted.extractedKey)
        assertTrue(extracted.matchesCurrentBundle)

        // Mid-typing partial prefixes must NOT trigger premature cross-bundle suggestions
        assertEquals(null, SmartKeyExtractor.parse("sk-", qwenCoding).suggestedBundle)
        assertEquals(null, SmartKeyExtractor.parse("sk-sp-", qwenStandard).suggestedBundle)
        assertEquals(null, SmartKeyExtractor.parse("sk-tp-", qwenStandard).suggestedBundle)

        // JWT containing "sk-" inside payload pasted with curl/Authorization text must remain intact
        val jwtWithEmbeddedSk = listOf("eyJ" + "d".repeat(17), "eyJ" + "task-sk-" + "g".repeat(24), "h".repeat(24)).joinToString(".")
        val jwtInAuthHeader = SmartKeyExtractor.parse("Authorization: Bearer $jwtWithEmbeddedSk", qwenStandard)
        assertEquals(jwtWithEmbeddedSk, jwtInAuthHeader.extractedKey)
        assertEquals("minimax_token_plan", jwtInAuthHeader.suggestedBundle?.id)
    }
}
