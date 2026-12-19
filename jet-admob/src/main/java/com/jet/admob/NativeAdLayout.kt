@file:Suppress("OPT_IN_USAGE")

package com.jet.admob

import android.graphics.drawable.Drawable
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCompositionContext
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.OneShotPreDrawListener
import androidx.core.view.doOnPreDraw
import com.google.android.libraries.ads.mobile.sdk.common.AdChoicesView
import com.google.android.libraries.ads.mobile.sdk.nativead.MediaView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import com.jet.admob.annotations.JetAdMobAlpha
import kotlin.math.roundToInt

/**
 * Scope used to build a custom native ad layout.
 *
 * Native ad assets must be emitted through the corresponding scope function so the underlying
 * Android [View] can be registered with Google Mobile Ads. Do not install `Modifier.clickable`, a
 * `Button`, or any other click/gesture handler on an asset, the ad root, or content layered over
 * the ad. Google Mobile Ads must remain the sole owner of ad interaction handling.
 */
@JetAdMobAlpha
interface NativeAdLayoutScope {

    /**
     * Displays and registers the headline when it is available.
     *
     * If constrained, the headline must not be truncated before 25 characters. AdMob applies
     * language-specific limits for some Asian languages.
     */
    @Composable
    fun Headline(
        modifier: Modifier = Modifier,
        content: @Composable (String) -> Unit,
    )

    /**
     * Displays and registers the body when it is available.
     *
     * If constrained, the body must not be truncated before 90 characters. AdMob applies
     * language-specific limits for some Asian languages.
     */
    @Composable
    fun Body(
        modifier: Modifier = Modifier,
        content: @Composable (String) -> Unit,
    )

    /**
     * Displays and registers the call-to-action when it is available.
     *
     * The call-to-action must not be truncated before 15 characters and must remain clearly
     * legible. AdMob applies language-specific limits for some Asian languages.
     * The supplied content must not use `Button`, `Modifier.clickable`, or another click handler.
     * Use [NativeAdActionButton] for a button-shaped, non-clickable default.
     */
    @Composable
    fun CallToAction(
        modifier: Modifier = Modifier,
        content: @Composable (String) -> Unit,
    )

    /**
     * Displays and registers the icon when it is available. Keep SDK image downloading enabled
     * so a supplied icon has a [Drawable] that this slot can display.
     */
    @Composable
    fun Icon(
        modifier: Modifier = Modifier,
        content: @Composable (Drawable) -> Unit,
    )

    /**
     * Displays and registers the SDK-owned media view when media is available.
     *
     * Defaults to full width at 16:9 with a minimum height of 120 dp. Explicit sizes and
     * parent constraints take precedence. Video requires at least 120 x 120 dp.
     * A null [scaleType] fits the image without cropping with [ImageView.ScaleType.CENTER_INSIDE].
     */
    @Composable
    fun Media(
        modifier: Modifier = Modifier,
        scaleType: ImageView.ScaleType? = null,
    )

    /** Displays and registers the advertiser when it is available. */
    @Composable
    fun Advertiser(
        modifier: Modifier = Modifier,
        content: @Composable (String) -> Unit,
    )

    /** Displays and registers the star rating when it is available. */
    @Composable
    fun StarRating(
        modifier: Modifier = Modifier,
        content: @Composable (Double) -> Unit,
    )

    /** Displays and registers the price when it is available. */
    @Composable
    fun Price(
        modifier: Modifier = Modifier,
        content: @Composable (String) -> Unit,
    )

    /** Displays and registers the store when it is available. */
    @Composable
    fun Store(
        modifier: Modifier = Modifier,
        content: @Composable (String) -> Unit,
    )

    /**
     * Displays and registers a custom AdChoices view.
     *
     * This is optional, and access to custom AdChoices views is limited by Google. Most layouts
     * should omit this slot and leave the top-right corner clear for the SDK-inserted overlay. If
     * the account is not enabled for custom AdChoices views, the SDK can ignore this view and add
     * its own overlay instead.
     */
    @Composable
    fun AdChoices(modifier: Modifier = Modifier)

