package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DirectoryDao {

    @Query("SELECT COUNT(*) FROM directorates")
    suspend fun countDirectorates(): Int

    @Query(
        """
        SELECT 
            (SELECT COUNT(*) FROM directorates) AS directorate_count,
            (SELECT COUNT(*) FROM stations) AS station_count,
            (SELECT COUNT(*) FROM areas) AS area_count
        """
    )
    fun observeStats(): Flow<DirectoryStats>

    @Query(
        """
        SELECT 
            d.id,
            d.name,
            d.normalized_name,
            d.is_manual,
            COUNT(DISTINCT s.id) AS station_count,
            COUNT(a.id) AS area_count
        FROM directorates d
        LEFT JOIN stations s ON s.directorate_id = d.id
        LEFT JOIN areas a ON a.station_id = s.id
        GROUP BY d.id
        ORDER BY d.is_manual ASC, d.id ASC
        """
    )
    fun observeDirectorateSummaries(): Flow<List<DirectorateSummary>>

    @Query("SELECT * FROM directorates ORDER BY is_manual ASC, id ASC")
    fun observeAllDirectorates(): Flow<List<DirectorateEntity>>

    @Query("SELECT * FROM directorates WHERE normalized_name = :normalizedName LIMIT 1")
    suspend fun findDirectorateByNormalizedName(normalizedName: String): DirectorateEntity?

    @Query("SELECT * FROM directorates WHERE id = :id LIMIT 1")
    suspend fun getDirectorateById(id: Long): DirectorateEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDirectorate(directorate: DirectorateEntity): Long

    @Update
    suspend fun updateDirectorate(directorate: DirectorateEntity)

    @Delete
    suspend fun deleteDirectorate(directorate: DirectorateEntity)

    @Query(
        """
        SELECT 
            s.id,
            s.directorate_id,
            d.name AS directorate_name,
            s.name,
            s.normalized_name,
            s.type,
            s.is_manual,
            COUNT(a.id) AS area_count
        FROM stations s
        INNER JOIN directorates d ON d.id = s.directorate_id
        LEFT JOIN areas a ON a.station_id = s.id
        WHERE s.directorate_id = :directorateId
        GROUP BY s.id
        ORDER BY s.is_manual ASC, s.id ASC
        """
    )
    fun observeStationsForDirectorate(directorateId: Long): Flow<List<StationSummary>>

    @Query(
        """
        SELECT 
            s.id,
            s.directorate_id,
            d.name AS directorate_name,
            s.name,
            s.normalized_name,
            s.type,
            s.is_manual,
            COUNT(a.id) AS area_count
        FROM stations s
        INNER JOIN directorates d ON d.id = s.directorate_id
        LEFT JOIN areas a ON a.station_id = s.id
        GROUP BY s.id
        ORDER BY s.is_manual DESC, s.id DESC
        """
    )
    fun observeAllStationSummaries(): Flow<List<StationSummary>>

    @Query("SELECT * FROM stations ORDER BY is_manual ASC, id ASC")
    fun observeAllStations(): Flow<List<StationEntity>>

    @Query(
        """
        SELECT * FROM stations 
        WHERE directorate_id = :directorateId AND normalized_name = :normalizedName 
        LIMIT 1
        """
    )
    suspend fun findStation(directorateId: Long, normalizedName: String): StationEntity?

    @Query("SELECT * FROM stations WHERE id = :id LIMIT 1")
    suspend fun getStationById(id: Long): StationEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStation(station: StationEntity): Long

    @Update
    suspend fun updateStation(station: StationEntity)

    @Delete
    suspend fun deleteStation(station: StationEntity)

    @Query(
        """
        SELECT 
            a.id AS area_id,
            a.name AS area_name,
            a.normalized_name AS normalized_area_name,
            a.is_manual AS is_area_manual,
            s.id AS station_id,
            s.name AS station_name,
            s.type AS station_type,
            d.id AS directorate_id,
            d.name AS directorate_name
        FROM areas a
        INNER JOIN stations s ON s.id = a.station_id
        INNER JOIN directorates d ON d.id = s.directorate_id
        ORDER BY a.normalized_name ASC, d.id ASC, s.id ASC
        """
    )
    fun observeAllAreasWithDetails(): Flow<List<AreaWithDetails>>

    @Query(
        """
        SELECT 
            a.id AS area_id,
            a.name AS area_name,
            a.normalized_name AS normalized_area_name,
            a.is_manual AS is_area_manual,
            s.id AS station_id,
            s.name AS station_name,
            s.type AS station_type,
            d.id AS directorate_id,
            d.name AS directorate_name
        FROM areas a
        INNER JOIN stations s ON s.id = a.station_id
        INNER JOIN directorates d ON d.id = s.directorate_id
        WHERE a.station_id = :stationId
        ORDER BY a.is_manual DESC, a.name ASC
        """
    )
    fun observeAreasForStation(stationId: Long): Flow<List<AreaWithDetails>>

    @Query(
        """
        SELECT 
            a.id AS area_id,
            a.name AS area_name,
            a.normalized_name AS normalized_area_name,
            a.is_manual AS is_area_manual,
            s.id AS station_id,
            s.name AS station_name,
            s.type AS station_type,
            d.id AS directorate_id,
            d.name AS directorate_name
        FROM areas a
        INNER JOIN stations s ON s.id = a.station_id
        INNER JOIN directorates d ON d.id = s.directorate_id
        WHERE a.normalized_name LIKE '%' || :normalizedQuery || '%'
           OR s.normalized_name LIKE '%' || :normalizedQuery || '%'
           OR d.normalized_name LIKE '%' || :normalizedQuery || '%'
        ORDER BY 
            CASE 
                WHEN a.normalized_name = :normalizedQuery THEN 0
                WHEN a.normalized_name LIKE :normalizedQuery || '%' THEN 1
                WHEN a.normalized_name LIKE '%' || :normalizedQuery || '%' THEN 2
                ELSE 3
            END,
            a.name ASC,
            d.id ASC,
            s.id ASC
        """
    )
    fun searchAreas(normalizedQuery: String): Flow<List<AreaWithDetails>>

    @Query(
        """
        SELECT 
            a.id AS area_id,
            a.name AS area_name,
            a.normalized_name AS normalized_area_name,
            a.is_manual AS is_area_manual,
            s.id AS station_id,
            s.name AS station_name,
            s.type AS station_type,
            d.id AS directorate_id,
            d.name AS directorate_name
        FROM areas a
        INNER JOIN stations s ON s.id = a.station_id
        INNER JOIN directorates d ON d.id = s.directorate_id
        WHERE a.is_manual = 1
        ORDER BY a.created_at DESC
        """
    )
    fun observeManualAreas(): Flow<List<AreaWithDetails>>

    @Query("SELECT * FROM areas WHERE station_id = :stationId AND normalized_name = :normalizedName LIMIT 1")
    suspend fun findArea(stationId: Long, normalizedName: String): AreaEntity?

    @Query("SELECT * FROM areas WHERE id = :id LIMIT 1")
    suspend fun getAreaById(id: Long): AreaEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertArea(area: AreaEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAreas(areas: List<AreaEntity>)

    @Update
    suspend fun updateArea(area: AreaEntity)

    @Delete
    suspend fun deleteArea(area: AreaEntity)
}
