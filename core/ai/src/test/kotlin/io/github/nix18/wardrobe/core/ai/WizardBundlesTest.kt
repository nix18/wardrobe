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
            bundle.docUrl?.let {
                assertTrue(it.startsWith("https://"), "docUrl must be https for ${bundle.id}")
            }
        }
        assertEquals("https://open.bigmodel.cn/apikey/platform", WizardBundles.byId("zhipu_free")?.apiKeyUrl)
        assertEquals("https://bailian.console.aliyun.com/?tab=model#/api-key", WizardBundles.byId("qwen_all")?.apiKeyUrl)
        assertEquals("https://cloud.siliconflow.cn/me/account/ak", WizardBundles.byId("siliconflow_starter")?.apiKeyUrl)
    }
}
