@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.jet.admob.annotations.JetAdMobAlpha
import org.junit.Rule
import org.junit.Test

class NativeAdLayoutPreviewTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun studioInspectionInvokesTheCustomLayoutWithoutAnAdRequest() {
        compose.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                val state = rememberAdMobNativeAdState(
                    adUnitId = "preview",
                    loadAdRequest = { error("Studio previews must never load ads") },
                )
                AdMobNativeLayout(state = state) {
                    Column {
                        AdAttribution()
                        Icon()
                        Headline { Text(text = "[$it]") }
                        CallToAction()
                    }
                }
            }
        }

        val title = compose.activity.getString(R.string.jet_admob_sample_headline)
        compose.onNodeWithText("[$title]").assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.jet_admob_sample_action))
            .assertHasNoClickAction()
    }

    @Test
    fun switchingSampleAndSlotLabelsUpdatesTheSameLayout() {
        var sample by mutableStateOf(NativeAdSample.Standard)
        var showNames by mutableStateOf(false)
        compose.setContent {
            AdMobNativeLayoutPreview(
                modifier = Modifier.width(200.dp).verticalScroll(rememberScrollState()),
                sample = sample,
                showSlotNames = showNames,
            ) {
                Column {
                    AdAttribution()
                    Advertiser()
                    Icon()
                    Headline()
                    Media()
                    Body()
                    CallToAction()
                }
            }
        }

        fun label(id: Int) = compose.onNodeWithText(compose.activity.getString(id))
        label(R.string.jet_admob_sample_advertiser).assertExists()
        label(R.string.jet_admob_sample_body).assertExists()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.jet_admob_sample_landscape))
            .assertHeightIsAtLeast(120.dp)

        compose.runOnIdle { sample = NativeAdSample.Minimal }
        label(R.string.jet_admob_sample_advertiser).assertDoesNotExist()
        label(R.string.jet_admob_sample_body).assertDoesNotExist()
        label(R.string.jet_admob_sample_action).assertExists()

        compose.runOnIdle { sample = NativeAdSample.LongText }
        label(R.string.jet_admob_sample_long_headline).assertExists()
        label(R.string.jet_admob_sample_long_body).assertExists()

        compose.runOnIdle { sample = NativeAdSample.Video }
        label(R.string.jet_admob_sample_video).assertExists()
        compose.runOnIdle { showNames = true }
        label(R.string.jet_admob_slot_headline).assertExists()
        label(R.string.jet_admob_slot_icon).assertExists()
        label(R.string.jet_admob_slot_media).assertExists()
        label(R.string.jet_admob_slot_action).assertHasNoClickAction()
        label(R.string.jet_admob_sample_video).assertDoesNotExist()
    }
}
