package com.example.game

/** What a cat bed looks like. Colours are ARGB. [kind]: "ear" is a cushion with cat ears, "basket" is wicker. */
data class BedLook(
    val id: String,
    val name: String,
    val kind: String,
    val rim: Long,
    val inner: Long,
    val cost: Long,
    val premium: Boolean = false,
    val glow: Boolean = false,
)

object BedLooks {
    val all: List<BedLook> = listOf(
        BedLook("mint", "Mint Cushion", "ear", 0xFF86D6BC, 0xFFB9EBDD, 0L),
        BedLook("pink", "Rose Cushion", "ear", 0xFFF29AB5, 0xFFF9C4D4, 0L),
        BedLook("basket", "Wicker Basket", "basket", 0xFFD9AE6E, 0xFFE8D2A6, 0L),
        BedLook("lilac", "Lilac Cushion", "ear", 0xFFB9B3D6, 0xFFD9D5EC, 0L),
        BedLook("sky", "Sky Cushion", "ear", 0xFF8EC8F0, 0xFFC4E3F8, 60L),
        BedLook("butter", "Butter Cushion", "ear", 0xFFF6D77A, 0xFFFBE9A9, 60L),
        BedLook("peach", "Peach Cushion", "ear", 0xFFF7B38C, 0xFFFAD0B4, 80L),
        BedLook("cream", "Cloud Cushion", "ear", 0xFFF3EAD8, 0xFFFFF7E8, 80L),
        BedLook("bamboo", "Bamboo Basket", "basket", 0xFFE6CC8A, 0xFFF3E6C0, 90L),
        BedLook("midnight", "Midnight Cushion", "ear", 0xFF4B4F6B, 0xFF6A6F90, 120L),
        BedLook("neon", "Neon Glow", "ear", 0xFF5A3A93, 0xFF8D5FD6, 4L, premium = true, glow = true),
        BedLook("gold", "Royal Gold", "ear", 0xFFF2C14E, 0xFFFBE29A, 6L, premium = true),
    )

    /** What each of the four beds starts with. */
    val defaults: List<String> = listOf("mint", "pink", "basket", "lilac")

    fun get(id: String): BedLook = all.firstOrNull { it.id == id } ?: all.first()
    fun find(id: String): BedLook? = all.firstOrNull { it.id == id }
    fun key(id: String) = "bed:$id"
    fun owns(look: BedLook, p: PlayerProfile): Boolean =
        look.cost == 0L || look.id in defaults || key(look.id) in p.unlockedRooms
}

/** The painted storage carrier can be dyed. "orig" keeps the colours painted into the room. */
data class CrateLook(
    val id: String,
    val name: String,
    val tint: Long,
    val cost: Long,
    val premium: Boolean = false,
)

object CrateLooks {
    val all: List<CrateLook> = listOf(
        CrateLook("orig", "Room Colours", 0xFFFFFFFF, 0L),
        CrateLook("coral", "Coral", 0xFFFF8F7A, 80L),
        CrateLook("mint", "Mint", 0xFF7FD6B8, 80L),
        CrateLook("sky", "Sky", 0xFF7FC0F0, 80L),
        CrateLook("lilac", "Lilac", 0xFFB79CF0, 100L),
        CrateLook("butter", "Butter", 0xFFF5D56A, 100L),
        CrateLook("charcoal", "Charcoal", 0xFF5A5F78, 140L),
        CrateLook("neon", "Neon Violet", 0xFFB26BFF, 5L, premium = true),
        CrateLook("gold", "Royal Gold", 0xFFF5C947, 6L, premium = true),
    )

    fun get(id: String): CrateLook = all.firstOrNull { it.id == id } ?: all.first()
    fun find(id: String): CrateLook? = all.firstOrNull { it.id == id }
    fun key(id: String) = "crate:$id"
    fun owns(look: CrateLook, p: PlayerProfile): Boolean = look.cost == 0L || key(look.id) in p.unlockedRooms
}
