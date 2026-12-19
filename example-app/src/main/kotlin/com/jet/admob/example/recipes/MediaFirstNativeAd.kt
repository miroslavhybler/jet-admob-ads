@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob.example.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.jet.admob.AdMobNativeAdState
import com.jet.admob.AdMobNativeLayout
import com.jet.admob.AdMobNativeLayoutPreview
import com.jet.admob.Advertiser
import com.jet.admob.Body
import com.jet.admob.CallToAction
import com.jet.admob.Headline
import com.jet.admob.Icon
import com.jet.admob.NativeAdLayoutScope
import com.jet.admob.annotations.JetAdMobAlpha

/**
 * Shows the ad in [state] with a
 * full-width image or video.
 */
@Composable
fun MediaFirstNativeAd(
    state: AdMobNativeAdState,
    modifier: Modifier = Modifier,
) {
    AdMobNativeLayout(
        state = state,
        modifier = modifier,
    ) { MediaFirstNativeContent() }
}

/**
 * Places the headline and action below
 * the media. The body appears only when
 * the ad provides it.
 */
@Composable
fun NativeAdLayoutScope.MediaFirstNativeContent() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(color = colors.surfaceContainer, shape = MaterialTheme.shapes.extraLarge),
    ) {
        FlowRow(
            // Leave the SDK's top-right AdChoices overlay clear, even with long names.
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .absolutePadding(right = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
            verticalArrangement = Arrangement.spacedBy(space = 4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            AdAttribution(
                shape = MaterialTheme.shapes.extraSmall,
                containerColor = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer,
            )
            Advertiser()
        }
        Media()
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(space = 8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(modifier = Modifier.size(size = 44.dp))
                Headline()
            }
            Body()
            CallToAction(modifier = Modifier.fillMaxWidth())
        }
    }
}

@PreviewLightDark
@Composable
private fun MediaFirstNativeAdPreview() {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
    ) {
        Surface(modifier = Modifier.width(width = 360.dp)) {
            AdMobNativeLayoutPreview(modifier = Modifier.padding(all = 16.dp)) {
                MediaFirstNativeContent()
            }
        }
    }
}
