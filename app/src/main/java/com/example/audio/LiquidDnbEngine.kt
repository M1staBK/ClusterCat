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
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * 100% original, copyright-free procedural music (see [SongSynth]) plus the feline SFX.
 * A playlist of full songs in twelve different styles (see [TrackLibrary]); shuffled or one looping.
 */
class LiquidDnbEngine(private val context: android.content.Context? = null) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var isLifecycleResumed = true

    private val _musicEnabled = MutableStateFlow(true)
    val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

    private val _nowPlaying = MutableStateFlow("")
    val nowPlaying: StateFlow<String> = _nowPlaying.asStateFlow()

    private val _sfxEnabled = MutableStateFlow(true)
    val sfxEnabled: StateFlow<Boolean> = _sfxEnabled.asStateFlow()

    private val prefs = context?.getSharedPreferences("audio", android.content.Context.MODE_PRIVATE)

    private val _musicVolume = MutableStateFlow(prefs?.getFloat("musicVol", 0.8f) ?: 0.8f)
    val musicVolume: StateFlow<Float> = _musicVolume.asStateFlow()

    private val _sfxVolume = MutableStateFlow(prefs?.getFloat("sfxVol", 0.8f) ?: 0.8f)
    val sfxVolume: StateFlow<Float> = _sfxVolume.asStateFlow()

    fun setMusicVolume(v: Float) {
        _musicVolume.value = v.coerceIn(0f, 1f)
        prefs?.edit()?.putFloat("musicVol", _musicVolume.value)?.apply()
    }

    fun setSfxVolume(v: Float) {
        _sfxVolume.value = v.coerceIn(0f, 1f)
        prefs?.edit()?.putFloat("sfxVol", _sfxVolume.value)?.apply()
    }

    private val sampleRate = 22050 // Warm lo-fi/liquid friendly & super light on older CPUs

    /** Names of all songs, in the order [selectTrack] uses. */
    val trackNames: List<String> = TrackLibrary.tracks.map { it.name }

    private val _currentTrackIndex = MutableStateFlow(-1)
    val currentTrackIndex: StateFlow<Int> = _currentTrackIndex.asStateFlow()

    private val _shuffleEnabled = MutableStateFlow(true)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled.asStateFlow()

    /** Track the player asked for; -1 when there is no pending request. */
    private val requestedTrack = AtomicInteger(-1)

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

    /** Plays this song now and keeps looping it (shuffle is switched off). */
    fun selectTrack(index: Int) {
        if (trackNames.isEmpty()) return
        val i = index.coerceIn(0, trackNames.lastIndex)
        _shuffleEnabled.value = false
        requestedTrack.set(i)
        if (!_musicEnabled.value) {
            setMusicEnabled(true)
        } else {
            startMusicIfNeeded()
        }
    }

    /** On: songs play in a shuffled playlist. Off: the current song loops. */
    fun setShuffle(on: Boolean) {
        _shuffleEnabled.value = on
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

                track.setVolume(_musicVolume.value)
                track.play()

                val count = TrackLibrary.tracks.size
                var order = (0 until count).shuffled()
                var next = 0
                var current = _currentTrackIndex.value
                var first = true
                while (isActive && _musicEnabled.value && isLifecycleResumed) {
                    // which song comes next?
                    val asked = requestedTrack.getAndSet(-1)
                    var switchedByRequest = false
                    val idx: Int
                    if (asked >= 0) {
                        idx = asked
                        switchedByRequest = true
                    } else if (!_shuffleEnabled.value && current >= 0) {
                        idx = current // loop the chosen song
                    } else {
                        if (next >= order.size) {
                            order = (0 until count).shuffled()
                            if (order.size > 1 && order.first() == current) order = order.drop(1) + order.first()
                            next = 0
                        }
                        idx = order[next++]
                    }
                    current = idx
                    _currentTrackIndex.value = idx
                    val spec = TrackLibrary.tracks[idx]
                    _nowPlaying.value = spec.name
                    if (switchedByRequest && !first) {
                        // throw away what is still buffered so the new song starts right away
                        try {
                            track.pause()
                            track.flush()
                            track.play()
                        } catch (_: Throwable) {
                        }
                    }
                    first = false
                    val synth = SongSynth(spec, sampleRate)
                    val buffer = ShortArray(synth.maxStepSamples)
                    while (isActive && _musicEnabled.value && isLifecycleResumed && !synth.done) {
                        if (requestedTrack.get() >= 0) break // a new song was picked
                        track.setVolume(_musicVolume.value)
                        val n = synth.renderStep(buffer)
                        val written = track.write(buffer, 0, n)
                        if (written < 0) delay(50)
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
            track.setVolume(_sfxVolume.value)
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
