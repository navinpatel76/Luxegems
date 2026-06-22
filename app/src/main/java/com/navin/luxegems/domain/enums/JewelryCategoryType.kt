package com.navin.luxegems.domain.enums

/**
 * Fixed catalog category identifiers synced with Firebase / Remote Config.
 */
enum class JewelryCategoryType(val id: String, val displayName: String) {
    RINGS("rings", "Rings"),
    NECKLACES("necklaces", "Necklaces"),
    EARRINGS("earrings", "Earrings"),
    BRACELETS("bracelets", "Bracelets"),
    BANGLES("bangles", "Bangles"),
    PENDANTS("pendants", "Pendants"),
    SETS("sets", "Sets"),
    WEDDING_COLLECTION("wedding", "Wedding Collection"),
    MENS_JEWELRY("mens_jewelry", "Men's Jewelry"),
    ;

    companion object {
        fun fromId(id: String): JewelryCategoryType? =
            entries.find { it.id.equals(id, ignoreCase = true) }
    }
}
