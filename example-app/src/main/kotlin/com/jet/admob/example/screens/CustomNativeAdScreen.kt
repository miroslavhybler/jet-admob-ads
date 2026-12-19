@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob.example.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.jet.admob.AdMobAdsUtil
import com.jet.admob.AdMobNativeLayout
import com.jet.admob.AdMobNativeLayoutPreview
import com.jet.admob.AdStatus
import com.jet.admob.NativeAdLayoutScope
import com.jet.admob.NativeAdSample
import com.jet.admob.annotations.JetAdMobAlpha
import com.jet.admob.example.JetAdMobAdsTheme
import com.jet.admob.example.R
import com.jet.admob.example.WithMobileAds
import com.jet.admob.example.recipes.CompactNativeContent
import com.jet.admob.example.recipes.EditorialNativeContent
import com.jet.admob.example.recipes.MediaFirstNativeContent
import com.jet.admob.rememberAdMobNativeAdState

/** Pairs each layout with the Kotlin file shown by the code viewer. */
internal enum class NativeRecipe private constructor(
    @param:StringRes val label: Int,
    val file: String,
) {
    MediaFirst(label = R.string.native_media_first, file = "MediaFirstNativeAd.kt"),
    Compact(label = R.string.native_compact, file = "CompactNativeAd.kt"),
    Editorial(label = R.string.native_editorial, file = "EditorialNativeAd.kt");

    /** Gradle packages the source as text so the IDE sees each declaration only once. */
    val assetPath: String get() = "$file.txt"
}

/** Uses the same layout for offline samples and ads loaded by the SDK. */
@Composable
private fun NativeAdLayoutScope.Recipe(recipe: NativeRecipe) {
    when (recipe) {
        NativeRecipe.MediaFirst -> MediaFirstNativeContent()
        NativeRecipe.Compact -> CompactNativeContent()
        NativeRecipe.Editorial -> EditorialNativeContent()
    }
}

/**
 * Lets developers preview native ad layouts, inspect their slots and copy the Kotlin source.
 * The screen starts offline and requests a test ad only after the user taps Load test ad.
 *
 * [onBack] returns to the list of examples.
 */
@Composable
fun CustomNativeAdScreen(onBack: () -> Unit) {
    var recipe by rememberSaveable { mutableStateOf(value = NativeRecipe.MediaFirst) }
    var showCode by rememberSaveable { mutableStateOf(value = false) }
    CustomNativeAdScreenImpl(
        recipe = recipe,
        onRecipeChange = { recipe = it },
        onViewCode = { showCode = true },
        onBack = onBack,
    )
    if (showCode) NativeRecipeCode(recipe = recipe, onDismiss = { showCode = false })
}

@Composable
private fun CustomNativeAdScreenImpl(
    recipe: NativeRecipe,
    onRecipeChange: (NativeRecipe) -> Unit,
    onViewCode: () -> Unit,
    onBack: () -> Unit,
) {
    var testing by rememberSaveable { mutableStateOf(value = false) }
    var sample by rememberSaveable { mutableStateOf(value = NativeAdSample.Standard) }
    var video by rememberSaveable { mutableStateOf(value = false) }
    var showSlots by rememberSaveable { mutableStateOf(value = false) }
    val testSample = if (video) NativeAdSample.Video else NativeAdSample.Standard
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(end = 8.dp)
                    .heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painterResource(id = R.drawable.ic_native_back),
                        contentDescription = stringResource(id = R.string.native_back)
                    )
                }
                Text(
                    modifier = Modifier
                        .weight(weight = 1f)
                        .semantics { heading() },
                    text = stringResource(id = R.string.custom_native_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                FilledTonalButton(
                    onClick = onViewCode,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(stringResource(id = R.string.native_code))
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(state = rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(space = 8.dp),
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !testing,
                        onClick = { testing = false },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                    ) { Text(stringResource(R.string.native_preview)) }
                    SegmentedButton(
                        selected = testing,
                        onClick = { testing = true },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                    ) { Text(stringResource(R.string.native_test)) }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(space = 8.dp),
                ) {
                    // Let the selectors stack when larger text needs more room.
                    val pickerModifier = Modifier
                        .weight(weight = 1f)
                        .widthIn(min = 128.dp * LocalDensity.current.fontScale)
                    Picker(
                        modifier = pickerModifier,
                        title = R.string.native_layout,
                        current = recipe,
                        options = NativeRecipe.entries,
                        label = { it.label },
                        onSelect = onRecipeChange,
                    )
                    Picker(
                        modifier = pickerModifier,
                        title = if (testing) R.string.native_test_format else R.string.native_source,
                        current = if (testing) testSample else sample,
                        options = if (testing) listOf(
                            NativeAdSample.Standard,
                            NativeAdSample.Video
                        ) else NativeAdSample.entries,
                        label = { it.label },
                        onSelect = {
                            if (testing) video = it == NativeAdSample.Video else sample = it
                        },
                    )
                }
                if (testing) {
                    TestAd(recipe = recipe, sample = testSample)
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = showSlots,
                                role = Role.Switch,
                                onValueChange = { showSlots = it },
                            )
                            .padding(horizontal = 4.dp)
                            .heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(id = R.string.native_show_slots),
                            modifier = Modifier.weight(weight = 1f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Switch(checked = showSlots, onCheckedChange = null)
                    }
                    AdMobNativeLayoutPreview(
                        modifier = Modifier.fillMaxWidth(),
                        sample = sample,
                        showSlotNames = showSlots,
                    ) { Recipe(recipe) }
                }
            }
        }
    }
}

