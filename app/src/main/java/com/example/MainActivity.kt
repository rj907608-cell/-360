package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DirectoryViewModel
import com.example.ui.MainTab
import com.example.ui.UiEvent
import com.example.ui.screens.DirectoratesScreen
import com.example.ui.screens.ManageScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.AlDalilTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SovereignNavy
import com.example.util.ShareHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val app = application as AlDalilApplication

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val useDarkTheme = isDarkOverride ?: systemDark

            val viewModel: DirectoryViewModel = viewModel(
                factory = DirectoryViewModel.Factory(app.repository)
            )

            AlDalilTheme(darkTheme = useDarkTheme) {
                AlDalilApp(
                    viewModel = viewModel,
                    isDarkTheme = useDarkTheme,
                    onToggleTheme = { isDarkOverride = !useDarkTheme }
                )
            }
        }
    }
}

@Composable
private fun AlDalilApp(
    viewModel: DirectoryViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val isInitializing by viewModel.isInitializing.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val directorateSummaries by viewModel.directorateSummaries.collectAsStateWithLifecycle()
    val allDirectorates by viewModel.allDirectorates.collectAsStateWithLifecycle()
    val allStations by viewModel.allStations.collectAsStateWithLifecycle()
    val selectedDirectorateId by viewModel.selectedDirectorateId.collectAsStateWithLifecycle()
    val selectedStationId by viewModel.selectedStationId.collectAsStateWithLifecycle()
    val stationsInDirectorate by viewModel.stationsInSelectedDirectorate.collectAsStateWithLifecycle()
    val areasInStation by viewModel.areasInSelectedStation.collectAsStateWithLifecycle()
    val stationSearchQuery by viewModel.stationSearchQuery.collectAsStateWithLifecycle()
    val manageMode by viewModel.manageMode.collectAsStateWithLifecycle()
    val manualAreas by viewModel.manualAreas.collectAsStateWithLifecycle()
    val manualStations by viewModel.manualStations.collectAsStateWithLifecycle()
    val manualDirectorates by viewModel.manualDirectorates.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(context.getString(event.messageRes))
                }
            }
        }
    }

    // Handle back button gracefully from secondary top-level tabs back to Search
    BackHandler(enabled = activeTab != MainTab.SEARCH && selectedDirectorateId == null && selectedStationId == null) {
        viewModel.selectTab(MainTab.SEARCH)
    }

    if (isInitializing) {
        SovereignLoadingScreen()
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (activeTab != MainTab.MANAGE) {
                FloatingActionButton(
                    onClick = { viewModel.jumpToAddAreaForCurrentStation() },
                    containerColor = RoyalGold,
                    contentColor = MidnightNavy,
                    shape = RoundedCornerShape(16.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                    modifier = Modifier.testTag("fab_add_record")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.action_add),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )

                NavigationBarItem(
                    selected = activeTab == MainTab.SEARCH,
                    onClick = { viewModel.selectTab(MainTab.SEARCH) },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == MainTab.SEARCH) Icons.Rounded.Search else Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.nav_search)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.nav_search),
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_search")
                )

                NavigationBarItem(
                    selected = activeTab == MainTab.DIRECTORATES,
                    onClick = { viewModel.selectTab(MainTab.DIRECTORATES) },
                    icon = {
                        Icon(
                            painter = painterResource(
                                if (activeTab == MainTab.DIRECTORATES) R.drawable.ic_account_balance
                                else R.drawable.ic_account_balance_outlined
                            ),
                            contentDescription = stringResource(R.string.nav_directorates)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.nav_directorates),
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_directorates")
                )

                NavigationBarItem(
                    selected = activeTab == MainTab.MANAGE,
                    onClick = { viewModel.selectTab(MainTab.MANAGE) },
                    icon = {
                        if (activeTab == MainTab.MANAGE) {
                            Icon(
                                imageVector = Icons.Rounded.AddCircle,
                                contentDescription = stringResource(R.string.nav_manage)
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_add_circle_outlined),
                                contentDescription = stringResource(R.string.nav_manage)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.nav_manage),
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_manage")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (activeTab) {
                MainTab.SEARCH -> {
                    SearchScreen(
                        searchQuery = searchQuery,
                        searchResults = searchResults,
                        stats = stats,
                        directorates = directorateSummaries,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onCopyArea = { area ->
                            ShareHelper.copyToClipboard(context, area)
                            viewModel.notifyMessage(R.string.copied_snackbar)
                        },
                        onShareArea = { area ->
                            ShareHelper.shareText(context, area)
                        },
                        onOpenDirectorate = viewModel::openDirectorate
                    )
                }

                MainTab.DIRECTORATES -> {
                    DirectoratesScreen(
                        directorates = directorateSummaries,
                        selectedDirectorateId = selectedDirectorateId,
                        selectedStationId = selectedStationId,
                        stationsInDirectorate = stationsInDirectorate,
                        areasInStation = areasInStation,
                        stationSearchQuery = stationSearchQuery,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onSelectDirectorate = viewModel::openDirectorate,
                        onSelectStation = viewModel::openStation,
                        onBack = viewModel::navigateBackInDirectorates,
                        onStationSearchChange = viewModel::updateStationSearchQuery,
                        onCopyArea = { area ->
                            ShareHelper.copyToClipboard(context, area)
                            viewModel.notifyMessage(R.string.copied_snackbar)
                        },
                        onShareArea = { area ->
                            ShareHelper.shareText(context, area)
                        },
                        onDeleteDirectorate = viewModel::deleteDirectorate,
                        onDeleteStation = viewModel::deleteStation,
                        onDeleteArea = viewModel::deleteArea,
                        onEditAreaNavigate = { viewModel.selectTab(MainTab.MANAGE) }
                    )
                }

                MainTab.MANAGE -> {
                    ManageScreen(
                        mode = manageMode,
                        directorates = allDirectorates,
                        stations = allStations,
                        manualAreas = manualAreas,
                        manualStations = manualStations,
                        manualDirectorates = manualDirectorates,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onModeChange = viewModel::selectManageMode,
                        onAddArea = viewModel::addArea,
                        onUpdateArea = viewModel::updateArea,
                        onDeleteArea = viewModel::deleteArea,
                        onAddStation = viewModel::addStation,
                        onUpdateStation = viewModel::updateStation,
                        onDeleteStation = viewModel::deleteStation,
                        onAddDirectorate = viewModel::addDirectorate,
                        onUpdateDirectorate = viewModel::updateDirectorate,
                        onDeleteDirectorate = viewModel::deleteDirectorate
                    )
                }
            }
        }
    }
}

@Composable
private fun SovereignLoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightNavy, SovereignNavy, ElevatedNavy))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_scales_logo),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(84.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge,
                color = ChampagneGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.loading_database),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(
                color = ChampagneGold,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
