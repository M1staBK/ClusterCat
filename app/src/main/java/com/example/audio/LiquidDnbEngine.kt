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
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/** One procedurally generated Liquid DnB tune. All chords, drums and melodies are original. */
private class DnbTrack(
    val name: String,
    val bpm: Int,
    val chords: Array<IntArray>,
    val bassRoots: IntArray,
    val arp: IntArray,
    val kick: BooleanArray,
    val snare: BooleanArray,
    val ghostSteps: Set<Int>,
    val hat: BooleanArray,
    val bassPattern: BooleanArray,
    val arpEvery: Int,
)

private fun pat(s: String) = BooleanArray(16) { s.getOrElse(it) { '.' } == 'x' }

private fun midiHz(m: Int): Double = 440.0 * 2.0.pow((m - 69) / 12.0)

private val PAT_AMEN = Triple(pat("x.........x....."), pat("....x..x.x..x..."), pat("x.xxx.x.x.xxx.xx"))
private val PAT_TWO_STEP = Triple(pat("x.........x....."), pat("....x.......x..."), pat("x.x.x.x.x.x.x.x."))
private val PAT_ROLLING = Triple(pat("x..x......x....."), pat("....x.......x..x"), pat("xxx.xxx.xxx.xxx."))
private val PAT_HALFTIME = Triple(pat("x.......x......."), pat("........x......."), pat("x.x.x.x.x.x.x.xx"))
private val PAT_SKIP = Triple(pat("x.....x...x....."), pat("....x.......x..."), pat("x.xxx.xxx.xxx.xx"))

private val BASS_A = pat("x..x..x.x...x.x.")
private val BASS_B = pat("x.....x...x.....")
private val BASS_C = pat("x..x....x..x....")
private val BASS_D = pat("x...x...x...x.xx")
private val BASS_E = pat("x..x..x...x..x..")

private const val BARS_PER_TRACK = 24

private val TRACKS: List<DnbTrack> = listOf(
    DnbTrack(
        "Sunday Rain", 172,
        arrayOf(intArrayOf(53, 57, 60, 64, 67), intArrayOf(50, 53, 57, 60, 64), intArrayOf(46, 53, 57, 62, 65), intArrayOf(48, 55, 58, 62, 64)),
        intArrayOf(29, 26, 34, 36), intArrayOf(72, 76, 79, 77, 74, 69),
        PAT_AMEN.first, PAT_AMEN.second, setOf(7, 9), PAT_AMEN.third, BASS_A, 3,
    ),
    DnbTrack(
        "Neon Tides", 174,
        arrayOf(intArrayOf(45, 52, 55, 59, 60), intArrayOf(41, 48, 52, 57, 60), intArrayOf(48, 55, 59, 62, 64), intArrayOf(43, 50, 55, 59, 64)),
        intArrayOf(33, 29, 36, 31), intArrayOf(69, 72, 76, 79, 76, 72),
        PAT_TWO_STEP.first, PAT_TWO_STEP.second, emptySet(), PAT_TWO_STEP.third, BASS_B, 2,
    ),
    DnbTrack(
        "Paper Lanterns", 170,
        arrayOf(intArrayOf(51, 55, 58, 62, 65), intArrayOf(48, 55, 58, 62, 63), intArrayOf(44, 51, 55, 60, 63), intArrayOf(46, 53, 56, 62, 67)),
        intArrayOf(39, 36, 32, 34), intArrayOf(75, 79, 82, 79, 75, 70),
        PAT_ROLLING.first, PAT_ROLLING.second, setOf(15), PAT_ROLLING.third, BASS_C, 3,
    ),
    DnbTrack(
        "Midnight Bodega", 172,
        arrayOf(intArrayOf(50, 53, 57, 60, 64), intArrayOf(43, 50, 53, 58, 62), intArrayOf(46, 53, 57, 60, 62), intArrayOf(45, 50, 55, 57, 64)),
        intArrayOf(38, 31, 34, 33), intArrayOf(74, 77, 81, 77, 72, 69),
        PAT_AMEN.first, PAT_AMEN.second, setOf(7, 9), PAT_AMEN.third, BASS_E, 4,
    ),
    DnbTrack(
        "Catnap Horizon", 168,
        arrayOf(intArrayOf(43, 50, 54, 57, 59), intArrayOf(40, 47, 50, 54, 59), intArrayOf(48, 55, 59, 62, 64), intArrayOf(38, 45, 48, 54, 59)),
        intArrayOf(43, 40, 36, 38), intArrayOf(71, 74, 78, 83, 78, 74),
        PAT_TWO_STEP.first, PAT_TWO_STEP.second, emptySet(), PAT_TWO_STEP.third, BASS_B, 3,
    ),
    DnbTrack(
        "Void Whisper", 174,
        arrayOf(intArrayOf(48, 51, 55, 58, 62), intArrayOf(44, 51, 55, 58, 60), intArrayOf(41, 48, 51, 55, 56), intArrayOf(43, 47, 53, 56, 63)),
        intArrayOf(36, 32, 29, 31), intArrayOf(72, 75, 79, 75, 70, 67),
        PAT_HALFTIME.first, PAT_HALFTIME.second, emptySet(), PAT_HALFTIME.third, BASS_D, 6,
    ),
    DnbTrack(
        "Solar Zoomies", 176,
        arrayOf(intArrayOf(46, 53, 57, 60, 62), intArrayOf(43, 50, 53, 58, 62), intArrayOf(39, 46, 50, 55, 58), intArrayOf(41, 48, 51, 57, 62)),
        intArrayOf(34, 31, 39, 41), intArrayOf(74, 77, 81, 79, 74, 70),
        PAT_ROLLING.first, PAT_ROLLING.second, setOf(15), PAT_ROLLING.third, BASS_A, 2,
    ),
    DnbTrack(
        "Cozy Static", 170,
        arrayOf(intArrayOf(41, 48, 51, 55, 56), intArrayOf(37, 44, 48, 51, 53), intArrayOf(44, 51, 53, 60, 63), intArrayOf(39, 46, 49, 55, 60)),
        intArrayOf(41, 37, 32, 39), intArrayOf(72, 75, 79, 84, 79, 75),
        PAT_SKIP.first, PAT_SKIP.second, setOf(14), PAT_SKIP.third, BASS_E, 3,
    ),
)

