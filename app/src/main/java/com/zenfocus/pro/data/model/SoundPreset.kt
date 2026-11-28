package com.zenfocus.pro.data.model

enum class SoundPreset(
    val order: Int,
    val displayName: String,
    val subtitle: String,
    val synthesisDescription: String,
    val frequencyTag: String
) {
    OM_CHANTING(
        order = 1,
        displayName = "Om Chanting (ॐ)",
        subtitle = "136.1 Hz Cosmic Om & Breathing Formants",
        synthesisDescription = "Deep resonant 136.1 Hz (Cosmic Om) fundamental sine/triangle wave layered with warm vocal-like formant harmonics (272.2 Hz, 408.3 Hz) and slow breathing amplitude modulation (0.12 Hz cycle).",
        frequencyTag = "136.1 Hz • 0.12 Hz Breath"
    ),
    SOFT_ASMR_RAIN(
        order = 2,
        displayName = "Soft ASMR Rain",
        subtitle = "Low-Pass Filtered Pink & Brown Rainfall",
        synthesisDescription = "Low-pass filtered pink/brown noise generator simulating steady gentle rainfall on sanctuary bamboo leaves.",
        frequencyTag = "Pink/Brown LPF • 480 Hz"
    ),
    TIBETAN_SINGING_BOWL(
        order = 3,
        displayName = "Tibetan Singing Bowl",
        subtitle = "Harmonic Bell Partials & Binaural Shimmer",
        synthesisDescription = "Harmonic bell partials (256 Hz, 512 Hz, 768 Hz) with slow binaural beat shimmer for deep meditative stillness.",
        frequencyTag = "256/512/768 Hz • 4 Hz Theta"
    ),
    DEEP_FOREST_WIND(
        order = 4,
        displayName = "Deep Forest Wind",
        subtitle = "Band-Pass Swept Canopy Breeze",
        synthesisDescription = "Band-pass swept wind noise with subtle low-frequency warmth and slow organic resonance sweeps.",
        frequencyTag = "Band-Pass Sweep • 110-340 Hz"
    );

    companion object {
        val DEFAULT = OM_CHANTING

        fun fromOrdinalOrName(value: String?): SoundPreset {
            if (value.isNullOrBlank()) return DEFAULT
            return entries.firstOrNull { it.name == value } ?: DEFAULT
        }
    }
}
