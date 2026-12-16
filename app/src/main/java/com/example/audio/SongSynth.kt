package com.example.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Original, copyright-free procedural music for ClusterCat. Nothing here is sampled or copied:
 * every sound is synthesised from oscillators and noise, every tune is composed in this file.
 *
 * Each track is a small song with its own genre, tempo, key, chords (voice-led), drum kit and
 * groove, bass style, chord instrument, lead instrument, melody motifs, effects and song form
 * (intro / verse / chorus / break / outro). Melodies are built from short motifs that repeat,
 * ask a question and answer it, so they sound like tunes instead of random notes.
 */

internal fun mtof(m: Int): Double = 440.0 * 2.0.pow((m - 69) / 12.0)

private const val TWO_PI = 2.0 * PI

// ---------------------------------------------------------------------------------- instruments

internal enum class Inst {
    // kicks
    K_HOUSE, K_DNB, K_808, K_SOFT, K_CHIP, K_DUB,

    // snares / claps / rim
    S_LOFI, S_CRACK, S_GATED, S_BRUSH, S_CHIP, S_RIM, S_CLAP,

    // hats and percussion
    H_CLOSED, H_OPEN, H_CHIP, H_SHAKER, H_RIDE, T_TOM, P_CONGA, P_WOOD, X_CRASH, X_RISER,

    // bass
    B_SUB, B_REESE, B_PLUCK, B_CHIP, B_ANALOG, B_UPRIGHT, B_NYLON, B_DUB,

    // harmony
    C_RHODES, C_PAD_SAW, C_PAD_SOFT, C_STRINGS, C_ORGAN, C_STAB, C_PIANO,
    C_KS_NYLON, C_KS_KOTO, C_KS_HARP, C_MUSICBOX, C_SKANK,

    // lead
    L_BELL, L_VIBES, L_SAW, L_SQUARE, L_FLUTE, L_PLUCK, L_GLASS, L_REED, L_TRUMPET, L_HARPSI,
}

internal enum class Bed { NONE, VINYL, RAIN, WIND, ROOM }

// layer flags
private const val D = 1 // drums
private const val B = 2 // bass
private const val C = 4 // chord comping
private const val P = 8 // pad
private const val A = 16 // arpeggio
private const val L = 32 // lead melody
private const val X = 64 // extra percussion (shaker, congas...)
private const val K = 128 // kick + hats only (builds)

internal class Part(
    val name: String,
    val bars: Int,
    val layers: Int,
    val level: Double = 1.0,
    /** Level at the end of the part (for fades and builds). Negative = same as [level]. */
    val endLevel: Double = -1.0,
    /** 0 = motif A, 1 = motif B, 2 = hook. */
    val mel: Int = 0,
    /** First bar inside the part where the lead comes in. */
    val leadFrom: Int = 0,
    /** Transposes the lead (semitones, multiples of 12 sound best). */
    val shift: Int = 0,
    /** Drum pattern variant offset. */
    val pv: Int = 0,
)

/** Chord with intervals from the root. */
internal class Chord(val rootPc: Int, val ivs: IntArray) {
    val pcs: IntArray = ivs.map { (rootPc + it) % 12 }.toIntArray()
    val fifthPc: Int get() = (rootPc + 7) % 12
    val thirdPc: Int get() = if (ivs.size > 1) (rootPc + ivs[1]) % 12 else (rootPc + 4) % 12
}

private val CHORD_TYPES: Map<String, IntArray> = mapOf(
    "maj" to intArrayOf(0, 4, 7),
    "m" to intArrayOf(0, 3, 7),
    "5" to intArrayOf(0, 7, 12),
    "sus2" to intArrayOf(0, 2, 7),
    "add9" to intArrayOf(0, 4, 7, 14),
    "maj7" to intArrayOf(0, 4, 7, 11),
    "maj9" to intArrayOf(0, 4, 7, 11, 14),
    "m7" to intArrayOf(0, 3, 7, 10),
    "m9" to intArrayOf(0, 3, 7, 10, 14),
    "7" to intArrayOf(0, 4, 7, 10),
    "9" to intArrayOf(0, 4, 7, 10, 14),
)

internal fun chord(root: Int, type: String): Chord = Chord(root % 12, CHORD_TYPES.getValue(type))

internal class Motif(val text: String)

internal class TrackSpec(
    val name: String,
    val genre: String,
    val bpm: Double,
    val swing: Double = 0.0,
    val beats: Int = 4,
    val stepsPerBeat: Int = 4,
    /** Pitch classes of the key's scale. */
    val scale: IntArray,
    /** Tonic of the melody as a MIDI note: motif degree 0 sits here. */
    val melTonic: Int,
    val melLow: Int,
    val melHigh: Int,
    val chords: List<Chord>,
    val chordBars: Int = 2,
    /** Range of the chord voicings. */
    val voiceLow: Int = 52,
    val voiceHigh: Int = 74,
    val form: List<Part>,
    val motifA: Motif,
    val motifB: Motif,
    val hook: Motif,
    // drums
    val kick: Inst? = null,
    val snare: Inst? = null,
    val hat: Inst? = null,
    val perc: Inst? = null,
    val kickPat: List<String> = emptyList(),
    val snarePat: List<String> = emptyList(),
    val hatPat: List<String> = emptyList(),
    val percPat: List<String> = emptyList(),
    // bass
    val bass: Inst? = null,
    val bassPat: List<String> = emptyList(),
    val bassLow: Int = 33,
    val walking: Boolean = false,
    // harmony
    val chordInst: Inst? = null,
    val chordPat: List<String> = emptyList(),
    val strumMs: Int = 0,
    val padInst: Inst? = null,
    val arpInst: Inst? = null,
    val arpPat: List<String> = emptyList(),
    val arpSeq: IntArray = intArrayOf(0, 1, 2, 3),
    val arpShift: Int = 0,
    val leadInst: Inst,
    // levels
    val kickGain: Double = 1.0,
    val bassGain: Double = 1.0,
    val chordGain: Double = 1.0,
    val padGain: Double = 1.0,
    val arpGain: Double = 1.0,
    val leadGain: Double = 1.0,
    val drumGain: Double = 1.0,
    // fx
    val reverb: Double = 0.2,
    val reverbDecay: Double = 0.8,
    val echoSteps: Int = 0,
    val echoFb: Double = 0.35,
    val echoLevel: Double = 0.25,
    val leadEcho: Double = 0.5,
    val chordEcho: Double = 0.0,
    val bed: Bed = Bed.NONE,
    val bedLevel: Double = 0.5,
    val sidechain: Double = 0.0,
    val tape: Boolean = false,
    val crash: Boolean = false,
    val fills: Boolean = false,
    val riser: Boolean = false,
    val gain: Double = 1.0,
    val seed: Int = 1,
) {
    val stepsPerBar: Int get() = beats * stepsPerBeat
    val totalBars: Int get() = form.sumOf { it.bars }
}

// ------------------------------------------------------------------------------------- library

