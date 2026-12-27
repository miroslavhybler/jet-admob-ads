@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob.example.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jet.admob.AdErrorInfo
import com.jet.admob.AdMobAdsUtil.TestIds
import com.jet.admob.AdPresentationState
import com.jet.admob.AdStatus
import com.jet.admob.annotations.JetAdMobAlpha
import com.jet.admob.example.Format
import com.jet.admob.example.PlacementArt
import com.jet.admob.example.R
import com.jet.admob.rememberAdMobInterstitialAdState
import com.jet.admob.rememberAdMobRewardedAdState

@Composable
internal fun InterstitialExample(modifier: Modifier = Modifier) {
    var attempt by remember { mutableIntStateOf(0) }
    var dismissed by rememberSaveable { mutableStateOf(false) }
    val state = key(attempt) {
        rememberAdMobInterstitialAdState(adUnitId = TestIds.INTERSTITIAL)
    }
    val presentation = state.presentationState
    FullScreenDemo(
        modifier = modifier,
        format = Format.Interstitial,
        status = when {
            presentation == AdPresentationState.Showed -> AdStatus.Shown
            state.isAdLoaded -> AdStatus.Loaded
            else -> AdStatus.Loading
        },
        error = (presentation as? AdPresentationState.FailedToShow)?.errorInfo ?: state.errorInfo,
        loadFailure = state.errorInfo != null,
        dismissed = dismissed,
        onShow = {
            dismissed = false
            state.show(onAdDismissed = { dismissed = true })
        },
        onRetry = { attempt++ },
    )
}

@Composable
internal fun RewardedExample(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var points by rememberSaveable { mutableIntStateOf(0) }
    val state = rememberAdMobRewardedAdState(
        adUnitId = TestIds.REWARDED_ADS,
        onUserEarnedReward = { points++ },
    )
    val status by state.adStatus.collectAsState()
    val error by state.errorInfo.collectAsState()
    FullScreenDemo(
        modifier = modifier,
        format = Format.Rewarded,
        status = status,
        error = error,
        // Rewarded reports both load and presentation failures through the same flow.
        loadFailure = false,
        points = points,
        onShow = { state.show(context = context) },
        onRetry = { state.load(context = context) },
    )
}

@Composable
private fun FullScreenDemo(
    modifier: Modifier = Modifier,
    format: Format,
    status: AdStatus,
    error: AdErrorInfo?,
    loadFailure: Boolean,
    dismissed: Boolean = false,
    points: Int? = null,
    onShow: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(
        modifier = modifier.widthIn(max = 520.dp).padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        PlacementArt(
            modifier = Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.extraLarge),
            format = format,
        )
        Text(
            text = stringResource(format.examples.first().guidance),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
        )
        if (points != null) {
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = points.toString(), style = MaterialTheme.typography.displaySmall)
                Text(text = stringResource(R.string.points), style = MaterialTheme.typography.labelLarge)
            }
        }
        when {
            error != null -> AdFailure(error = error, loadFailure = loadFailure, onRetry = onRetry)
            status == AdStatus.Loaded -> {
                Button(onClick = onShow) {
                    Text(text = stringResource(if (points == null) R.string.show_interstitial else R.string.show_rewarded))
                }
                Text(
                    text = stringResource(if (dismissed) R.string.next_ready else R.string.ready),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            status == AdStatus.Shown -> Text(text = stringResource(R.string.showing))
            else -> LoadingAd(label = stringResource(if (dismissed) R.string.dismissed else R.string.loading))
        }
    }
}
