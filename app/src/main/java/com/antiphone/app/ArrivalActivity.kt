package com.antiphone.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.hilt.navigation.compose.hiltViewModel
import com.antiphone.app.ui.arrival.ArrivalRoute
import com.antiphone.app.ui.theme.AntiPhoneTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ArrivalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AntiPhoneTheme {
                ArrivalRoute(
                    viewModel = hiltViewModel(),
                    onDone = { finish() },
                )
            }
        }
    }
}