internal object TrackLibrary {
    val tracks: List<TrackSpec> = listOf(
        // 1 ------------------------------------------------------------ lo-fi hip hop, A minor
        TrackSpec(
            name = "Sunbeam Window", genre = "Lo-fi hip hop", bpm = 78.0, swing = 0.20,
            scale = intArrayOf(9, 11, 0, 2, 4, 5, 7), melTonic = 69, melLow = 62, melHigh = 86,
            chords = listOf(chord(57, "m9"), chord(53, "maj9"), chord(50, "m9"), chord(52, "m7")),
            chordBars = 2, voiceLow = 52, voiceHigh = 72,
            form = listOf(
                Part("intro", 4, P or C, 0.8),
                Part("verse", 8, D or B or C or P or X or L, 1.0, leadFrom = 4),
                Part("verse b", 8, D or B or C or P or X or L, 1.0, mel = 1),
                Part("break", 4, P or C or L, 0.75, mel = 0),
                Part("hook", 8, D or B or C or P or X or L, 1.05, mel = 2),
                Part("outro", 4, P or C or L, 0.8, endLevel = 0.0, mel = 0),
            ),
            motifA = Motif("2:2 6:4 8:3 12:2 18:1 22:2 26:0 30:-1"),
            motifB = Motif("0:4 4:5 6:4 10:2 16:3 20:2 22:1 26:0"),
            hook = Motif("0:2 3:4 6:5 8:4 14:2 16:3 19:4 22:2 28:0"),
            kick = Inst.K_SOFT, snare = Inst.S_LOFI, hat = Inst.H_CLOSED, perc = Inst.H_SHAKER,
            kickPat = listOf("x.....x..x......", "x.....x..x...x..", "x..o..x..x......", "x.....x..xo....."),
            snarePat = listOf("....x.......x...", "....x..o....x..o"),
            hatPat = listOf("x.x.x.x.x.x.x.x.", "x.xox.x.x.xox.xo"),
            percPat = listOf("..o...o...o...o."),
            bass = Inst.B_SUB, bassPat = listOf("x.......x.x.....", "x.....x.x.......", "x.......x...x.x."), bassLow = 33,
            chordInst = Inst.C_RHODES, chordPat = listOf("x.....x....x....", "x.......x.....x."),
            padInst = Inst.C_PAD_SOFT, leadInst = Inst.C_RHODES,
            kickGain = 0.85, bassGain = 0.6, chordGain = 1.15, padGain = 0.6, leadGain = 1.1, drumGain = 0.9,
            reverb = 0.22, reverbDecay = 0.8, echoSteps = 3, echoFb = 0.4, echoLevel = 0.3, leadEcho = 0.45,
            bed = Bed.VINYL, bedLevel = 0.55, tape = true, seed = 11,
        ),
        // 2 ----------------------------------------------------- liquid drum and bass, G minor
        TrackSpec(
            name = "Rooftop Roll", genre = "Liquid drum & bass", bpm = 172.0,
            scale = intArrayOf(7, 9, 10, 0, 2, 3, 5), melTonic = 67, melLow = 60, melHigh = 91,
            chords = listOf(chord(55, "m9"), chord(51, "maj9"), chord(58, "maj9"), chord(53, "7")),
            chordBars = 2, voiceLow = 55, voiceHigh = 76,
            form = listOf(
                Part("intro", 8, P or A or K, 0.8, endLevel = 1.0),
                Part("drop", 16, D or B or P or C or L, 1.0, leadFrom = 8),
                Part("break", 8, P or A or L, 0.8, mel = 1),
                Part("drop b", 16, D or B or P or C or A or L, 1.05, mel = 2),
                Part("drop c", 8, D or B or P or C or A or L, 1.0, mel = 1),
                Part("outro", 8, D or B or P, 0.9, endLevel = 0.0),
            ),
            motifA = Motif("0:4 3:2 6:4 10:5 16:4 19:2 22:3 26:1 28:0"),
            motifB = Motif("2:5 4:4 6:2 8:4 12:5 16:7 20:5 22:4 26:2"),
            hook = Motif("0:7 4:5 6:4 8:5 12:2 16:4 20:5 22:7 24:5 28:4"),
            kick = Inst.K_DNB, snare = Inst.S_CRACK, hat = Inst.H_CLOSED,
            kickPat = listOf("x.........x.....", "x.........x...x.", "x.....o...x....."),
            snarePat = listOf("....x.......x...", "....x..o.o..x...", "....x.......x.o."),
            hatPat = listOf("x.x.x.x.x.x.x.x.", "xoxoxoxoxoxoxoxo"),
            bass = Inst.B_REESE, bassPat = listOf("x..x..x.x..x..x.", "x..x....x..x.x..", "x.x...x.x.....x."), bassLow = 34,
            chordInst = Inst.C_RHODES, chordPat = listOf("..x...x.........", "..x...x...x....."),
            padInst = Inst.C_PAD_SAW,
            arpInst = Inst.L_GLASS, arpPat = listOf("x.x.x.x.x.x.x.x.", "x..x..x.x..x..x."), arpSeq = intArrayOf(0, 2, 1, 3, 2, 4), arpShift = 12,
            leadInst = Inst.L_BELL,
            kickGain = 1.0, bassGain = 0.85, chordGain = 0.7, padGain = 0.7, arpGain = 0.55, leadGain = 0.95, drumGain = 1.0,
            reverb = 0.28, reverbDecay = 0.84, echoSteps = 3, echoFb = 0.42, echoLevel = 0.3, leadEcho = 0.6,
            sidechain = 0.25, crash = true, fills = true, riser = true, seed = 23,
        ),
        // 3 --------------------------------------------------------------- deep house, D minor
        TrackSpec(
            name = "Moon Bowl", genre = "Deep house", bpm = 120.0,
            scale = intArrayOf(2, 4, 5, 7, 9, 10, 0), melTonic = 74, melLow = 62, melHigh = 91,
            chords = listOf(chord(50, "m9"), chord(46, "maj9"), chord(43, "m9"), chord(57, "m7")),
            chordBars = 2, voiceLow = 54, voiceHigh = 74,
            form = listOf(
                Part("intro", 8, K or X or P, 0.85, endLevel = 1.0),
                Part("build", 8, D or B or X or P, 1.0),
                Part("main", 16, D or B or C or P or X or L, 1.0, leadFrom = 8),
                Part("break", 8, P or A or L or C, 0.8, mel = 1),
                Part("main b", 16, D or B or C or P or X or A or L, 1.05, mel = 2),
                Part("outro", 8, K or X or P, 0.9, endLevel = 0.0),
            ),
            motifA = Motif("0:2 6:4 10:2 14:0 16:2 22:4 26:5 30:4"),
            motifB = Motif("2:4 6:5 8:4 10:2 18:4 22:5 24:7 28:5"),
            hook = Motif("0:5 3:5 6:4 8:2 16:4 19:4 22:2 24:0"),
            kick = Inst.K_HOUSE, snare = Inst.S_CLAP, hat = Inst.H_OPEN, perc = Inst.H_SHAKER,
            kickPat = listOf("x...x...x...x...", "x...x...x...x..o"),
            snarePat = listOf("....x.......x...", "....x.......x..o"),
            hatPat = listOf("..O...O...O...O.", "..O...O...O...OO"),
            percPat = listOf("x.xxx.xxx.xxx.xx", "xoxxxoxxxoxxxoxx"),
            bass = Inst.B_PLUCK, bassPat = listOf("..x...x...x...x.", "..x..fx...x..fx.", "..x...x..ox...x."), bassLow = 38,
            chordInst = Inst.C_STAB, chordPat = listOf("..x....x..x..x..", "..x..x..x....x.x"),
            padInst = Inst.C_STRINGS,
            arpInst = Inst.L_PLUCK, arpPat = listOf("x.x.x.x.x.x.x.x."), arpSeq = intArrayOf(0, 1, 2, 3, 2, 1), arpShift = 12,
            leadInst = Inst.L_PLUCK,
            kickGain = 0.95, bassGain = 0.6, chordGain = 0.7, padGain = 0.6, arpGain = 0.4, leadGain = 1.0, drumGain = 0.95,
            reverb = 0.25, reverbDecay = 0.82, echoSteps = 3, echoFb = 0.45, echoLevel = 0.3, leadEcho = 0.6, chordEcho = 0.2,
            sidechain = 0.4, crash = true, fills = true, riser = true, seed = 37,
        ),
        // 4 ------------------------------------------------------------ dream ambient, G lydian
        TrackSpec(
            name = "Cardboard Castle", genre = "Dreamy ambient", bpm = 68.0,
            scale = intArrayOf(7, 9, 11, 1, 2, 4, 6), melTonic = 79, melLow = 67, melHigh = 96,
            chords = listOf(chord(55, "maj9"), chord(50, "maj7"), chord(52, "m9"), chord(57, "add9")),
            chordBars = 2, voiceLow = 55, voiceHigh = 79,
            form = listOf(
                Part("intro", 4, P, 0.7, endLevel = 1.0),
                Part("verse", 8, P or A or L or B, 1.0, leadFrom = 4),
                Part("verse b", 8, P or A or L or B or X, 1.0, mel = 1),
                Part("hook", 8, P or A or L or B or X or K, 1.05, mel = 2),
                Part("outro", 4, P or A, 0.9, endLevel = 0.0),
            ),
            motifA = Motif("0:4 6:2 12:3 16:4 22:5 28:2"),
            motifB = Motif("0:2 8:4 12:3 16:2 24:0"),
            hook = Motif("0:7 8:5 12:4 16:5 24:2 28:4"),
            kick = Inst.K_SOFT, hat = Inst.H_SHAKER, perc = Inst.H_SHAKER,
            kickPat = listOf("x.......x......."), hatPat = listOf("..o...o...o...o."), percPat = listOf("....o.......o..."),
            bass = Inst.B_SUB, bassPat = listOf("x...............", "x.......x......."), bassLow = 31,
            padInst = Inst.C_PAD_SOFT,
            arpInst = Inst.L_GLASS, arpPat = listOf("x..x..x...x.....", "x.....x...x...x."), arpSeq = intArrayOf(0, 2, 3, 1, 4, 2), arpShift = 12,
            leadInst = Inst.L_GLASS,
            kickGain = 0.55, bassGain = 0.7, padGain = 1.0, arpGain = 0.55, leadGain = 1.0, drumGain = 0.6,
            reverb = 0.5, reverbDecay = 0.9, echoSteps = 6, echoFb = 0.55, echoLevel = 0.35, leadEcho = 0.7,
            bed = Bed.WIND, bedLevel = 0.6, seed = 53,
        ),
        // 5 -------------------------------------------------------- koto and rain, D hirajoshi
        TrackSpec(
            name = "Paper Lantern Rain", genre = "Koto & rain", bpm = 64.0,
            scale = intArrayOf(2, 4, 5, 9, 10), melTonic = 74, melLow = 62, melHigh = 93,
            chords = listOf(chord(50, "sus2"), chord(46, "maj"), chord(53, "maj"), chord(57, "5")),
            chordBars = 2, voiceLow = 53, voiceHigh = 76,
            form = listOf(
                Part("intro", 4, X or P, 0.8, endLevel = 1.0),
                Part("verse", 8, A or P or L or B, 1.0, leadFrom = 4),
                Part("verse b", 8, A or P or L or B or D, 1.0, mel = 1),
                Part("hook", 8, A or P or L or B or D, 1.05, mel = 2),
                Part("outro", 4, A or P, 0.9, endLevel = 0.0),
            ),
            motifA = Motif("0:0 4:2 8:1 12:3 16:2 20:1 24:0 28:-2"),
            motifB = Motif("0:3 3:2 6:1 10:2 16:4 20:3 24:2 28:0"),
            hook = Motif("0:4 6:3 8:2 12:3 16:4 20:5 24:4 28:2"),
            perc = Inst.T_TOM,
            percPat = listOf("x.......o...x...", "x.......o......."),
            bass = Inst.B_SUB, bassPat = listOf("x...............", "x.......x......."), bassLow = 38,
            padInst = Inst.C_PAD_SOFT,
            arpInst = Inst.C_KS_KOTO, arpPat = listOf("x.x.x.x.x.x.x.x.", "x.x...x.x.x.x..."), arpSeq = intArrayOf(0, 2, 1, 3, 2, 0), arpShift = 0,
            leadInst = Inst.L_FLUTE,
            bassGain = 0.7, padGain = 0.55, arpGain = 0.85, leadGain = 0.95, drumGain = 0.75,
            reverb = 0.35, reverbDecay = 0.86, echoSteps = 4, echoFb = 0.4, echoLevel = 0.25, leadEcho = 0.35,
            bed = Bed.RAIN, bedLevel = 0.9, seed = 71,
        ),
        // 6 -------------------------------------------------------------- synthwave, F# minor
        TrackSpec(
            name = "Neon Paws", genre = "Synthwave", bpm = 108.0,
            scale = intArrayOf(6, 8, 9, 11, 1, 2, 4), melTonic = 78, melLow = 66, melHigh = 93,
            chords = listOf(chord(54, "m"), chord(50, "maj"), chord(57, "maj"), chord(52, "maj")),
            chordBars = 2, voiceLow = 54, voiceHigh = 75,
            form = listOf(
                Part("intro", 8, P or A, 0.8, endLevel = 1.0),
                Part("verse", 8, D or B or A or P, 1.0),
                Part("chorus", 8, D or B or A or P or L, 1.05, mel = 2),
                Part("verse b", 8, D or B or A or P or L, 1.0, mel = 0),
                Part("break", 4, P or A or L, 0.8, mel = 1),
                Part("chorus b", 8, D or B or A or P or L, 1.1, mel = 2),
                Part("outro", 4, A or P or B, 0.9, endLevel = 0.0),
            ),
            motifA = Motif("0:4 3:4 6:5 8:4 12:2 16:4 19:4 22:5 24:7 28:5"),
            motifB = Motif("0:2 2:4 4:5 8:7 12:5 16:4 18:5 20:7 24:9 28:7"),
            hook = Motif("0:7 4:7 6:5 8:4 10:5 12:7 16:9 20:7 22:5 24:4 28:2"),
            kick = Inst.K_808, snare = Inst.S_GATED, hat = Inst.H_CLOSED, perc = Inst.T_TOM,
            kickPat = listOf("x...x...x...x...", "x...x...x...x..x"),
            snarePat = listOf("....x.......x..."),
            hatPat = listOf("x.x.x.x.x.x.x.x.", "xxx.x.x.xxx.x.xx"),
            bass = Inst.B_ANALOG, bassPat = listOf("x.xxx.xxx.xxx.xx", "x.xox.xxx.xox.xx"), bassLow = 34,
            padInst = Inst.C_STRINGS,
            arpInst = Inst.L_SAW, arpPat = listOf("xxxxxxxxxxxxxxxx"), arpSeq = intArrayOf(0, 1, 2, 3, 2, 1), arpShift = 12,
            leadInst = Inst.L_SAW,
            kickGain = 0.95, bassGain = 0.85, padGain = 0.7, arpGain = 0.32, leadGain = 0.85, drumGain = 1.0,
            reverb = 0.32, reverbDecay = 0.85, echoSteps = 3, echoFb = 0.42, echoLevel = 0.3, leadEcho = 0.55,
            sidechain = 0.15, crash = true, fills = true, riser = true, seed = 89,
        ),
        // 7 ---------------------------------------------------------------- swing jazz, Eb major
        TrackSpec(
            name = "Midnight Tuna Run", genre = "Late-night swing jazz", bpm = 132.0, beats = 4, stepsPerBeat = 3,
            scale = intArrayOf(3, 5, 7, 8, 10, 0, 2), melTonic = 75, melLow = 62, melHigh = 87,
            chords = listOf(chord(53, "m7"), chord(46, "7"), chord(51, "maj7"), chord(48, "m7")),
            chordBars = 1, voiceLow = 53, voiceHigh = 70,
            form = listOf(
                Part("intro", 4, C or B, 0.8),
                Part("head a", 8, D or B or C or L, 1.0),
                Part("head b", 8, D or B or C or L, 1.0, mel = 1),
                Part("solo", 8, D or B or C or L, 1.05, mel = 2),
                Part("head a2", 8, D or B or C or L, 1.0, mel = 0),
                Part("head b2", 8, D or B or C or L, 1.0, mel = 1),
                Part("outro", 4, C or B or L, 0.85, endLevel = 0.0, mel = 0),
            ),
            motifA = Motif("0:4 3:5 5:4 6:2 9:4 12:5 15:7 17:5 18:4 21:2"),
            motifB = Motif("0:2 2:4 3:5 6:7 9:5 11:4 12:2 15:4 18:5 21:4"),
            hook = Motif("0:7 3:5 6:4 9:2 12:4 14:5 15:7 18:5 21:4"),
            kick = Inst.K_SOFT, snare = Inst.S_BRUSH, hat = Inst.H_RIDE,
            kickPat = listOf("o..o..o..o.."),
            snarePat = listOf("..........o.", "...o........", "............"),
            hatPat = listOf("x..x.xx..x.x", "x..x.xx..x.."),
            bass = Inst.B_UPRIGHT, walking = true, bassLow = 33,
            chordInst = Inst.C_PIANO, chordPat = listOf("x.....o..x..", "..o..x.....o", "x........o.."),
            leadInst = Inst.L_TRUMPET,
            kickGain = 0.5, bassGain = 0.75, chordGain = 1.0, leadGain = 1.0, drumGain = 0.9,
            reverb = 0.2, reverbDecay = 0.78, bed = Bed.ROOM, bedLevel = 0.4, seed = 97,
        ),
        // 8 ------------------------------------------------------------------ lullaby, F major
        TrackSpec(
            name = "Yarn Cloud Lullaby", genre = "Music-box lullaby", bpm = 58.0, beats = 4, stepsPerBeat = 3,
            scale = intArrayOf(5, 7, 9, 10, 0, 2, 4), melTonic = 77, melLow = 65, melHigh = 96,
            chords = listOf(chord(53, "add9"), chord(50, "m7"), chord(58, "maj7"), chord(48, "maj")),
            chordBars = 1, voiceLow = 55, voiceHigh = 77,
            form = listOf(
                Part("intro", 2, P or A, 0.8),
                Part("verse", 8, P or A or L, 1.0),
                Part("verse b", 8, P or A or L, 1.0, mel = 1),
                Part("hook", 8, P or A or L or B, 1.05, mel = 2),
                Part("outro", 4, P or A, 0.9, endLevel = 0.0),
            ),
            motifA = Motif("0:2 3:4 6:5 9:4 12:2 15:4 18:2 21:0"),
            motifB = Motif("0:4 3:5 6:7 9:5 12:4 15:2 18:3 21:2"),
            hook = Motif("0:7 3:5 6:4 9:5 12:7 15:5 18:4 21:2"),
            bass = Inst.B_SUB, bassPat = listOf("x...........", "x.....x....."), bassLow = 29,
            padInst = Inst.C_PAD_SOFT,
            arpInst = Inst.C_MUSICBOX, arpPat = listOf("x.x.x.x.x.x.", "x.xxx.x.xxx."), arpSeq = intArrayOf(0, 1, 2, 3, 2, 1), arpShift = 0,
            leadInst = Inst.C_MUSICBOX,
            bassGain = 0.55, padGain = 0.7, arpGain = 0.6, leadGain = 0.85,
            reverb = 0.4, reverbDecay = 0.86, bed = Bed.ROOM, bedLevel = 0.3, gain = 1.4, seed = 103,
        ),
        // 9 ------------------------------------------------------------------ bossa nova, E minor
        TrackSpec(
            name = "Saucer of Milk", genre = "Bossa nova", bpm = 132.0,
            scale = intArrayOf(4, 6, 7, 9, 11, 0, 2), melTonic = 76, melLow = 64, melHigh = 88,
            chords = listOf(chord(52, "m9"), chord(57, "m9"), chord(50, "7"), chord(55, "maj7")),
            chordBars = 1, voiceLow = 52, voiceHigh = 70,
            form = listOf(
                Part("intro", 4, C or X or D, 0.85),
                Part("verse", 8, D or B or C or X or L, 1.0, leadFrom = 4),
                Part("verse b", 8, D or B or C or X or L, 1.0, mel = 1),
                Part("break", 4, C or B or L or X, 0.85, mel = 0),
                Part("hook", 8, D or B or C or X or L, 1.05, mel = 2),
                Part("verse c", 8, D or B or C or X or L, 1.0, mel = 1),
                Part("outro", 4, C or B or X, 0.85, endLevel = 0.0),
            ),
            motifA = Motif("0:4 3:5 6:4 10:2 13:4 16:5 19:4 22:2 26:0"),
            motifB = Motif("0:2 3:4 6:5 8:4 12:2 16:4 19:5 22:7 26:5 29:4"),
            hook = Motif("2:7 6:5 8:4 12:5 18:7 22:5 24:4 28:2"),
            kick = Inst.K_SOFT, snare = Inst.S_RIM, hat = Inst.H_SHAKER, perc = Inst.P_CONGA,
            kickPat = listOf("x.....x.x.....x."),
            snarePat = listOf("x..x..x...x..x.."),
            hatPat = listOf("xoxoxoxoxoxoxoxo"),
            percPat = listOf("..x...x...x...x.", "..x..ox...x...x."),
            bass = Inst.B_NYLON, bassPat = listOf("x.....f...x...f.", "x.....f.x.....f."), bassLow = 33,
            chordInst = Inst.C_KS_NYLON, chordPat = listOf("x..x..x...x..x..", "x..x..x...x...x."), strumMs = 12,
            leadInst = Inst.L_VIBES,
            kickGain = 0.55, bassGain = 0.95, chordGain = 0.9, leadGain = 0.95, drumGain = 0.8,
            reverb = 0.24, reverbDecay = 0.8, bed = Bed.ROOM, bedLevel = 0.2, seed = 113,
        ),
        // 10 ------------------------------------------------------------- 8-bit arcade, C major
        TrackSpec(
            name = "Pixel Pounce", genre = "8-bit arcade chiptune", bpm = 150.0,
            scale = intArrayOf(0, 2, 4, 5, 7, 9, 11), melTonic = 72, melLow = 60, melHigh = 91,
            chords = listOf(chord(48, "maj"), chord(55, "maj"), chord(57, "m"), chord(53, "maj")),
            chordBars = 2, voiceLow = 55, voiceHigh = 76,
            form = listOf(
                Part("intro", 4, A or B, 0.9),
                Part("level 1", 8, D or B or A or L, 1.0),
                Part("level 2", 8, D or B or A or L, 1.0, mel = 1),
                Part("break", 4, A or L, 0.85, mel = 0),
                Part("boss", 8, D or B or A or L, 1.1, mel = 2),
                Part("level 1 again", 8, D or B or A or L, 1.0, mel = 0, shift = 12),
                Part("level 2 again", 8, D or B or A or L, 1.0, mel = 1),
                Part("outro", 4, D or B or A, 0.9, endLevel = 0.0),
            ),
            motifA = Motif("0:4 2:4 4:5 6:4 8:2 12:4 16:5 18:5 20:7 22:5 24:4 28:2"),
            motifB = Motif("0:7 2:5 4:4 6:2 8:4 10:5 12:7 16:9 20:7 24:5 28:4"),
            hook = Motif("0:7 3:7 6:5 8:4 10:5 12:7 16:9 18:7 20:5 22:4 24:2 28:0"),
            kick = Inst.K_CHIP, snare = Inst.S_CHIP, hat = Inst.H_CHIP,
            kickPat = listOf("x...x...x...x...", "x..xx...x..xx..."),
            snarePat = listOf("....x.......x...", "....x.......x.x."),
            hatPat = listOf("x.x.x.x.x.x.x.x.", "xxxxxxxxxxxxxxxx"),
            bass = Inst.B_CHIP, bassPat = listOf("x.x.o.x.x.x.o.x.", "xxo.xxo.xxo.xxo."), bassLow = 36,
            arpInst = Inst.L_SQUARE, arpPat = listOf("xxxxxxxxxxxxxxxx"), arpSeq = intArrayOf(0, 1, 2, 1), arpShift = 12,
            leadInst = Inst.L_SQUARE,
            kickGain = 0.85, bassGain = 0.8, arpGain = 0.2, leadGain = 0.55, drumGain = 0.8,
            reverb = 0.05, reverbDecay = 0.6, echoSteps = 3, echoFb = 0.3, echoLevel = 0.15, leadEcho = 0.3,
            crash = true, fills = true, seed = 131,
        ),
        // 11 ------------------------------------------------- spooky waltz, B harmonic minor
        TrackSpec(
            name = "Spooky Attic Waltz", genre = "Haunted waltz", bpm = 104.0, beats = 3, stepsPerBeat = 4,
            scale = intArrayOf(11, 1, 2, 4, 6, 7, 10), melTonic = 71, melLow = 59, melHigh = 86,
            chords = listOf(chord(47, "m"), chord(43, "maj"), chord(54, "7"), chord(47, "m")),
            chordBars = 2, voiceLow = 50, voiceHigh = 70,
            form = listOf(
                Part("intro", 4, P or A, 0.8),
                Part("verse", 8, P or A or B or C or L or D, 1.0, leadFrom = 4),
                Part("verse b", 8, P or A or B or C or L or D, 1.0, mel = 1),
                Part("break", 4, P or A or L, 0.8, mel = 0),
                Part("hook", 8, P or A or B or C or L or D, 1.05, mel = 2),
                Part("verse c", 8, P or A or B or C or L or D, 1.0, mel = 1),
                Part("outro", 4, P or A, 0.85, endLevel = 0.0),
            ),
            motifA = Motif("0:4 4:5 8:4 12:3 16:2 20:1"),
            motifB = Motif("0:2 4:4 8:5 12:7 16:5 20:4"),
            hook = Motif("0:7 4:5 8:4 12:5 16:4 20:2"),
            kick = Inst.T_TOM, snare = Inst.P_WOOD, kickPat = listOf("x...........", "x.......o..."),
            snarePat = listOf("....x...x...", "....x...x.x."),
            bass = Inst.B_UPRIGHT, bassPat = listOf("x...........", "x.......f..."), bassLow = 35,
            chordInst = Inst.C_ORGAN, chordPat = listOf("....x...x...", "....x...x.x."),
            padInst = Inst.C_STRINGS,
            arpInst = Inst.L_HARPSI, arpPat = listOf("x.x.x.x.x.x.", "x.x.x.x.xxx."), arpSeq = intArrayOf(0, 1, 2, 3, 2, 1), arpShift = 12,
            leadInst = Inst.L_HARPSI,
            kickGain = 0.7, bassGain = 0.85, chordGain = 0.45, padGain = 0.5, arpGain = 0.5, leadGain = 0.9, drumGain = 0.7,
            reverb = 0.4, reverbDecay = 0.88, echoSteps = 3, echoFb = 0.35, echoLevel = 0.2, leadEcho = 0.35,
            bed = Bed.WIND, bedLevel = 0.35, gain = 1.35, seed = 149,
        ),
        // 12 ---------------------------------------------------------------- dub reggae, C minor
        TrackSpec(
            name = "Sleepy Paws Dub", genre = "Dub reggae", bpm = 72.0,
            scale = intArrayOf(0, 2, 3, 5, 7, 8, 10), melTonic = 72, melLow = 60, melHigh = 86,
            chords = listOf(chord(48, "m7"), chord(53, "m7"), chord(48, "m7"), chord(55, "m7")),
            chordBars = 2, voiceLow = 51, voiceHigh = 68,
            form = listOf(
                Part("intro", 4, D or B, 0.9),
                Part("verse", 8, D or B or C or X or L, 1.0, leadFrom = 4),
                Part("verse b", 8, D or B or C or X or L, 1.0, mel = 1),
                Part("dub break", 4, D or B or X, 0.9),
                Part("hook", 8, D or B or C or X or L, 1.05, mel = 2),
                Part("outro", 4, D or B or C, 0.85, endLevel = 0.0),
            ),
            motifA = Motif("0:2 6:4 10:2 16:0 22:1 26:2"),
            motifB = Motif("0:4 6:2 8:4 16:5 22:4 26:2"),
            hook = Motif("0:4 4:5 8:4 12:2 16:4 22:5 26:4"),
            kick = Inst.K_DUB, snare = Inst.S_RIM, hat = Inst.H_CLOSED, perc = Inst.P_WOOD,
            kickPat = listOf("........x......."),
            snarePat = listOf("........x......."),
            hatPat = listOf("x.o.x.o.x.o.x.o."),
            percPat = listOf("...x.......x.o..", "...x....o..x...."),
            bass = Inst.B_DUB, bassPat = listOf("x..x..x.x.......", "x.....x.x..x....", "x..x....x.t.f..."), bassLow = 31,
            chordInst = Inst.C_SKANK, chordPat = listOf("..x...x...x...x."),
            leadInst = Inst.L_REED,
            kickGain = 0.8, bassGain = 0.7, chordGain = 1.1, leadGain = 1.05, drumGain = 0.95,
            reverb = 0.3, reverbDecay = 0.84, echoSteps = 6, echoFb = 0.58, echoLevel = 0.4, leadEcho = 0.7, chordEcho = 0.5,
            bed = Bed.ROOM, bedLevel = 0.3, seed = 167,
        ),
    )
}

