package com.sycord.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sycord.app.ui.navigation.SyCordNavHost
import com.sycord.app.ui.state.SyCordViewModel
import com.sycord.app.ui.state.SyCordViewModelFactory
import com.sycord.app.ui.theme.SyCordTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as SyCordApplication

        setContent {
            SyCordTheme {
                val vm: SyCordViewModel = viewModel(
                    factory = SyCordViewModelFactory(app.tokenStore)
                )
                SyCordNavHost(viewModel = vm)
            }
        }
    }
}
