package com.navin.luxegems.data.local.converters

import androidx.room.TypeConverter
import com.navin.luxegems.domain.enums.MetalType
import com.navin.luxegems.domain.enums.StoneType
import com.navin.luxegems.domain.enums.StockStatus
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RoomTypeConverters {

    private val json = Json { ignoreUnknownKeys = true }
    private val stringListSerializer = ListSerializer(String.serializer())
    private val stringMapSerializer = MapSerializer(String.serializer(), String.serializer())

    @TypeConverter
    fun fromStringList(value: List<String>?): String? =
        value?.let { json.encodeToString(stringListSerializer, it) }

    @TypeConverter
    fun toStringList(value: String?): List<String>? =
        value?.takeIf { it.isNotBlank() }?.let { json.decodeFromString(stringListSerializer, it) }

    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String? =
        value?.let { json.encodeToString(stringMapSerializer, it) }

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String>? =
        value?.takeIf { it.isNotBlank() }?.let { json.decodeFromString(stringMapSerializer, it) }

    @TypeConverter
    fun fromMetalType(value: MetalType?): String? = value?.name

    @TypeConverter
    fun toMetalType(value: String?): MetalType? =
        value?.let { runCatching { MetalType.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun fromStoneType(value: StoneType?): String? = value?.name

    @TypeConverter
    fun toStoneType(value: String?): StoneType? =
        value?.let { runCatching { StoneType.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun fromStockStatus(value: StockStatus?): String? = value?.name

    @TypeConverter
    fun toStockStatus(value: String?): StockStatus? =
        value?.let { runCatching { StockStatus.valueOf(it) }.getOrNull() }
}
