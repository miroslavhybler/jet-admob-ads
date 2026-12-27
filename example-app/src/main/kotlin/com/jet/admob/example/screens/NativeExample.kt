@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob.example.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jet.admob.AdMobAdsUtil.TestIds
import com.jet.admob.AdMobNative
import com.jet.admob.AdMobNativeAdState
import com.jet.admob.AdRequestConfig
import com.jet.admob.NativeAdDefaults
import com.jet.admob.NativeAdFormat
import com.jet.admob.annotations.JetAdMobAlpha
import com.jet.admob.example.Example
import com.jet.admob.example.Format
import com.jet.admob.example.PlacementArt
import com.jet.admob.example.R
import com.jet.admob.rememberAdMobNativeAdState

// The medium template has a 175 dp high, 16:9 media view.
internal const val MediaWidth = 312

@Composable
internal fun NativeExample(modifier: Modifier = Modifier, example: Example) {
    BoxWithConstraints(modifier = modifier.widthIn(max = 520.dp).fillMaxWidth()) {
        val small = example == Example.NativeSmall
        if (!small && maxWidth < MediaWidth.dp) {
            WidthNotice(required = MediaWidth, available = maxWidth.value.toInt())
        } else {
            val listener = remember { LoadListener() }
            val state = rememberAdMobNativeAdState(
                adUnitId = if (example == Example.NativeVideo) TestIds.NATIVE_VIDEO else TestIds.NATIVE,
                requestConfig = AdRequestConfig(),
                eventListener = listener,
            )
            NativePlacement(
                state = state,
                listener = listener,
                format = if (small) NativeAdFormat.Small else NativeAdFormat.Medium,
            )
        }
    }
}

@Composable
internal fun NativePlacement(
    modifier: Modifier = Modifier,
    state: AdMobNativeAdState,
    listener: LoadListener,
    format: NativeAdFormat,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AdLabel()
        val error = listener.error
        when {
            error != null -> AdFailure(error = error, onRetry = { listener.retry { state.loadAd() } })
            listener.loading -> LoadingAd()
            else -> BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val gutter = ((maxWidth - MediaWidth.dp) / 2).coerceIn(0.dp, 16.dp)
                AdMobNative(
                    modifier = Modifier.padding(horizontal = gutter),
                    state = state,
                    adFormat = format,
                    contentPadding = PaddingValues(vertical = 12.dp),
                    colors = NativeAdDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = MaterialTheme.shapes.large,
                )
            }
        }
    }
}

@Composable
internal fun FullScreenNative() {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        // The template puts a full-width 16:9 media panel above a bottom-aligned action.
        // Bound its width on tablets, and never put the SDK view in a scrolling container.
        val textHeight = 320.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val maxAdWidth = (maxHeight - textHeight) * (16f / 9f)
        if (maxAdWidth < 280.dp) {
            Text(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                text = stringResource(R.string.too_short),
            )
            return@BoxWithConstraints
        }
        val listener = remember { LoadListener() }
        val state = rememberAdMobNativeAdState(
            adUnitId = TestIds.NATIVE,
            requestConfig = AdRequestConfig(),
            eventListener = listener,
        )
        val error = listener.error
        when {
            error != null -> Column(
                modifier = Modifier.widthIn(max = 440.dp).padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                PlacementArt(
                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.extraLarge),
                    format = Format.FullScreen,
                )
                AdFailure(error = error, onRetry = { listener.retry { state.loadAd() } })
            }
            listener.loading -> LoadingAd()
            else -> Column(
                modifier = Modifier.widthIn(max = maxAdWidth).fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AdLabel()
                AdMobNative(
                    modifier = Modifier.weight(1f),
                    state = state,
                    adFormat = NativeAdFormat.FullScreen,
                    contentPadding = PaddingValues(0.dp),
                )
            }
        }
    }
}
