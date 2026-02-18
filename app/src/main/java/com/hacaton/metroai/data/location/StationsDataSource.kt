package com.hacaton.metroai.data.location

/**
 * Статический список станций для примера (Москва, несколько станций).
 * В реальном приложении можно загружать из API или assets.
 */
object StationsDataSource {

    val stations: List<MetroStation> = listOf(
        MetroStation("1", "Комсомольская", "line_1", "Сокольническая", 55.7764, 37.6553),
        MetroStation("2", "Красные ворота", "line_1", "Сокольническая", 55.7697, 37.6493),
        MetroStation("3", "Чистые пруды", "line_1", "Сокольническая", 55.7649, 37.6385),
        MetroStation("4", "Лубянка", "line_1", "Сокольническая", 55.7624, 37.6258),
        MetroStation("5", "Охотный ряд", "line_1", "Сокольническая", 55.7570, 37.6167),
        MetroStation("6", "Библиотека им. Ленина", "line_1", "Сокольническая", 55.7522, 37.6104),
        MetroStation("7", "Парк культуры", "line_1", "Сокольническая", 55.7353, 37.5932),
        MetroStation("8", "Маяковская", "line_2", "Замоскворецкая", 55.7700, 37.5953),
        MetroStation("9", "Тверская", "line_2", "Замоскворецкая", 55.7647, 37.6050),
        MetroStation("10", "Театральная", "line_2", "Замоскворецкая", 55.7586, 37.6174),
    )

    fun findNearestStation(lat: Double, lon: Double): MetroStation? {
        if (stations.isEmpty()) return null
        return stations.minByOrNull { station ->
            val dx = station.latitude - lat
            val dy = station.longitude - lon
            dx * dx + dy * dy
        }
    }
}
