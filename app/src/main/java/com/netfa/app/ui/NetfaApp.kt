package com.netfa.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.netfa.app.data.NetfaSettings
import com.netfa.app.ui.screens.HomeScreen
import com.netfa.app.ui.screens.OnboardingScreen
import com.netfa.app.viewmodel.NetfaViewModel

@Composable
fun NetfaApp(viewModel: NetfaViewModel) {
    val settings by viewModel.settings.collectAsState()
    Surface(modifier = Modifier.fillMaxSize()) {
        if (settings.animationsEnabled) {
            AnimatedContent(
                targetState = settings.onboardingComplete,
                transitionSpec = {
                    (fadeIn(tween(180)) togetherWith fadeOut(tween(120)))
                        .using(SizeTransform(clip = false))
                },
                label = "onboarding-home"
            ) { complete ->
                AppDestination(complete, settings, viewModel)
            }
        } else {
            AppDestination(settings.onboardingComplete, settings, viewModel)
        }
    }
}

@Composable
private fun AppDestination(
    complete: Boolean,
    settings: NetfaSettings,
    viewModel: NetfaViewModel
) {
    if (complete) {
        HomeScreen(settings, viewModel)
    } else {
        OnboardingScreen(
            selectedAccent = settings.accent,
            onAccentSelected = viewModel::setAccent,
            onFinish = viewModel::finishOnboarding
        )
    }
}
