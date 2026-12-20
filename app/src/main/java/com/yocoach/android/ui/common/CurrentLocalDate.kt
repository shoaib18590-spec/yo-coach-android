package com.yocoach.android.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import java.time.LocalDate

/**
 * Keeps date-scoped screens aligned with the device's local day while visible.
 * The monitor stops when the UI is not STARTED and checks again after resume.
 */
@Composable
fun rememberCurrentLocalDate(): LocalDate {
    val lifecycleOwner = LocalLifecycleOwner.current
    var currentDate by remember { mutableStateOf(LocalDate.now()) }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val observedDate = LocalDate.now()
                if (currentDate != observedDate) currentDate = observedDate
                delay(60_000L)
            }
        }
    }

    return currentDate
}
