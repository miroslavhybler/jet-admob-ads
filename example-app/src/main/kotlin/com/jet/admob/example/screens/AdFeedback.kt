package com.jet.admob.example.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jet.admob.AdErrorInfo
import com.jet.admob.AdEventListener
import com.jet.admob.example.R

/** Banner and native states report loading results through the same library listener. */
internal class LoadListener : AdEventListener() {
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf<AdErrorInfo?>(null)
        private set

    override fun onAdLoaded() {
        loading = false
        error = null
    }

    override fun onAdFailedToLoad(error: AdErrorInfo) {
        loading = false
        this.error = error
    }

    fun retry(load: () -> Unit) {
        if (error == null) return
        error = null
        loading = true
        load()
    }
}

@Composable
internal fun LoadingAd(modifier: Modifier = Modifier, label: String = stringResource(R.string.loading)) {
    Row(
        modifier = modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun AdFailure(
    modifier: Modifier = Modifier,
    error: AdErrorInfo,
    loadFailure: Boolean = true,
    onRetry: () -> Unit,
) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            text = when {
                loadFailure && error.code == 0 -> stringResource(R.string.internal_error)
                loadFailure && error.code == 2 -> stringResource(R.string.network_error)
                loadFailure && error.code == 3 -> stringResource(R.string.no_fill)
                else -> stringResource(R.string.ad_failed, error.code)
            },
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        FilledTonalButton(onClick = onRetry) {
            Text(text = stringResource(R.string.retry))
        }
    }
}

@Composable
internal fun AdLabel(modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text = stringResource(R.string.test_ad),
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelLarge,
    )
}

@Composable
internal fun WidthNotice(modifier: Modifier = Modifier, required: Int, available: Int) {
    Text(
        modifier = modifier.padding(16.dp),
        text = stringResource(R.string.too_wide, required, available),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
}