// ---------------------------------------------------------------------------------- the engine

private const val BUS_DRUM = 0
private const val BUS_BASS = 1
private const val BUS_HARM = 2
private const val BUS_LEAD = 3

private class Voice(
    val kind: Inst,
    val freq: Double,
    val amp: Double,
    val life: Int,
    val bus: Int,
    val decay: Double = 0.0,
    val rev: Double = 0.0,
    val echo: Double = 0.0,
    var wait: Int = 0,
    val p: Double = 0.0,
) {
    var age = 0
    var ph = 0.0
    var ph2 = 0.0
    var ph3 = 0.0
    var m1 = 0.0
    var m2 = 0.0
    var hold = 0.0
    var hc = 0
    var buf: DoubleArray? = null
    var bi = 0
    var prevX = 0.0
    var apX = 0.0
    var apY = 0.0
    var apC = 0.0
}

private class MelNote(val step: Int, val deg: Int, val len: Int, val vel: Double)

private class Raw(val step: Int, val deg: Int, val len: Int)

/** Renders one track, one step at a time. */
internal class SongSynth(private val spec: TrackSpec, private val sr: Int) {
    private val srD = sr.toDouble()
    private val rng = Random(spec.seed * 7919 + 13)
    private val noise = Random(spec.seed)
    private val spBar = spec.stepsPerBar
    private val baseStep = srD * 60.0 / spec.bpm / spec.stepsPerBeat
    private val swing = if (spec.stepsPerBeat == 4) spec.swing else 0.0
    val maxStepSamples: Int = (baseStep * (1.0 + swing)).toInt() + 4
    private val totalBars = spec.totalBars

