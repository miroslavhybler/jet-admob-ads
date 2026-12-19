# jet-admob-ads

Use the Google Mobile Ads Next-Gen SDK in Jetpack Compose. Choose a built-in native ad format or
arrange the headline, media, icon and call to action in your own Compose layout.

> [!WARNING]
> The API is in alpha and can change. Before shipping an ad layout, test it on a device and
> review [Google’s native ad requirements](https://support.google.com/admob/answer/6329638?hl=en).

## Prerequisites

Before using this library, you should have a basic understanding of how to work with Google AdMob in Android applications. Please review the official documentation:

- [GMA Next-Gen SDK for Android](https://developers.google.com/admob/android/next-gen/quick-start)
- [Banner Ads](https://developers.google.com/admob/android/next-gen/banner)
- [Native Ads](https://developers.google.com/admob/android/next-gen/native)

This checkout uses `minSdk = 24` and requires `compileSdk = 37` or higher.
Enable Compose in the consuming app. The library treats Compose as a compile-only dependency,
so your app supplies Compose UI and Material 3.

## Installation

1.  Add the JitPack repository to your `settings.gradle.kts` file:

    ```kotlin
    dependencyResolutionManagement {
        repositories {
            maven(url = "https://jitpack.io")
        }
    }
    ```

2.  Add the library and Compose dependencies to your app's `build.gradle.kts`.

    ```kotlin
    dependencies {
        implementation("com.github.miroslavhybler:jet-admob-ads:2.0.0-alpha02")
        implementation(platform("androidx.compose:compose-bom:2026.09.00"))
        implementation("androidx.compose.ui:ui")
        implementation("androidx.compose.material3:material3")
        implementation("androidx.compose.ui:ui-tooling-preview")
        debugImplementation("androidx.compose.ui:ui-tooling")
    }
    ```

## Initialization

Initialize the Next-Gen SDK once on a worker thread before creating any ad state.
The [example app](example-app/src/main/kotlin/com/jet/admob/example/WithMobileAds.kt) waits until you open a demo
that needs ads or explicitly request a test ad. It skips initialization in offline previews.
The application ID is supplied programmatically instead of through the legacy manifest metadata:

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

The custom builder and preview APIs are available in this checkout and are absent from
`2.0.0-alpha02`. To try them, use the local `jet-admob` module with
`implementation(project(":jet-admob"))` as in the [example app](example-app/build.gradle.kts).

Copy [MediaFirstNativeAd.kt](example-app/src/main/kotlin/com/jet/admob/example/recipes/MediaFirstNativeAd.kt)
into your app and adjust the package and imports if needed. The layout lives in
`MediaFirstNativeContent()`. Both the offline preview and the SDK-backed `MediaFirstNativeAd`
use that same function. The preview needs neither an ad state nor SDK initialization.

```kotlin
@file:OptIn(JetAdMobAlpha::class)

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.jet.admob.AdMobAdsUtil
import com.jet.admob.AdMobNativeLayoutPreview
import com.jet.admob.AdStatus
import com.jet.admob.NativeAdSample
import com.jet.admob.annotations.JetAdMobAlpha
import com.jet.admob.example.recipes.MediaFirstNativeAd
import com.jet.admob.example.recipes.MediaFirstNativeContent
import com.jet.admob.rememberAdMobNativeAdState

@Preview
@Composable
private fun ArticleAdPreview() {
    AdMobNativeLayoutPreview(sample = NativeAdSample.LongText) {
        MediaFirstNativeContent()
    }
}

// Call after SDK initialization. Use a demo unit during development.
@Composable
fun ArticleAd() {
    val state = rememberAdMobNativeAdState(adUnitId = AdMobAdsUtil.TestIds.NATIVE)
    when (state.adStatus) {
        AdStatus.Loading -> LinearProgressIndicator()
        AdStatus.Failed -> TextButton(onClick = { state.loadAd() }) { Text("Retry") }
        else -> MediaFirstNativeAd(state)
    }
}
```

The [custom example](example-app/src/main/kotlin/com/jet/admob/example/screens/CustomNativeAdScreen.kt)
shows how to switch layouts and handle layout errors. Its
[request feedback](example-app/src/main/kotlin/com/jet/admob/example/screens/NativeAdsScreen.kt)
uses `state.adError` to distinguish a connection failure from a no-fill response.
Use your own ad unit ID in production.

When adapting a recipe, keep these details in mind.

- Use one `AdAttribution()` and include `Headline()`, `Icon()`, `Media()` and `CallToAction()`.
  Text and icon slots skip unavailable assets. Pass a trailing lambda to customize a slot's content.
- For custom requests, use `NativeAd.NativeAdType.NATIVE` and keep SDK image downloads enabled.
  The builder needs a drawable to display a supplied icon.
- The default media area fits the image and keeps at least 120 dp of height when space allows.
  Leave at least 120 × 120 dp for video and keep the SDK's AdChoices corner clear.
- Use `NativeAdActionButton` to style a call to action. Leave clicks to the
  [Next-Gen SDK](https://developers.google.com/admob/android/next-gen/native/advanced).
  Avoid click handlers on the ad, its children and overlays.
- A failed request exposes `AdStatus.Failed`. A loaded ad with an invalid layout is hidden before
  binding. Use `AdMobNativeLayout(state, onLayoutError = { ... }) { ... }` to handle the
  diagnostic. Fixing the layout lets you reuse the loaded state.
- The preview uses fictional assets. Verify playback, AdChoices and interaction handling on a
  device with a test ad.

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
