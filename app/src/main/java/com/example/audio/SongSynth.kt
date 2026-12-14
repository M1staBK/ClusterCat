package com.example.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Original, copyright-free procedural music for ClusterCat.
 *
 * Every track is a full little song (intro, verse, lift, breakdown) with its own tempo, key,
 * chord progression, drum feel, bass line and melody. The melodies are composed from a seeded
 * motif so they repeat and answer themselves like a real tune instead of wandering randomly.
 */

internal fun mtof(m: Int): Double = 440.0 * 2.0.pow((m - 69) / 12.0)

internal enum class Style { LOFI, DNB, HOUSE, DREAM }

internal class TrackSpec(
    val name: String,
    val bpm: Double,
    val swing: Double,
    val style: Style,
    /** Four chords as absolute MIDI notes. */
    val chords: List<IntArray>,
    /** Bass root (MIDI) for each chord. */
    val roots: IntArray,
    /** How many bars each chord lasts. */
    val chordBars: Int,
    /** Pitch classes (0..11) of the key's scale. */
    val scalePcs: IntArray,
    val seed: Int,
    val melodyLow: Int,
    val melodyHigh: Int,
)

internal object TrackLibrary {
    val tracks: List<TrackSpec> = listOf(
        TrackSpec(
            name = "Sunbeam Window",
            bpm = 82.0, swing = 0.16, style = Style.LOFI,
            chords = listOf(
                intArrayOf(57, 60, 64, 67, 71), // Am9
                intArrayOf(53, 57, 60, 64, 67), // Fmaj9
                intArrayOf(55, 59, 62, 64, 67), // Cmaj9 (rootless-ish)
                intArrayOf(52, 55, 59, 62, 66), // Em9
            ),
            roots = intArrayOf(45, 41, 48, 40),
            chordBars = 2,
            scalePcs = intArrayOf(0, 2, 4, 5, 7, 9, 11),
            seed = 11, melodyLow = 69, melodyHigh = 88,
        ),
        TrackSpec(
            name = "Rooftop Roll",
            bpm = 172.0, swing = 0.0, style = Style.DNB,
            chords = listOf(
                intArrayOf(53, 57, 60, 64, 67), // Fmaj9
                intArrayOf(50, 53, 57, 60, 64), // Dm9
                intArrayOf(58, 62, 65, 69, 72), // Bbmaj9
                intArrayOf(48, 52, 58, 62, 64), // C13
            ),
            roots = intArrayOf(41, 38, 46, 36),
            chordBars = 1,
            scalePcs = intArrayOf(5, 7, 9, 10, 0, 2, 4),
            seed = 23, melodyLow = 65, melodyHigh = 86,
        ),
        TrackSpec(
            name = "Moon Bowl",
            bpm = 118.0, swing = 0.06, style = Style.HOUSE,
            chords = listOf(
                intArrayOf(50, 53, 57, 60, 64), // Dm9
                intArrayOf(58, 62, 65, 69, 72), // Bbmaj9
                intArrayOf(55, 58, 62, 65, 69), // Gm9
                intArrayOf(57, 60, 64, 67, 69), // Am7
            ),
            roots = intArrayOf(38, 46, 43, 45),
            chordBars = 2,
            scalePcs = intArrayOf(2, 4, 5, 7, 9, 10, 0),
            seed = 37, melodyLow = 69, melodyHigh = 91,
        ),
        TrackSpec(
            name = "Cardboard Castle",
            bpm = 92.0, swing = 0.12, style = Style.DREAM,
            chords = listOf(
                intArrayOf(55, 59, 62, 66, 69), // Gmaj9-ish
                intArrayOf(52, 55, 59, 62, 66), // Em9
                intArrayOf(48, 52, 55, 59, 62), // Cmaj9
                intArrayOf(50, 54, 57, 59, 64), // D6/9
            ),
            roots = intArrayOf(43, 40, 48, 38),
            chordBars = 2,
            scalePcs = intArrayOf(7, 9, 11, 0, 2, 4, 6),
            seed = 53, melodyLow = 67, melodyHigh = 86,
        ),
        TrackSpec(
            name = "Paper Lantern Rain",
            bpm = 76.0, swing = 0.18, style = Style.LOFI,
            chords = listOf(
                intArrayOf(50, 53, 57, 60, 64), // Dm9
                intArrayOf(55, 58, 62, 65, 69), // Gm9
                intArrayOf(48, 52, 55, 59, 62), // Cmaj9
                intArrayOf(53, 57, 60, 64, 67), // Fmaj9
            ),
            roots = intArrayOf(38, 43, 36, 41),
            chordBars = 2,
            scalePcs = intArrayOf(2, 4, 5, 7, 9, 10, 0),
            seed = 71, melodyLow = 67, melodyHigh = 86,
        ),
        TrackSpec(
            name = "Neon Paws",
            bpm = 174.0, swing = 0.0, style = Style.DNB,
            chords = listOf(
                intArrayOf(57, 60, 64, 67, 71), // Am9
                intArrayOf(55, 59, 62, 66, 69), // G6/9
                intArrayOf(53, 57, 60, 64, 67), // Fmaj9
                intArrayOf(52, 56, 59, 62, 66), // E7#9-ish
            ),
            roots = intArrayOf(45, 43, 41, 40),
            chordBars = 1,
            scalePcs = intArrayOf(9, 11, 0, 2, 4, 5, 7),
            seed = 89, melodyLow = 69, melodyHigh = 88,
        ),
        TrackSpec(
            name = "Midnight Tuna Run",
            bpm = 122.0, swing = 0.05, style = Style.HOUSE,
            chords = listOf(
                intArrayOf(52, 55, 59, 62, 66), // Em9
                intArrayOf(48, 52, 55, 59, 62), // Cmaj9
                intArrayOf(50, 54, 57, 59, 64), // D6/9
                intArrayOf(47, 51, 54, 57, 61), // Bm7b5-ish
            ),
            roots = intArrayOf(40, 36, 38, 35),
            chordBars = 2,
            scalePcs = intArrayOf(4, 6, 7, 9, 11, 0, 2),
            seed = 97, melodyLow = 67, melodyHigh = 90,
        ),
        TrackSpec(
            name = "Yarn Cloud Lullaby",
            bpm = 86.0, swing = 0.10, style = Style.DREAM,
            chords = listOf(
                intArrayOf(53, 57, 60, 64, 67), // Fmaj9
                intArrayOf(55, 59, 62, 66, 69), // G6/9
                intArrayOf(57, 60, 64, 67, 71), // Am9
                intArrayOf(50, 53, 57, 60, 64), // Dm9
            ),
            roots = intArrayOf(41, 43, 45, 38),
            chordBars = 2,
            scalePcs = intArrayOf(5, 7, 9, 10, 0, 2, 4),
            seed = 103, melodyLow = 65, melodyHigh = 86,
        ),
    )
}

