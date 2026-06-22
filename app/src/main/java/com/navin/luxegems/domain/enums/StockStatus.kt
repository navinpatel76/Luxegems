package com.navin.luxegems.domain.enums

enum class StockStatus(val displayName: String) {
    IN_STOCK("In Stock"),
    OUT_OF_STOCK("Out of Stock"),
    FEW_LEFT("Few Left"),
    MADE_TO_ORDER("Made to Order"),
    COMING_SOON("Coming Soon"),
}
