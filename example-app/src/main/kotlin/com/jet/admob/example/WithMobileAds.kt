package com.jet.admob.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.jet.admob.AdMobAdsUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val initialization = Mutex()

/** Only demos that request an ad need the SDK. The offline gallery can open immediately. */
@Composable
internal fun WithMobileAds(
    loading: @Composable () -> Unit = {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    },
    content: @Composable () -> Unit,
) {
    if (LocalInspectionMode.current) {
        content()
        return
    }

    val app = LocalContext.current.applicationContext
    val ready by produceState(initialValue = MobileAds.isInitialized) {
        if (!value) {
            // Navigation transitions and activity recreation can overlap an in-flight initialization.
            withContext(Dispatchers.IO) {
                initialization.withLock {
                    if (!MobileAds.isInitialized) {
                        MobileAds.initialize(
                            app,
                            InitializationConfig.Builder(AdMobAdsUtil.TestIds.SAMPLE_APP_ID).build(),
                        )
                    }
                }
            }
            value = true
        }
    }
    if (ready) content() else loading()
}