private enum class Section(val bars: Int) { INTRO(4), A(8), B(8), BREAK(4) }

private val sectionOrder = listOf(Section.INTRO, Section.A, Section.B, Section.BREAK)
private const val TOTAL_BARS = 24

private class MelShape(val step: Int, val offset: Int, val len: Int, val vel: Double)

private const val K_KICK = 0
private const val K_SNARE = 1
private const val K_HAT = 2
private const val K_BASS = 3
private const val K_PAD = 4
private const val K_BELL = 5
private const val K_CLAP = 6
private const val K_RISER = 7

private class Voice(
    val kind: Int,
    val freq: Double,
    val amp: Double,
    val decay: Double,
    val life: Int,
    val sus: Double = 0.0,
) {
    var age = 0
    var phase = 0.0
    var memA = 0.0
    var memB = 0.0
}

/** Renders one track, one 16th step at a time. */
internal class SongSynth(private val spec: TrackSpec, private val sr: Int) {
    private val rng = Random(spec.seed * 7919 + 13)
    private val noise = Random(spec.seed)
    private val baseStep = sr * 60.0 / spec.bpm / 4.0
    val maxStepSamples: Int = (baseStep * (1.0 + spec.swing)).toInt() + 4

    private val voices = ArrayList<Voice>(48)
    private var stepInBar = 0
    private var bar = 0
    private var sinceKick = 1_000_000
    private var started = 0

    // dotted-eighth echo on the melody
    private val delayLen = (baseStep * 3).toInt().coerceAtLeast(8)
    private val delayBuf = DoubleArray(delayLen)
    private var delayIdx = 0
    private var lpState = 0.0

    var done = false
        private set

