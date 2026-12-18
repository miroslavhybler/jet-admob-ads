@file:OptIn(JetAdMobAlpha::class)

package com.jet.admob

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.jet.admob.annotations.JetAdMobAlpha

/** Renders the complete title. Supply a trailing lambda to customize its presentation. */
@JetAdMobAlpha
@Composable
fun NativeAdLayoutScope.Headline(modifier: Modifier = Modifier) {
    Headline(modifier = modifier) { title ->
        Text(text = title, style = MaterialTheme.typography.titleMedium)
    }
}

/** Shows the description when supplied by the advertiser. */
@JetAdMobAlpha
@Composable
fun NativeAdLayoutScope.Body(modifier: Modifier = Modifier) {
    Body(modifier = modifier) { body ->
        Text(text = body, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Shows the advertiser's name when available. */
@JetAdMobAlpha
@Composable
fun NativeAdLayoutScope.Advertiser(modifier: Modifier = Modifier) {
    Advertiser(modifier = modifier) { name ->
        Text(text = name, style = MaterialTheme.typography.labelMedium)
    }
}

/** Fits the complete icon into a 48 dp square. Use [modifier] to change the size. */
@JetAdMobAlpha
@Composable
fun NativeAdLayoutScope.Icon(modifier: Modifier = Modifier) {
    Icon(modifier = modifier.size(48.dp)) { drawable ->
        val bitmap = remember(drawable) {
            drawable.toBitmap(
                width = drawable.intrinsicWidth.coerceAtLeast(1),
                height = drawable.intrinsicHeight.coerceAtLeast(1),
            ).asImageBitmap()
        }
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Fit,
        )
    }
}

/** Uses a full-width [NativeAdActionButton]. The SDK handles clicks on the registered slot. */
@JetAdMobAlpha
@Composable
fun NativeAdLayoutScope.CallToAction(modifier: Modifier = Modifier) {
    CallToAction(modifier = modifier) { label ->
        NativeAdActionButton(
            text = label,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
