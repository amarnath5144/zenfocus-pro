package com.zenfocus.pro.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.zenfocus.pro.data.model.SoundPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time 16-bit PCM AudioTrack synthesizer running on a background coroutine thread
 * with smooth fade-in/fade-out and volume control. Zero external .mp3 or .wav dependencies.
 *
 * Presets:
 * 1. Om Chanting (ॐ) [DEFAULT]: Deep resonant 136.1 Hz (Cosmic Om) fundamental sine/triangle wave
 *    layered with warm vocal-like formant harmonics (272.2 Hz, 408.3 Hz) and slow breathing
 *    amplitude modulation (0.12 Hz cycle) to mimic continuous meditative Om chanting.
 * 2. Soft ASMR Rain: Low-pass filtered pink/brown noise generator simulating steady gentle rainfall.
 * 3. Tibetan Singing Bowl: Harmonic bell partials (256 Hz, 512 Hz, 768 Hz) with slow binaural beat shimmer.
 * 4. Deep Forest Wind: Band-pass swept wind noise with subtle low-frequency warmth.
 */
object ProceduralSoundSynthesizer {

    private const val SAMPLE_RATE = 44100
    private const val BUFFER_SAMPLES = 2048
    private const val TWO_PI = 2.0 * PI

    private val synthScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var synthJob: Job? = null

    @Volatile
    private var currentPreset: SoundPreset = SoundPreset.OM_CHANTING

    @Volatile
    private var targetVolume: Float = 0.72f

    @Volatile
    private var shouldFadeOutAndStop: Boolean = false

    @Volatile
    var isPlaying: Boolean = false
        private set

    fun start(preset: SoundPreset = SoundPreset.OM_CHANTING, volume: Float = 0.72f) {
        currentPreset = preset
        targetVolume = volume.coerceIn(0f, 1f)
        shouldFadeOutAndStop = false

        if (synthJob?.isActive == true) {
            return
        }

        synthJob = synthScope.launch {
            runSynthesisLoop()
        }
    }

    fun setPreset(preset: SoundPreset) {
        currentPreset = preset
    }

    fun setVolume(volume: Float) {
        targetVolume = volume.coerceIn(0f, 1f)
    }

    fun stopWithFadeOut() {
        shouldFadeOutAndStop = true
    }

    suspend fun stopImmediate() {
        shouldFadeOutAndStop = true
        synthJob?.cancelAndJoin()
        synthJob = null
        isPlaying = false
    }