/**
 * 100% original, copyright-free procedural Liquid Drum & Bass synthesizer and feline SFX engine.
 * Eight different synthesized tunes (different keys, chord progressions, tempos and breakbeats)
 * rotate automatically, so there are no audio files and no licensing to worry about.
 */
class LiquidDnbEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var isLifecycleResumed = true

    private val _musicEnabled = MutableStateFlow(true)
    val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

    private val _sfxEnabled = MutableStateFlow(true)
    val sfxEnabled: StateFlow<Boolean> = _sfxEnabled.asStateFlow()

    private val _currentTrackName = MutableStateFlow(TRACKS[0].name)
    val currentTrackName: StateFlow<String> = _currentTrackName.asStateFlow()

    @Volatile
    private var nextTrackIndex = 0

    @Volatile
    private var skipRequested = false

    private val sampleRate = 22050 // Warm lo-fi/liquid friendly & super light on older CPUs

    /** Jump to the next tune in the playlist. */
    fun nextTrack() {
        skipRequested = true
    }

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

                var trk = TRACKS[nextTrackIndex % TRACKS.size]
                _currentTrackName.value = trk.name
                var stepSamples = (sampleRate * (60.0 / trk.bpm / 4.0)).toInt()
                var stepSeconds = stepSamples.toDouble() / sampleRate
                var buffer = ShortArray(stepSamples)

                var step = 0
                var bar = 0
                var barsInTrack = 0
                var padPhase = 0.0
                var padEnvelope = 0.0
                var bassEnv = 0.0
                var bassPhase = 0.0
                var arpFreq = 0.0
                var arpEnv = 0.0
                var arpPhase = 0.0
                val rng = Random(42)

                while (isActive && _musicEnabled.value && isLifecycleResumed) {
                    if (skipRequested || barsInTrack >= BARS_PER_TRACK) {
                        skipRequested = false
                        nextTrackIndex = (nextTrackIndex + 1) % TRACKS.size
                        trk = TRACKS[nextTrackIndex]
                        _currentTrackName.value = trk.name
                        stepSamples = (sampleRate * (60.0 / trk.bpm / 4.0)).toInt()
                        stepSeconds = stepSamples.toDouble() / sampleRate
                        buffer = ShortArray(stepSamples)
                        step = 0
                        bar = 0
                        barsInTrack = 0
                        padEnvelope = 0.0
                        bassEnv = 0.0
                        arpEnv = 0.0
                    }

                    val chordIdx = (bar / 2) % trk.chords.size
                    val chord = DoubleArray(trk.chords[chordIdx].size) { midiHz(trk.chords[chordIdx][it]) }
                    val bassFreq = midiHz(trk.bassRoots[chordIdx])

                    val isKick = trk.kick[step]
                    val isSnare = trk.snare[step]
                    val isGhostSnare = step in trk.ghostSteps
                    val isHat = trk.hat[step]
                    if (step == 0 && bar % 2 == 0) padEnvelope = 1.0
                    if (trk.bassPattern[step]) bassEnv = 1.0
                    if (step % trk.arpEvery == 0) {
                        arpFreq = midiHz(trk.arp[(step + bar) % trk.arp.size])
                        arpEnv = 0.45
                    }

                    for (i in 0 until stepSamples) {
                        val t = i.toDouble() / sampleRate
                        var mix = 0.0

                        // 1. Warm Rhodes Pad Chord
                        var padSum = 0.0
                        for (n in chord.indices) {
                            padSum += sin(2.0 * PI * chord[n] * (padPhase + t)) * 0.14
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
                        } else if (isGhostSnare) {
                            val sNoise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 26.0)
                            mix += sNoise * 0.10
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
                    if (step == 0) {
                        bar++
                        barsInTrack++
                    }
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
