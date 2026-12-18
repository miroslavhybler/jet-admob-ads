package com.jet.admob.example

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.jet.admob.example.screens.AdsInContentExampleScreen
import com.jet.admob.example.screens.AdaptiveBannersScreen
import com.jet.admob.example.screens.BannersScreen
import com.jet.admob.example.screens.CustomNativeAdScreen
import com.jet.admob.example.screens.HomeScreen
import com.jet.admob.example.screens.InterstitialAdScreen
import com.jet.admob.example.screens.NativeAdFullScreenScreen
import com.jet.admob.example.screens.NativeAdsScreen
import com.jet.admob.example.screens.RewardedScreen
import kotlinx.serialization.Serializable


/**
 * @author Miroslav Hýbler <br>
 * created on 07.01.2026
 */
@Composable
fun MainNavDisplay() {
    val backStack = rememberNavBackStack(Route.Home)
    NavDisplay(
        backStack = backStack,
        entryProvider = entryProvider(
            builder = {
                entry<Route.Home> {
                    HomeScreen(
                        onNavigate = { route ->
                            backStack += route
                        }
                    )
                }

                entry<Route.Banners> {
                    WithMobileAds { BannersScreen() }
                }

                entry<Route.AdaptiveBanners> {
                    WithMobileAds { AdaptiveBannersScreen() }
                }

                entry<Route.InterstitialAd> {
                    WithMobileAds { InterstitialAdScreen() }
                }

                entry<Route.CustomNativeAd> {
                    CustomNativeAdScreen(
                        onBack = {
                            if (backStack.lastOrNull() == Route.CustomNativeAd) backStack.removeLastOrNull()
                        },
                    )
                }
                entry<Route.NativeAds> {
                    WithMobileAds { NativeAdsScreen() }
                }
                entry<Route.NativeAdFullScreen> {
                    WithMobileAds { NativeAdFullScreenScreen() }
                }
                entry<Route.AdsInContent> {
                    WithMobileAds { AdsInContentExampleScreen() }
                }
                entry<Route.Rewarded> {
                    WithMobileAds { RewardedScreen() }
                }
            }
        )
    )
}


@Serializable
sealed class Route : NavKey {

    @Serializable
    object Home : Route()

    @Serializable
    object Banners : Route()

    @Serializable
    object AdaptiveBanners : Route()

    @Serializable
    object InterstitialAd : Route()

    @Serializable
    object NativeAds : Route()

    @Serializable
    object CustomNativeAd : Route()

    @Serializable
    object NativeAdFullScreen : Route()

    @Serializable
    object AdsInContent : Route()

    @Serializable
    object Rewarded : Route()
}
