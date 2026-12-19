package com.jet.admob.example.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.jet.admob.example.JetAdMobAdsTheme
import com.jet.admob.example.LazyColumnScreen
import com.jet.admob.example.R
import com.jet.admob.example.Route


/**
 * @author Miroslav Hýbler <br>
 * created on 07.01.2026
 */
@Composable
fun HomeScreen(
    onNavigate: (Route) -> Unit,
) {
    val presets = stringResource(R.string.native_presets)
    LazyColumnScreen(
        title = stringResource(R.string.ad_examples),
    ) {
        buttonItem(text = presets, onClick = { onNavigate(Route.NativeAds) })

        buttonItem(
            text = "Fixed size Banners",
            onClick = {
                onNavigate(Route.Banners)
            },
        )

        buttonItem(
            text = "Adaptive size Banners",
            onClick = {
                onNavigate(Route.AdaptiveBanners)
            },
        )

        buttonItem(
            text = "Interstitial Ad",
            onClick = {
                onNavigate(Route.InterstitialAd)
            },
        )

        buttonItem(
            text = "Native fullscreen Ad",
            onClick = {
                onNavigate(Route.NativeAdFullScreen)
            },
        )

        buttonItem(
            text = "Ads in Content",
            onClick = {
                onNavigate(Route.AdsInContent)
            },
        )

        buttonItem(
            text = "Rewarded Ad",
            onClick = {
                onNavigate(Route.Rewarded)
            },
        )

        item {
            Card(
                onClick = { onNavigate(Route.CustomNativeAd) },
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = MaterialTheme.shapes.large,
            ) {
                Row(
                    modifier = Modifier.padding(all = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = com.jet.admob.R.drawable.jet_admob_sample_trail),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(shape = MaterialTheme.shapes.medium),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(space = 4.dp)) {
                        Text(
                            text = stringResource(id = R.string.custom_native_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(id = R.string.custom_native_summary),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }

    }
}


private fun LazyListScope.buttonItem(
    onClick: () -> Unit,
    text: String,
) {
    item {
        FilledTonalButton(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .heightIn(min = 64.dp),
            onClick = onClick,
        ) {
            Text(text = text, textAlign = TextAlign.Center)
        }
    }
}


@Composable
@PreviewLightDark
private fun HomeScreenPreview() {
    JetAdMobAdsTheme() {
        HomeScreen(
            onNavigate = {},
        )
    }
}