private val NativeAdSample.label: Int
    get() = when (this) {
        NativeAdSample.Standard -> R.string.native_regular
        NativeAdSample.Minimal -> R.string.native_minimal
        NativeAdSample.LongText -> R.string.native_long
        NativeAdSample.Video -> R.string.native_video
    }

@Composable
private fun <T> Picker(
    modifier: Modifier = Modifier,
    @StringRes title: Int,
    current: T,
    options: List<T>,
    label: (T) -> Int,
    onSelect: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val description = stringResource(title)
    val selected = stringResource(label(current))
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { open = true },
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = description
                    stateDescription = selected
                },
            shape = MaterialTheme.shapes.medium,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Column(modifier = Modifier.weight(weight = 1f)) {
                Text(
                    text = description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = selected,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            Icon(
                painter = painterResource(id = R.drawable.ic_native_down),
                contentDescription = null,
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(label(option))) },
                    onClick = {
                        open = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}

/** Keeps a labeled offline sample visible until a test ad can be displayed. */
@Composable
private fun TestAdFallback(recipe: NativeRecipe, sample: NativeAdSample) {
    Text(
        text = stringResource(
            if (sample == NativeAdSample.Video) R.string.native_video_preview else R.string.native_preview_only,
        ),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    AdMobNativeLayoutPreview(
        modifier = Modifier.fillMaxWidth(),
        sample = sample,
    ) { Recipe(recipe) }
}

/** Defers SDK initialization and the first request until the user asks for an ad. */
@Composable
private fun TestAd(
    recipe: NativeRecipe,
    sample: NativeAdSample,
) {
    var requested by remember(key1 = sample) { mutableStateOf(value = false) }
    if (!requested) {
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { requested = true },
        ) {
            Text(stringResource(R.string.native_load))
        }
        TestAdFallback(recipe = recipe, sample = sample)
        return
    }

    WithMobileAds(
        loading = {
            Text(stringResource(id = R.string.native_loading))
            TestAdFallback(recipe = recipe, sample = sample)
        },
    ) {
        RequestedTestAd(recipe = recipe, sample = sample)
    }
}

/** Reuses the loaded ad across layout changes and resets errors for each new layout. */
@Composable
private fun RequestedTestAd(
    recipe: NativeRecipe,
    sample: NativeAdSample,
) {
    val unit =
        if (sample == NativeAdSample.Video) AdMobAdsUtil.TestIds.NATIVE_VIDEO else AdMobAdsUtil.TestIds.NATIVE
    val state = rememberAdMobNativeAdState(adUnitId = unit)
    if (state.adStatus != AdStatus.Loaded) {
        NativeRequestFeedback(state = state)
        TestAdFallback(recipe = recipe, sample = sample)
        return
    }

    key(recipe) {
        var problem by remember { mutableStateOf<String?>(value = null) }
        val error = problem
        if (error == null) {
            Text(
                stringResource(R.string.native_test_live),
                style = MaterialTheme.typography.labelMedium
            )
            AdMobNativeLayout(
                state = state,
                modifier = Modifier.fillMaxWidth(),
                onLayoutError = { problem = it },
            ) { Recipe(recipe) }
        } else {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
            TextButton(onClick = { problem = null }) {
                Text(text = stringResource(id = R.string.native_retry))
            }
            TestAdFallback(recipe = recipe, sample = sample)
        }
    }
}

internal class NativeRecipePreviews : PreviewParameterProvider<NativeRecipe> {
    override val values = NativeRecipe.entries.asSequence()
}

@Composable
@PreviewLightDark
private fun CustomNativeAdScreenPreview(
    @PreviewParameter(provider = NativeRecipePreviews::class) recipe: NativeRecipe,
) {
    JetAdMobAdsTheme {
        CustomNativeAdScreenImpl(
            recipe = recipe,
            onRecipeChange = {},
            onViewCode = {},
            onBack = {}
        )
    }
}
