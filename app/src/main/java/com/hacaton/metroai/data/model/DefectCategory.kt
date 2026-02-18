package com.hacaton.metroai.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Window
import androidx.compose.ui.graphics.vector.ImageVector

enum class DefectCategory(
    val displayName: String,
    val icon: ImageVector
) {
    SEAT("Сиденье", Icons.Default.Star),
    HANDRAIL("Поручень", Icons.Default.Handyman),
    WALL_DOOR("Стена/дверь", Icons.Default.DoorFront),
    FLOOR("Пол", Icons.Default.Layers),
    GRAFFITI("Граффити", Icons.Default.Brush),
    GLASS("Стекло", Icons.Default.Window),
    OTHER("Другое", Icons.Default.Grain);

    companion object {
        fun fromString(value: String?): DefectCategory =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: OTHER
    }
}
