package com.example.ui.components

/**
 * How a cat is put together. Every cat is a "teacup" cat (small body, big head) but each species has
 * its own build: how long and tall the body is, how long and thick the legs are, how big the paws,
 * head and tail are, and whether it is fluffy.
 */
internal class Build(
    /** Body length and height. */
    val kx: Float,
    val ky: Float,
    /** Leg length and thickness. */
    val legScale: Float,
    val legThick: Float,
    val paw: Float,
    val head: Float,
    val tail: Float,
    /** 0 = sleek, 1 = fluffy (tufts on the belly, chest and haunch). */
    val fluff: Float,
) {
    companion object {
        val CLASSIC = Build(1f, 1f, 1f, 1f, 1f, 1f, 1f, 0f)
    }
}

private val TEACUPS = arrayOf(
    //          kx    ky    leg   thick paw   head  tail  fluff
    Build(0.72f, 0.74f, 0.72f, 0.85f, 1.05f, 1.32f, 0.80f, 0.0f), // Pudding: the plain teacup
    Build(0.92f, 0.66f, 0.60f, 0.90f, 1.00f, 1.25f, 0.90f, 0.0f), // Bean: long and low
    Build(0.82f, 0.84f, 0.70f, 1.00f, 1.10f, 1.30f, 1.00f, 1.0f), // Puff: fluffy
    Build(0.70f, 0.68f, 1.02f, 0.72f, 0.95f, 1.30f, 1.05f, 0.0f), // Tippy: tall thin legs
    Build(0.84f, 0.92f, 0.50f, 1.12f, 1.25f, 1.35f, 0.60f, 0.5f), // Chunk: wide and stubby
    Build(0.96f, 0.62f, 0.92f, 0.64f, 0.95f, 1.15f, 1.30f, 0.0f), // Noodle: slim, long tail
    Build(0.66f, 0.86f, 0.55f, 0.95f, 1.00f, 1.44f, 0.55f, 0.0f), // Mochi: tiny round body, huge head
    Build(0.78f, 0.72f, 0.82f, 0.90f, 1.42f, 1.30f, 0.90f, 0.3f), // Biscuit: big paws
)

/** The build of a species: always the same one for the same species. */
internal fun buildFor(speciesId: String): Build {
    val h = speciesId.hashCode()
    val base = TEACUPS[((h % TEACUPS.size) + TEACUPS.size) % TEACUPS.size]
    fun j(bits: Int) = 1f + (((h ushr bits) and 15) - 7.5f) / 7.5f * 0.07f
    return Build(
        base.kx * j(3), base.ky * j(7), base.legScale * j(11), base.legThick * j(15),
        base.paw * j(19), base.head * j(23), base.tail * j(27), base.fluff,
    )
}