    private val voices = ArrayList<Voice>(64)
    private var stepInBar = 0
    private var bar = 0
    private var started = 0
    private var sinceKick = 1_000_000
    private var arpCounter = 0
    private var lastBass = -1
    private var walkNotes = IntArray(spec.beats)

    var done = false
        private set

    private val partStart = IntArray(spec.form.size)

    // voice-led chord voicings
    private val padV: List<IntArray>
    private val compV: List<IntArray>

    init {
        var acc = 0
        for (i in spec.form.indices) {
            partStart[i] = acc
            acc += spec.form[i].bars
        }
        val pads = ArrayList<IntArray>()
        val comps = ArrayList<IntArray>()
        var prevP: IntArray? = null
        var prevC: IntArray? = null
        for (c in spec.chords) {
            val iv = c.ivs.toList()
            val padIv = if (iv.size >= 4) iv.take(4) else iv + listOf(12)
            val compIv = if (iv.size >= 5) iv.drop(1).take(4) else if (iv.size == 4) iv else iv + listOf(iv[1] + 12)
            val pv = voice(padIv.map { (c.rootPc + it) % 12 }.toIntArray(), prevP, spec.voiceLow, spec.voiceHigh)
            val cv = voice(compIv.map { (c.rootPc + it) % 12 }.toIntArray(), prevC, spec.voiceLow, spec.voiceHigh)
            pads.add(pv)
            comps.add(cv)
            prevP = pv
            prevC = cv
        }
        padV = pads
        compV = comps
    }

    private fun voice(pcs: IntArray, prev: IntArray?, lo: Int, hi: Int): IntArray {
        val n = pcs.size
        var best: IntArray? = null
        var bestCost = Double.MAX_VALUE
        val center = (lo + hi) / 2.0
        for (rot in 0 until n) {
            for (base in lo until lo + 12) {
                if (base % 12 != pcs[rot]) continue
                val notes = IntArray(n)
                notes[0] = base
                var last = base
                for (k in 1 until n) {
                    val pc = pcs[(rot + k) % n]
                    var m = last + 1
                    while (m % 12 != pc) m++
                    notes[k] = m
                    last = m
                }
                if (notes[n - 1] > hi + 4) continue
                var cost: Double
                if (prev == null) {
                    cost = abs(notes.average() - center)
                } else {
                    cost = 0.0
                    for (x in notes) {
                        var md = 99
                        for (y in prev) md = min(md, abs(x - y))
                        cost += md
                    }
                    cost += abs(notes.average() - center) * 0.15
                }
                if (cost < bestCost) {
                    bestCost = cost
                    best = notes
                }
            }
        }
        return best ?: IntArray(n) { lo + it * 4 }
    }

    // ---------------- melody: motifs, question and answer
    private val pool: IntArray = (spec.melLow..spec.melHigh).filter { it % 12 in spec.scale }.toIntArray()
    private val tonicIdx: Int = pool.indices.minByOrNull { abs(pool[it] - spec.melTonic) } ?: 0
    private val phrases: Array<Array<List<MelNote>>> = Array(3) { buildPhrases(it) }

    private fun parse(m: Motif): List<Raw> {
        val span = spBar * 2
        val toks = ArrayList<Pair<Int, Int>>()
        for (tok in m.text.trim().split(Regex("\\s+"))) {
            val p = tok.split(":")
            if (p.size < 2) continue
            val s = p[0].toIntOrNull() ?: continue
            val d = p[1].toIntOrNull() ?: continue
            if (s in 0 until span) toks.add(s to d)
        }
        val out = ArrayList<Raw>()
        for ((i, t) in toks.withIndex()) {
            val next = if (i < toks.lastIndex) toks[i + 1].first else span
            out.add(Raw(t.first, t.second, (next - t.first).coerceIn(1, spBar)))
        }
        return out
    }

    private fun variant(notes: List<Raw>, kind: Int, shift: Int): List<Raw> {
        val n = notes.size
        return notes.mapIndexed { i, r ->
            var d = r.deg + shift
            var len = r.len
            if (kind == 1 && i >= n - 2) d += if (i == n - 1) 2 else 1 // question: ends up in the air
            if (kind == 3) {
                if (i == n - 1) {
                    d = 0
                    len = (spBar * 2 - r.step).coerceIn(1, spBar)
                } else if (i == n - 2) d = if (r.deg > 0) 1 else -1 // step into home
            }
            Raw(r.step, d, len)
        }
    }

    private fun buildPhrases(mel: Int): Array<List<MelNote>> {
        val a = parse(spec.motifA)
        val b = parse(spec.motifB)
        val h = parse(spec.hook)
        val base = when (mel) { 1 -> b; 2 -> h; else -> a }
        val alt = when (mel) { 0 -> b; 1 -> a; else -> h }
        val altShift = if (mel == 2) 2 else 0
        val pairs = listOf(
            variant(base, 0, 0),
            variant(base, 1, 0),
            variant(alt, 0, altShift),
            variant(base, 3, 0),
        )
        val bars = Array(8) { emptyList<MelNote>() }
        for ((pi, pair) in pairs.withIndex()) {
            for (bi in 0..1) {
                val lo = bi * spBar
                val list = ArrayList<MelNote>()
                for (r in pair) {
                    if (r.step < lo || r.step >= lo + spBar) continue
                    val vel = if (r.step % spec.stepsPerBeat == 0) 1.0 else 0.82
                    list.add(MelNote(r.step - lo, r.deg, r.len, vel))
                }
                bars[pi * 2 + bi] = list
            }
        }
        return bars
    }

