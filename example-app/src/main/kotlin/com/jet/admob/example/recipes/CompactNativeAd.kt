@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob.example.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.jet.admob.AdMobNativeAdState
import com.jet.admob.AdMobNativeLayout
import com.jet.admob.AdMobNativeLayoutPreview
import com.jet.admob.Advertiser
import com.jet.admob.CallToAction
import com.jet.admob.Headline
import com.jet.admob.Icon
import com.jet.admob.NativeAdLayoutScope
import com.jet.admob.annotations.JetAdMobAlpha

/**
 * Shows a compact ad in a feed.
 * Hoist [state] above the list to keep
 * the ad loaded while it is offscreen.
 */
@Composable
fun CompactNativeAd(
    state: AdMobNativeAdState,
    modifier: Modifier = Modifier,
) {
    AdMobNativeLayout(
        state = state,
        modifier = modifier,
    ) { CompactNativeContent() }
}

/**
 * Stacks the media, headline and action
 * when they no longer fit side by side.
 */
@Composable
fun NativeAdLayoutScope.CompactNativeContent() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(color = colors.surfaceContainerHigh, shape = MaterialTheme.shapes.large)
            .padding(all = 12.dp),
        verticalArrangement = Arrangement.spacedBy(space = 10.dp),
    ) {
        FlowRow(
            // AdChoices occupies the physical top right, including in RTL layouts.
            modifier = Modifier.fillMaxWidth().absolutePadding(right = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
            verticalArrangement = Arrangement.spacedBy(space = 4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            AdAttribution(
                shape = MaterialTheme.shapes.extraSmall,
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            )
            Icon(modifier = Modifier.size(size = 32.dp))
            Advertiser()
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // Stack instead of squeezing the text or shrinking the video below 120 dp.
            val thumbnail = 132.dp
            val gap = 12.dp
            val textWidth = 128.dp * LocalDensity.current.fontScale
            if (maxWidth >= thumbnail + gap + textWidth) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(space = gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Media(modifier = Modifier.size(size = thumbnail))
                    Column(verticalArrangement = Arrangement.spacedBy(space = gap)) {
                        Headline()
                        CallToAction(modifier = Modifier.fillMaxWidth())
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(space = gap)) {
                    Headline()
                    Media()
                    CallToAction(modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CompactNativeAdPreview() {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
    ) {
        Surface(modifier = Modifier.width(width = 360.dp)) {
            AdMobNativeLayoutPreview(modifier = Modifier.padding(all = 16.dp)) {
                CompactNativeContent()
            }
        }
    }
}
