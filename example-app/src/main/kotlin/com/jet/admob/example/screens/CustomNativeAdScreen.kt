@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob.example.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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

internal enum class NativeRecipe(@param:StringRes val label: Int, val file: String) {
    MediaFirst(R.string.native_media_first, "MediaFirstNativeAd.kt"),
    Compact(R.string.native_compact, "CompactNativeAd.kt"),
    Editorial(R.string.native_editorial, "EditorialNativeAd.kt"),
}

@Composable
private fun NativeAdLayoutScope.Recipe(recipe: NativeRecipe) {
    when (recipe) {
        NativeRecipe.MediaFirst -> MediaFirstNativeContent()
        NativeRecipe.Compact -> CompactNativeContent()
        NativeRecipe.Editorial -> EditorialNativeContent()
    }
}

@Composable
fun CustomNativeAdScreen(onBack: () -> Unit) {
    var recipe by rememberSaveable { mutableStateOf(NativeRecipe.MediaFirst) }
    var showCode by rememberSaveable { mutableStateOf(false) }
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
    var testing by rememberSaveable { mutableStateOf(false) }
    var sample by rememberSaveable { mutableStateOf(NativeAdSample.Standard) }
    var video by rememberSaveable { mutableStateOf(false) }
    var showSlots by rememberSaveable { mutableStateOf(false) }
    val testSample = if (video) NativeAdSample.Video else NativeAdSample.Standard
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(end = 8.dp).heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.ic_native_back), stringResource(R.string.native_back))
                }
                Text(
                    text = stringResource(R.string.custom_native_title),
                    modifier = Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
                TextButton(onClick = onViewCode) { Text(stringResource(R.string.native_code)) }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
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
                FlowRow(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Picker(
                        title = R.string.native_layout,
                        current = recipe,
                        options = NativeRecipe.entries,
                        label = { it.label },
                        onSelect = onRecipeChange,
                    )
                    Picker(
                        title = R.string.native_source,
                        current = if (testing) testSample else sample,
                        options = if (testing) listOf(NativeAdSample.Standard, NativeAdSample.Video) else NativeAdSample.entries,
                        label = { it.label },
                        onSelect = { if (testing) video = it == NativeAdSample.Video else sample = it },
                    )
                }
                if (testing) {
                    TestAd(recipe = recipe, sample = testSample)
                } else {
                    AdMobNativeLayoutPreview(
                        modifier = Modifier.fillMaxWidth(),
                        sample = sample,
                        showSlotNames = showSlots,
                    ) { Recipe(recipe) }
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .toggleable(value = showSlots, role = Role.Switch, onValueChange = { showSlots = it })
                            .padding(horizontal = 4.dp).heightIn(min = 52.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(R.string.native_show_slots), modifier = Modifier.weight(1f))
                        Switch(checked = showSlots, onCheckedChange = null)
                    }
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
    @StringRes title: Int,
    current: T,
    options: List<T>,
    label: (T) -> Int,
    onSelect: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val description = stringResource(title)
    val selected = stringResource(label(current))
    Box {
        TextButton(
            onClick = { open = true },
            modifier = Modifier.semantics {
                contentDescription = description
                stateDescription = selected
            },
        ) {
            Text(selected, modifier = Modifier.weight(1f, fill = false))
            Icon(painterResource(R.drawable.ic_native_down), contentDescription = null)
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

@Composable
private fun TestAd(recipe: NativeRecipe, sample: NativeAdSample) {
    // Creating the state starts a request. Preview, format changes and code inspection must not.
    var requested by remember(sample) { mutableStateOf(false) }
    if (!requested) {
        Button(onClick = { requested = true }) { Text(stringResource(R.string.native_load)) }
        TestAdFallback(recipe, sample)
        return
    }

    WithMobileAds(
        loading = {
            Text(stringResource(R.string.native_loading))
            TestAdFallback(recipe, sample)
        },
    ) {
        RequestedTestAd(recipe, sample)
    }
}

@Composable
private fun RequestedTestAd(recipe: NativeRecipe, sample: NativeAdSample) {
    val unit = if (sample == NativeAdSample.Video) AdMobAdsUtil.TestIds.NATIVE_VIDEO else AdMobAdsUtil.TestIds.NATIVE
    val state = rememberAdMobNativeAdState(adUnitId = unit)
    if (state.adStatus != AdStatus.Loaded) {
        NativeRequestFeedback(state)
        TestAdFallback(recipe, sample)
        return
    }

    key(recipe) {
        var problem by remember { mutableStateOf<String?>(null) }
        val error = problem
        if (error == null) {
            Text(stringResource(R.string.native_test_live), style = MaterialTheme.typography.labelMedium)
            AdMobNativeLayout(
                state = state,
                modifier = Modifier.fillMaxWidth(),
                onLayoutError = { problem = it },
            ) { Recipe(recipe) }
        } else {
            Text(error, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = { problem = null }) { Text(stringResource(R.string.native_retry)) }
            TestAdFallback(recipe, sample)
        }
    }
}

internal class NativeRecipePreviews : PreviewParameterProvider<NativeRecipe> {
    override val values = NativeRecipe.entries.asSequence()
}

@Composable
@PreviewLightDark
private fun CustomNativeAdScreenPreview(
    @PreviewParameter(NativeRecipePreviews::class) recipe: NativeRecipe,
) {
    JetAdMobAdsTheme {
        CustomNativeAdScreenImpl(recipe, {}, {}, {})
    }
}
