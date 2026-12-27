package com.jet.admob.example

import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal enum class Format(
    @param:StringRes val title: Int,
    @param:StringRes val summary: Int,
    vararg variants: Example,
) : NavKey {
    Fixed(
        R.string.fixed_title, R.string.fixed_summary,
        Example.Standard, Example.Large, Example.Rectangle, Example.FullBanner,
        Example.Leaderboard, Example.Skyscraper,
    ),
    Adaptive(
        R.string.adaptive_title, R.string.adaptive_summary,
        Example.Anchored, Example.Portrait, Example.Landscape, Example.Inline,
    ),
    Native(
        R.string.native_title, R.string.native_summary,
        Example.NativeMedium, Example.NativeSmall, Example.NativeVideo,
    ),
    FullScreen(R.string.fullscreen_title, R.string.fullscreen_summary, Example.NativeFullScreen),
    Interstitial(R.string.interstitial_title, R.string.interstitial_summary, Example.Interstitial),
    Rewarded(R.string.rewarded_title, R.string.rewarded_summary, Example.Rewarded),
    Feed(R.string.feed_title, R.string.feed_summary, Example.Feed);

    val examples = variants.toList()
}

internal enum class Example(
    @param:StringRes val title: Int,
    @param:StringRes val guidance: Int,
) {
    Standard(R.string.standard, R.string.standard_tip),
    Large(R.string.large, R.string.large_tip),
    Rectangle(R.string.rectangle, R.string.rectangle_tip),
    FullBanner(R.string.full_banner, R.string.full_banner_tip),
    Leaderboard(R.string.leaderboard, R.string.leaderboard_tip),
    Skyscraper(R.string.skyscraper, R.string.skyscraper_tip),
    Anchored(R.string.anchored, R.string.anchored_tip),
    Portrait(R.string.portrait, R.string.portrait_tip),
    Landscape(R.string.landscape, R.string.landscape_tip),
    Inline(R.string.inline_banner, R.string.inline_tip),
    NativeSmall(R.string.small, R.string.small_tip),
    NativeMedium(R.string.medium, R.string.medium_tip),
    NativeVideo(R.string.video, R.string.video_tip),
    NativeFullScreen(R.string.fullscreen_title, R.string.fullscreen_summary),
    Interstitial(R.string.interstitial_title, R.string.interstitial_tip),
    Rewarded(R.string.rewarded_title, R.string.rewarded_tip),
    Feed(R.string.feed_title, R.string.feed_tip),
}
