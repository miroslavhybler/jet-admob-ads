package com.jet.admob.example

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class GalleryTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun everyCardOpensItsExampleAndReturnsToTheGallery() {
        val titles = listOf(
            R.string.fixed_title,
            R.string.adaptive_title,
            R.string.native_title,
            R.string.fullscreen_title,
            R.string.interstitial_title,
            R.string.rewarded_title,
            R.string.feed_title,
        )
        val back = compose.activity.getString(R.string.back_to_gallery)
        titles.forEach { title ->
            label(title).performScrollTo().performClick()
            label(title).assertIsDisplayed()
            label(R.string.code).assertHasClickAction()
            compose.onNodeWithContentDescription(label = back).performClick()
            label(R.string.gallery_title).assertExists()
        }
    }

    @Test
    fun selectedBannerSurvivesRecreationAndDeterminesTheKotlinExample() {
        label(R.string.fixed_title).performScrollTo().performClick()
        label(R.string.standard).performClick()
        label(R.string.leaderboard).performClick()
        compose.waitForIdle()

        compose.activityRule.scenario.recreate()

        label(R.string.leaderboard).assertIsDisplayed()
        label(R.string.code).performClick()
        compose.onNodeWithText(text = "BannerAdSize.LEADERBOARD", substring = true).assertExists()
        label(R.string.copy_code).performClick()
        label(R.string.copied).assertIsDisplayed()
    }

    private fun label(@StringRes id: Int) = compose.onNodeWithText(text = compose.activity.getString(id))
}