    private fun chordIndex(absBar: Int) = (absBar / spec.chordBars) % spec.chords.size

    private fun resolveMidi(n: MelNote, absBar: Int, shift: Int): Int {
        val chord = spec.chords[chordIndex(absBar)]
        var idx = (tonicIdx + n.deg).coerceIn(0, pool.lastIndex)
        if (n.step % spec.stepsPerBeat == 0 && n.vel >= 1.0 && pool[idx] % 12 !in chord.pcs) {
            for (d in 1..2) {
                val up = idx + d
                val dn = idx - d
                if (dn >= 0 && pool[dn] % 12 in chord.pcs) { idx = dn; break }
                if (up <= pool.lastIndex && pool[up] % 12 in chord.pcs) { idx = up; break }
            }
        }
        return pool[idx] + shift
    }

    // ---------------- helpers
    private fun add(v: Voice) {
        if (voices.size > 96) voices.removeAt(0)
        voices.add(v)
    }

    private fun hit(p: List<String>, idx: Int, step: Int): Char {
        if (p.isEmpty()) return '.'
        val s = p[idx % p.size]
        return s[step % s.length]
    }

    private fun placeBass(pc: Int, near: Int?, lo: Int, span: Int): Int {
        var best = lo
        var bd = Int.MAX_VALUE
        for (m in lo until lo + span) {
            if (m % 12 != pc) continue
            val d = if (near == null) m - lo else abs(m - near)
            if (d < bd) {
                bd = d
                best = m
            }
        }
        return best
    }

    private fun partIndexAt(absBar: Int): Int {
        for (i in spec.form.indices.reversed()) if (absBar >= partStart[i]) return i
        return 0
    }

    private fun levelAt(part: Part, barInPart: Int): Double {
        val end = if (part.endLevel < 0.0) part.level else part.endLevel
        val f = (barInPart + stepInBar / spBar.toDouble()) / part.bars
        return part.level + (end - part.level) * f
    }

    // ---------------- scheduling
    private fun trigger() {
        val pi = partIndexAt(bar)
        val part = spec.form[pi]
        val barInPart = bar - partStart[pi]
        val layers = part.layers
        val st = stepInBar
        val lvl = levelAt(part, barInPart)
        val chIdx = chordIndex(bar)
        val chord = spec.chords[chIdx]
        val spb = spec.stepsPerBeat
        val drums = layers and D != 0
        val kickOnly = layers and K != 0
        val lastBarOfPart = barInPart == part.bars - 1
        val nextPart = if (pi + 1 < spec.form.size) spec.form[pi + 1] else null
        val fillBar = spec.fills && drums && barInPart % 4 == 3 && !(lastBarOfPart && nextPart == null)
        val pv = (barInPart / 2) + part.pv

        // crash at the start of a drum section
        if (spec.crash && st == 0 && barInPart == 0 && drums && pi > 0) {
            val prevLayers = spec.form[pi - 1].layers
            if (prevLayers and D == 0 || prevLayers and K != 0) {
                add(Voice(Inst.X_CRASH, 0.0, 0.16 * lvl, (srD * 1.1).toInt(), BUS_DRUM, rev = 0.3))
            }
        }
        // riser into a drum section
        if (spec.riser && lastBarOfPart && st == 0 && nextPart != null && nextPart.layers and D != 0 && !drums) {
            add(Voice(Inst.X_RISER, 0.0, 0.12, (spBar * baseStep).toInt(), BUS_LEAD, rev = 0.2))
        }

        // pad on chord change
        val chordStart = bar % spec.chordBars == 0
        val padInst = spec.padInst
        if (layers and P != 0 && padInst != null && st == 0 && chordStart) {
            val life = (spec.chordBars * spBar * baseStep).toInt()
            val pv2 = padV[chIdx]
            val amp = 0.085 * spec.padGain * lvl / sqrt(pv2.size / 3.0)
            for (n in pv2) add(Voice(padInst, mtof(n), amp, life, BUS_HARM, rev = 0.55, echo = spec.chordEcho * 0.3))
            if (padInst == Inst.C_PAD_SOFT || padInst == Inst.C_PAD_SAW) {
                add(Voice(padInst, mtof(pv2[0] - 12), amp * 0.8, life, BUS_HARM, rev = 0.4))
            }
        }

        // chord comping
        val chordInst = spec.chordInst
        if (layers and C != 0 && chordInst != null) {
            val ch = hit(spec.chordPat, barInPart / 2 + part.pv, st)
            if (ch != '.') {
                val vel = if (ch == 'o') 0.55 else 1.0
                val v = compV[chIdx]
                val amp = 0.11 * spec.chordGain * lvl * vel / sqrt(v.size / 3.0)
                val strum = (spec.strumMs * srD / 1000.0).toInt()
                val tail = when (chordInst) {
                    Inst.C_RHODES -> 2.4
                    Inst.C_PIANO -> 1.8
                    Inst.C_STAB -> 0.35
                    Inst.C_SKANK -> 0.22
                    Inst.C_KS_NYLON -> 1.6
                    Inst.C_ORGAN -> 0.7
                    else -> 1.0
                }
                for ((i, n) in v.withIndex()) {
                    val life = (tail * srD).toInt()
                    val wait = i * strum + (if (chordInst == Inst.C_PIANO) rng.nextInt(0, 500) else 0)
                    if (chordInst == Inst.C_KS_NYLON) add(ks(chordInst, mtof(n), amp * 1.1, life, BUS_HARM, 0.9955, 0.35, 0.3, 0.0, wait))
                    else if (chordInst == Inst.C_SKANK) add(ks(chordInst, mtof(n), amp * 1.2, life, BUS_HARM, 0.93, 0.7, 0.25, spec.chordEcho, wait))
                    else add(Voice(chordInst, mtof(n), amp, life, BUS_HARM, decay = if (chordInst == Inst.C_STAB) 11.0 else 2.2, rev = 0.3, echo = spec.chordEcho, wait = wait))
                }
            }
        }

        // arpeggio
        val arpInst = spec.arpInst
        if (layers and A != 0 && arpInst != null) {
            val ah = hit(spec.arpPat, barInPart / 4, st)
            if (ah != '.') {
                val v = compV[chIdx]
                val k = spec.arpSeq[arpCounter % spec.arpSeq.size]
                arpCounter++
                val note = v[k % v.size] + 12 * (k / v.size) + spec.arpShift
                val amp = 0.1 * spec.arpGain * lvl * (if (ah == 'o') 0.6 else 1.0)
                addLeadVoice(arpInst, note, amp, (baseStep * 2.5).toInt(), 0.4, true)
            }
        }

        // drums
        val kickInst = spec.kick
        if ((drums || kickOnly) && kickInst != null) {
            val kp = hit(spec.kickPat, pv, st)
            if (kp != '.' && !(fillBar && st >= spBar - 2 && kickInst != Inst.K_CHIP)) {
                val kv = if (kp == 'o') 0.4 else 1.0
                add(Voice(kickInst, 0.0, 0.55 * spec.kickGain * spec.drumGain * kv * lvl, (srD * 0.45).toInt(), BUS_DRUM))
                sinceKick = 0
            }
        }
        val snareInst = spec.snare
        if (drums && snareInst != null) {
            val sp = hit(spec.snarePat, pv, st)
            val rollStart = spBar - 4
            if (sp != '.' && !(fillBar && st >= rollStart)) {
                val sv = when (sp) { 'o' -> 0.38; 'X' -> 1.25; else -> 1.0 }
                val base = when (snareInst) {
                    Inst.S_BRUSH -> 0.2
                    Inst.S_RIM -> 0.3
                    Inst.P_WOOD -> 0.3
                    else -> 0.4
                }
                val pitch = if (snareInst == Inst.P_WOOD) 900.0 + 100.0 * (st % 3) else 0.0
                add(Voice(snareInst, pitch, base * spec.drumGain * sv * lvl, (srD * 0.55).toInt(), BUS_DRUM, rev = if (snareInst == Inst.S_GATED) 0.0 else 0.35))
            }
            if (fillBar && st >= rollStart) {
                val vel = 0.25 + 0.08 * (st - rollStart)
                if (snareInst == Inst.S_GATED && spec.perc == Inst.T_TOM) {
                    val f = 220.0 * 2.0.pow(-(st - rollStart) / 6.0)
                    add(Voice(Inst.T_TOM, f, 0.4 * spec.drumGain * lvl, (srD * 0.4).toInt(), BUS_DRUM, rev = 0.25))
                } else {
                    add(Voice(snareInst, 0.0, vel * 0.8 * spec.drumGain * lvl, (srD * 0.3).toInt(), BUS_DRUM, rev = 0.3))
                }
            }
        }
        val hatInst = spec.hat
        if ((drums || kickOnly) && hatInst != null) {
            val hc = hit(spec.hatPat, pv, st)
            if (hc != '.') {
                val open = hc == 'O'
                val kind = if (open) Inst.H_OPEN else hatInst
                val hv = if (hc == 'o') 0.5 else 1.0
                val accent = if (st % spb == spb / 2) 1.1 else 0.95
                val base = when (kind) {
                    Inst.H_RIDE -> 0.1
                    Inst.H_SHAKER -> 0.13
                    Inst.H_OPEN -> 0.075
                    else -> 0.1
                }
                val ride = kind == Inst.H_RIDE
                val lifeS = if (open) 0.3 else if (ride) 0.45 else 0.12
                add(Voice(kind, 0.0, base * spec.drumGain * hv * accent * lvl, (srD * lifeS).toInt(), BUS_DRUM, rev = if (ride) 0.2 else 0.1))
            }
        }
        val percInst = spec.perc
        if (percInst != null && (layers and X != 0 || (drums && percInst == Inst.T_TOM && spec.kick == null))) {
            val pc = hit(spec.percPat, pv, st)
            if (pc != '.') {
                val pvv = if (pc == 'o') 0.5 else 1.0
                val freq = when (percInst) {
                    Inst.T_TOM -> 98.0 + 12.0 * (pv % 2)
                    Inst.P_CONGA -> if (st % 8 < 4) 235.0 else 190.0
                    Inst.P_WOOD -> 900.0 + 120.0 * (st % 3)
                    else -> 0.0
                }
                val base = when (percInst) {
                    Inst.H_SHAKER -> 0.11
                    Inst.T_TOM -> 0.42
                    Inst.P_CONGA -> 0.3
                    Inst.P_WOOD -> 0.2
                    else -> 0.15
                }
                val lifeS = if (percInst == Inst.T_TOM) 0.7 else 0.2
                add(Voice(percInst, freq, base * spec.drumGain * pvv * lvl, (srD * lifeS).toInt(), BUS_DRUM, rev = if (percInst == Inst.T_TOM) 0.5 else 0.12))
            }
        }

        // bass
        val bassInst = spec.bass
        if (layers and B != 0 && bassInst != null) {
            if (spec.walking) {
                if (st == 0) planWalk(chIdx)
                if (st % spb == 0) {
                    val beat = st / spb
                    val note = walkNotes[beat.coerceIn(0, walkNotes.lastIndex)]
                    add(Voice(bassInst, mtof(note), 0.36 * spec.bassGain * lvl, (spb * baseStep * 1.05).toInt(), BUS_BASS, decay = 4.0))
                }
            } else if (spec.bassPat.isNotEmpty()) {
                val pat = spec.bassPat[(barInPart + part.pv) % spec.bassPat.size]
                val bc = pat[st % pat.length]
                if (bc != '.') {
                    var pc = chord.rootPc
                    var octave = 0
                    when (bc) {
                        'f' -> pc = chord.fifthPc
                        't' -> pc = chord.thirdPc
                        'o' -> octave = 12
                    }
                    var len = 1
                    while (st + len < pat.length && pat[st + len] == '.' && len < 8) len++
                    val note = placeBass(pc, null, spec.bassLow, 12) + octave
                    val life = (len * baseStep * 0.95).toInt().coerceAtLeast(baseStep.toInt())
                    val dec = when (bassInst) { Inst.B_PLUCK -> 7.0; Inst.B_REESE -> 3.5; Inst.B_SUB -> 3.0; else -> 4.0 }
                    add(Voice(bassInst, mtof(note), 0.36 * spec.bassGain * lvl, life, BUS_BASS, decay = dec))
                }
            }
        }

        // lead melody
        if (layers and L != 0 && barInPart >= part.leadFrom) {
            val cyc = phrases[part.mel.coerceIn(0, 2)][(barInPart - part.leadFrom) % 8]
            for (m in cyc) {
                if (m.step != st) continue
                val midi = resolveMidi(m, bar, part.shift)
                val gain = 0.16 * spec.leadGain * m.vel * lvl * (0.92 + 0.16 * rng.nextDouble())
                addLeadVoice(spec.leadInst, midi, gain, (m.len * baseStep).toInt(), spec.leadEcho, false)
            }
        }
    }

