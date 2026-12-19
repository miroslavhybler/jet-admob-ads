@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob

import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.view.View
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.core.view.allViews
import com.google.android.libraries.ads.mobile.sdk.common.Image
import com.google.android.libraries.ads.mobile.sdk.nativead.MediaContent
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import com.jet.admob.annotations.JetAdMobAlpha
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.lang.reflect.Proxy
import kotlin.math.roundToInt

class NativeAdLayoutTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun registersAssetsAndUpdatesConditionalSlotsWithoutDestroyingTheAd() {
        var destroyed = false
        val media = stub<MediaContent> { method ->
            when (method) {
                "getHasVideoContent" -> true
                else -> null
            }
        }
        val ad = stub<NativeAd> { method ->
            when (method) {
                "getHeadline" -> "Example headline"
                "getBody" -> "Example body"
                "getCallToAction" -> "Install"
                "getMediaContent" -> media
                "destroy" -> destroyed = true
                else -> null
            }
        }
        var visible by mutableStateOf(true)
        var showBody by mutableStateOf(true)

        compose.setContent {
            if (visible) {
                NativeAdLayout(ad, Modifier) {
                    Column {
                        AdAttribution()
                        Headline { Text(it) }
                        if (showBody) Body { Text(it) }
                        Media(Modifier.size(120.dp), ImageView.ScaleType.CENTER_CROP)
                        CallToAction { NativeAdActionButton(it) }
                    }
                }
            }
        }

        compose.onNodeWithText("Example headline").assertIsDisplayed()
        compose.onNodeWithText("Install").assertIsDisplayed()
        val root = compose.runOnIdle {
            compose.activity.window.decorView.allViews.filterIsInstance<NativeAdView>().single()
        }
        val headline = compose.runOnIdle {
            assertNotNull(root.headlineView)
            assertNotNull(root.callToActionView)
            assertNotNull(root.bodyView)
            assertEquals(ImageView.ScaleType.CENTER_CROP, root.mediaView?.imageScaleType)
            root.headlineView
        }

