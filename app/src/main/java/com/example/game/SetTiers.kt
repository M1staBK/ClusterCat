package com.example.game

/**
 * Every set is collected three times: first as normal cats, then as Holo cats, then as Gilded cats.
 * While a round is on, every new cat of that set hatches with that round's finish. Finding all the
 * cats of the set in a round pays yarn and starts the next round.
 */
object SetTiers {
    const val PLAIN = 0
    const val HOLO = 1
    const val GILDED = 2

    fun label(finish: Int): String = when (finish) { HOLO -> "Holo"; GILDED -> "Gilded"; else -> "Normal" }

    /** The cats found so far in the given round (0 normal, 1 holo, 2 gilded). */
    fun found(p: PlayerProfile, finish: Int): Set<String> = when (finish) {
        HOLO -> p.discoveredHoloIds
        GILDED -> p.discoveredGildedIds
        else -> p.discoveredCatIds
    }.toSet()

    fun isDone(set: CatSetDef, p: PlayerProfile, finish: Int): Boolean {
        val f = found(p, finish)
        return set.catIds.all { it in f }
    }

    fun countFound(set: CatSetDef, p: PlayerProfile, finish: Int): Int {
        val f = found(p, finish)
        return set.catIds.count { it in f }
    }

    /** The round a set is in right now = the finish its newly hatched cats get. Stays Gilded once mastered. */
    fun activeFinish(set: CatSetDef, p: PlayerProfile): Int = when {
        !isDone(set, p, PLAIN) -> PLAIN
        !isDone(set, p, HOLO) -> HOLO
        else -> GILDED
    }

    fun isMastered(set: CatSetDef, p: PlayerProfile): Boolean = isDone(set, p, GILDED)

    /** A hybrid carries the lowest finish among its three parts, so every part has to come from a Holo set to shine. */
    fun finishForParts(headId: String, bodyId: String, tailId: String, p: PlayerProfile): Int =
        listOf(headId, bodyId, tailId).minOf { activeFinish(CatCatalog.getSet(CatCatalog.getCat(it).setId), p) }

    /** Yarn for finishing a set's round: bigger for Holo and Gilded. */
    fun rewardYarn(set: CatSetDef, finish: Int): Long = set.rewardYarn * (finish + 1)

    fun setsDone(p: PlayerProfile, finish: Int): Int = CatCatalog.sets.count { isDone(it, p, finish) }
}
