# Jet AdMob ad gallery

Open a card to try an ad format. Choose a size or layout, then tap **Code** to copy the Kotlin for that placement. The app uses the local [jet-admob](../jet-admob) module and [Google’s demo ad units](https://developers.google.com/admob/android/test-ads). You can run it without an AdMob account.

<p>
  <img src="screenshots/gallery.png" width="245" alt="The seven illustrated ad format cards in dark mode">
  <img src="screenshots/banner.png" width="245" alt="A standard 320 × 50 dp banner with the size picker and Code button">
  <img src="screenshots/feed.png" width="245" alt="A Google test banner between stories in the scrolling feed">
</p>

## Run the gallery

Install Android SDK Platform 37.1. From the repository root, with an Android 7.0 or newer device or emulator connected, run

```sh
./gradlew :example-app:installDebug
```

Open **Jet AdMob Ads Example**. Use an internet connection to load ads. The Kotlin snippets remain available offline.

## Try these examples

- [Fixed and adaptive banners](src/main/kotlin/com/jet/admob/example/screens/BannerExample.kt) — Compare the six fixed sizes, then rotate the device with **Anchored** selected. Wide fixed sizes show their space requirements on smaller screens.
- [Native ads](src/main/kotlin/com/jet/admob/example/screens/NativeExample.kt) — Switch between small, medium and video, or open **Full-screen native** in portrait.
- [Interstitial and rewarded](src/main/kotlin/com/jet/admob/example/screens/FullScreenExamples.kt) — Show an ad and dismiss it. The rewarded example counts a point when the SDK confirms the reward.
- [Ads in a feed](src/main/kotlin/com/jet/admob/example/screens/FeedExample.kt) — Scroll past both placements and back. The screen keeps the ad states outside the lazy list items.
