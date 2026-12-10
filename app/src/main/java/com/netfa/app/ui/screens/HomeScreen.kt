package com.netfa.app.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.netfa.app.data.NetfaSettings
import com.netfa.app.ui.components.NetfaCard
import com.netfa.app.viewmodel.NetfaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(settings: NetfaSettings, viewModel: NetfaViewModel) {
    Scaffold(topBar = { TopAppBar(title = { Text("NETFA") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("CONTROL CENTRE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("Your Android toolbox.", style = MaterialTheme.typography.headlineMedium)
            }
            item {
                NetfaCard(settings.blurEnabled, settings.blurStrength) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Phase 1 foundation", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text("NETFA is ready for its first modules.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { SettingsSection(settings, viewModel) }
        }
    }
}

@Composable
private fun SettingsSection(settings: NetfaSettings, viewModel: NetfaViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth().animateContentSize().padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("APPEARANCE & PERFORMANCE", style = MaterialTheme.typography.titleMedium)
        SettingSwitch(
            title = "Interface blur",
            subtitle = "Optional blur accent. Off by default.",
            checked = settings.blurEnabled,
            onCheckedChange = viewModel::setBlurEnabled
        )
        if (settings.blurEnabled) {
            Column(Modifier.fillMaxWidth().animateContentSize()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Blur strength", modifier = Modifier.weight(1f))
                    Text("${settings.blurStrength.toInt()} dp", color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = settings.blurStrength,
                    onValueChange = viewModel::setBlurStrength,
                    valueRange = 0f..30f
                )
                Text(
                    "Higher blur may reduce smoothness on some devices.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingSwitch(
            title = "Animations",
            subtitle = "Enable subtle transitions and interface motion.",
            checked = settings.animationsEnabled,
            onCheckedChange = viewModel::setAnimationsEnabled
        )
        SettingSwitch(
            title = "Haptic feedback",
            subtitle = "Tactile feedback for supported actions.",
            checked = settings.hapticsEnabled,
            onCheckedChange = viewModel::setHapticsEnabled
        )
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
