package com.example.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "directorates",
    indices = [
        Index(value = ["external_key"], unique = true),
        Index(value = ["normalized_name"])
    ]
)
data class DirectorateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "external_key") val externalKey: String,
    val name: String,
    @ColumnInfo(name = "normalized_name") val normalizedName: String,
    @ColumnInfo(name = "is_manual") val isManual: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "stations",
    foreignKeys = [
        ForeignKey(
            entity = DirectorateEntity::class,
            parentColumns = ["id"],
            childColumns = ["directorate_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["directorate_id"]),
        Index(value = ["external_key"], unique = true),
        Index(value = ["normalized_name"])
    ]
)
data class StationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "directorate_id") val directorateId: Long,
    @ColumnInfo(name = "external_key") val externalKey: String,
    val name: String,
    @ColumnInfo(name = "normalized_name") val normalizedName: String,
    val type: String = "قسم / مخفر",
    @ColumnInfo(name = "is_manual") val isManual: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "areas",
    foreignKeys = [
        ForeignKey(
            entity = StationEntity::class,
            parentColumns = ["id"],
            childColumns = ["station_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["station_id"]),
        Index(value = ["normalized_name"])
    ]
)
data class AreaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "station_id") val stationId: Long,
    val name: String,
    @ColumnInfo(name = "normalized_name") val normalizedName: String,
    @ColumnInfo(name = "is_manual") val isManual: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