    /**
     * Displays the required publisher-rendered ad attribution.
     *
     * Pass a localized equivalent of "Ad", "Advertisement", or "Sponsored" when needed.
     */
    @Composable
    fun AdAttribution(
        modifier: Modifier = Modifier,
        text: String = stringResource(R.string.jet_admob_attribution),
        shape: Shape = ButtonDefaults.shape,
        containerColor: Color = ButtonDefaults.buttonColors().containerColor,
        contentColor: Color = ButtonDefaults.buttonColors().contentColor,
        contentPadding: PaddingValues = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
    )
}

/**
 * Displays a loaded native ad with a developer-defined Compose layout.
 *
 * The implementation keeps [NativeAdView] as the root of the complete ad asset subtree. Each
 * asset emitted by [NativeAdLayoutScope] is backed by a distinct descendant Android [View] and is
 * registered before the native ad is associated with the root view.
 *
 * [state] remains the owner of the loaded [NativeAd]. Removing this composable releases only its
 * view hierarchy, which allows a hoisted state to survive temporary lazy-list disposal.
 *
 * The resulting native ad must be at least 32 x 32 dp. The [NativeAdLayoutScope.AdAttribution]
 * helper defaults to at least 15 x 15 dp, safely exceeding the policy minimum of 15 x 15 pixels.
 * Video media must be at least 120 x 120 dp. Unless using an enabled custom AdChoices view, the
 * caller must also leave the top-right corner visible for the SDK-inserted overlay.
 *
 * The layout must emit exactly one attribution, Headline, CallToAction and Icon when available,
 * and Media for video ads. Invalid layouts are hidden and logged before binding. Use the
 * overload with `onLayoutError` to replace the ad with your own fallback.
 *
 * Do not apply a clickable or gesture-handling modifier to [modifier], and do not add click
 * handlers anywhere inside [content]. Use [NativeAdActionButton] for a CTA with button styling.
 */
@JetAdMobAlpha
@Composable
fun AdMobNativeLayout(
    state: AdMobNativeAdState,
    modifier: Modifier = Modifier,
    content: @Composable NativeAdLayoutScope.() -> Unit,
) {
    AdMobNativeLayout(state = state, modifier = modifier, onLayoutError = {}, content = content)
}

/**
 * Renders the same layout as [AdMobNativeLayout] and reports invalid slot configurations.
 * [onLayoutError] runs on the main thread once per distinct layout problem. Its diagnostic
 * is for developers. The loaded ad stays in [state] so a corrected layout can reuse it.
 */
@JetAdMobAlpha
@Composable
fun AdMobNativeLayout(
    state: AdMobNativeAdState,
    modifier: Modifier = Modifier,
    onLayoutError: (String) -> Unit,
    content: @Composable NativeAdLayoutScope.() -> Unit,
) {
    if (LocalInspectionMode.current) {
        AdMobNativeLayoutPreview(modifier = modifier, content = content)
        return
    }
    val nativeAd = state.nativeAd ?: return
    NativeAdLayout(nativeAd = nativeAd, modifier = modifier, onLayoutError = onLayoutError, content = content)
}

@Composable
internal fun NativeAdLayout(
    nativeAd: NativeAd,
    modifier: Modifier,
    onLayoutError: (String) -> Unit = {},
    content: @Composable NativeAdLayoutScope.() -> Unit,
) {
    val generation = remember(nativeAd) { mutableIntStateOf(0) }
    val lastError = remember(nativeAd) { mutableStateOf<String?>(null) }
    val currentError = rememberUpdatedState(onLayoutError)
    key(nativeAd, generation.intValue) {
        val parentComposition = rememberCompositionContext()
        val currentContent = rememberUpdatedState(content)

        AndroidView(
            modifier = modifier,
            factory = { context ->
                val nativeAdView = NativeAdView(context)
                val composeView = ComposeView(context).apply {
                    id = View.generateViewId()
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    setParentCompositionContext(parentComposition)
                }

                nativeAdView.addView(composeView)
                composeView.setContent {
                    val registry = remember {
                        NativeAdAssetRegistry(
                            nativeAdView = nativeAdView,
                            nativeAd = nativeAd,
                            onValidation = { error ->
                                if (error != null && error != lastError.value) {
                                    Log.e("AdMobNativeLayout", error)
                                    currentError.value(error)
                                }
                                lastError.value = error
                            },
                            onDiscardBinding = { generation.intValue++ },
                        )
                    }
                    val scope = remember { NativeAdLayoutScopeImpl(nativeAd, registry) }

                    DisposableEffect(registry) {
                        // Validate even if the caller omitted every slot.
                        registry.requestCommit()
                        onDispose { registry.release() }
                    }

                    currentContent.value.invoke(scope)
                }

                nativeAdView
            },
            onRelease = { nativeAdView ->
                (nativeAdView.getChildAt(0) as? ComposeView)?.disposeComposition()
                // The SDK clears its view bindings here. The hoisted state owns the ad itself.
                nativeAdView.destroy()
            },
        )
    }
}

