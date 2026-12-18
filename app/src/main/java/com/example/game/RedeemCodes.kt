package com.example.game

/** What a redeem code pays. */
data class CodeReward(val yarn: Long, val whiskers: Long)

/**
 * The codes the game knows. Add a line to [codes] to make a new one: the key is the code in
 * capital letters and digits only (players can type it in any case, with spaces or dashes).
 * Each code can be used once per save.
 */
object RedeemCodes {
    private val codes: Map<String, CodeReward> = mapOf(
        "CLUSTERCAT" to CodeReward(yarn = 30L, whiskers = 1500L),
    )

    fun normalize(input: String): String = input.uppercase().filter { it.isLetterOrDigit() }

    fun find(input: String): CodeReward? = codes[normalize(input)]
}

/** Trading yarn for fish bones: a little is lost in the swap (a yarn is worth about 50 bones in the shop). */
object YarnExchange {
    const val BONES_PER_YARN = 40L
}