    private fun planWalk(chIdx: Int) {
        val c = spec.chords[chIdx]
        val next = spec.chords[(chIdx + 1) % spec.chords.size]
        val span = 19
        val seventh = if (c.ivs.size > 3) (c.rootPc + c.ivs[3]) % 12 else c.fifthPc
        val notes = IntArray(spec.beats)
        val prev = if (lastBass >= 0) lastBass else null
        notes[0] = placeBass(c.rootPc, prev, spec.bassLow, span)
        if (spec.beats >= 2) {
            val pc = if (bar % 2 == 0) c.thirdPc else c.fifthPc
            notes[1] = placeBass(pc, notes[0], spec.bassLow, span)
        }
        if (spec.beats >= 4) {
            val pc = if (bar % 2 == 0) c.fifthPc else seventh
            notes[2] = placeBass(pc, notes[1], spec.bassLow, span)
        }
        val targetPc = if ((bar + 1) % spec.chordBars == 0) next.rootPc else c.rootPc
        val target = placeBass(targetPc, notes[(spec.beats - 2).coerceAtLeast(0)], spec.bassLow, span)
        val approachPc = (targetPc + (if (bar % 2 == 0) 11 else 1)) % 12
        notes[spec.beats - 1] = placeBass(approachPc, target, spec.bassLow, span)
        walkNotes = notes
        lastBass = notes.last()
    }

    private fun ks(kind: Inst, f: Double, amp: Double, life: Int, bus: Int, g: Double, bright: Double, rev: Double, echo: Double, wait: Int): Voice {
        val v = Voice(kind, f, amp, life, bus, decay = g, rev = rev, echo = echo, wait = wait, p = bright)
        val d = srD / f - 0.5
        val n = d.toInt().coerceAtLeast(2)
        val fr = d - n
        v.apC = (1.0 - fr) / (1.0 + fr)
        val b = DoubleArray(n)
        var lpn = 0.0
        for (i in 0 until n) {
            val x = noise.nextDouble() * 2.0 - 1.0
            lpn += (0.25 + 0.75 * bright) * (x - lpn)
            b[i] = lpn
        }
        v.buf = b
        return v
    }

    private fun addLeadVoice(kind: Inst, midi: Int, amp: Double, lifeSamples: Int, echo: Double, arp: Boolean) {
        val f = mtof(midi)
        when (kind) {
            Inst.C_KS_KOTO -> add(ks(kind, f, amp * 2.2, (srD * 1.8).toInt(), BUS_LEAD, 0.9985, 0.9, 0.35, echo * 0.5, 0))
            Inst.L_HARPSI -> add(ks(kind, f, amp * 2.0, (srD * 1.1).toInt(), BUS_LEAD, 0.9955, 1.0, 0.3, echo, 0))
            Inst.C_KS_HARP -> add(ks(kind, f, amp * 2.0, (srD * 1.8).toInt(), BUS_LEAD, 0.9985, 0.5, 0.35, echo, 0))
            else -> {
                val sustained = kind == Inst.L_SAW || kind == Inst.L_FLUTE || kind == Inst.L_REED || kind == Inst.L_TRUMPET || kind == Inst.L_SQUARE
                val tail = when (kind) {
                    Inst.L_BELL -> 1.5
                    Inst.L_GLASS -> 2.4
                    Inst.L_VIBES -> 1.6
                    Inst.C_RHODES -> 1.6
                    Inst.C_MUSICBOX -> 1.8
                    Inst.L_PLUCK -> 0.5
                    else -> 0.12
                }
                val life = if (sustained) lifeSamples + (0.1 * srD).toInt() else lifeSamples + (tail * srD).toInt()
                val decay = when (kind) {
                    Inst.L_BELL -> 4.2
                    Inst.L_GLASS -> 1.7
                    Inst.L_VIBES -> 1.9
                    Inst.C_RHODES -> 2.6
                    Inst.C_MUSICBOX -> 2.4
                    Inst.L_PLUCK -> 5.0
                    else -> 0.0
                }
                val duty = if (kind == Inst.L_SQUARE) (if (arp) 0.125 else 0.25) else 0.0
                add(Voice(kind, f, amp, life.coerceAtLeast(200), BUS_LEAD, decay = decay, rev = 0.35, echo = echo, p = duty))
            }
        }
    }

    // ---------------- reverb and echo
    private val combLens = intArrayOf((srD * 0.0253).toInt(), (srD * 0.0269).toInt(), (srD * 0.0290).toInt(), (srD * 0.0307).toInt())
    private val combBufs = Array(4) { DoubleArray(combLens[it]) }
    private val combIdx = IntArray(4)
    private val combLp = DoubleArray(4)
    private val apLens = intArrayOf((srD * 0.0051).toInt(), (srD * 0.0126).toInt())
    private val apBufs = Array(2) { DoubleArray(apLens[it]) }
    private val apIdx = IntArray(2)
    private val echoLen = if (spec.echoSteps > 0) (baseStep * spec.echoSteps).toInt().coerceAtLeast(16) else 16
    private val echoBuf = DoubleArray(echoLen)
    private var echoIdx = 0
    private var echoLp = 0.0
    private var lofiLp = 0.0
    private var lofiLp2 = 0.0
    private var rainA = 0.0
    private var rainB = 0.0
    private var windA = 0.0
    private var windB = 0.0
    private var hissA = 0.0
    private var dcState = 0.0

    private fun reverbProcess(x: Double): Double {
        var sum = 0.0
        val fb = spec.reverbDecay
        for (c in 0 until 4) {
            val buf = combBufs[c]
            val i = combIdx[c]
            val y = buf[i]
            combLp[c] += 0.45 * (y - combLp[c])
            buf[i] = x + combLp[c] * fb
            combIdx[c] = if (i + 1 >= buf.size) 0 else i + 1
            sum += y
        }
        var s = sum * 0.25
        for (a in 0 until 2) {
            val buf = apBufs[a]
            val i = apIdx[a]
            val d = buf[i]
            val inp = s + d * 0.5
            buf[i] = inp
            s = d - inp * 0.5
            apIdx[a] = if (i + 1 >= buf.size) 0 else i + 1
        }
        return s
    }

    // ---------------- voice rendering
    private fun nz(): Double = noise.nextDouble() * 2.0 - 1.0

    private fun saw(p: Double) = 2.0 * p - 1.0
    private fun tri(p: Double) = 4.0 * abs(p - 0.5) - 1.0
    private fun sq(p: Double, d: Double) = if (p < d) 1.0 else -1.0

    private fun lp1(v: Voice, x: Double, fc: Double): Double {
        val a = min(0.92, fc * TWO_PI / srD)
        v.m1 += a * (x - v.m1)
        return v.m1
    }

    private fun lp2(v: Voice, x: Double, fc: Double): Double {
        val a = min(0.92, fc * TWO_PI / srD)
        v.m1 += a * (x - v.m1)
        v.m2 += a * (v.m1 - v.m2)
        return v.m2
    }

    private fun adv(v: Voice, f: Double): Double {
        v.ph += f / srD
        if (v.ph >= 1.0) v.ph -= 1.0
        return v.ph
    }

