package com.navin.luxegems.data.local.dao

import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.navin.luxegems.domain.enums.MetalType
import com.navin.luxegems.domain.enums.StoneType

object ProductFilterQueryBuilder {

    fun build(
        categories: List<String>,
        metalTypes: List<MetalType>,
        stoneTypes: List<StoneType>,
        minPrice: Double,
        maxPrice: Double,
        minRating: Float,
    ): SupportSQLiteQuery {
        val conditions = mutableListOf<String>()
        val args = mutableListOf<Any>()

        conditions += "price >= ?"
        args += minPrice
        conditions += "price <= ?"
        args += maxPrice
        conditions += "rating >= ?"
        args += minRating

        if (categories.isNotEmpty()) {
            conditions += "category_id IN (${categories.joinToString { "?" }})"
            args.addAll(categories)
        }
        if (metalTypes.isNotEmpty()) {
            conditions += "metal_type IN (${metalTypes.joinToString { "?" }})"
            args.addAll(metalTypes.map { it.name })
        }
        if (stoneTypes.isNotEmpty()) {
            conditions += "stone_type IN (${stoneTypes.joinToString { "?" }})"
            args.addAll(stoneTypes.map { it.name })
        }

        val sql = buildString {
            append("SELECT * FROM products WHERE ")
            append(conditions.joinToString(" AND "))
            append(" ORDER BY name ASC")
        }
        return SimpleSQLiteQuery(sql, args.toTypedArray())
    }
}