/**
 * A button-shaped call-to-action label that deliberately installs no click handler.
 *
 * Google Mobile Ads handles clicks on the Android view registered by
 * [NativeAdLayoutScope.CallToAction]. A regular Compose `Button` would consume those events.
 */
@JetAdMobAlpha
@Composable
fun NativeAdActionButton(
    text: String,
    modifier: Modifier = Modifier,
    shape: Shape = ButtonDefaults.shape,
    containerColor: Color = ButtonDefaults.buttonColors().containerColor,
    contentColor: Color = ButtonDefaults.buttonColors().contentColor,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(color = containerColor, shape = shape)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
    }
}

private const val MEDIA_MIN_DP = 120

// Constrain the height *after* applying the aspect ratio. A regular aspectRatio modifier
// can otherwise force the height below the video minimum when its width is fixed.
internal fun Modifier.nativeMediaSize(): Modifier = layout { measurable, constraints ->
    val minimum = MEDIA_MIN_DP.dp.roundToPx()
    val width = if (constraints.hasBoundedWidth) constraints.maxWidth
    else maxOf(constraints.minWidth, (minimum * 16f / 9f).roundToInt())
    val height = constraints.constrainHeight(maxOf(minimum, (width * 9f / 16f).roundToInt()))
    val media = measurable.measure(Constraints.fixed(width, height))
    layout(width, height) { media.placeRelative(0, 0) }
}

private enum class NativeAdAsset {
    Headline,
    Body,
    CallToAction,
    Icon,
    Media,
    Advertiser,
    StarRating,
    Price,
    Store,
    AdChoices,
}