    private fun render(v: Voice, t: Double): Double {
        val a = v.amp
        val f = v.freq
        return when (v.kind) {
            // ------------------------------------------------ kicks
            Inst.K_HOUSE -> {
                v.ph += (46.0 + 125.0 * exp(-t * 42.0)) / srD
                (sin(TWO_PI * v.ph) * exp(-t * 8.0) + nz() * exp(-t * 500.0) * 0.25) * a
            }
            Inst.K_DNB -> {
                v.ph += (54.0 + 190.0 * exp(-t * 60.0)) / srD
                (sin(TWO_PI * v.ph) * exp(-t * 14.0) + nz() * exp(-t * 700.0) * 0.2) * a
            }
            Inst.K_808 -> {
                v.ph += (40.0 + 80.0 * exp(-t * 22.0)) / srD
                tanh(1.7 * sin(TWO_PI * v.ph)) * exp(-t * 5.0) * a * 0.9
            }
            Inst.K_SOFT -> {
                v.ph += (49.0 + 75.0 * exp(-t * 30.0)) / srD
                lp1(v, sin(TWO_PI * v.ph), 240.0) * exp(-t * 11.0) * a * 1.6
            }
            Inst.K_CHIP -> {
                v.ph += (42.0 + 170.0 * exp(-t * 26.0)) / srD
                if (v.ph >= 1.0) v.ph -= 1.0
                sq(v.ph, 0.5) * exp(-t * 17.0) * a * 0.75
            }
            Inst.K_DUB -> {
                v.ph += (52.0 + 32.0 * exp(-t * 28.0)) / srD
                sin(TWO_PI * v.ph) * exp(-t * 6.5) * a * 1.1
            }

            // ------------------------------------------------ snares
            Inst.S_LOFI -> {
                val n = nz()
                v.m1 += 0.45 * (n - v.m1)
                (v.m1 * exp(-t * 17.0) * 0.95 + sin(TWO_PI * 182.0 * t) * exp(-t * 26.0) * 0.5) * a
            }
            Inst.S_CRACK -> {
                val n = nz()
                val hp = n - v.m1
                v.m1 = n
                v.ph += (195.0 + 70.0 * exp(-t * 60.0)) / srD
                (hp * exp(-t * 19.0) * 0.8 + sin(TWO_PI * v.ph) * exp(-t * 30.0) * 0.55) * a
            }
            Inst.S_GATED -> {
                val gate = if (t < 0.15) 1.0 else exp(-(t - 0.15) * 110.0)
                val n = nz()
                val hp = n - v.m1
                v.m1 = n
                (hp * 0.75 * (0.55 + 0.45 * exp(-t * 14.0)) + sin(TWO_PI * 205.0 * t) * exp(-t * 18.0) * 0.5) * gate * a
            }
            Inst.S_BRUSH -> {
                val n = nz()
                v.m1 += 0.3 * (n - v.m1)
                val env = min(1.0, t / 0.012) * exp(-t * 13.0)
                (v.m1 * 0.9 + (n - v.m1) * 0.12) * env * a * 1.4
            }
            Inst.S_CHIP -> {
                if (v.hc-- <= 0) {
                    v.hold = nz()
                    v.hc = 3 + (t * 30.0).toInt()
                }
                v.hold * exp(-t * 22.0) * a * 0.85
            }
            Inst.S_RIM -> {
                (sin(TWO_PI * 1750.0 * t) * 0.45 + sin(TWO_PI * 470.0 * t) * 0.55) * exp(-t * 75.0) * a + nz() * 0.18 * exp(-t * 210.0) * a
            }
            Inst.S_CLAP -> {
                val n = nz()
                val hp = n - v.m1
                v.m1 = n
                val burst = if (t < 0.036) exp(-(t % 0.012) * 260.0) else exp(-(t - 0.036) * 24.0)
                hp * 0.6 * burst * a
            }

            // ------------------------------------------------ hats and percussion
            Inst.H_CLOSED -> {
                val n = nz()
                val hp = n - v.m1
                v.m1 = n
                hp * 0.6 * exp(-t * 66.0) * a
            }
            Inst.H_OPEN -> {
                val n = nz()
                val hp = n - v.m1
                v.m1 = n
                hp * 0.6 * exp(-t * 15.0) * a
            }
            Inst.H_CHIP -> {
                if (v.hc-- <= 0) {
                    v.hold = nz()
                    v.hc = 2
                }
                v.hold * exp(-t * 55.0) * a * 0.7
            }
            Inst.H_SHAKER -> {
                val n = nz()
                val hp = n - v.m1
                v.m1 = n
                hp * min(1.0, t / 0.006) * exp(-t * 30.0) * a * 0.8
            }
            Inst.H_RIDE -> {
                val ping = sin(TWO_PI * 3150.0 * t) * 0.3 + sin(TWO_PI * 4400.0 * t) * 0.25 + sin(TWO_PI * 5800.0 * t) * 0.2 + sin(TWO_PI * 7100.0 * t) * 0.12
                val n = nz()
                val hp = n - v.m1
                v.m1 = n
                (ping * exp(-t * 7.5) + hp * 0.3 * exp(-t * 18.0)) * a
            }
            Inst.T_TOM -> {
                v.ph += f * (1.0 + 0.6 * exp(-t * 18.0)) / srD
                (sin(TWO_PI * v.ph) * exp(-t * 7.5) + nz() * 0.1 * exp(-t * 100.0)) * a
            }
            Inst.P_CONGA -> {
                v.ph += f * (1.0 + 0.25 * exp(-t * 40.0)) / srD
                (sin(TWO_PI * v.ph) * exp(-t * 17.0) + nz() * 0.15 * exp(-t * 300.0)) * a
            }
            Inst.P_WOOD -> {
                sin(TWO_PI * (if (f > 0) f else 900.0) * t) * exp(-t * 48.0) * a + nz() * 0.1 * exp(-t * 400.0) * a
            }
            Inst.X_CRASH -> {
                val n = nz()
                val hp = n - v.m1
                v.m1 = n
                hp * exp(-t * 2.8) * a
            }
            Inst.X_RISER -> {
                val n = nz()
                val prog = v.age.toDouble() / v.life
                v.m1 += (0.02 + 0.55 * prog * prog) * (n - v.m1)
                v.m1 * prog * prog * a * 2.0
            }

            // ------------------------------------------------ bass
            Inst.B_SUB -> {
                val p = adv(v, f)
                (sin(TWO_PI * p) + 0.22 * sin(2.0 * TWO_PI * p)) * (1.0 - exp(-t * 300.0)) * (0.55 + 0.45 * exp(-t * v.decay)) * a * 0.95
            }
            Inst.B_REESE -> {
                v.ph += f / srD
                if (v.ph >= 1.0) v.ph -= 1.0
                v.ph2 += f * 1.006 / srD
                if (v.ph2 >= 1.0) v.ph2 -= 1.0
                v.ph3 += f * 0.994 / srD
                if (v.ph3 >= 1.0) v.ph3 -= 1.0
                val s = (saw(v.ph) + saw(v.ph2) + saw(v.ph3)) * 0.33
                val fc = 420.0 + 300.0 * sin(TWO_PI * 0.4 * (bar + stepInBar / 16.0))
                val y = lp2(v, s, fc)
                (tanh(2.0 * y) * 0.9 + sin(TWO_PI * v.ph) * 0.45) * (1.0 - exp(-t * 200.0)) * (0.6 + 0.4 * exp(-t * v.decay)) * a * 0.75
            }
            Inst.B_PLUCK -> {
                val p = adv(v, f)
                val s = saw(p) * 0.8 + sq(p, 0.5) * 0.4
                val y = lp2(v, s, 220.0 + 2300.0 * exp(-t * 16.0))
                (y * 1.1 + sin(TWO_PI * p) * 0.4) * (1.0 - exp(-t * 300.0)) * (0.3 + 0.7 * exp(-t * v.decay)) * a
            }
            Inst.B_CHIP -> {
                val p = adv(v, f)
                tri(p) * min(1.0, t / 0.003) * (0.7 + 0.3 * exp(-t * 6.0)) * a * 1.05
            }
            Inst.B_ANALOG -> {
                val p = adv(v, f)
                val y = lp2(v, saw(p), 260.0 + 1700.0 * exp(-t * 7.0))
                (tanh(1.6 * y) * 0.9 + sin(TWO_PI * p) * 0.4) * (1.0 - exp(-t * 300.0)) * (0.55 + 0.45 * exp(-t * 3.0)) * a
            }
            Inst.B_UPRIGHT -> {
                val p = adv(v, f)
                val s = sin(TWO_PI * p) + 0.45 * sin(2.0 * TWO_PI * p) + 0.22 * sin(3.0 * TWO_PI * p)
                val thump = nz() * 0.12 * exp(-t * 170.0)
                lp1(v, s * exp(-t * v.decay) + thump, 950.0) * min(1.0, t / 0.004) * a * 1.25
            }
            Inst.B_NYLON -> {
                val p = adv(v, f)
                (sin(TWO_PI * p) + 0.28 * sin(2.0 * TWO_PI * p)) * (1.0 - exp(-t * 250.0)) * exp(-t * 4.8) * a * 1.1
            }
            Inst.B_DUB -> {
                val p = adv(v, f)
                tanh(1.9 * sin(TWO_PI * p)) * (1.0 - exp(-t * 200.0)) * (0.45 + 0.55 * exp(-t * 2.6)) * a * 0.85
            }

            // ------------------------------------------------ harmony
            Inst.C_RHODES -> {
                v.ph += f / srD
                v.ph2 += f / srD
                val idx = 1.5 * exp(-t * 4.8) + 0.22
                val tine = sin(TWO_PI * v.ph + idx * sin(TWO_PI * v.ph2))
                val trem = 1.0 + 0.08 * sin(TWO_PI * 4.6 * t)
                val dec = if (v.decay > 0) v.decay else 2.0
                (tine + 0.15 * sin(TWO_PI * f * 2.0 * t) * exp(-t * 9.0)) * (1.0 - exp(-t * 400.0)) * exp(-t * dec) * trem * a
            }
            Inst.C_PAD_SAW -> {
                v.ph += f / srD
                if (v.ph >= 1.0) v.ph -= 1.0
                v.ph2 += f * 1.004 / srD
                if (v.ph2 >= 1.0) v.ph2 -= 1.0
                v.ph3 += f * 0.996 / srD
                if (v.ph3 >= 1.0) v.ph3 -= 1.0
                val s = (saw(v.ph) + saw(v.ph2) + saw(v.ph3)) * 0.33
                lp2(v, s, 850.0 + 450.0 * sin(TWO_PI * 0.18 * t)) * (1.0 - exp(-t * 3.5)) * a * 1.6
            }
            Inst.C_PAD_SOFT -> {
                v.ph += f * (1.0 + 0.0025 * sin(TWO_PI * 0.3 * t)) / srD
                val p = v.ph
                (sin(TWO_PI * p) + 0.28 * sin(2.0 * TWO_PI * p) + 0.1 * sin(3.0 * TWO_PI * p)) * (1.0 - exp(-t * 2.0)) * a
            }
            Inst.C_STRINGS -> {
                v.ph += f / srD
                if (v.ph >= 1.0) v.ph -= 1.0
                v.ph2 += f * 1.005 / srD
                if (v.ph2 >= 1.0) v.ph2 -= 1.0
                v.ph3 += f * 0.995 / srD
                if (v.ph3 >= 1.0) v.ph3 -= 1.0
                val s = (saw(v.ph) + saw(v.ph2) + saw(v.ph3)) * 0.33
                lp2(v, s, 1700.0) * (1.0 - exp(-t * 7.0)) * (1.0 + 0.08 * sin(TWO_PI * 5.0 * t)) * a * 1.5
            }
            Inst.C_ORGAN -> {
                v.ph += f * (1.0 + 0.003 * sin(TWO_PI * 6.0 * t)) / srD
                val p = v.ph
                (sin(TWO_PI * p) + 0.6 * sin(2.0 * TWO_PI * p) + 0.4 * sin(3.0 * TWO_PI * p) + 0.22 * sin(4.0 * TWO_PI * p)) * 0.5 * (1.0 - exp(-t * 90.0)) * a + nz() * 0.05 * exp(-t * 300.0) * a
            }
            Inst.C_STAB -> {
                v.ph += f / srD
                if (v.ph >= 1.0) v.ph -= 1.0
                v.ph2 += f * 1.005 / srD
                if (v.ph2 >= 1.0) v.ph2 -= 1.0
                val s = (saw(v.ph) + saw(v.ph2)) * 0.5
                val dec = if (v.decay > 0) v.decay else 9.0
                lp2(v, s, 300.0 + 3600.0 * exp(-t * 13.0)) * exp(-t * dec) * (1.0 - exp(-t * 400.0)) * a * 1.4
            }
            Inst.C_PIANO -> {
                var s = 0.0
                for (k in 1..5) {
                    val ak = PIANO_AMPS[k - 1]
                    s += ak * sin(TWO_PI * f * k * (1.0 + 0.0003 * k * k) * t) * exp(-t * (2.4 + 1.5 * k))
                }
                s += lp1(v, nz(), 1500.0) * 0.12 * exp(-t * 120.0)
                s * (1.0 - exp(-t * 500.0)) * a
            }
            Inst.C_MUSICBOX -> {
                (sin(TWO_PI * f * t) * exp(-t * 2.3) + 0.35 * sin(TWO_PI * f * 2.0 * t) * exp(-t * 3.8) +
                    0.18 * sin(TWO_PI * f * 4.02 * t) * exp(-t * 6.5) + 0.08 * sin(TWO_PI * f * 5.9 * t) * exp(-t * 10.0)) *
                    (1.0 - exp(-t * 600.0)) * a + nz() * 0.04 * exp(-t * 400.0) * a
            }
            Inst.C_KS_NYLON, Inst.C_KS_KOTO, Inst.C_KS_HARP, Inst.C_SKANK, Inst.L_HARPSI -> karplus(v) * a

            // ------------------------------------------------ leads
            Inst.L_BELL -> {
                v.ph += f / srD
                v.ph2 += f * 3.5 / srD
                val idx = 2.2 * exp(-t * 6.0)
                (sin(TWO_PI * v.ph + idx * sin(TWO_PI * v.ph2)) * exp(-t * v.decay) + 0.15 * sin(TWO_PI * f * 2.0 * t) * exp(-t * 5.0)) * (1.0 - exp(-t * 500.0)) * a
            }
            Inst.L_GLASS -> {
                v.ph += f / srD
                v.ph2 += f * 2.0 / srD
                val idx = 1.1 * exp(-t * 2.0)
                (sin(TWO_PI * v.ph + idx * sin(TWO_PI * v.ph2)) * exp(-t * v.decay) + 0.14 * sin(TWO_PI * f * 3.0 * t) * exp(-t * 4.0)) * (1.0 - exp(-t * 120.0)) * a
            }
            Inst.L_VIBES -> {
                val trem = 1.0 + 0.3 * sin(TWO_PI * 5.2 * t)
                (sin(TWO_PI * f * t) * exp(-t * v.decay) + 0.3 * sin(TWO_PI * f * 4.0 * t) * exp(-t * 7.0)) * trem * (1.0 - exp(-t * 400.0)) * a
            }
            Inst.L_SAW -> {
                val vib = 0.0045 * sin(TWO_PI * 5.5 * t) * min(1.0, t * 3.0)
                v.ph += f * (1.0 + vib) / srD
                if (v.ph >= 1.0) v.ph -= 1.0
                v.ph2 += f * (1.0 + vib) * 1.006 / srD
                if (v.ph2 >= 1.0) v.ph2 -= 1.0
                val s = (saw(v.ph) + saw(v.ph2)) * 0.5
                lp2(v, s, 900.0 + 2400.0 * exp(-t * 3.0)) * min(1.0, t / 0.01) * (0.8 + 0.2 * exp(-t * 2.0)) * a * 1.5
            }
            Inst.L_SQUARE -> {
                val vib = if (t > 0.12) 0.006 * sin(TWO_PI * 6.0 * t) else 0.0
                v.ph += f * (1.0 + vib) / srD
                if (v.ph >= 1.0) v.ph -= 1.0
                sq(v.ph, if (v.p > 0.0) v.p else 0.25) * min(1.0, t / 0.004) * (0.75 + 0.25 * exp(-t * 5.0)) * a
            }
            Inst.L_FLUTE -> {
                val vib = 0.006 * sin(TWO_PI * 5.0 * t) * min(1.0, t * 2.5)
                v.ph += f * (1.0 + vib) / srD
                val p = v.ph
                val breath = lp1(v, nz(), 3200.0) * 0.18 * (0.5 + exp(-t * 8.0))
                (sin(TWO_PI * p) + 0.12 * sin(2.0 * TWO_PI * p) + 0.04 * sin(3.0 * TWO_PI * p) + breath) * (1.0 - exp(-t * 40.0)) * a * 1.1
            }
            Inst.L_PLUCK -> {
                v.ph += f / srD
                if (v.ph >= 1.0) v.ph -= 1.0
                v.ph2 += f * 1.007 / srD
                if (v.ph2 >= 1.0) v.ph2 -= 1.0
                val s = (saw(v.ph) + saw(v.ph2)) * 0.5
                lp2(v, s, 400.0 + 3600.0 * exp(-t * 12.0)) * exp(-t * v.decay) * (1.0 - exp(-t * 400.0)) * a * 1.5
            }
            Inst.L_REED -> {
                val vib = 0.005 * sin(TWO_PI * 5.2 * t) * min(1.0, t * 2.0)
                v.ph += f * (1.0 + vib) / srD
                val p = v.ph
                val breath = nz() * 0.04
                (sin(TWO_PI * p) + 0.4 * sin(2.0 * TWO_PI * p) + 0.3 * sin(3.0 * TWO_PI * p) + 0.12 * sin(5.0 * TWO_PI * p) + breath) * 0.7 * (1.0 - exp(-t * 35.0)) * a
            }
            Inst.L_TRUMPET -> {
                val vib = 0.007 * sin(TWO_PI * 5.4 * t) * min(1.0, t * 2.0)
                v.ph += f * (1.0 + vib) / srD
                val p = v.ph
                var s = 0.0
                for (k in 1..6) s += TRUMPET_W[k - 1] * sin(TWO_PI * p * k)
                s * 0.4 * (1.0 - exp(-t * 28.0)) * (0.85 + 0.15 * exp(-t * 3.0)) * a
            }
        }
    }