    private val pool: IntArray = (spec.melodyLow..spec.melodyHigh).filter { it % 12 in spec.scalePcs }.toIntArray()
    private val phraseA = buildPhrase(Random(spec.seed + 1), busy = false)
    private val phraseAVar = buildPhrase(Random(spec.seed + 2), busy = false)
    private val phraseB = buildPhrase(Random(spec.seed + 3), busy = true)
    private val phraseBVar = buildPhrase(Random(spec.seed + 4), busy = true)

    // ---------- composition ----------

    private fun buildPhrase(r: Random, busy: Boolean): List<List<MelShape>> {
        val templates = listOf(
            intArrayOf(0, 3, 6, 10),
            intArrayOf(2, 6, 8, 12),
            intArrayOf(0, 4, 7, 10, 12),
            intArrayOf(3, 6, 11),
            intArrayOf(0, 2, 6, 8, 11),
            intArrayOf(4, 7, 10, 14),
        )
        val busyTemplates = listOf(
            intArrayOf(0, 2, 4, 7, 10, 12),
            intArrayOf(0, 3, 4, 6, 8, 11, 14),
            intArrayOf(2, 4, 6, 8, 10, 12, 14),
            intArrayOf(0, 3, 6, 7, 10, 12),
        )
        val src = if (busy) busyTemplates else templates
        val firstRhythm = src[r.nextInt(src.size)]
        val bars = ArrayList<List<MelShape>>()
        var cur = r.nextInt(3) - 1
        for (p in 0 until 4) {
            val rhythm = when (p) {
                2 -> firstRhythm
                else -> src[r.nextInt(src.size)]
            }
            val notes = ArrayList<MelShape>()
            for ((i, st) in rhythm.withIndex()) {
                if (p == 1 && i == rhythm.lastIndex && r.nextInt(3) == 0) continue // breathing room
                val move = when (r.nextInt(6)) {
                    0 -> -2
                    1 -> -1
                    2 -> 0
                    3 -> 1
                    4 -> 2
                    else -> if (cur > 1) -2 else 2
                }
                cur = (cur + move).coerceIn(-3, 5)
                if (p == 3 && i == rhythm.lastIndex) cur = 0 // resolve home at the end of the phrase
                val next = if (i < rhythm.lastIndex) rhythm[i + 1] else 16
                val len = (next - st).coerceIn(1, 6)
                val vel = (if (st % 4 == 0) 1.0 else 0.8) * (0.85 + 0.15 * r.nextDouble())
                notes.add(MelShape(st, cur, len, vel))
            }
            bars.add(notes)
        }
        return bars
    }

    private fun chordIndex(absBar: Int) = (absBar / spec.chordBars) % spec.chords.size

    private fun resolve(shape: MelShape, absBar: Int): Int {
        val chord = spec.chords[chordIndex(absBar)]
        val pcs = chord.map { it % 12 }.toSet()
        val center = (spec.melodyLow + spec.melodyHigh) / 2
        var anchor = 0
        var best = Int.MAX_VALUE
        for (i in pool.indices) {
            if (pool[i] % 12 in pcs) {
                val d = abs(pool[i] - center)
                if (d < best) { best = d; anchor = i }
            }
        }
        var idx = (anchor + shape.offset).coerceIn(0, pool.lastIndex)
        if (shape.step % 4 == 0 && pool[idx] % 12 !in pcs) {
            // snap strong beats onto a chord tone
            for (d in 1..3) {
                val up = idx + d
                val dn = idx - d
                if (up <= pool.lastIndex && pool[up] % 12 in pcs) { idx = up; break }
                if (dn >= 0 && pool[dn] % 12 in pcs) { idx = dn; break }
            }
        }
        return pool[idx]
    }

    // ---------- patterns ----------

    private class Pats(
        val kick: List<String>, val snare: List<String>, val hat: List<String>, val bass: List<String>,
    )

