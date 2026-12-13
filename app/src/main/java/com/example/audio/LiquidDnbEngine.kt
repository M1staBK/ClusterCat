package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * 100% original, copyright-free procedural Liquid Drum & Bass synthesizer and feline SFX engine.
 * Synthesizes 172 BPM breakbeats, warm rolling sub-bass, and lush Rhodes-style maj9 chords
 * in lightweight PCM buffers for smooth performance even on older devices.
 */
class LiquidDnbEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var isLifecycleResumed = true

    private val _musicEnabled = MutableStateFlow(true)
    val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

    private val _sfxEnabled = MutableStateFlow(true)
    val sfxEnabled: StateFlow<Boolean> = _sfxEnabled.asStateFlow()

    private val sampleRate = 22050 // Warm lo-fi/liquid friendly & super light on older CPUs

    fun setMusicEnabled(enabled: Boolean) {
        _musicEnabled.value = enabled
        if (enabled && isLifecycleResumed) {
            startMusicIfNeeded()
        } else {
            stopMusicLoop()
        }
    }

    fun setSfxEnabled(enabled: Boolean) {
        _sfxEnabled.value = enabled
    }

    fun onLifecycleResume() {
        isLifecycleResumed = true
        if (_musicEnabled.value) {
            startMusicIfNeeded()
        }
    }

    fun onLifecyclePause() {
        isLifecycleResumed = false
        stopMusicLoop()
    }

    private fun startMusicIfNeeded() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            delay(400L)
            var track: AudioTrack? = null
            try {
                val minBufBytes = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(sampleRate / 2)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufBytes * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                // 172 BPM -> 1 bar (4 beats) = 1.3953s -> 16th step = 0.0872s
                val stepSeconds = 60.0 / 172.0 / 4.0
                val stepSamples = (sampleRate * stepSeconds).toInt()
                val buffer = ShortArray(stepSamples)

                // Lush Liquid DnB progression: Fmaj9 -> Dm9 -> Bbmaj7 -> C13
                val chordProgressions = arrayOf(
                    doubleArrayOf(174.61, 220.00, 261.63, 329.63, 392.00), // Fmaj9
                    doubleArrayOf(146.83, 174.61, 220.00, 261.63, 329.63), // Dm9
                    doubleArrayOf(116.54, 174.61, 220.00, 293.66, 349.23), // Bbmaj7
                    doubleArrayOf(130.81, 196.00, 233.08, 293.66, 329.63), // C13
                )
                val bassRoots = doubleArrayOf(43.65, 36.71, 58.27, 65.41) // F1, D1, Bb1, C2
                val arpNotes = doubleArrayOf(523.25, 659.25, 783.99, 698.46, 587.33, 440.00)

                // Three original liquid-DnB grooves rotate every bar: a steady pocket,
                // a syncopated shuffle and a lighter half-time variation.
                val kickPatterns = arrayOf(
                    booleanArrayOf(true, false, false, false, false, false, false, false, false, false, true, false, false, false, false, false),
                    booleanArrayOf(true, false, false, false, false, false, true, false, false, false, false, false, true, false, false, false),
                    booleanArrayOf(true, false, false, false, false, false, false, false, true, false, false, false, false, false, true, false),
                )
                val snarePatterns = arrayOf(
                    booleanArrayOf(false, false, false, false, true, false, false, true, false, true, false, false, true, false, false, false),
                    booleanArrayOf(false, false, false, false, true, false, false, false, false, false, true, false, true, false, false, false),
                    booleanArrayOf(false, false, false, false, true, false, false, false, false, false, false, false, true, false, false, false),
                )
                val hatPatterns = arrayOf(
                    booleanArrayOf(true, false, true, true, true, false, true, false, true, false, true, true, true, false, true, true),
                    booleanArrayOf(true, false, true, false, true, true, false, true, true, false, true, false, true, true, false, true),
                    booleanArrayOf(true, false, false, true, true, false, true, false, true, false, false, true, true, false, true, false),
                )
                val bassPatterns = arrayOf(
                    booleanArrayOf(true, false, false, true, false, false, true, false, true, false, false, false, true, false, true, false),
                    booleanArrayOf(true, false, false, false, true, false, true, false, false, false, true, false, true, false, false, false),
                    booleanArrayOf(true, false, false, true, false, false, false, false, true, false, false, true, false, false, true, false),
                )

                var step = 0
                var bar = 0
                var padPhase = 0.0
                var padEnvelope = 0.0
                var bassEnv = 0.0
                var bassPhase = 0.0
                var arpFreq = 0.0
                var arpEnv = 0.0
                var arpPhase = 0.0
                val rng = Random(42)

                while (isActive && _musicEnabled.value && isLifecycleResumed) {
                    val chordIdx = (bar / 2) % chordProgressions.size
                    val chord = chordProgressions[chordIdx]
                    val bassFreq = bassRoots[chordIdx]

                    val groove = (bar % kickPatterns.size)
                    val isKick = kickPatterns[groove][step]
                    val isSnare = snarePatterns[groove][step]
                    val isGhostSnare = (groove == 1 && step == 10) || (groove == 0 && step == 7)
                    val isHat = hatPatterns[groove][step]
                    if (step == 0 && bar % 2 == 0) padEnvelope = 1.0
                    if (bassPatterns[groove][step]) bassEnv = 1.0
                    if (step % (if (groove == 2) 4 else 3) == 0) {
                        arpFreq = arpNotes[(step + bar * (groove + 1)) % arpNotes.size]
                        arpEnv = if (groove == 1) 0.34 else 0.45
                    }

                    for (i in 0 until stepSamples) {
                        val t = i.toDouble() / sampleRate
                        var mix = 0.0

                        // 1. Warm Rhodes Pad Chord
                        var padSum = 0.0
                        for (n in chord.indices) {
                            val freq = chord[n]
                            padSum += sin(2.0 * PI * freq * (padPhase + t)) * 0.14
                        }
                        padEnvelope *= 0.99993
                        mix += padSum * (0.35 + 0.65 * padEnvelope)

                        // 2. Rolling Sub-Bass
                        bassPhase += bassFreq / sampleRate
                        if (bassPhase > 1.0) bassPhase -= 1.0
                        val sub = sin(2.0 * PI * bassPhase) + 0.25 * sin(4.0 * PI * bassPhase)
                        bassEnv *= 0.9994
                        mix += tanh(sub * 1.2) * bassEnv * 0.34

                        // 3. Punchy Liquid Kick
                        if (isKick) {
                            val kEnv = exp(-t * 28.0)
                            val kFreq = 46.0 + 115.0 * exp(-t * 48.0)
                            mix += sin(2.0 * PI * kFreq * t) * kEnv * 0.55
                        }

                        // 4. Snare / Ghost Snare
                        if (isSnare) {
                            val gain = if (isGhostSnare) 0.18 else 0.42
                            val sBody = sin(2.0 * PI * 195.0 * t) * exp(-t * 24.0)
                            val sNoise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 18.0)
                            mix += (sBody * 0.45 + sNoise * 0.55) * gain
                        }

                        // 5. Crisp Liquid Hi-Hat
                        if (isHat) {
                            val hDecay = if (step % 4 == 2) 32.0 else 55.0
                            val hNoise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * hDecay)
                            mix += hNoise * 0.11
                        }

                        // 6. Dreamy Bell Pluck
                        if (arpEnv > 0.01) {
                            arpPhase += arpFreq / sampleRate
                            if (arpPhase > 1.0) arpPhase -= 1.0
                            arpEnv *= 0.9988
                            mix += sin(2.0 * PI * arpPhase) * arpEnv * 0.15
                        }

                        val clamped = (tanh(mix * 0.85) * 24000.0).toInt().coerceIn(-32767, 32767)
                        buffer[i] = clamped.toShort()
                    }

                    padPhase += stepSeconds
                    val written = track.write(buffer, 0, buffer.size)
                    if (written < 0) {
                        delay(50)
                    }

                    step = (step + 1) % 16
                    if (step == 0) bar++
                }
            } catch (t: Throwable) {
                Log.w("LiquidDnbEngine", "Audio loop stopped: ${t.message}")
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playEggTap() = playShortTone(frequencies = doubleArrayOf(520.0, 680.0), durationMs = 75, volume = 0.28)

    fun playMeowChirp() = playSweep(startFreq = 540.0, midFreq = 780.0, endFreq = 460.0, durationMs = 190, volume = 0.34)

    fun playHatchPop() = playArpChime(doubleArrayOf(523.25, 659.25, 783.99, 1046.5), stepMs = 65, volume = 0.36)

    fun playVoidWhoosh() = playSweep(startFreq = 320.0, midFreq = 160.0, endFreq = 70.0, durationMs = 260, volume = 0.32)

    fun playRewardChime() = playArpChime(doubleArrayOf(587.33, 739.99, 880.0, 1174.66), stepMs = 75, volume = 0.38)

    private fun playShortTone(frequencies: DoubleArray, durationMs: Int, volume: Double) {
        if (!_sfxEnabled.value) return
        scope.launch {
            val totalSamples = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 24.0)
                val f = frequencies[(i * frequencies.size / totalSamples).coerceIn(0, frequencies.lastIndex)]
                val sample = sin(2.0 * PI * f * t) * env * volume
                pcm[i] = (sample * 32000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            emitOneShotPcm(pcm)
        }
    }

    private fun playSweep(startFreq: Double, midFreq: Double, endFreq: Double, durationMs: Int, volume: Double) {
        if (!_sfxEnabled.value) return
        scope.launch {
            val totalSamples = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(totalSamples)
            var phase = 0.0
            for (i in 0 until totalSamples) {
                val progress = i.toDouble() / totalSamples
                val freq = if (progress < 0.45) {
                    startFreq + (midFreq - startFreq) * (progress / 0.45)
                } else {
                    midFreq + (endFreq - midFreq) * ((progress - 0.45) / 0.55)
                }
                phase += freq / sampleRate
                val env = sin(PI * progress) * (1.0 - progress * 0.25)
                val tone = sin(2.0 * PI * phase) + 0.22 * sin(4.0 * PI * phase)
                pcm[i] = (tone * env * volume * 26000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            emitOneShotPcm(pcm)
        }
    }

    private fun playArpChime(notes: DoubleArray, stepMs: Int, volume: Double) {
        if (!_sfxEnabled.value) return
        scope.launch {
            val stepSamples = (sampleRate * stepMs) / 1000
            val totalSamples = stepSamples * notes.size + (sampleRate * 140) / 1000
            val pcm = ShortArray(totalSamples)
            for (nIdx in notes.indices) {
                val startIdx = nIdx * stepSamples
                val freq = notes[nIdx]
                for (i in startIdx until totalSamples) {
                    val t = (i - startIdx).toDouble() / sampleRate
                    val env = exp(-t * 11.0)
                    val add = (sin(2.0 * PI * freq * t) + 0.3 * sin(4.0 * PI * freq * t)) * env * volume
                    val mixed = pcm[i] + (add * 16000.0).toInt()
                    pcm[i] = mixed.coerceIn(-32767, 32767).toShort()
                }
            }
            emitOneShotPcm(pcm)
        }
    }

    private suspend fun emitOneShotPcm(pcm: ShortArray) {
        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            delay((pcm.size * 1000L) / sampleRate + 30L)
        } catch (_: Throwable) {
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
