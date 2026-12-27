@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob.example.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jet.admob.AdMobAdsUtil.TestIds
import com.jet.admob.AdMobBanner
import com.jet.admob.AdMobBannerState
import com.jet.admob.AdRequestConfig
import com.jet.admob.BannerAdSize
import com.jet.admob.annotations.JetAdMobAlpha
import com.jet.admob.example.Example
import com.jet.admob.example.R
import com.jet.admob.rememberAdMobBannerState

internal val Example.fixedSize: BannerAdSize?
    get() = when (this) {
        Example.Standard -> BannerAdSize.BANNER
        Example.Large -> BannerAdSize.LARGE_BANNER
        Example.Rectangle -> BannerAdSize.MEDIUM_RECTANGLE
        Example.FullBanner -> BannerAdSize.FULL_BANNER
        Example.Leaderboard -> BannerAdSize.LEADERBOARD
        Example.Skyscraper -> BannerAdSize.WIDE_SKYSCRAPER
        else -> null
    }

private const val InlineMaxHeight = 128

@Composable
internal fun BannerExample(modifier: Modifier = Modifier, example: Example) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val width = maxWidth.value.toInt()
        val context = LocalContext.current
        val size = remember(context, example, width) {
            example.fixedSize ?: when (example) {
                Example.Anchored -> BannerAdSize.getLargeAnchoredAdaptiveBannerAdSize(context, width)
                Example.Landscape -> BannerAdSize.getLargeLandscapeAnchoredAdaptiveBannerAdSize(context, width)
                Example.Portrait -> BannerAdSize.getLargePortraitAnchoredAdaptiveBannerAdSize(context, width)
                Example.Inline -> BannerAdSize.getInlineAdaptiveBannerAdSize(width, InlineMaxHeight)
                else -> error("Expected a banner example")
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AdLabel()
            if (width < size.width) {
                WidthNotice(required = size.width, available = width)
            } else {
                key(size) {
                    val listener = remember { LoadListener() }
                    val state = rememberAdMobBannerState(
                        adUnitId = if (example.fixedSize == null) TestIds.ADAPTIVE_BANNER else TestIds.FIXED_SIZE_BANNER,
                        adSize = size,
                        requestConfig = AdRequestConfig(),
                        eventListener = listener,
                    )
                    BannerPlacement(state = state, listener = listener)
                }
            }
            if (example.fixedSize == null) {
                Text(
                    text = if (example == Example.Inline) {
                        stringResource(R.string.max_dimensions, width, InlineMaxHeight)
                    } else {
                        stringResource(R.string.dimensions, size.width, size.height)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (width >= size.width) {
                Text(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    text = stringResource(R.string.fixed_size_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun BannerPlacement(
    modifier: Modifier = Modifier,
    state: AdMobBannerState,
    listener: LoadListener,
) {
    Box(modifier = modifier.fillMaxWidth().heightIn(min = 50.dp), contentAlignment = Alignment.Center) {
        val error = listener.error
        if (error != null) {
            AdFailure(error = error, onRetry = { listener.retry { state.loadAd() } })
        } else {
            if (listener.loading) LoadingAd()
            // An inline adaptive size has no fixed height before its creative is loaded.
            AdMobBanner(state = state, preOccupySpace = state.size.height > 0)
        }
    }
}
