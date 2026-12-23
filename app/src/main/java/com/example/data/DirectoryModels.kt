package com.example.data

import androidx.room.ColumnInfo

data class AreaWithDetails(
    @ColumnInfo(name = "area_id") val areaId: Long,
    @ColumnInfo(name = "area_name") val areaName: String,
    @ColumnInfo(name = "normalized_area_name") val normalizedAreaName: String,
    @ColumnInfo(name = "is_area_manual") val isAreaManual: Boolean,
    @ColumnInfo(name = "station_id") val stationId: Long,
    @ColumnInfo(name = "station_name") val stationName: String,
    @ColumnInfo(name = "station_type") val stationType: String,
    @ColumnInfo(name = "directorate_id") val directorateId: Long,
    @ColumnInfo(name = "directorate_name") val directorateName: String
)

data class DirectorateSummary(
    val id: Long,
    val name: String,
    @ColumnInfo(name = "normalized_name") val normalizedName: String,
    @ColumnInfo(name = "is_manual") val isManual: Boolean,
    @ColumnInfo(name = "station_count") val stationCount: Int,
    @ColumnInfo(name = "area_count") val areaCount: Int
)

data class StationSummary(
    val id: Long,
    @ColumnInfo(name = "directorate_id") val directorateId: Long,
    @ColumnInfo(name = "directorate_name") val directorateName: String,
    val name: String,
    @ColumnInfo(name = "normalized_name") val normalizedName: String,
    val type: String,
    @ColumnInfo(name = "is_manual") val isManual: Boolean,
    @ColumnInfo(name = "area_count") val areaCount: Int
)

data class DirectoryStats(
    @ColumnInfo(name = "directorate_count") val directorateCount: Int,
    @ColumnInfo(name = "station_count") val stationCount: Int,
    @ColumnInfo(name = "area_count") val areaCount: Int
)

data class SearchResultItem(
    val details: AreaWithDetails,
    val occurrencesCount: Int
)