    private fun karplus(v: Voice): Double {
        val b = v.buf ?: return 0.0
        val n = b.size
        val x = b[v.bi]
        val damped = (x + v.prevX) * 0.5 * v.decay
        v.prevX = x
        val y = v.apC * (damped - v.apY) + v.apX
        v.apX = damped
        v.apY = y
        b[v.bi] = y
        v.bi = if (v.bi + 1 >= n) 0 else v.bi + 1
        return x
    }

    // ---------------- the sample loop
    /** Renders the next step into [out]; returns the number of samples written. */
    fun renderStep(out: ShortArray): Int {
        if (done) return 0
        trigger()
        val len = (if (stepInBar % 2 == 0) baseStep * (1.0 + swing) else baseStep * (1.0 - swing)).toInt()
            .coerceIn(8, maxStepSamples)
        val lastStep = bar == totalBars - 1 && stepInBar == spBar - 1
        val gainScale = spec.gain
        val clock = (bar * spBar + stepInBar) * baseStep / srD

        for (i in 0 until len) {
            var drums = 0.0
            var bassM = 0.0
            var harm = 0.0
            var lead = 0.0
            var revIn = 0.0
            var echoIn = 0.0

            var vi = 0
            while (vi < voices.size) {
                val v = voices[vi]
                if (v.wait > 0) {
                    v.wait--
                    vi++
                    continue
                }
                if (v.age >= v.life) {
                    voices.removeAt(vi)
                    continue
                }
                val t = v.age / srD
                val remain = (v.life - v.age) / srD
                val rel = if (remain < 0.03) remain / 0.03 else 1.0
                val s = render(v, t) * rel
                when (v.bus) {
                    BUS_DRUM -> drums += s
                    BUS_BASS -> bassM += s
                    BUS_HARM -> harm += s
                    else -> lead += s
                }
                if (v.rev > 0.0) revIn += s * v.rev
                if (v.echo > 0.0) echoIn += s * v.echo
                v.age++
                vi++
            }

            // echo
            var echoOut = 0.0
            if (spec.echoSteps > 0) {
                val e = echoBuf[echoIdx]
                echoLp += 0.55 * (e - echoLp)
                echoOut = echoLp
                echoBuf[echoIdx] = echoIn + echoOut * spec.echoFb
                echoIdx = if (echoIdx + 1 >= echoLen) 0 else echoIdx + 1
            }

            val duck = if (spec.sidechain > 0.0) 1.0 - spec.sidechain * exp(-sinceKick / srD * 8.0) else 1.0
            sinceKick++

            val revOut = reverbProcess((revIn + echoOut * 0.35) * spec.reverb)

            var mix = drums + (bassM + harm + lead) * duck + echoOut * spec.echoLevel + revOut * 1.6

            // beds: vinyl crackle, rain, wind, room hiss
            when (spec.bed) {
                Bed.VINYL -> {
                    hissA += 0.3 * (nz() - hissA)
                    mix += hissA * 0.006 * spec.bedLevel
                    if (noise.nextInt(1500) == 0) mix += nz() * 0.07 * spec.bedLevel
                    if (noise.nextInt(9000) == 0) mix += nz() * 0.16 * spec.bedLevel
                }
                Bed.RAIN -> {
                    val n = nz()
                    rainA += 0.45 * (n - rainA)
                    rainB += 0.015 * (rainA - rainB)
                    val swell = 0.8 + 0.2 * sin(TWO_PI * 0.07 * clock)
                    mix += (rainA - rainB) * 0.075 * spec.bedLevel * swell
                    if (noise.nextInt(700) == 0) mix += nz() * 0.05 * spec.bedLevel
                }
                Bed.WIND -> {
                    windA += 0.006 * (nz() - windA)
                    windB += 0.02 * (windA * 9.0 - windB)
                    val swell = 0.55 + 0.45 * sin(TWO_PI * 0.06 * clock)
                    mix += windB * 0.14 * spec.bedLevel * swell
                }
                Bed.ROOM -> {
                    hissA += 0.2 * (nz() - hissA)
                    mix += hissA * 0.004 * spec.bedLevel
                }
                Bed.NONE -> {}
            }

            if (spec.tape) {
                // gentle low-pass: dusty cassette sound
                lofiLp += 0.5 * (mix - lofiLp)
                lofiLp2 += 0.6 * (lofiLp - lofiLp2)
                mix = lofiLp2
            }

            // remove any DC and soft clip
            dcState += 0.0006 * (mix - dcState)
            mix -= dcState
            var sample = tanh(mix * 0.9 * gainScale)

            val gpos = started
            if (gpos < 600) sample *= gpos / 600.0
            if (lastStep && i >= len - 600) sample *= (len - i) / 600.0
            started++
            out[i] = (sample * 29000.0).toInt().coerceIn(-32767, 32767).toShort()
        }

        stepInBar++
        if (stepInBar == spBar) {
            stepInBar = 0
            bar++
            if (bar >= totalBars) done = true
        }
        return len
    }
}

private val PIANO_AMPS = doubleArrayOf(1.0, 0.5, 0.3, 0.2, 0.12)
private val TRUMPET_W = doubleArrayOf(1.0, 0.8, 0.65, 0.45, 0.3, 0.18)
