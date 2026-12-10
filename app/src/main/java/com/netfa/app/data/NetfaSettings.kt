package com.netfa.app.data

data class NetfaSettings(
    val onboardingComplete: Boolean = false,
    val accent: AccentChoice = AccentChoice.ELECTRIC_CYAN,
    val blurEnabled: Boolean = false,
    val blurStrength: Float = 12f,
    val animationsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

enum class AccentChoice(val label: String, val argb: Long) {
    ELECTRIC_CYAN("Electric cyan", 0xFF42D9FF),
    VIOLET("Violet", 0xFFB69CFF),
    LIME("Lime", 0xFFB8F36B),
    AMBER("Amber", 0xFFFFC266)
}
