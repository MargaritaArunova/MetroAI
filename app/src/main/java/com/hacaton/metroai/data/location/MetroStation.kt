package com.hacaton.metroai.data.location

/**
 * Станция метро с координатами (упрощённая модель; можно расширить данными по линиям).
 */
data class MetroStation(
    val id: String,
    val name: String,
    val lineId: String,
    val lineName: String,
    val latitude: Double,
    val longitude: Double
)