private class NativeAdLayoutScopeImpl(
    private val nativeAd: NativeAd,
    private val registry: NativeAdAssetRegistry,
) : NativeAdLayoutScope {

    @Composable
    override fun Headline(
        modifier: Modifier,
        content: @Composable (String) -> Unit,
    ) {
        val value = nativeAd.headline ?: return
        NativeAdComposeAsset(
            asset = NativeAdAsset.Headline,
            modifier = modifier,
        ) {
            content(value)
        }
    }

    @Composable
    override fun Body(
        modifier: Modifier,
        content: @Composable (String) -> Unit,
    ) {
        val value = nativeAd.body ?: return
        NativeAdComposeAsset(
            asset = NativeAdAsset.Body,
            modifier = modifier,
        ) {
            content(value)
        }
    }

    @Composable
    override fun CallToAction(
        modifier: Modifier,
        content: @Composable (String) -> Unit,
    ) {
        val value = nativeAd.callToAction ?: return
        NativeAdComposeAsset(
            asset = NativeAdAsset.CallToAction,
            modifier = modifier,
        ) {
            content(value)
        }
    }

    @Composable
    override fun Icon(
        modifier: Modifier,
        content: @Composable (Drawable) -> Unit,
    ) {
        val value = nativeAd.icon?.drawable ?: return
        NativeAdComposeAsset(
            asset = NativeAdAsset.Icon,
            modifier = modifier,
        ) {
            content(value)
        }
    }

    @Composable
    override fun Media(
        modifier: Modifier,
        scaleType: ImageView.ScaleType?,
    ) {
        AndroidView(
            modifier = modifier.nativeMediaSize(),
            factory = { context ->
                MediaView(context).apply {
                    id = View.generateViewId()
                }
            },
            update = { mediaView ->
                mediaView.imageScaleType = scaleType ?: ImageView.ScaleType.CENTER_INSIDE
                registry.register(NativeAdAsset.Media, mediaView)
            },
            onRelease = { mediaView ->
                registry.unregister(NativeAdAsset.Media, mediaView)
            },
        )
    }

    @Composable
    override fun Advertiser(
        modifier: Modifier,
        content: @Composable (String) -> Unit,
    ) {
        val value = nativeAd.advertiser ?: return
        NativeAdComposeAsset(
            asset = NativeAdAsset.Advertiser,
            modifier = modifier,
        ) {
            content(value)
        }
    }

    @Composable
    override fun StarRating(
        modifier: Modifier,
        content: @Composable (Double) -> Unit,
    ) {
        val value = nativeAd.starRating ?: return
        NativeAdComposeAsset(
            asset = NativeAdAsset.StarRating,
            modifier = modifier,
        ) {
            content(value)
        }
    }

    @Composable
    override fun Price(
        modifier: Modifier,
        content: @Composable (String) -> Unit,
    ) {
        val value = nativeAd.price ?: return
        NativeAdComposeAsset(
            asset = NativeAdAsset.Price,
            modifier = modifier,
        ) {
            content(value)
        }
    }

    @Composable
    override fun Store(
        modifier: Modifier,
        content: @Composable (String) -> Unit,
    ) {
        val value = nativeAd.store ?: return
        NativeAdComposeAsset(
            asset = NativeAdAsset.Store,
            modifier = modifier,
        ) {
            content(value)
        }
    }

    @Composable
    override fun AdChoices(modifier: Modifier) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                val minimumSize = (15 * context.resources.displayMetrics.density).roundToInt()
                AdChoicesView(context).apply {
                    id = View.generateViewId()
                    minimumWidth = minimumSize
                    minimumHeight = minimumSize
                }
            },
            update = { adChoicesView ->
                registry.register(NativeAdAsset.AdChoices, adChoicesView)
            },
            onRelease = { adChoicesView ->
                registry.unregister(NativeAdAsset.AdChoices, adChoicesView)
            },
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
        val registration = remember { Attribution() }
        val blank = text.isBlank()
        DisposableEffect(registry, registration, blank) {
            registration.blank = blank
            registry.registerAttribution(registration)
            onDispose { registry.unregisterAttribution(registration) }
        }

        NativeAttributionBadge(
            modifier = modifier.onSizeChanged {
                registration.size = it
                registry.requestCommit()
            },
            text = text,
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            contentPadding = contentPadding,
        )
    }

    @Composable
    private fun NativeAdComposeAsset(
        asset: NativeAdAsset,
        modifier: Modifier,
        content: @Composable () -> Unit,
    ) {
        val parentComposition = rememberCompositionContext()
        val currentContent = rememberUpdatedState(content)

        AndroidView(
            modifier = modifier,
            factory = { context ->
                ComposeView(context).apply {
                    id = View.generateViewId()
                    setParentCompositionContext(parentComposition)
                    setContent {
                        currentContent.value.invoke()
                    }
                }
            },
            update = { composeView ->
                registry.register(asset, composeView)
            },
            onRelease = { composeView ->
                registry.unregister(asset, composeView)
                composeView.disposeComposition()
            },
        )
    }
}

@Composable
internal fun NativeAttributionBadge(
    modifier: Modifier,
    text: String,
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    contentPadding: PaddingValues,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 15.dp, minHeight = 15.dp)
            .background(color = containerColor, shape = shape)
            .padding(contentPadding),
    ) {
        Text(text = text, color = contentColor)
    }
}

private class Attribution {
    var blank = false
    var size = IntSize.Zero
}

