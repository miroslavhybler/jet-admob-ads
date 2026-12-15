@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob

import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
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
import com.google.android.libraries.ads.mobile.sdk.nativead.MediaContent
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import com.jet.admob.annotations.JetAdMobAlpha
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import java.lang.reflect.Proxy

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
