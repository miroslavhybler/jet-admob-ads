package com.jet.admob.example.screens

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jet.admob.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

/** Shows the selected recipe and copies its entire source, even when imports are hidden. */
@Composable
internal fun NativeRecipeCode(recipe: NativeRecipe, onDismiss: () -> Unit) {
    var imports by rememberSaveable { mutableStateOf(false) }
    val assets = LocalContext.current.assets
    val code by produceState<String?>(null, recipe) {
        value = withContext(Dispatchers.IO) {
            try {
                assets.open(recipe.assetPath).bufferedReader().use { it.readText() }
            } catch (_: IOException) {
                ""
            }
        }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.safeDrawingPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(painterResource(R.drawable.ic_native_back), stringResource(R.string.native_close_code))
                    }
                    Text(
                        text = recipe.file,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                if (!code.isNullOrEmpty()) {
                    TextButton(
                        onClick = { imports = !imports },
                        modifier = Modifier.padding(start = 4.dp),
                    ) {
                        val label = if (imports) R.string.native_hide_imports else R.string.native_show_imports
                        Text(text = stringResource(id = label))
                    }
                }
                // Start at the first line when switching between the layout and the full file.
                key(imports) {
                    SelectionContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(weight = 1f)
                            .background(color = MaterialTheme.colorScheme.surfaceContainerLow)
                            .verticalScroll(state = rememberScrollState()),
                    ) {
                        Text(
                            text = when (val source = code) {
                                null -> stringResource(R.string.native_loading_source)
                                "" -> stringResource(R.string.native_source_unavailable)
                                else -> if (imports) source else source.substringAfterLast("\nimport ").substringAfter("\n\n")
                            },
                            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(16.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        )
                    }
                }
                CopyRecipe(recipe.file, code)
            }
        }
    }
}

@Composable
private fun CopyRecipe(file: String, code: String?) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var copied by remember(file) { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(2_000)
            copied = false
        }
    }
    Button(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        enabled = !code.isNullOrEmpty(),
        onClick = {
            scope.launch {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(file, code)))
                copied = true
            }
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_native_copy), contentDescription = null)
            Text(
                text = stringResource(id = if (copied) R.string.native_copied else R.string.native_copy),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}
