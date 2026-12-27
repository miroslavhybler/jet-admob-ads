@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob.example.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jet.admob.AdMobAdsUtil.TestIds
import com.jet.admob.AdRequestConfig
import com.jet.admob.BannerAdSize
import com.jet.admob.NativeAdFormat
import com.jet.admob.annotations.JetAdMobAlpha
import com.jet.admob.example.Format
import com.jet.admob.example.PlacementArt
import com.jet.admob.example.R
import com.jet.admob.rememberAdMobBannerState
import com.jet.admob.rememberAdMobNativeAdState

@Composable
internal fun FeedExample(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.widthIn(max = 560.dp).fillMaxWidth()) {
        val width = maxWidth.value.toInt()
        // The state belongs to the feed. A recycled lazy item only reattaches the existing view.
        val bannerListener = remember { LoadListener() }
        val banner = if (width >= BannerAdSize.BANNER.width) {
            rememberAdMobBannerState(
                adUnitId = TestIds.FIXED_SIZE_BANNER,
                adSize = BannerAdSize.BANNER,
                requestConfig = AdRequestConfig(),
                eventListener = bannerListener,
            )
        } else null
        val nativeListener = remember { LoadListener() }
        val native = rememberAdMobNativeAdState(
            adUnitId = TestIds.NATIVE,
            requestConfig = AdRequestConfig(),
            eventListener = nativeListener,
        )
        val stories = stringArrayResource(R.array.stories)
        LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Text(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    text = stringResource(R.string.feed_tip),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            stories.forEachIndexed { index, story ->
                if (index == 3) {
                    item(key = "banner") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AdLabel()
                            if (banner != null) {
                                BannerPlacement(state = banner, listener = bannerListener)
                            } else {
                                WidthNotice(required = BannerAdSize.BANNER.width, available = width)
                            }
                        }
                    }
                }
                if (index == 7) {
                    item(key = "native") {
                        NativePlacement(
                            state = native,
                            listener = nativeListener,
                            format = if (width >= MediaWidth) NativeAdFormat.Medium else NativeAdFormat.Small,
                        )
                    }
                }
                item(key = index) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PlacementArt(
                            modifier = Modifier.size(width = 88.dp, height = 68.dp).clip(MaterialTheme.shapes.medium),
                            format = Format.entries[index % Format.entries.size],
                            showDevice = false,
                        )
                        Column {
                            Text(text = story, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(R.string.read_time, 3 + index % 5),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