    private val pats: Pats = when (spec.style) {
        Style.LOFI -> Pats(
            kick = listOf("x.....x..x......", "x.....x..x...x..", "x..o..x..x......", "x.....x..xo....."),
            snare = listOf("....x.......x...", "....x..o....x..o"),
            hat = listOf("x.x.x.x.x.x.x.x.", "x.xxx.x.x.xxx.x."),
            bass = listOf("x.......x.x.....", "x.....x.x.......", "x.......x...x.x."),
        )
        Style.DNB -> Pats(
            kick = listOf("x.........x.....", "x.........x...x.", "x.....o...x....."),
            snare = listOf("....x.......x...", "....x..o.o..x...", "....x.......x.o."),
            hat = listOf("x.x.x.x.x.x.x.x.", "xoxoxoxoxoxoxoxo"),
            bass = listOf("x..x..x.x..x..x.", "x..x....x..x.x..", "x.x...x.x.....x."),
        )
        Style.HOUSE -> Pats(
            kick = listOf("x...x...x...x...", "x...x...x...x..o"),
            snare = listOf("....x.......x...", "....x.......x..o"),
            hat = listOf("..x...x...x...x.", "..x...x...x...xx"),
            bass = listOf("..x...x...x...x.", "..x..xx...x..x.."),
        )
        Style.DREAM -> Pats(
            kick = listOf("x..x....x.x.....", "x..x....x.x...x."),
            snare = listOf("....x.......x...", "....x.......x..o"),
            hat = listOf("x.x.x.x.x.x.x.x.", "x.xox.x.x.xox.x."),
            bass = listOf("x.....x.x.......", "x..x....x.....x."),
        )
    }

    private fun hit(p: String, step: Int) = p[step % p.length]

    // ---------- scheduling ----------

    private fun sectionAt(absBar: Int): Pair<Section, Int> {
        var b = absBar
        for (s in sectionOrder) {
            if (b < s.bars) return s to b
            b -= s.bars
        }
        return Section.BREAK to 0
    }

    private fun add(v: Voice) {
        if (voices.size > 64) voices.removeAt(0)
        voices.add(v)
    }

