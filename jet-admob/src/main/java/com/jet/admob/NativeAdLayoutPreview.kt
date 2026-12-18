@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob

import android.graphics.drawable.Drawable
import android.widget.ImageView
import androidx.annotation.StringRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.jet.admob.annotations.JetAdMobAlpha

/** Fictional creatives for [AdMobNativeLayoutPreview]. Video uses a static poster. */
@JetAdMobAlpha
enum class NativeAdSample {
    Standard,
    /** Omits the icon, advertiser, body, store, price and rating. */
    Minimal,
    LongText,
    Video,
}

/**
 * Renders the same slot lambda as [AdMobNativeLayout] without initializing the ads SDK.
 *
 * Use [showSlotNames] to identify assets while designing a layout. The sample never requests
 * ads, registers views or records interactions. Check real media, AdChoices and click handling
 * separately with a test ad.
 */
@JetAdMobAlpha
@Composable
fun AdMobNativeLayoutPreview(
    modifier: Modifier = Modifier,
    sample: NativeAdSample = NativeAdSample.Standard,
    showSlotNames: Boolean = false,
    content: @Composable NativeAdLayoutScope.() -> Unit,
) {
    val scope = remember(sample, showSlotNames) { PreviewScope(sample, showSlotNames) }
    Box(modifier = modifier, propagateMinConstraints = true) {
        scope.content()
    }
}

private class PreviewScope(
    private val sample: NativeAdSample,
    private val showSlotNames: Boolean,
) : NativeAdLayoutScope {
    private val minimal = sample == NativeAdSample.Minimal
    private val longText = sample == NativeAdSample.LongText

    @Composable
    private fun TextAsset(
        modifier: Modifier,
        @StringRes label: Int,
        @StringRes value: Int,
        content: @Composable (String) -> Unit,
    ) {
        Box(modifier = modifier, propagateMinConstraints = true) {
            content(stringResource(if (showSlotNames) label else value))
        }
    }

    @Composable
    override fun Headline(modifier: Modifier, content: @Composable (String) -> Unit) {
        TextAsset(
            modifier = modifier,
            label = R.string.jet_admob_slot_headline,
            value = if (longText) R.string.jet_admob_sample_long_headline else R.string.jet_admob_sample_headline,
            content = content,
        )
    }

    @Composable
    override fun Body(modifier: Modifier, content: @Composable (String) -> Unit) {
        if (minimal) return
        TextAsset(
            modifier = modifier,
            label = R.string.jet_admob_slot_body,
            value = if (longText) R.string.jet_admob_sample_long_body else R.string.jet_admob_sample_body,
            content = content,
        )
    }

    @Composable
    override fun Advertiser(modifier: Modifier, content: @Composable (String) -> Unit) {
        if (minimal) return
        TextAsset(
            modifier = modifier,
            label = R.string.jet_admob_slot_advertiser,
            value = if (longText) R.string.jet_admob_sample_long_advertiser else R.string.jet_admob_sample_advertiser,
            content = content,
        )
    }

    @Composable
    override fun CallToAction(modifier: Modifier, content: @Composable (String) -> Unit) {
        TextAsset(
            modifier = modifier,
            label = R.string.jet_admob_slot_action,
            value = if (longText) R.string.jet_admob_sample_long_action else R.string.jet_admob_sample_action,
            content = content,
        )
    }

    @Composable
    override fun Icon(modifier: Modifier, content: @Composable (Drawable) -> Unit) {
        if (minimal) return
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center,
            propagateMinConstraints = !showSlotNames,
        ) {
            if (showSlotNames) {
                // A compact layout may use a 32 dp icon even at 200% system font size.
                Text(
                    text = stringResource(R.string.jet_admob_slot_icon),
                    style = MaterialTheme.typography.labelSmall,
                    lineHeight = 1.2.em,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = 11.sp),
                )
            } else {
                val context = LocalContext.current
                val icon = remember(context, LocalConfiguration.current) {
                    requireNotNull(AppCompatResources.getDrawable(context, R.drawable.jet_admob_sample_icon))
                }
                content(icon)
            }
        }
    }

    @Composable
    override fun Media(modifier: Modifier, scaleType: ImageView.ScaleType?) {
        val poster = sample == NativeAdSample.Video
        Box(
            modifier = modifier.nativeMediaSize().background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(R.drawable.jet_admob_sample_trail),
                contentDescription = if (showSlotNames) null else stringResource(R.string.jet_admob_sample_landscape),
                contentScale = if (scaleType == ImageView.ScaleType.CENTER_CROP) ContentScale.Crop else ContentScale.Fit,
            )
            if (showSlotNames || poster) {
                Text(
                    text = stringResource(if (showSlotNames) R.string.jet_admob_slot_media else R.string.jet_admob_sample_video),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.inverseSurface, MaterialTheme.shapes.small)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }

    @Composable
    override fun StarRating(modifier: Modifier, content: @Composable (Double) -> Unit) {
        if (minimal) return
        Box(modifier = modifier, propagateMinConstraints = true) {
            if (showSlotNames) Text(text = stringResource(R.string.jet_admob_slot_rating))
            else content(4.7)
        }
    }

    @Composable
    override fun Price(modifier: Modifier, content: @Composable (String) -> Unit) {
        if (!minimal) TextAsset(modifier, R.string.jet_admob_slot_price, R.string.jet_admob_sample_price, content)
    }

    @Composable
    override fun Store(modifier: Modifier, content: @Composable (String) -> Unit) {
        if (!minimal) TextAsset(modifier, R.string.jet_admob_slot_store, R.string.jet_admob_sample_store, content)
    }

    @Composable
    override fun AdChoices(modifier: Modifier) {
        Text(
            text = stringResource(if (showSlotNames) R.string.jet_admob_slot_choices else R.string.jet_admob_sample_choices),
            modifier = modifier,
            style = MaterialTheme.typography.labelSmall,
        )
    }

    @Composable
    override fun AdAttribution(
        modifier: Modifier,
        text: String,
        shape: Shape,
        containerColor: Color,
        contentColor: Color,
        contentPadding: PaddingValues,
    ) {
        NativeAttributionBadge(
            modifier = modifier,
            text = if (showSlotNames) stringResource(R.string.jet_admob_slot_attribution) else text,
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            contentPadding = contentPadding,
        )
    }
}
