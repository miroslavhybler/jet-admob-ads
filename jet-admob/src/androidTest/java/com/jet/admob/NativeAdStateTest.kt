@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import com.jet.admob.annotations.JetAdMobAlpha
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import java.lang.reflect.Proxy

class NativeAdStateTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun failureRecomposesAndRetryClearsTheErrorWithoutStartingDuplicateRequests() {
        val requests = mutableListOf<NativeAdLoaderCallback>()
        val id = AdMobAdsUtil.TestIds.NATIVE
        val state = AdMobNativeAdState(
            context = compose.activity,
            adUnitId = id,
            loadAdRequest = { NativeAdRequest.Builder(id, listOf(NativeAd.NativeAdType.NATIVE)).build() },
            adListener = null,
            load = { _, callback -> requests.add(callback) },
        )
        compose.setContent {
            Text(when (state.adStatus) {
                AdStatus.Loading -> "Loading"
                AdStatus.Failed -> "Retry"
                else -> "Loaded"
            })
        }
        val error = LoadAdError(LoadAdError.ErrorCode.NO_FILL, "No fill", null)
        compose.runOnIdle {
            state.loadAd()
            state.loadAd()
            requests.single().onAdFailedToLoad(error)
            assertSame(error, state.adError)
        }
        compose.onNodeWithText("Retry").assertIsDisplayed()
        compose.runOnIdle {
            state.loadAd()
            state.loadAd()
            assertNull(state.adError)
            assertEquals(2, requests.size)
        }
        compose.onNodeWithText("Loading").assertIsDisplayed()

        var destructions = 0
        val ad = Proxy.newProxyInstance(
            NativeAd::class.java.classLoader,
            arrayOf(NativeAd::class.java),
        ) { proxy, method, args ->
            when (method.name) {
                "equals" -> proxy === args?.first()
                "hashCode" -> System.identityHashCode(proxy)
                "destroy" -> destructions++
                else -> null
            }
        } as NativeAd
        compose.runOnIdle { requests.last().onNativeAdLoaded(ad) }
        compose.onNodeWithText("Loaded").assertIsDisplayed()
        compose.runOnIdle {
            state.loadAd()
            assertEquals(2, requests.size)
            state.destroy()
            state.destroy()
            assertEquals(1, destructions)
        }
    }
}
