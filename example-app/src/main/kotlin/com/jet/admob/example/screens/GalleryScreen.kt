package com.jet.admob.example.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.jet.admob.example.Format
import com.jet.admob.example.JetAdMobAdsTheme
import com.jet.admob.example.PlacementArt
import com.jet.admob.example.R

@Composable
internal fun GalleryScreen(onNavigate: (Format) -> Unit) {
    GalleryScreenImpl(onNavigate = onNavigate)
}

@Composable
private fun GalleryScreenImpl(onNavigate: (Format) -> Unit) {
    Scaffold { padding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val width = maxWidth.coerceAtMost(840.dp)
            val columns = ((width - 20.dp) / (152.dp * LocalDensity.current.fontScale))
                .toInt().coerceIn(1, 3)
            val artHeight = (maxHeight * .125f).coerceIn(72.dp, 120.dp)
            Column(
                modifier = Modifier.widthIn(max = width).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.brand),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        modifier = Modifier.semantics { heading() },
                        text = stringResource(R.string.gallery_title),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        modifier = Modifier.padding(bottom = 4.dp),
                        text = stringResource(R.string.gallery_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Format.entries.chunked(columns).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        row.forEach { format ->
                            Card(
                                onClick = { onNavigate(format) },
                                modifier = Modifier.weight(1f).fillMaxHeight().semantics { role = Role.Button },
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            ) {
                                if (row.size == 1) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        PlacementArt(
                                            modifier = Modifier.width(92.dp).height(84.dp),
                                            format = format,
                                        )
                                        FormatLabel(format = format)
                                    }
                                } else {
                                    PlacementArt(
                                        modifier = Modifier.fillMaxWidth().height(artHeight),
                                        format = format,
                                    )
                                    FormatLabel(format = format)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormatLabel(modifier: Modifier = Modifier, format: Format) {
    Column(modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
        Text(
            text = stringResource(format.title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = stringResource(format.summary),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun GalleryScreenPreview() {
    JetAdMobAdsTheme { GalleryScreenImpl(onNavigate = {}) }
}
