package com.hacaton.metroai.data.model

import java.util.UUID

/**
 * Модель отчёта о дефекте для отправки на сервер и отображения в UI.
 */
data class DefectReport(
    val id: String = UUID.randomUUID().toString(),
    val photoPath: String? = null,
    val photoBase64: String? = null,
    val category: DefectCategory = DefectCategory.OTHER,
    val description: String = "",
    val metroLine: String? = null,
    val metroStation: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isDraft: Boolean = false
) {
    fun toApiRequest(): DefectApiRequest = DefectApiRequest(
        photoBase64 = photoBase64,
        category = category.name,
        description = description,
        metroLine = metroLine,
        metroStation = metroStation,
        latitude = latitude,
        longitude = longitude,
        timestamp = timestamp
    )
}

/**
 * Тело запроса для POST /api/defects
 */
data class DefectApiRequest(
    val photoBase64: String? = null,
    val category: String,
    val description: String,
    val metroLine: String? = null,
    val metroStation: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timestamp: Long
)