    private fun runSynthesisLoop() {
        val minBufferBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(BUFFER_SAMPLES * 2)

        val audioTrack = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        val pcmBuffer = ShortArray(BUFFER_SAMPLES)
        var envelopeGain = 0.0 // Smooth fade-in from 0.0 to 1.0
        val fadeInStep = 1.0 / (SAMPLE_RATE * 1.6)   // ~1.6s smooth fade-in
        val fadeOutStep = 1.0 / (SAMPLE_RATE * 0.75) // ~0.75s smooth fade-out

        // Phase accumulators for Om Chanting (136.1 Hz, 272.2 Hz, 408.3 Hz, 0.12 Hz breathing)
        var omFundPhase = 0.0
        var omSubPhase = 0.0
        var omFormant2Phase = 0.0
        var omFormant3Phase = 0.0
        var omBreathPhase = 0.0
        var omMicroDetunePhase = 0.0

        // State for Soft ASMR Rain (Paul Kellet pink noise + brownian integrator + low-pass filter)
        var b0 = 0.0
        var b1 = 0.0
        var b2 = 0.0
        var brownState = 0.0
        var rainLpState1 = 0.0
        var rainLpState2 = 0.0
        var dropletEnv = 0.0

        // Phase accumulators for Tibetan Singing Bowl (256 Hz, 512 Hz, 768 Hz + binaural shimmer)
        var bowl256Phase = 0.0
        var bowl256ShimmerPhase = 0.0
        var bowl512Phase = 0.0
        var bowl768Phase = 0.0
        var bowlStrikeCyclePhase = 0.0

        // State for Deep Forest Wind (Band-pass swept wind noise + 68 Hz warmth)
        var windBpLow = 0.0
        var windBpBand = 0.0
        var windSweepPhase = 0.0
        var windWarmthPhase = 0.0

        try {
            audioTrack.play()
            isPlaying = true

            while (synthJob?.isActive == true) {
                val activePreset = currentPreset
                val userVol = targetVolume.toDouble()

                for (i in 0 until BUFFER_SAMPLES) {
                    if (shouldFadeOutAndStop) {
                        envelopeGain = (envelopeGain - fadeOutStep).coerceAtLeast(0.0)
                    } else if (envelopeGain < 1.0) {
                        envelopeGain = (envelopeGain + fadeInStep).coerceAtMost(1.0)
                    }

                    val rawSample: Double = when (activePreset) {
                        SoundPreset.OM_CHANTING -> {
                            // 136.1 Hz Cosmic Om fundamental (Earth year frequency)
                            val f1 = 136.1
                            val fSub = 68.05
                            val f2 = 272.2
                            val f3 = 408.3
                            val breathRate = 0.12 // Slow 8.3-second meditative breath cycle

                            omFundPhase = (omFundPhase + TWO_PI * f1 / SAMPLE_RATE) % TWO_PI
                            omSubPhase = (omSubPhase + TWO_PI * fSub / SAMPLE_RATE) % TWO_PI
                            omFormant2Phase = (omFormant2Phase + TWO_PI * f2 / SAMPLE_RATE) % TWO_PI
                            omFormant3Phase = (omFormant3Phase + TWO_PI * f3 / SAMPLE_RATE) % TWO_PI
                            omBreathPhase = (omBreathPhase + TWO_PI * breathRate / SAMPLE_RATE) % TWO_PI
                            omMicroDetunePhase = (omMicroDetunePhase + TWO_PI * (f1 + 0.35) / SAMPLE_RATE) % TWO_PI

                            // Blend sine and soft triangle wave for warm vocal cord resonance
                            val fundSine = sin(omFundPhase)
                            val fundTriangle = (2.0 / PI) * asin(fundSine)
                            val fundamental = 0.68 * fundSine + 0.32 * fundTriangle

                            // Subtle choir chorus detune + sub-octave grounding
                            val chorusDetune = sin(omMicroDetunePhase) * 0.22
                            val subOctave = sin(omSubPhase) * 0.25

                            // Vocal formant harmonics (272.2 Hz "O" vowel body + 408.3 Hz "M" nasal hum)
                            val formantShift = 0.5 + 0.5 * cos(omBreathPhase)
                            val harmonic2 = sin(omFormant2Phase) * (0.24 + 0.12 * formantShift)
                            val harmonic3 = sin(omFormant3Phase) * (0.14 + 0.08 * (1.0 - formantShift))

                            // Breathing amplitude modulation (0.12 Hz cycle)
                            val breathMod = 0.72 + 0.28 * (0.5 + 0.5 * sin(omBreathPhase))

                            ((fundamental * 0.45 + chorusDetune + subOctave + harmonic2 + harmonic3) * breathMod) * 0.65
                        }

                        SoundPreset.SOFT_ASMR_RAIN -> {
                            val white = Random.nextDouble(-1.0, 1.0)
                            // Pink noise filter
                            b0 = 0.99765 * b0 + white * 0.0990460
                            b1 = 0.96300 * b1 + white * 0.2965164
                            b2 = 0.57000 * b2 + white * 1.0526913
                            val pink = (b0 + b1 + b2 + white * 0.1848) * 0.06

                            // Brown noise integration for gentle distant rain rumble
                            brownState = ((brownState + 0.02 * white) / 1.02).coerceIn(-1.0, 1.0)

                            // Gentle random soft leaf patters
                            if (Random.nextDouble() < 0.00045) {
                                dropletEnv = 0.18
                            }
                            dropletEnv *= 0.994
                            val droplet = white * dropletEnv

                            // Cascaded low-pass filter for warm non-harsh ASMR texture
                            val combined = pink * 0.65 + brownState * 0.35 + droplet
                            rainLpState1 += 0.14 * (combined - rainLpState1)
                            rainLpState2 += 0.22 * (rainLpState1 - rainLpState2)
                            rainLpState2 * 0.85
                        }

                        SoundPreset.TIBETAN_SINGING_BOWL -> {
                            // 256 Hz, 512 Hz, 768 Hz harmonic partials + 3.2 Hz theta binaural shimmer
                            bowl256Phase = (bowl256Phase + TWO_PI * 256.0 / SAMPLE_RATE) % TWO_PI
                            bowl256ShimmerPhase = (bowl256ShimmerPhase + TWO_PI * 259.2 / SAMPLE_RATE) % TWO_PI
                            bowl512Phase = (bowl512Phase + TWO_PI * 512.0 / SAMPLE_RATE) % TWO_PI
                            bowl768Phase = (bowl768Phase + TWO_PI * 768.0 / SAMPLE_RATE) % TWO_PI
                            bowlStrikeCyclePhase = (bowlStrikeCyclePhase + TWO_PI * 0.075 / SAMPLE_RATE) % TWO_PI

                            val swell = 0.62 + 0.38 * (0.5 + 0.5 * sin(bowlStrikeCyclePhase))
                            val partial1 = (sin(bowl256Phase) * 0.52 + sin(bowl256ShimmerPhase) * 0.38)
                            val partial2 = sin(bowl512Phase) * 0.24 * swell
                            val partial3 = sin(bowl768Phase) * 0.11 * (1.0 - 0.3 * swell)

                            (partial1 + partial2 + partial3) * swell * 0.55
                        }

                        SoundPreset.DEEP_FOREST_WIND -> {
                            val white = Random.nextDouble(-1.0, 1.0)
                            windSweepPhase = (windSweepPhase + TWO_PI * 0.09 / SAMPLE_RATE) % TWO_PI
                            windWarmthPhase = (windWarmthPhase + TWO_PI * 108.0 / SAMPLE_RATE) % TWO_PI

                            // State-variable band-pass filter sweeping gently between 130 Hz and 340 Hz
                            val cutoffFreq = 195.0 + 115.0 * sin(windSweepPhase)
                            val f = (2.0 * sin(PI * cutoffFreq / SAMPLE_RATE)).coerceIn(0.005, 0.25)
                            val q = 0.22

                            windBpLow += f * windBpBand
                            val high = white - windBpLow - q * windBpBand
                            windBpBand += f * high

                            // Subtle low-frequency forest warmth
                            val warmth = sin(windWarmthPhase) * 0.11 * (0.6 + 0.4 * cos(windSweepPhase))
                            (windBpBand * 0.38 + warmth) * 0.75
                        }
                    }

                    val scaled = (rawSample * envelopeGain * userVol).coerceIn(-0.98, 0.98)
                    pcmBuffer[i] = (scaled * Short.MAX_VALUE).toInt().toShort()
                }

                audioTrack.write(pcmBuffer, 0, BUFFER_SAMPLES)

                if (shouldFadeOutAndStop && abs(envelopeGain) < 0.0005) {
                    break
                }
            }
        } catch (_: Exception) {
            // AudioTrack safely closed in finally block
        } finally {
            isPlaying = false
            runCatching {
                audioTrack.pause()
                audioTrack.flush()
                audioTrack.release()
            }
        }
    }
}
