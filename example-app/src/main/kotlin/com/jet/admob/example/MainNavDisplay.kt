package com.jet.admob.example

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.jet.admob.example.screens.ExampleScreen
import com.jet.admob.example.screens.GalleryScreen
import kotlinx.serialization.Serializable

@Serializable
private data object Gallery : NavKey

@Composable
fun MainNavDisplay() {
    val backStack = rememberNavBackStack(Gallery)
    val onBack: () -> Unit = {
        if (backStack.size > 1) backStack.removeAt(index = backStack.lastIndex)
    }
    NavDisplay(
        backStack = backStack,
        onBack = onBack,
        entryProvider = entryProvider {
            entry<Gallery> {
                GalleryScreen(onNavigate = { format ->
                    if (backStack.last() == Gallery) backStack.add(format)
                })
            }
            entry<Format> { format ->
                ExampleScreen(format = format, onBack = onBack)
            }
        },
    )
}
