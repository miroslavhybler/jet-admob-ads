package com.jet.admob.example

/** Copyable composable bodies. All requests use Google's demo ad units. */
internal fun Example.kotlinSnippet(): String = when (this) {
    Example.Standard -> fixedBanner(size = "BANNER")
    Example.Large -> fixedBanner(size = "LARGE_BANNER")
    Example.Rectangle -> fixedBanner(size = "MEDIUM_RECTANGLE")
    Example.FullBanner -> fixedBanner(size = "FULL_BANNER")
    Example.Leaderboard -> fixedBanner(size = "LEADERBOARD")
    Example.Skyscraper -> fixedBanner(size = "WIDE_SKYSCRAPER")
    Example.Anchored -> adaptiveBanner(method = "getLargeAnchoredAdaptiveBannerAdSize")
    Example.Portrait -> adaptiveBanner(method = "getLargePortraitAnchoredAdaptiveBannerAdSize")
    Example.Landscape -> adaptiveBanner(method = "getLargeLandscapeAnchoredAdaptiveBannerAdSize")
    Example.Inline -> adaptiveBanner(method = "getInlineAdaptiveBannerAdSize", inline = true)
    Example.NativeSmall -> nativeAd(format = "Small")
    Example.NativeMedium -> nativeAd(format = "Medium")
    Example.NativeVideo -> nativeAd(format = "Medium", testId = "NATIVE_VIDEO")
    Example.NativeFullScreen -> """
        // Use a tall portrait screen with a Back action.
        // Leave room for 16:9 media above the button.
        val state = rememberAdMobNativeAdState(
            adUnitId = AdMobAdsUtil.TestIds.NATIVE,
        )
        Column(
            modifier = Modifier.fillMaxSize()
                .safeDrawingPadding(),
        ) {
            Text(text = "Ad")
            AdMobNative(
                modifier = Modifier.weight(1f),
                state = state,
                adFormat = NativeAdFormat.FullScreen,
                contentPadding = PaddingValues(0.dp),
            )
        }
    """.trimIndent()
    Example.Interstitial -> """
        val state = rememberAdMobInterstitialAdState(
            adUnitId = AdMobAdsUtil.TestIds.INTERSTITIAL,
        )
        Button(
            enabled = state.isAdLoaded &&
                state.presentationState != AdPresentationState.Showed,
            onClick = { state.show() },
        ) {
            Text(text = "Show interstitial")
        }
    """.trimIndent()
    Example.Rewarded -> """
        val context = LocalContext.current
        var points by rememberSaveable { mutableIntStateOf(0) }
        val state = rememberAdMobRewardedAdState(
            adUnitId = AdMobAdsUtil.TestIds.REWARDED_ADS,
            onUserEarnedReward = { points++ },
        )
        val status by state.adStatus.collectAsState()
        Column {
            Text(text = "Points: ${'$'}points")
            Button(
                enabled = status == AdStatus.Loaded,
                onClick = { state.show(context = context) },
            ) {
                Text(text = "Watch an ad for one point")
            }
        }
    """.trimIndent()
    Example.Feed -> """
        // Allow 320 dp or more for both placements.
        // Keep both states alive when items scroll away.
        val banner = rememberAdMobBannerState(
            adUnitId = AdMobAdsUtil.TestIds.FIXED_SIZE_BANNER,
            adSize = BannerAdSize.BANNER,
        )
        val native = rememberAdMobNativeAdState(
            adUnitId = AdMobAdsUtil.TestIds.NATIVE,
        )
        LazyColumn {
            items(count = 8) { Text(text = "Story ${'$'}{it + 1}") }
            item(key = "banner") {
                AdMobBanner(state = banner, preOccupySpace = true)
            }
            items(count = 8) { Text(text = "Story ${'$'}{it + 9}") }
            item(key = "native") {
                Text(text = "Ad")
                AdMobNative(
                    state = native,
                    adFormat = NativeAdFormat.Medium,
                    contentPadding = PaddingValues(vertical = 12.dp),
                )
            }
            items(count = 8) { Text(text = "Story ${'$'}{it + 17}") }
        }
    """.trimIndent()
}

private fun fixedBanner(size: String): String = """
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val size = BannerAdSize.$size
        if (maxWidth >= size.width.dp) {
            val state = rememberAdMobBannerState(
                adUnitId = AdMobAdsUtil.TestIds.FIXED_SIZE_BANNER,
                adSize = size,
            )
            AdMobBanner(
                state = state,
                preOccupySpace = true,
            )
        }
    }
""".trimIndent()

private fun adaptiveBanner(method: String, inline: Boolean = false): String {
    val argument = if (inline) "maxHeight = 128" else "context = LocalContext.current"
    return """
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val size = BannerAdSize
                .$method(
                    width = maxWidth.value.toInt(),
                    $argument,
                )
            val state = rememberAdMobBannerState(
                adUnitId = AdMobAdsUtil.TestIds.ADAPTIVE_BANNER,
                adSize = size,
            )
            key(state) {
                AdMobBanner(
                    state = state,
                    preOccupySpace = ${!inline},
                )
            }
        }
    """.trimIndent()
}

private fun nativeAd(format: String, testId: String = "NATIVE"): String = """
    val state = rememberAdMobNativeAdState(
        adUnitId = AdMobAdsUtil.TestIds.$testId,
    )
    ${if (format == "Medium") "// Allow 312 dp or more for the media panel." else "// The small layout omits the media panel."}
    Column {
        Text(text = "Ad")
        AdMobNative(
            state = state,
            adFormat = NativeAdFormat.$format,
            contentPadding = PaddingValues(vertical = 12.dp),
        )
    }
""".trimIndent()
