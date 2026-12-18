@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob.example.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.jet.admob.AdMobAdsUtil
import com.jet.admob.AdMobNative
import com.jet.admob.AdMobNativeAdState
import com.jet.admob.AdStatus
import com.jet.admob.NativeAdFormat
import com.jet.admob.annotations.JetAdMobAlpha
import com.jet.admob.example.JetAdMobAdsTheme
import com.jet.admob.example.LazyColumnScreen
import com.jet.admob.example.R
import com.jet.admob.rememberAdMobNativeAdState

@Composable
fun NativeAdsScreen() {
    val small = rememberAdMobNativeAdState(adUnitId = AdMobAdsUtil.TestIds.NATIVE)
    val medium = rememberAdMobNativeAdState(adUnitId = AdMobAdsUtil.TestIds.NATIVE)
    LazyColumnScreen(title = stringResource(R.string.native_presets)) {
        item { Preset(R.string.native_small, small, NativeAdFormat.Small) }
        item { Preset(R.string.native_medium, medium, NativeAdFormat.Medium) }
    }
}

@Composable
private fun Preset(@StringRes title: Int, state: AdMobNativeAdState, format: NativeAdFormat) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = stringResource(title), style = MaterialTheme.typography.titleMedium)
        NativeRequestFeedback(state)
        AdMobNative(state = state, adFormat = format)
    }
}

@Composable
internal fun NativeRequestFeedback(state: AdMobNativeAdState) {
    val status = state.adStatus
    if (status == AdStatus.Loaded) return
    val message = when {
        status == AdStatus.Loading -> R.string.native_loading
        else -> when (state.adError?.code) {
            LoadAdError.ErrorCode.NO_FILL -> R.string.native_no_fill
            LoadAdError.ErrorCode.NETWORK_ERROR -> R.string.native_offline
            LoadAdError.ErrorCode.TIMEOUT -> R.string.native_timeout
            else -> R.string.native_load_error
        }
    }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(message),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyMedium,
        )
        if (status == AdStatus.Failed) {
            TextButton(onClick = { state.loadAd() }) { Text(stringResource(R.string.native_retry)) }
        }
    }
    if (status == AdStatus.Loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
}

@PreviewLightDark
@Composable
private fun NativeAdsPreview() {
    JetAdMobAdsTheme { NativeAdsScreen() }
}
