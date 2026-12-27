@file:OptIn(com.jet.admob.annotations.JetAdMobAlpha::class)

package com.jet.admob.example.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.jet.admob.example.Example
import com.jet.admob.example.Format
import com.jet.admob.example.JetAdMobAdsTheme
import com.jet.admob.example.PlacementArt
import com.jet.admob.example.R

@Composable
internal fun ExampleScreen(format: Format, onBack: () -> Unit) {
    var example by rememberSaveable(format) { mutableStateOf(format.examples.first()) }
    ExampleScreenImpl(
        format = format,
        example = example,
        onSelect = { example = it },
        onBack = onBack,
    ) {
        // Replace the SDK view and its callbacks together when a different variant is chosen.
        key(example) {
            when (format) {
                Format.Fixed, Format.Adaptive -> BannerExample(example = example)
                Format.Native -> NativeExample(example = example)
                Format.FullScreen -> FullScreenNative()
                Format.Interstitial -> InterstitialExample()
                Format.Rewarded -> RewardedExample()
                Format.Feed -> FeedExample()
            }
        }
    }
}

@Composable
private fun ExampleScreenImpl(
    format: Format,
    example: Example,
    onSelect: (Example) -> Unit,
    onBack: () -> Unit,
    placement: @Composable () -> Unit,
) {
    var showCode by rememberSaveable { mutableStateOf(false) }
    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()
                    .heightIn(min = 60.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = stringResource(R.string.back_to_gallery),
                    )
                }
                Text(
                    modifier = Modifier.weight(1f).semantics { heading() },
                    text = stringResource(format.title),
                    style = MaterialTheme.typography.titleLarge,
                )
                TextButton(onClick = { showCode = true }) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(R.drawable.ic_code),
                        contentDescription = null,
                    )
                    Text(modifier = Modifier.padding(start = 6.dp), text = stringResource(R.string.code))
                }
            }

            // The feed owns its scroll and the full-screen native template needs bounded height.
            if (format == Format.Feed || format == Format.FullScreen) {
                placement()
            } else {
                Column(
                    modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (format.examples.size > 1) {
                        VariantPicker(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            options = format.examples,
                            current = example,
                            onSelect = onSelect,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (LocalDensity.current.fontScale <= 1.3f) {
                                PlacementArt(
                                    modifier = Modifier.size(width = 104.dp, height = 88.dp)
                                        .clip(MaterialTheme.shapes.large),
                                    format = format,
                                )
                            }
                            Text(
                                text = stringResource(example.guidance),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                    placement()
                }
            }
        }
    }
    if (showCode) {
        CodeSheet(example = example, onDismiss = { showCode = false })
    }
}

@Composable
private fun VariantPicker(
    modifier: Modifier = Modifier,
    options: List<Example>,
    current: Example,
    onSelect: (Example) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier.fillMaxWidth().semantics { role = Role.DropdownList },
            onClick = { open = true },
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Row(
                modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VariantLabel(modifier = Modifier.weight(1f), example = current)
                Icon(painter = painterResource(R.drawable.ic_down), contentDescription = null)
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    modifier = Modifier.semantics { selected = current == option },
                    text = { VariantLabel(example = option) },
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
private fun VariantLabel(modifier: Modifier = Modifier, example: Example) {
    Column(modifier = modifier) {
        Text(text = stringResource(example.title), style = MaterialTheme.typography.titleMedium)
        example.fixedSize?.let { size ->
            Text(
                text = stringResource(R.string.dimensions, size.width, size.height),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ExampleScreenPreview() {
    JetAdMobAdsTheme {
        ExampleScreenImpl(
            format = Format.Fixed,
            example = Example.Standard,
            onSelect = {},
            onBack = {},
        ) { LoadingAd() }
    }
}
