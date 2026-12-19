@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob.example.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.jet.admob.AdMobNativeAdState
import com.jet.admob.AdMobNativeLayout
import com.jet.admob.AdMobNativeLayoutPreview
import com.jet.admob.Advertiser
import com.jet.admob.Body
import com.jet.admob.Icon
import com.jet.admob.NativeAdActionButton
import com.jet.admob.NativeAdLayoutScope
import com.jet.admob.annotations.JetAdMobAlpha

/**
 * Shows the ad in [state] with its
 * headline and body above the media.
 */
@Composable
fun EditorialNativeAd(
    state: AdMobNativeAdState,
    modifier: Modifier = Modifier,
) {
    AdMobNativeLayout(
        state = state,
        modifier = modifier,
    ) { EditorialNativeContent() }
}

/**
 * Styles the headline and action while
 * leaving click handling to the SDK.
 */
@Composable
fun NativeAdLayoutScope.EditorialNativeContent() {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(color = colors.surface, shape = shape)
            .border(width = 1.dp, color = colors.outlineVariant, shape = shape)
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(space = 12.dp),
    ) {
        FlowRow(
            // The SDK places AdChoices at the top right.
            modifier = Modifier.fillMaxWidth().absolutePadding(right = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
            verticalArrangement = Arrangement.spacedBy(space = 4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            AdAttribution(
                shape = MaterialTheme.shapes.extraSmall,
                containerColor = colors.inverseSurface,
                contentColor = colors.inverseOnSurface,
            )
            Advertiser()
        }
        Headline { title ->
            Text(
                text = title,
                color = colors.onSurface,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Body()
        Media()
        Row(
            horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(modifier = Modifier.size(size = 48.dp))
            // Style the label and let the SDK handle clicks on the registered slot.
            CallToAction(modifier = Modifier.fillMaxWidth()) { label ->
                NativeAdActionButton(
                    text = label,
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    containerColor = colors.tertiary,
                    contentColor = colors.onTertiary,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun EditorialNativeAdPreview() {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
    ) {
        Surface(modifier = Modifier.width(width = 360.dp)) {
            AdMobNativeLayoutPreview(modifier = Modifier.padding(all = 16.dp)) {
                EditorialNativeContent()
            }
        }
    }
}
