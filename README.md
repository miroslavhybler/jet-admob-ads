# jet-admob-ads

Use the Google Mobile Ads Next-Gen SDK in Jetpack Compose. Choose a built-in native ad format or
arrange the headline, media, icon and call to action in your own Compose layout.

> [!WARNING]
> The API is in alpha and can change. Before shipping an ad layout, test it on a device and
> review [Google’s native ad requirements](https://support.google.com/admob/answer/6329638?hl=en).

## Try the custom native ad example

Run `./gradlew :example-app:installDebug` with an Android device or emulator connected.
Open **Ad examples → Custom native ad**. Preview works offline and needs no AdMob account.

| Layout | When to use it |
| --- | --- |
| [Media first](example-app/src/main/kotlin/com/jet/admob/example/recipes/MediaFirstNativeAd.kt) | A full-width image or video with a headline, description and action below. |
| [Compact](example-app/src/main/kotlin/com/jet/admob/example/recipes/CompactNativeAd.kt) | A shorter feed card that stacks on narrow screens or with larger text. |
| [Editorial](example-app/src/main/kotlin/com/jet/admob/example/recipes/EditorialNativeAd.kt) | A prominent headline and body with custom typography and a styled action. |

1. Pick a layout and try **Fewer assets**, **Long text** or **Video**. Video uses a static poster in Preview.
2. Turn on **Show slot names** to match the visible elements to the Compose functions.
3. Open **Code → Copy code** for the complete Kotlin file, including its imports.
4. To check a real SDK response, select **Test ad**, choose **Standard** or **Video**, then **Load test ad**.
   The example uses [Google’s demo units](https://developers.google.com/admob/android/next-gen/test-ads).
   If the request fails, the labeled offline sample stays visible and you can retry.

**Native ad presets** opens the separate Small and Medium examples.

## Prerequisites

Before using this library, you should have a basic understanding of how to work with Google AdMob in Android applications. Please review the official documentation:

- [GMA Next-Gen SDK for Android](https://developers.google.com/admob/android/next-gen/quick-start)
- [Banner Ads](https://developers.google.com/admob/android/next-gen/banner)
- [Native Ads](https://developers.google.com/admob/android/next-gen/native)

This checkout uses `minSdk = 24` and requires `compileSdk = 37` or higher.
Enable Compose in the consuming app and include Compose UI and Material 3. The library treats
Compose as a compile-only dependency. See the [example dependencies](example-app/build.gradle.kts).

## Installation

The custom builder and preview APIs are in the source checkout for the upcoming `2.0.0-alpha03`.
The example uses `implementation(project(":jet-admob"))` so it always runs against that source.
To use it in another app before the release, include the `jet-admob` module in your Gradle
project and use the same project dependency.

The `2.0.0-alpha02` tag predates these APIs. The following steps install that earlier version.

1.  Add the JitPack repository to your `settings.gradle.kts` file:

    ```kotlin
    dependencyResolutionManagement {
        repositories {
            maven(url = "https://jitpack.io")
        }
    }
    ```

2.  Add the dependency to your app's `build.gradle.kts` file:

    ```kotlin
    dependencies {
        implementation("com.github.miroslavhybler:jet-admob-ads:2.0.0-alpha02")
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