    private fun trigger() {
        val (section, barInSec) = sectionAt(bar)
        val st = stepInBar
        val variant = (bar / 2) % 2
        val isFillBar = (bar % 4 == 3) && section != Section.BREAK && section != Section.INTRO
        val stepLenSamples = baseStep.toInt()
        val drums = section == Section.A || section == Section.B
        val houseIntro = spec.style == Style.HOUSE && section == Section.INTRO && barInSec >= 2
        val chordIdx = chordIndex(bar)
        val chord = spec.chords[chordIdx]

        // --- pad chords on chord change
        val chordStartBar = bar % spec.chordBars == 0
        if (st == 0 && chordStartBar) {
            val life = (spec.chordBars * 16 * baseStep).toInt()
            for (n in chord) add(Voice(K_PAD, mtof(n), 0.072, 1.4, life, sus = 0.5))
        }

        // --- rhythmic chord stabs for the club-ish styles
        if ((spec.style == Style.DNB || spec.style == Style.HOUSE) && drums) {
            val stabSteps = if (spec.style == Style.DNB) intArrayOf(6, 10) else intArrayOf(3, 7, 11, 14)
            if (st in stabSteps && (section == Section.B || bar % 2 == 1)) {
                for (n in chord) add(Voice(K_PAD, mtof(n + 12), 0.03, 11.0, (stepLenSamples * 2.5).toInt(), sus = 0.0))
            }
        }

        // --- drums
        if (drums || houseIntro) {
            val kp = pats.kick[if (section == Section.B) (variant + 1) % pats.kick.size else variant % pats.kick.size]
            val k = if (houseIntro) "x...x...x...x..." else kp
            val kc = hit(k, st)
            if (kc != '.' && !(isFillBar && st >= 14 && spec.style != Style.HOUSE)) {
                add(Voice(K_KICK, 0.0, if (kc == 'x') 0.58 else 0.3, 22.0, (sr * 0.38).toInt()))
                sinceKick = 0
            }
        }
        if (drums) {
            val sp = pats.snare[(bar / 2 + (if (section == Section.B) 1 else 0)) % pats.snare.size]
            val sc = hit(sp, st)
            val kindSnare = if (spec.style == Style.HOUSE) K_CLAP else K_SNARE
            if (sc != '.' && !(isFillBar && st >= 12)) {
                add(Voice(kindSnare, 0.0, if (sc == 'x') 0.42 else 0.16, 17.0, (sr * 0.32).toInt()))
            }
            if (isFillBar && st >= 12) {
                // snare roll that builds into the next phrase
                val vel = 0.2 + 0.07 * (st - 12)
                add(Voice(K_SNARE, 0.0, vel, 17.0, (sr * 0.25).toInt()))
                if (spec.style == Style.DNB && st == 14) add(Voice(K_SNARE, 0.0, vel, 17.0, (sr * 0.25).toInt()))
            }
        }
        val hatsOn = drums || section == Section.INTRO
        if (hatsOn) {
            val hp = pats.hat[if (section == Section.B) 1 else 0]
            val hc = hit(hp, st)
            if (hc != '.') {
                val open = spec.style == Style.HOUSE && st % 8 == 2
                val soft = if (section == Section.INTRO) 0.6 else 1.0
                val accent = if (st % 4 == 2) 1.15 else 0.9
                add(Voice(K_HAT, 0.0, (if (hc == 'x') 0.11 else 0.055) * soft * accent, if (open) 16.0 else 62.0, (sr * (if (open) 0.25 else 0.09)).toInt()))
            }
            if (spec.style == Style.HOUSE && drums && st % 2 == 1) {
                add(Voice(K_HAT, 0.0, 0.04, 90.0, (sr * 0.05).toInt()))
            }
        }

        // --- bass
        val bassOn = drums || (section == Section.INTRO && barInSec >= 2 && spec.style != Style.HOUSE)
        if (bassOn) {
            val bp = pats.bass[(bar + (if (section == Section.B) 1 else 0)) % pats.bass.size]
            val bc = hit(bp, st)
            if (bc != '.') {
                var note = spec.roots[chordIdx]
                // occasional octave jump / fifth for movement
                if (st >= 8 && (bar + st) % 5 == 0) note += 12
                else if (st == 14 && bar % 2 == 1) note += 7
                var len = 1
                while (st + len < 16 && hit(bp, st + len) == '.' && len < 4) len++
                val life = (len * baseStep * 0.95).toInt().coerceAtLeast(stepLenSamples)
                val dec = if (spec.style == Style.HOUSE) 7.0 else if (spec.style == Style.DNB) 4.0 else 3.0
                add(Voice(K_BASS, mtof(note), 0.34, dec, life))
            }
        }

        // --- melody
        val melodyBars = when (section) {
            Section.A, Section.B, Section.BREAK -> true
            Section.INTRO -> barInSec == 3
        }
        if (melodyBars) {
            val phraseBar = barInSec % 4
            val second = barInSec >= 4
            val phrase = when (section) {
                Section.B -> if (second && phraseBar == 3) phraseBVar else phraseB
                else -> if (second && phraseBar == 3) phraseAVar else phraseA
            }
            val shapes = phrase[phraseBar]
            for (m in shapes) {
                if (m.step != st) continue
                val midi = resolve(m, bar)
                val life = ((m.len + 5) * baseStep).toInt()
                val gain = (if (spec.style == Style.LOFI || spec.style == Style.DREAM) 0.17 else 0.15) * m.vel
                val dec = if (spec.style == Style.LOFI) 3.6 else if (spec.style == Style.DREAM) 4.2 else 5.5
                add(Voice(K_BELL, mtof(midi), gain, dec, life.coerceAtMost((sr * 1.6).toInt())))
            }
        }

        // --- riser into the next track
        if (bar == TOTAL_BARS - 1 && st == 0) {
            add(Voice(K_RISER, 0.0, 0.12, 0.0, (16 * baseStep).toInt()))
        }
    }

    // ---------- rendering ----------