        compose.runOnIdle { showBody = false }
        compose.runOnIdle {
            assertNull(root.bodyView)
            assertSame(headline, root.headlineView)
        }
        compose.runOnIdle { showBody = true }
        compose.runOnIdle { assertNotNull(root.bodyView) }
        compose.runOnIdle { visible = false }
        compose.runOnIdle {
            assertFalse(root.isAttachedToWindow)
            assertFalse(destroyed)
        }
    }

    @Test
    fun invalidSlotsAreReportedWithoutBindingAndRecoverWhenCorrected() {
        val ad = videoAd()
        val errors = mutableListOf<String>()
        var includeMedia by mutableStateOf(false)
        var duplicate by mutableStateOf(false)
        var label by mutableStateOf("Ad")
        compose.setContent {
            NativeAdLayout(ad, Modifier, onLayoutError = { errors.add(it) }) {
                Column {
                    AdAttribution(text = label)
                    Headline()
                    if (duplicate) Headline()
                    if (includeMedia) Media(Modifier.size(132.dp))
                }
            }
        }

        fun assertRejected(problem: String) = compose.runOnIdle {
            assertTrue(errors.toString(), errors.lastOrNull()?.contains(problem) == true)
            assertEquals(View.INVISIBLE, root().visibility)
            assertNull(root().headlineView)
        }

        assertRejected("Media")
        compose.runOnIdle {
            includeMedia = true
            duplicate = true
        }
        assertRejected("Headline")
        compose.runOnIdle {
            duplicate = false
            label = " "
        }
        assertRejected("blank")
        compose.runOnIdle { label = "Ad" }
        compose.runOnIdle {
            assertEquals(3, errors.size)
            assertEquals(View.VISIBLE, root().visibility)
            assertNotNull(root().headlineView)
            val media = checkNotNull(root().mediaView)
            assertEquals((132 * media.resources.displayMetrics.density).roundToInt(), media.height)
            assertEquals(media.width, media.height)
        }
    }

    @Test
    fun defaultMediaFitsNarrowCardsAndRevalidatesWhenConstraintsChange() {
        val ad = videoAd()
        val errors = mutableListOf<String>()
        var width by mutableStateOf(208.dp)
        compose.setContent {
            NativeAdLayout(ad, Modifier.width(width), onLayoutError = { errors.add(it) }) {
                Column {
                    AdAttribution()
                    Headline()
                    Media()
                }
            }
        }

        val initial = compose.runOnIdle {
            val view = root()
            val media = checkNotNull(view.mediaView)
            val density = media.resources.displayMetrics.density
            assertEquals((208 * density).roundToInt(), media.width)
            assertEquals((120 * density).roundToInt(), media.height)
            assertEquals(ImageView.ScaleType.CENTER_INSIDE, media.imageScaleType)
            width = 110.dp
            view
        }
        compose.runOnIdle {
            assertTrue(errors.toString(), errors.single().contains("120"))
            assertFalse(initial.isAttachedToWindow)
            assertNull(root().mediaView)
            assertEquals(View.INVISIBLE, root().visibility)
            width = 180.dp
        }
        compose.runOnIdle {
            assertEquals(View.VISIBLE, root().visibility)
            assertNotNull(root().mediaView)
        }
    }

    @Test
    fun providedIconRequiresADrawableBeforeBinding() {
        val media = stub<MediaContent> { false }
        fun adWithIcon(icon: Image) = stub<NativeAd> { method ->
            when (method) {
                "getHeadline" -> "Example"
                "getIcon" -> icon
                "getMediaContent" -> media
                else -> null
            }
        }
        val uri = Uri.parse("https://example.com/icon.png")
        var ad by mutableStateOf(adWithIcon(Image(null, uri, 1.0)))
        val errors = mutableListOf<String>()
        compose.setContent {
            NativeAdLayout(ad, Modifier, onLayoutError = { errors.add(it) }) {
                Column {
                    AdAttribution()
                    Icon()
                    Headline()
                }
            }
        }
        compose.runOnIdle {
            assertEquals(View.INVISIBLE, root().visibility)
            assertNull(root().headlineView)
            assertTrue(errors.single().contains("disableImageDownloading"))
            ad = adWithIcon(Image(ColorDrawable(android.graphics.Color.RED), uri, 1.0))
        }
        compose.runOnIdle {
            assertEquals(View.VISIBLE, root().visibility)
            assertNotNull(root().iconView)
            assertEquals(1, errors.size)
        }
    }

    @Test
    fun collapsedCallToActionCannotBindUntilItHasRoom() {
        val media = stub<MediaContent> { false }
        val ad = stub<NativeAd> { method ->
            when (method) {
                "getHeadline" -> "Example"
                "getCallToAction" -> "Install"
                "getMediaContent" -> media
                else -> null
            }
        }
        val errors = mutableListOf<String>()
        var collapsed by mutableStateOf(true)
        compose.setContent {
            NativeAdLayout(ad, Modifier, onLayoutError = { errors.add(it) }) {
                Column {
                    AdAttribution()
                    Headline()
                    CallToAction(if (collapsed) Modifier.size(0.dp) else Modifier)
                }
            }
        }
        compose.runOnIdle {
            assertTrue(errors.single().contains("CallToAction"))
            assertNull(root().callToActionView)
            collapsed = false
        }
        compose.runOnIdle {
            assertNotNull(root().callToActionView)
            assertEquals(View.VISIBLE, root().visibility)
        }
    }

    private fun root(): NativeAdView =
        compose.activity.window.decorView.allViews.filterIsInstance<NativeAdView>().single()

    private fun videoAd(): NativeAd {
        val media = stub<MediaContent> { it == "getHasVideoContent" }
        return stub<NativeAd> { method ->
            when (method) {
                "getHeadline" -> "Example headline"
                "getMediaContent" -> media
                else -> null
            }
        }
    }

    // Only the SDK asset getters are needed to exercise the real view hierarchy without a network request.
    private inline fun <reified T> stub(crossinline value: (String) -> Any?): T {
        val type = T::class.java
        return Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { proxy, method, args ->
            when (method.name) {
                "hashCode" -> System.identityHashCode(proxy)
                "equals" -> proxy === args?.first()
                "toString" -> type.simpleName
                else -> value(method.name)
            }
        } as T
    }
}
