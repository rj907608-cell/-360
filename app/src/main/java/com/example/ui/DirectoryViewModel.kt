package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AreaWithDetails
import com.example.data.DirectoryRepository
import com.example.data.DirectoryStats
import com.example.data.DirectorateEntity
import com.example.data.DirectorateSummary
import com.example.data.MutationError
import com.example.data.MutationResult
import com.example.data.SearchResultItem
import com.example.data.StationEntity
import com.example.data.StationSummary
import com.example.util.ArabicTextNormalizer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    SEARCH,
    DIRECTORATES,
    MANAGE
}

enum class ManageFormMode {
    AREA,
    STATION,
    DIRECTORATE
}

sealed interface UiEvent {
    data class ShowMessage(val messageRes: Int) : UiEvent
}

enum class EditableField {
    AREA,
    STATION,
    DIRECTORATE
}

data class FieldMutationError(
    val field: EditableField,
    val error: MutationError
)

@OptIn(ExperimentalCoroutinesApi::class)
class DirectoryViewModel(
    private val repository: DirectoryRepository
) : ViewModel() {

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing.asStateFlow()

    private val _activeTab = MutableStateFlow(MainTab.SEARCH)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDirectorateId = MutableStateFlow<Long?>(null)
    val selectedDirectorateId: StateFlow<Long?> = _selectedDirectorateId.asStateFlow()

    private val _selectedStationId = MutableStateFlow<Long?>(null)
    val selectedStationId: StateFlow<Long?> = _selectedStationId.asStateFlow()

    private val _stationSearchQuery = MutableStateFlow("")
    val stationSearchQuery: StateFlow<String> = _stationSearchQuery.asStateFlow()

    private val _manageMode = MutableStateFlow(ManageFormMode.AREA)
    val manageMode: StateFlow<ManageFormMode> = _manageMode.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val stats: StateFlow<DirectoryStats> = repository.stats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DirectoryStats(0, 0, 0)
    )

    val directorateSummaries: StateFlow<List<DirectorateSummary>> =
        repository.directorateSummaries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allDirectorates: StateFlow<List<DirectorateEntity>> =
        repository.allDirectorates.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allStations: StateFlow<List<StationEntity>> =
        repository.allStations.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allStationSummaries: StateFlow<List<StationSummary>> =
        repository.allStationSummaries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val manualAreas: StateFlow<List<AreaWithDetails>> =
        repository.manualAreas.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val manualDirectorates: StateFlow<List<DirectorateSummary>> =
        directorateSummaries.map { list -> list.filter { it.isManual } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val manualStations: StateFlow<List<StationSummary>> =
        allStationSummaries.map { list -> list.filter { it.isManual } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val searchResults: StateFlow<List<SearchResultItem>> =
        _searchQuery.flatMapLatest { query ->
            if (query.isBlank()) flowOf(emptyList()) else repository.searchAreas(query)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val stationsInSelectedDirectorate: StateFlow<List<StationSummary>> =
        _selectedDirectorateId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeStationsForDirectorate(id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val areasInSelectedStation: StateFlow<List<AreaWithDetails>> =
        combine(
            _selectedStationId.flatMapLatest { id ->
                if (id == null) flowOf(emptyList()) else repository.observeAreasForStation(id)
            },
            _stationSearchQuery
        ) { areas, query ->
            val norm = ArabicTextNormalizer.normalize(query)
            if (norm.isEmpty()) areas
            else areas.filter { it.normalizedAreaName.contains(norm) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.ensurePopulated()
            _isInitializing.value = false
        }
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openDirectorate(directorateId: Long) {
        _selectedDirectorateId.value = directorateId
        _selectedStationId.value = null
        _stationSearchQuery.value = ""
        _activeTab.value = MainTab.DIRECTORATES
    }

    fun openStation(stationId: Long) {
        _selectedStationId.value = stationId
        _stationSearchQuery.value = ""
    }

    fun navigateBackInDirectorates(): Boolean {
        return when {
            _selectedStationId.value != null -> {
                _selectedStationId.value = null
                _stationSearchQuery.value = ""
                true
            }
            _selectedDirectorateId.value != null -> {
                _selectedDirectorateId.value = null
                true
            }
            else -> false
        }
    }

    fun updateStationSearchQuery(query: String) {
        _stationSearchQuery.value = query
    }

    fun selectManageMode(mode: ManageFormMode) {
        _manageMode.value = mode
    }

    fun jumpToAddAreaForCurrentStation() {
        _manageMode.value = ManageFormMode.AREA
        _activeTab.value = MainTab.MANAGE
    }

    suspend fun addDirectorate(name: String): MutationError? {
        return when (val result = repository.addDirectorate(name)) {
            is MutationResult.Success -> {
                _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_added_directorate))
                null
            }
            is MutationResult.Error -> result.reason
        }
    }

    suspend fun updateDirectorate(id: Long, newName: String): MutationError? {
        return when (val result = repository.updateDirectorate(id, newName)) {
            is MutationResult.Success -> {
                _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_updated))
                null
            }
            is MutationResult.Error -> result.reason
        }
    }

    fun deleteDirectorate(id: Long) {
        viewModelScope.launch {
            if (_selectedDirectorateId.value == id) {
                _selectedDirectorateId.value = null
                _selectedStationId.value = null
            }
            repository.deleteDirectorate(id)
            _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_deleted))
        }
    }

    suspend fun addStation(
        directorateId: Long?,
        newDirectorateName: String?,
        name: String,
        type: String
    ): MutationError? {
        val targetDirectorateId = if (!newDirectorateName.isNullOrBlank()) {
            when (val dirResult = repository.addDirectorate(newDirectorateName)) {
                is MutationResult.Success -> dirResult.id
                is MutationResult.Error -> return dirResult.reason
            }
        } else {
            directorateId
        }
        return when (val result = repository.addStation(targetDirectorateId, name, type)) {
            is MutationResult.Success -> {
                _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_added_station))
                null
            }
            is MutationResult.Error -> result.reason
        }
    }

    suspend fun updateStation(
        id: Long,
        directorateId: Long,
        name: String,
        type: String
    ): MutationError? {
        return when (val result = repository.updateStation(id, directorateId, name, type)) {
            is MutationResult.Success -> {
                _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_updated))
                null
            }
            is MutationResult.Error -> result.reason
        }
    }

    fun deleteStation(id: Long) {
        viewModelScope.launch {
            if (_selectedStationId.value == id) {
                _selectedStationId.value = null
            }
            repository.deleteStation(id)
            _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_deleted))
        }
    }

    suspend fun addArea(stationId: Long?, name: String): MutationError? {
        return when (val result = repository.addArea(stationId, name)) {
            is MutationResult.Success -> {
                _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_added_area))
                null
            }
            is MutationResult.Error -> result.reason
        }
    }

    suspend fun updateArea(id: Long, stationId: Long, newName: String): MutationError? {
        return when (val result = repository.updateArea(id, stationId, newName)) {
            is MutationResult.Success -> {
                _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_updated))
                null
            }
            is MutationResult.Error -> result.reason
        }
    }

    fun deleteArea(id: Long) {
        viewModelScope.launch {
            repository.deleteArea(id)
            _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_deleted))
        }
    }

    suspend fun updateLocationHierarchy(
        area: AreaWithDetails,
        newAreaName: String,
        newStationName: String,
        newDirectorateName: String
    ): FieldMutationError? {
        val cleanArea = newAreaName.trim()
        val cleanStation = newStationName.trim()
        val cleanDirectorate = newDirectorateName.trim()

        if (cleanArea.isEmpty()) {
            return FieldMutationError(EditableField.AREA, MutationError.REQUIRED_FIELD)
        }
        if (cleanStation.isEmpty()) {
            return FieldMutationError(EditableField.STATION, MutationError.REQUIRED_FIELD)
        }
        if (cleanDirectorate.isEmpty()) {
            return FieldMutationError(EditableField.DIRECTORATE, MutationError.REQUIRED_FIELD)
        }

        val dirChanged = cleanDirectorate != area.directorateName
        val stationChanged = cleanStation != area.stationName
        val areaChanged = cleanArea != area.areaName

        if (!dirChanged && !stationChanged && !areaChanged) return null

        if (dirChanged) {
            val result = repository.updateDirectorate(area.directorateId, cleanDirectorate)
            if (result is MutationResult.Error) {
                return FieldMutationError(EditableField.DIRECTORATE, result.reason)
            }
        }
        if (stationChanged) {
            val result = repository.updateStation(
                area.stationId,
                area.directorateId,
                cleanStation,
                area.stationType
            )
            if (result is MutationResult.Error) {
                return FieldMutationError(EditableField.STATION, result.reason)
            }
        }
        if (areaChanged) {
            val result = repository.updateArea(area.areaId, area.stationId, cleanArea)
            if (result is MutationResult.Error) {
                return FieldMutationError(EditableField.AREA, result.reason)
            }
        }

        _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_updated))
        return null
    }

    suspend fun updateStationAndDirectorate(
        station: StationSummary,
        newStationName: String,
        newDirectorateName: String
    ): FieldMutationError? {
        val cleanStation = newStationName.trim()
        val cleanDirectorate = newDirectorateName.trim()

        if (cleanStation.isEmpty()) {
            return FieldMutationError(EditableField.STATION, MutationError.REQUIRED_FIELD)
        }
        if (cleanDirectorate.isEmpty()) {
            return FieldMutationError(EditableField.DIRECTORATE, MutationError.REQUIRED_FIELD)
        }

        val dirChanged = cleanDirectorate != station.directorateName
        val stationChanged = cleanStation != station.name

        if (!dirChanged && !stationChanged) return null

        if (dirChanged) {
            val result = repository.updateDirectorate(station.directorateId, cleanDirectorate)
            if (result is MutationResult.Error) {
                return FieldMutationError(EditableField.DIRECTORATE, result.reason)
            }
        }
        if (stationChanged) {
            val result = repository.updateStation(
                station.id,
                station.directorateId,
                cleanStation,
                station.type
            )
            if (result is MutationResult.Error) {
                return FieldMutationError(EditableField.STATION, result.reason)
            }
        }

        _events.tryEmit(UiEvent.ShowMessage(com.example.R.string.success_updated))
        return null
    }

    fun notifyMessage(resId: Int) {
        _events.tryEmit(UiEvent.ShowMessage(resId))
    }

    class Factory(
        private val repository: DirectoryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DirectoryViewModel(repository) as T
        }
    }
}