private class NativeAdAssetRegistry(
    private val nativeAdView: NativeAdView,
    private val nativeAd: NativeAd,
    private val onValidation: (String?) -> Unit,
    private val onDiscardBinding: () -> Unit,
) {
    private val assetViews = mutableMapOf<NativeAdAsset, MutableSet<View>>()
    private val attributions = mutableSetOf<Attribution>()
    private var pendingCommit: OneShotPreDrawListener? = null
    private var isReleased = false
    private var isBound = false
    private var assetsChanged = false
    private val sizeListener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
        requestCommit()
    }

    init {
        nativeAdView.addOnLayoutChangeListener(sizeListener)
    }

    // A slot can recompose independently of the ad layout. Coalesce changes until all nested
    // AndroidViews have attached, then bind the complete set of assets before the next draw.
    fun requestCommit() {
        if (isReleased || pendingCommit != null) return

        pendingCommit = nativeAdView.doOnPreDraw {
            pendingCommit = null
            commit()
        }
    }

    fun release() {
        isReleased = true
        pendingCommit?.removeListener()
        pendingCommit = null
        nativeAdView.removeOnLayoutChangeListener(sizeListener)
        assetViews.values.forEach { views -> views.forEach { it.removeOnLayoutChangeListener(sizeListener) } }
    }

    fun register(asset: NativeAdAsset, view: View) {
        if (assetViews.getOrPut(asset) { mutableSetOf() }.add(view)) {
            view.addOnLayoutChangeListener(sizeListener)
            assetsChanged = true
            requestCommit()
        }
    }

    fun unregister(asset: NativeAdAsset, view: View) {
        val views = assetViews[asset] ?: return
        if (views.remove(view)) {
            view.removeOnLayoutChangeListener(sizeListener)
            if (views.isEmpty()) assetViews.remove(asset)
            assetsChanged = true
            requestCommit()
        }
    }

    fun registerAttribution(registration: Attribution) {
        attributions.add(registration)
        requestCommit()
    }

    fun unregisterAttribution(registration: Attribution) {
        attributions.remove(registration)
        requestCommit()
    }

    private fun view(asset: NativeAdAsset): View? = assetViews[asset]?.singleOrNull()

    private fun requiredAssetError(asset: NativeAdAsset): String? {
        val view = view(asset) ?: return "Missing ${asset.name}"
        if (view.width <= 0 || view.height <= 0) return "${asset.name} has no visible area"
        return null
    }

    private fun layoutError(): String? {
        val attribution = attributions.singleOrNull()
            ?: return "Expected exactly one AdAttribution, found ${attributions.size}"
        if (attribution.blank) return "AdAttribution text must not be blank"
        if (attribution.size.width < 15 || attribution.size.height < 15) {
            return "AdAttribution must be at least 15 x 15 pixels"
        }
        for ((asset, views) in assetViews) {
            if (views.size > 1) return "Only one ${asset.name} may be registered"
        }
        if (nativeAd.headline != null) requiredAssetError(NativeAdAsset.Headline)?.let { return it }
        if (nativeAd.callToAction != null) requiredAssetError(NativeAdAsset.CallToAction)?.let { return it }
        nativeAd.icon?.let { icon ->
            if (icon.drawable == null) {
                return "Icon has no drawable. Remove disableImageDownloading() from the native ad request."
            }
            requiredAssetError(NativeAdAsset.Icon)?.let { return it }
        }
        if (nativeAd.mediaContent.hasVideoContent) {
            val media = view(NativeAdAsset.Media) ?: return "Missing Media for a video ad"
            if (media.isSmallerThan(MEDIA_MIN_DP)) return "Video Media must be at least 120 x 120 dp"
        }
        if (nativeAdView.isSmallerThan(32)) return "AdMobNativeLayout must be at least 32 x 32 dp"
        return null
    }

    private fun View.isSmallerThan(minimumDp: Int): Boolean {
        val minimum = (minimumDp * resources.displayMetrics.density).roundToInt()
        return width < minimum || height < minimum
    }

    private fun commit() {
        val error = layoutError()
        if (error != null) {
            // INVISIBLE keeps the layout measurable so it can recover after a resize. A previously
            // registered root must be released to drop all SDK click bindings, including Media.
            nativeAdView.visibility = View.INVISIBLE
            if (isBound) {
                release()
                onDiscardBinding()
            }
            onValidation(error)
            return
        }
        onValidation(null)
        nativeAdView.visibility = View.VISIBLE
        if (isBound && !assetsChanged) return

        nativeAdView.headlineView = view(NativeAdAsset.Headline)
        nativeAdView.bodyView = view(NativeAdAsset.Body)
        nativeAdView.callToActionView = view(NativeAdAsset.CallToAction)
        nativeAdView.iconView = view(NativeAdAsset.Icon)
        nativeAdView.advertiserView = view(NativeAdAsset.Advertiser)
        nativeAdView.starRatingView = view(NativeAdAsset.StarRating)
        nativeAdView.priceView = view(NativeAdAsset.Price)
        nativeAdView.storeView = view(NativeAdAsset.Store)
        nativeAdView.adChoicesView = view(NativeAdAsset.AdChoices) as? AdChoicesView

        // Must be the final SDK binding operation, after every asset view has been registered.
        nativeAdView.registerNativeAd(nativeAd, view(NativeAdAsset.Media) as? MediaView)
        isBound = true
        assetsChanged = false
    }
}
