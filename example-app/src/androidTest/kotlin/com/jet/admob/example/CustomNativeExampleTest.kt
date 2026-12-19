package com.jet.admob.example

import android.content.ClipboardManager
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.espresso.Espresso
import com.jet.admob.example.screens.NativeRecipe
import com.jet.admob.R as NativeR
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** These journeys should also pass in airplane mode without any ad response. */
class CustomNativeExampleTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun customExampleLabelsThePreviewAndTestControls() {
        openExample()
        label(R.string.native_layout).assertIsDisplayed()
        label(R.string.native_source).assertIsDisplayed()
        label(R.string.native_show_slots).assertIsDisplayed()

        label(R.string.native_test).performClick()
        select(R.string.native_test_format, R.string.native_video)
        label(R.string.native_video_preview).assertExists()
        label(R.string.native_load).assertIsDisplayed()
        label(R.string.native_preview).performClick()
        label(R.string.native_regular).assertIsDisplayed()
    }

    @Test
    fun previewReflowsForDifferentRecipesAndMissingAssets() {
        openExample()
        label(NativeR.string.jet_admob_sample_headline).performScrollTo().assertIsDisplayed()
        label(NativeR.string.jet_admob_sample_body).assertExists()
        label(NativeR.string.jet_admob_sample_action).assertHasNoClickAction()

        select(R.string.native_layout, R.string.native_compact)
        label(NativeR.string.jet_admob_sample_body).assertDoesNotExist()
        label(R.string.native_show_slots).performScrollTo().performClick()
        label(NativeR.string.jet_admob_slot_headline).performScrollTo().assertIsDisplayed()
        label(NativeR.string.jet_admob_slot_icon).assertExists()
        label(NativeR.string.jet_admob_slot_media).assertExists()
        label(NativeR.string.jet_admob_slot_action).assertHasNoClickAction()

        select(R.string.native_layout, R.string.native_editorial)
        label(NativeR.string.jet_admob_slot_body).assertExists()
        select(R.string.native_source, R.string.native_minimal)
        label(NativeR.string.jet_admob_slot_body).assertDoesNotExist()
        label(NativeR.string.jet_admob_slot_icon).assertDoesNotExist()
        label(NativeR.string.jet_admob_slot_advertiser).assertDoesNotExist()
        label(NativeR.string.jet_admob_slot_action).performScrollTo().assertIsDisplayed()

        label(R.string.native_test).performScrollTo().performClick()
        label(R.string.native_load).assertExists()
        label(R.string.native_preview).performScrollTo().performClick()
        label(R.string.native_show_slots).assertIsOn()
        label(R.string.native_minimal).assertExists()
        label(NativeR.string.jet_admob_slot_headline).assertExists()
        description(R.string.native_back).performClick()
        homeItem(R.string.native_presets).assertIsDisplayed()
    }

    @Test
    fun layoutAndSampleSurviveRecreationWithoutRequestingAnAd() {
        openExample()
        select(R.string.native_layout, R.string.native_compact)
        select(R.string.native_source, R.string.native_long)
        compose.activityRule.scenario.recreate()
        label(R.string.native_compact).assertExists()
        label(R.string.native_long).assertExists()
        label(NativeR.string.jet_admob_sample_long_headline).performScrollTo().assertIsDisplayed()
        label(R.string.native_test).performScrollTo().performClick()
        label(R.string.native_load).performScrollTo().assertIsDisplayed()
        label(R.string.native_preview_only).assertExists()
    }

    @Test
    fun recipeAssetsArePackagedAsTextWithoutDuplicateKotlinFiles() {
        val assets = compose.activity.assets.list("").orEmpty()
        for (recipe in NativeRecipe.entries) {
            assertTrue("Missing ${recipe.assetPath}", recipe.assetPath in assets)
            assertFalse("Duplicate Kotlin source ${recipe.file}", recipe.file in assets)
        }
    }

    @Test
    fun copyIncludesTheEntireSelectedKotlinFileAndBackKeepsTheLayout() {
        openExample()
        select(R.string.native_layout, R.string.native_editorial)
        val file = "EditorialNativeAd.kt"
        val expected = compose.activity.assets.open(NativeRecipe.Editorial.assetPath)
            .bufferedReader().use { it.readText() }
        label(R.string.native_code).performClick()
        compose.onNodeWithText(file).assertIsDisplayed()
        val copy = hasText(compose.activity.getString(R.string.native_copy)) and isEnabled()
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodes(copy).fetchSemanticsNodes().size == 1
        }
        compose.onNodeWithText("/**", substring = true).assertExists()
        compose.onNodeWithText("fun EditorialNativeAd(", substring = true).assertExists()
        val imports = compose.onNodeWithText("import com.jet.admob.AdMobNativeLayout", substring = true)
        imports.assertDoesNotExist()
        label(R.string.native_show_imports).performClick()
        imports.assertExists()
        label(R.string.native_hide_imports).performClick()
        imports.assertDoesNotExist()
        compose.onNode(copy).performClick()
        label(R.string.native_copied).assertIsDisplayed()
        val copiedText = compose.runOnIdle {
            val clipboard = compose.activity.getSystemService(ClipboardManager::class.java)
            clipboard.primaryClip?.getItemAt(0)?.text?.toString()
        }
        assertEquals(expected, copiedText)

        Espresso.pressBack()
        compose.onNodeWithText(file).assertDoesNotExist()
        label(R.string.native_editorial).assertIsDisplayed()
        label(NativeR.string.jet_admob_sample_headline).performScrollTo().assertIsDisplayed()
        Espresso.pressBack()
        homeItem(R.string.native_presets).assertIsDisplayed()
    }

    private fun openExample() {
        homeItem(R.string.custom_native_title).performClick()
        label(R.string.native_preview).assertIsDisplayed()
    }

    private fun homeItem(@StringRes id: Int) = label(id).also {
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(compose.activity.getString(id)))
    }

    private fun select(@StringRes picker: Int, @StringRes option: Int) {
        description(picker).performScrollTo().performClick()
        label(option).performClick()
        label(option).assertExists()
    }

    private fun label(@StringRes id: Int) = compose.onNodeWithText(compose.activity.getString(id))

    private fun description(@StringRes id: Int) =
        compose.onNodeWithContentDescription(compose.activity.getString(id))
}
