package com.hacaton.metroai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.hacaton.metroai.data.model.DefectCategory
import com.hacaton.metroai.data.model.DefectReport

@Entity(tableName = "defect_drafts")
data class DefectDraftEntity(
    @PrimaryKey val id: String,
    val photoPath: String?,
    val photoBase64: String?,
    val categoryName: String,
    val description: String,
    val metroLine: String?,
    val metroStation: String?,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: Long,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDefectReport(): DefectReport = DefectReport(
        id = id,
        photoPath = photoPath,
        photoBase64 = photoBase64,
        category = DefectCategory.fromString(categoryName),
        description = description,
        metroLine = metroLine,
        metroStation = metroStation,
        latitude = latitude,
        longitude = longitude,
        timestamp = timestamp,
        isDraft = true
    )

    companion object {
        fun from(report: DefectReport): DefectDraftEntity = DefectDraftEntity(
            id = report.id,
            photoPath = report.photoPath,
            photoBase64 = report.photoBase64,
            categoryName = report.category.name,
            description = report.description,
            metroLine = report.metroLine,
            metroStation = report.metroStation,
            latitude = report.latitude,
            longitude = report.longitude,
            timestamp = report.timestamp
        )
    }
}
