package com.netfa.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.netfa.app.data.SettingsRepository
import com.netfa.app.ui.NetfaApp
import com.netfa.app.ui.theme.NetfaTheme
import com.netfa.app.viewmodel.NetfaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = SettingsRepository(applicationContext)
        setContent {
            val vm: NetfaViewModel = viewModel(factory = NetfaViewModel.factory(repository))
            val settings by vm.settings.collectAsState()
            NetfaTheme(settings = settings) {
                NetfaApp(viewModel = vm)
            }
        }
    }
}
