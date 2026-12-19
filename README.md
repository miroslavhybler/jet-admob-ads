# jet-admob-ads

Use the Google Mobile Ads Next-Gen SDK in Jetpack Compose. Choose a built-in native ad format or
arrange the headline, media, icon and call to action in your own Compose layout.

> [!WARNING]
> Some APIs are experimental and may change. Before shipping an ad layout, test it on a device and
> review [Google’s native ad requirements](https://support.google.com/admob/answer/6329638?hl=en).

## Prerequisites

Use `minSdk` 24 or higher and `compileSdk` 37 or higher. Enable Jetpack Compose in your app
and include Compose UI and Material 3. The library uses Compose as a compile-only dependency.

If you're new to AdMob, start with Google's Android guides.

- [GMA Next-Gen SDK for Android](https://developers.google.com/admob/android/next-gen/quick-start)
- [Banner Ads](https://developers.google.com/admob/android/next-gen/banner)
- [Native Ads](https://developers.google.com/admob/android/next-gen/native)

## Installation

1.  Add JitPack alongside Google and Maven Central in `settings.gradle.kts`.

    ```kotlin
    dependencyResolutionManagement {
        repositories {
            google()
            mavenCentral()
            maven(url = "https://jitpack.io")
        }
    }
    ```

2.  Add the library and Compose dependencies to your app's `build.gradle.kts`.

    ```kotlin
    dependencies {
        implementation("com.github.miroslavhybler:jet-admob-ads:2.0.0-beta01")
        implementation(platform("androidx.compose:compose-bom:2026.09.00"))
        implementation("androidx.compose.ui:ui")
        implementation("androidx.compose.material3:material3")
        implementation("androidx.compose.ui:ui-tooling-preview")
        debugImplementation("androidx.compose.ui:ui-tooling")
    }
    ```

## Initialization

Initialize the Next-Gen SDK once on a worker thread before creating any ad state.
Pass your AdMob application ID to `InitializationConfig.Builder`. Offline previews skip this step.

```kotlin
var adsReady by mutableStateOf(false)

lifecycleScope.launch(Dispatchers.IO) {
    MobileAds.initialize(
        applicationContext,
        InitializationConfig.Builder("YOUR_ADMOB_APP_ID").build(),
    )

    withContext(Dispatchers.Main) {
        adsReady = true
    }
}
```

Only create `rememberAdMob…State` objects after `adsReady` becomes `true`. If your app uses
mediation, wait for the `MobileAds.initialize` completion callback so adapters are ready too.
Configure consent and request-level privacy options before initialization because the SDK or a
mediation adapter can preload ads during initialization.

If you use the User Messaging Platform SDK, keep the AdMob application ID metadata in your
manifest as required by UMP. Mediation adapters can also pull the legacy SDK transitively; exclude
the `play-services-ads` and `play-services-ads-lite` modules from those integrations.

## Usage

### Banner Ad

Create a banner state with `rememberAdMobBannerState`, then pass it to `AdMobBanner`:

```kotlin
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize

val bannerState = rememberAdMobBannerState(
    adUnitId = "YOUR_AD_UNIT_ID",
    adSize = AdSize.BANNER,
)

AdMobBanner(
    state = bannerState,
    preOccupySpace = true,
)
```

### Native Ad

Create a native ad state with `rememberAdMobNativeAdState`, then pass it to `AdMobNative`.
You can choose from different formats and customize the colors and shapes to match your app's theme.

```kotlin
val nativeAdState = rememberAdMobNativeAdState(
    adUnitId = "YOUR_AD_UNIT_ID",
)

AdMobNative(
    state = nativeAdState,
    adFormat = NativeAdFormat.Medium,
    shape = RoundedCornerShape(12.dp),
    colors = NativeAdColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        buttonColor = MaterialTheme.colorScheme.primary,
        buttonTextColor = MaterialTheme.colorScheme.onPrimary
    )
)
```

### Custom native ad layouts

Use `AdMobNativeLayout` to arrange ad assets with Compose. Each slot, such as `Headline()`
or `Media()`, registers its view with the SDK. Call `Headline()` for the default style
or pass a trailing lambda to render the headline with your own typography.

This example puts the icon beside a custom headline and the call to action below the media.
Both the live ad and the Android Studio preview use the same `ArticleAdContent` layout.

```kotlin
@file:OptIn(JetAdMobAlpha::class)

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jet.admob.AdMobNativeLayout
import com.jet.admob.AdMobNativeLayoutPreview
import com.jet.admob.Body
import com.jet.admob.CallToAction
import com.jet.admob.Icon
import com.jet.admob.NativeAdLayoutScope
import com.jet.admob.NativeAdSample
import com.jet.admob.annotations.JetAdMobAlpha
import com.jet.admob.rememberAdMobNativeAdState

@Composable
fun ArticleAd(adUnitId: String, modifier: Modifier = Modifier) {
    val state = rememberAdMobNativeAdState(adUnitId = adUnitId)
    AdMobNativeLayout(state = state, modifier = modifier) {
        ArticleAdContent()
    }
}

@Composable
private fun NativeAdLayoutScope.ArticleAdContent() {
    Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Leave the top-right corner clear for AdChoices.
        AdAttribution(modifier = Modifier.absolutePadding(right = 28.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon()
            Headline { title ->
                Text(text = title, style = MaterialTheme.typography.titleLarge)
            }
        }
        Media()
        Body()
        CallToAction()
    }
}

@Preview(widthDp = 360, showBackground = true)
@Composable
private fun ArticleAdPreview() {
    AdMobNativeLayoutPreview(sample = NativeAdSample.LongText) {
        ArticleAdContent()
    }
}
```

After [SDK initialization](#initialization), call `ArticleAd(adUnitId = com.jet.admob.AdMobAdsUtil.TestIds.NATIVE)`
to load a test ad. Use your own native ad unit ID in production.

The preview uses sample assets and makes no ad request. Try `NativeAdSample.Minimal` to see
how the layout handles missing assets, or set `showSlotNames = true` to identify each slot.
`NativeAdSample.Video` shows a static poster. Check playback and AdChoices on a device with a test ad.

**Layout requirements**

- Include exactly one `AdAttribution()` and one slot each for `Headline()`, `Icon()` and
  `CallToAction()`. These slots skip assets the ad doesn't supply.
- Include `Media()` for video ads and give it at least 120 × 120 dp. Keep the top-right corner
  clear for the default AdChoices overlay.
- Let the [SDK handle clicks](https://developers.google.com/admob/android/next-gen/native/advanced).
  Keep click and gesture handlers off the ad and its assets. Use `NativeAdActionButton` to
  style the call to action without adding a click handler.
- For custom requests, use `NativeAd.NativeAdType.NATIVE` and keep SDK image downloads enabled
  so the icon slot receives a drawable.

**Loading and errors**

`rememberAdMobNativeAdState` starts the request automatically. If `state.adStatus` is
`AdStatus.Failed`, inspect `state.adError` and call `state.loadAd()` to retry.
If the ad loads but the layout is invalid, the library hides it. Pass `onLayoutError` to
`AdMobNativeLayout` to see the reason. You can reuse the loaded ad after correcting the layout.

For more layouts, see the [media-first](example-app/src/main/kotlin/com/jet/admob/example/recipes/MediaFirstNativeAd.kt),
[compact](example-app/src/main/kotlin/com/jet/admob/example/recipes/CompactNativeAd.kt) and
[editorial](example-app/src/main/kotlin/com/jet/admob/example/recipes/EditorialNativeAd.kt) examples.

### Ads in Lazy Lists

When placing ads inside `LazyColumn` or `LazyRow`, hoist the ad state outside the lazy item.
This keeps the loaded ad alive when Compose temporarily disposes off-screen list items.

```kotlin
val bannerState = rememberAdMobBannerState(
    adUnitId = "YOUR_BANNER_AD_UNIT_ID",
    adSize = AdMobBannerState.BANNER,
)
val nativeAdState = rememberAdMobNativeAdState(
    adUnitId = "YOUR_NATIVE_AD_UNIT_ID",
)

LazyColumn {
    items(contentItems) { item ->
        Text(text = item.title)
    }

    item(key = "banner-ad") {
        AdMobBanner(
            state = bannerState,
            preOccupySpace = true,
        )
    }

    items(moreContentItems) { item ->
        Text(text = item.title)
    }

    item(key = "native-ad") {
        AdMobNative(
            state = nativeAdState,
            adFormat = NativeAdFormat.Medium,
        )
    }
}
```

Both `rememberAdMobBannerState` and `rememberAdMobNativeAdState` also accept optional
`loadAdRequest` and `adListener` parameters for custom targeting and event observation. Banner
customization uses `BannerAdRequest`, native customization uses `NativeAdRequest`, and events are
reported through `AdMobAdListener`.

For more advanced usage and customization options, please refer to the source code and the example app included in this project.
