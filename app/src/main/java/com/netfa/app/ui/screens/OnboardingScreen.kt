package com.netfa.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.netfa.app.data.AccentChoice

@Composable
fun OnboardingScreen(
    selectedAccent: AccentChoice,
    onAccentSelected: (AccentChoice) -> Unit,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("NETFA", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text("Not enough tools for Android.", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Text(
            "Your phone. Your tools. Your control.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(32.dp))
        Text("Choose your accent", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        AccentChoice.entries.forEach { choice ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                if (choice == selectedAccent) {
                    Button(onClick = { onAccentSelected(choice) }, modifier = Modifier.fillMaxWidth()) {
                        Text("${choice.label}  ✓")
                    }
                } else {
                    OutlinedButton(onClick = { onAccentSelected(choice) }, modifier = Modifier.fillMaxWidth()) {
                        Text(choice.label)
                    }
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
            Text("Enter NETFA")
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "You can change these choices later in Settings.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