    /** Renders the next 16th step into [out]; returns the number of samples written. */
    fun renderStep(out: ShortArray): Int {
        if (done) return 0
        trigger()
        val len = (if (stepInBar % 2 == 0) baseStep * (1.0 + spec.swing) else baseStep * (1.0 - spec.swing)).toInt()
            .coerceIn(8, maxStepSamples)
        val lofi = spec.style == Style.LOFI || spec.style == Style.DREAM
        val pump = spec.style == Style.DNB || spec.style == Style.HOUSE
        val lastStep = bar == TOTAL_BARS - 1 && stepInBar == 15

        for (i in 0 until len) {
            var drumMix = 0.0
            var musicMix = 0.0
            var melMix = 0.0

            var vi = 0
            while (vi < voices.size) {
                val v = voices[vi]
                if (v.age >= v.life) {
                    voices.removeAt(vi)
                    continue
                }
                val t = v.age.toDouble() / sr
                val remain = (v.life - v.age).toDouble() / sr
                val rel = if (remain < 0.04) remain / 0.04 else 1.0
                when (v.kind) {
                    K_KICK -> {
                        val f = 44.0 + 120.0 * exp(-t * 42.0)
                        v.phase += f / sr
                        drumMix += sin(2.0 * PI * v.phase) * exp(-t * v.decay) * v.amp * rel
                    }
                    K_SNARE -> {
                        val n = noise.nextDouble() * 2.0 - 1.0
                        val hp = n - v.memA
                        v.memA = n
                        val body = sin(2.0 * PI * 188.0 * t) * exp(-t * 26.0)
                        drumMix += (body * 0.42 + hp * 0.5 * exp(-t * v.decay)) * v.amp * rel
                    }
                    K_CLAP -> {
                        val n = noise.nextDouble() * 2.0 - 1.0
                        val hp = n - v.memA
                        v.memA = n
                        val burst = if (t < 0.036) {
                            val tt = t % 0.012
                            exp(-tt * 260.0)
                        } else exp(-(t - 0.036) * 24.0)
                        drumMix += hp * 0.55 * burst * v.amp * rel
                    }
                    K_HAT -> {
                        val n = noise.nextDouble() * 2.0 - 1.0
                        val hp = n - v.memA
                        v.memA = n
                        drumMix += hp * 0.6 * exp(-t * v.decay) * v.amp * rel
                    }
                    K_BASS -> {
                        v.phase += v.freq / sr
                        if (v.phase >= 1.0) v.phase -= 1.0
                        val s = sin(2.0 * PI * v.phase) + 0.28 * sin(4.0 * PI * v.phase) + 0.08 * sin(6.0 * PI * v.phase)
                        val env = (1.0 - exp(-t * 400.0)) * (0.35 + 0.65 * exp(-t * v.decay))
                        musicMix += tanh(s * 1.15) * env * v.amp * rel
                    }
                    K_PAD -> {
                        val f = v.freq
                        val s = sin(2.0 * PI * f * t) +
                            0.28 * sin(4.0 * PI * f * t) * exp(-t * 6.0) +
                            0.08 * sin(6.0 * PI * f * t) * exp(-t * 11.0)
                        val env = (1.0 - exp(-t * 55.0)) * (v.sus + (1.0 - v.sus) * exp(-t * v.decay))
                        val trem = 1.0 + 0.1 * sin(2.0 * PI * 4.4 * t)
                        musicMix += s * env * trem * v.amp * rel
                    }
                    K_BELL -> {
                        val f = v.freq
                        val s = sin(2.0 * PI * f * t) +
                            0.35 * sin(4.0 * PI * f * t) * exp(-t * 8.0) +
                            0.12 * sin(2.0 * PI * 3.01 * f * t) * exp(-t * 15.0)
                        val env = (1.0 - exp(-t * 140.0)) * exp(-t * v.decay)
                        melMix += s * env * v.amp * rel
                    }
                    K_RISER -> {
                        val n = noise.nextDouble() * 2.0 - 1.0
                        val prog = v.age.toDouble() / v.life
                        val a = 0.02 + 0.55 * prog * prog
                        v.memA += a * (n - v.memA)
                        musicMix += v.memA * prog * prog * v.amp * 2.0
                    }
                }
                v.age++
                vi++
            }

            // echo on the melody
            val echo = delayBuf[delayIdx]
            delayBuf[delayIdx] = melMix + echo * 0.4
            delayIdx = (delayIdx + 1) % delayLen
            val melOut = melMix + echo * 0.5

            // sidechain pump for the club styles
            val duck = if (pump) 1.0 - 0.4 * exp(-sinceKick.toDouble() / sr * 9.0) else 1.0
            sinceKick++

            var mix = drumMix + (musicMix + melOut) * duck

            if (lofi) {
                // tape-ish warmth: gentle low-pass plus a rare vinyl tick
                lpState += 0.5 * (mix - lpState)
                mix = lpState
                if (noise.nextInt(2400) == 0) mix += (noise.nextDouble() - 0.5) * 0.06
            }

            var sample = tanh(mix * 0.9) * 1.05
            // tiny fades at track edges so tracks join without clicks
            val gpos = started
            if (gpos < 400) sample *= gpos / 400.0
            if (lastStep && i >= len - 400) sample *= (len - i) / 400.0
            started++
            out[i] = (sample * 30000.0).toInt().coerceIn(-32767, 32767).toShort()
        }

        stepInBar++
        if (stepInBar == 16) {
            stepInBar = 0
            bar++
            if (bar >= TOTAL_BARS) done = true
        }
        return len
    }
}
