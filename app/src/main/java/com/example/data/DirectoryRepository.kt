package com.example.data

import android.content.Context
import com.example.util.ArabicTextNormalizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

sealed class MutationResult {
    data class Success(val id: Long = 0L) : MutationResult()
    data class Error(val reason: MutationError) : MutationResult()
}

enum class MutationError {
    REQUIRED_FIELD,
    SELECT_DIRECTORATE,
    SELECT_STATION,
    DUPLICATE_DIRECTORATE,
    DUPLICATE_STATION,
    DUPLICATE_AREA
}

class DirectoryRepository(
    private val context: Context,
    private val database: AlDalilDatabase
) {
    private val dao = database.directoryDao()

    suspend fun ensurePopulated() {
        JsonDirectoryPrepopulator.populateIfNeeded(context, database)
    }

    val stats: Flow<DirectoryStats> = dao.observeStats()
    val directorateSummaries: Flow<List<DirectorateSummary>> = dao.observeDirectorateSummaries()
    val allDirectorates: Flow<List<DirectorateEntity>> = dao.observeAllDirectorates()
    val allStationSummaries: Flow<List<StationSummary>> = dao.observeAllStationSummaries()
    val allStations: Flow<List<StationEntity>> = dao.observeAllStations()
    val manualAreas: Flow<List<AreaWithDetails>> = dao.observeManualAreas()

    fun observeStationsForDirectorate(directorateId: Long): Flow<List<StationSummary>> =
        dao.observeStationsForDirectorate(directorateId)

    fun observeAreasForStation(stationId: Long): Flow<List<AreaWithDetails>> =
        dao.observeAreasForStation(stationId)

    fun searchAreas(rawQuery: String): Flow<List<SearchResultItem>> {
        val normalized = ArabicTextNormalizer.normalize(rawQuery)
        if (normalized.isEmpty()) {
            return dao.observeAllAreasWithDetails().map { emptyList() }
        }
        return dao.searchAreas(normalized).map { list ->
            val countByNormName = list.groupingBy { it.normalizedAreaName }.eachCount()
            list.map { item ->
                SearchResultItem(
                    details = item,
                    occurrencesCount = countByNormName[item.normalizedAreaName] ?: 1
                )
            }
        }
    }

    suspend fun addDirectorate(name: String): MutationResult {
        val clean = name.trim()
        if (clean.isEmpty()) return MutationResult.Error(MutationError.REQUIRED_FIELD)
        val norm = ArabicTextNormalizer.normalize(clean)
        if (dao.findDirectorateByNormalizedName(norm) != null) {
            return MutationResult.Error(MutationError.DUPLICATE_DIRECTORATE)
        }
        val id = dao.insertDirectorate(
            DirectorateEntity(
                externalKey = "manual_dir_${UUID.randomUUID()}",
                name = clean,
                normalizedName = norm,
                isManual = true
            )
        )
        return MutationResult.Success(id)
    }

    suspend fun updateDirectorate(id: Long, newName: String): MutationResult {
        val clean = newName.trim()
        if (clean.isEmpty()) return MutationResult.Error(MutationError.REQUIRED_FIELD)
        val norm = ArabicTextNormalizer.normalize(clean)
        val existing = dao.findDirectorateByNormalizedName(norm)
        if (existing != null && existing.id != id) {
            return MutationResult.Error(MutationError.DUPLICATE_DIRECTORATE)
        }
        val current = dao.getDirectorateById(id) ?: return MutationResult.Error(MutationError.SELECT_DIRECTORATE)
        dao.updateDirectorate(current.copy(name = clean, normalizedName = norm))
        return MutationResult.Success(id)
    }

    suspend fun deleteDirectorate(id: Long) {
        dao.getDirectorateById(id)?.let { dao.deleteDirectorate(it) }
    }

    suspend fun addStation(directorateId: Long?, name: String, type: String): MutationResult {
        if (directorateId == null || directorateId <= 0L) {
            return MutationResult.Error(MutationError.SELECT_DIRECTORATE)
        }
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return MutationResult.Error(MutationError.REQUIRED_FIELD)
        val cleanType = type.trim().ifEmpty { "قسم / مخفر" }
        val norm = ArabicTextNormalizer.normalize(cleanName)
        if (dao.findStation(directorateId, norm) != null) {
            return MutationResult.Error(MutationError.DUPLICATE_STATION)
        }
        val id = dao.insertStation(
            StationEntity(
                directorateId = directorateId,
                externalKey = "manual_st_${UUID.randomUUID()}",
                name = cleanName,
                normalizedName = norm,
                type = cleanType,
                isManual = true
            )
        )
        return MutationResult.Success(id)
    }

    suspend fun updateStation(id: Long, directorateId: Long, newName: String, newType: String): MutationResult {
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) return MutationResult.Error(MutationError.REQUIRED_FIELD)
        val cleanType = newType.trim().ifEmpty { "قسم / مخفر" }
        val norm = ArabicTextNormalizer.normalize(cleanName)
        val existing = dao.findStation(directorateId, norm)
        if (existing != null && existing.id != id) {
            return MutationResult.Error(MutationError.DUPLICATE_STATION)
        }
        val current = dao.getStationById(id) ?: return MutationResult.Error(MutationError.SELECT_STATION)
        dao.updateStation(
            current.copy(
                directorateId = directorateId,
                name = cleanName,
                normalizedName = norm,
                type = cleanType
            )
        )
        return MutationResult.Success(id)
    }

    suspend fun deleteStation(id: Long) {
        dao.getStationById(id)?.let { dao.deleteStation(it) }
    }

    suspend fun addArea(stationId: Long?, name: String): MutationResult {
        if (stationId == null || stationId <= 0L) {
            return MutationResult.Error(MutationError.SELECT_STATION)
        }
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return MutationResult.Error(MutationError.REQUIRED_FIELD)
        val norm = ArabicTextNormalizer.normalize(cleanName)
        if (dao.findArea(stationId, norm) != null) {
            return MutationResult.Error(MutationError.DUPLICATE_AREA)
        }
        val id = dao.insertArea(
            AreaEntity(
                stationId = stationId,
                name = cleanName,
                normalizedName = norm,
                isManual = true
            )
        )
        return MutationResult.Success(id)
    }

    suspend fun updateArea(id: Long, stationId: Long, newName: String): MutationResult {
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) return MutationResult.Error(MutationError.REQUIRED_FIELD)
        val norm = ArabicTextNormalizer.normalize(cleanName)
        val existing = dao.findArea(stationId, norm)
        if (existing != null && existing.id != id) {
            return MutationResult.Error(MutationError.DUPLICATE_AREA)
        }
        val current = dao.getAreaById(id) ?: return MutationResult.Error(MutationError.REQUIRED_FIELD)
        dao.updateArea(current.copy(stationId = stationId, name = cleanName, normalizedName = norm))
        return MutationResult.Success(id)
    }

    suspend fun deleteArea(id: Long) {
        dao.getAreaById(id)?.let { dao.deleteArea(it) }
    }
}
