package com.swordfish.lemuroid.app.mobile.feature.main

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidAlertDialog
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fredporciuncula.flow.preferences.FlowSharedPreferences
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.editgame.EditGameScreen
import com.swordfish.lemuroid.app.mobile.feature.editgame.EditGameViewModel
import com.swordfish.lemuroid.app.mobile.feature.favorites.FavoritesScreen
import com.swordfish.lemuroid.app.mobile.feature.favorites.FavoritesViewModel
import com.swordfish.lemuroid.app.mobile.feature.games.GamesScreen
import com.swordfish.lemuroid.app.mobile.feature.games.GamesViewModel
import com.swordfish.lemuroid.app.mobile.feature.home.HomeScreen
import com.swordfish.lemuroid.app.mobile.feature.home.HomeViewModel
import com.swordfish.lemuroid.app.mobile.feature.search.SearchScreen
import com.swordfish.lemuroid.app.mobile.feature.search.SearchViewModel
import com.swordfish.lemuroid.app.mobile.feature.settings.advanced.AdvancedSettingsScreen
import com.swordfish.lemuroid.app.mobile.feature.settings.advanced.AdvancedSettingsViewModel
import com.swordfish.lemuroid.app.mobile.feature.settings.bios.BiosScreen
import com.swordfish.lemuroid.app.mobile.feature.settings.bios.BiosSettingsViewModel
import com.swordfish.lemuroid.app.mobile.feature.settings.coreselection.CoresSelectionScreen
import com.swordfish.lemuroid.app.mobile.feature.settings.coreselection.CoresSelectionViewModel
import com.swordfish.lemuroid.app.mobile.feature.settings.general.SettingsScreen
import com.swordfish.lemuroid.app.mobile.feature.settings.general.SettingsViewModel
import com.swordfish.lemuroid.app.mobile.feature.settings.inputdevices.InputDevicesSettingsScreen
import com.swordfish.lemuroid.app.mobile.feature.settings.inputdevices.InputDevicesSettingsViewModel
import com.swordfish.lemuroid.app.mobile.feature.settings.savesync.SaveSyncSettingsScreen
import com.swordfish.lemuroid.app.mobile.feature.settings.savesync.SaveSyncSettingsViewModel
import com.swordfish.lemuroid.app.mobile.feature.shortcuts.ShortcutsGenerator
import com.swordfish.lemuroid.app.mobile.feature.systems.MetaSystemsScreen
import com.swordfish.lemuroid.app.mobile.feature.systems.MetaSystemsViewModel
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidActionHelp
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidActionSync
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.FocusRestore
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.restoreFocusOnEnter
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.lemuroidNavigationEnterTransition
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.lemuroidNavigationExitTransition
import com.swordfish.lemuroid.app.mobile.feature.app.LemuroidApp
import com.swordfish.lemuroid.app.mobile.feature.app.LemuroidAppViewModel
import com.swordfish.lemuroid.app.shared.GameInteractor
import com.swordfish.lemuroid.app.shared.game.BaseGameActivity
import com.swordfish.lemuroid.app.shared.game.GameLauncher
import com.swordfish.lemuroid.app.shared.input.InputDeviceManager
import com.swordfish.lemuroid.app.shared.library.PendingOperationsMonitor
import com.swordfish.lemuroid.app.shared.main.BusyActivity
import com.swordfish.lemuroid.app.shared.main.GameLaunchTaskHandler
import com.swordfish.lemuroid.app.shared.savesync.SaveSyncWork
import com.swordfish.lemuroid.app.shared.settings.SettingsInteractor
import com.swordfish.lemuroid.common.coroutines.safeLaunch
import com.swordfish.lemuroid.ext.feature.review.ReviewManager
import com.swordfish.lemuroid.common.preferences.SharedPreferencesProvider
import com.swordfish.lemuroid.lib.android.RetrogradeComponentActivity
import com.swordfish.lemuroid.lib.bios.BiosManager
import com.swordfish.lemuroid.lib.core.CoresSelection
import com.swordfish.lemuroid.lib.injection.PerActivity
import com.swordfish.lemuroid.lib.library.MetaSystemID
import com.swordfish.lemuroid.lib.library.SystemID
import com.swordfish.lemuroid.lib.library.db.RetrogradeDatabase
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.lemuroid.lib.preferences.SharedPreferencesHelper
import com.swordfish.lemuroid.lib.savesync.SaveSyncManager
import com.swordfish.lemuroid.lib.storage.DirectoriesManager
import dagger.Provides
import de.charlex.compose.material3.HtmlText
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.serialization.json.Json
import javax.inject.Inject
import androidx.compose.ui.input.key.KeyEvent as ComposeKeyEvent

@OptIn(DelicateCoroutinesApi::class)
class MainActivity :
    RetrogradeComponentActivity(),
    BusyActivity {
    @Inject
    lateinit var sharedPreferences: SharedPreferencesProvider

    @Inject
    lateinit var gameLaunchTaskHandler: GameLaunchTaskHandler

    @Inject
    lateinit var saveSyncManager: SaveSyncManager

    @Inject
    lateinit var retrogradeDb: RetrogradeDatabase

    @Inject
    lateinit var lemuroidLibrary: com.swordfish.lemuroid.lib.library.LemuroidLibrary

    @Inject
    lateinit var libretroMetadataProvider: com.swordfish.lemuroid.metadata.libretrodb.LibretroDBMetadataProvider

    @Inject
    lateinit var gameInteractor: GameInteractor

    @Inject
    lateinit var biosManager: BiosManager

    @Inject
    lateinit var coresSelection: CoresSelection

    @Inject
    lateinit var coreUpdater: com.swordfish.lemuroid.lib.core.CoreUpdater

    @Inject
    lateinit var settingsInteractor: SettingsInteractor

    @Inject
    lateinit var inputDeviceManager: InputDeviceManager

    private val reviewManager = ReviewManager()

    private val mainViewModel: MainViewModel by viewModels {
        MainViewModel.Factory(applicationContext, saveSyncManager, coreUpdater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            SystemBarStyle.dark(Color.TRANSPARENT),
            SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        GlobalScope.safeLaunch {
            reviewManager.initialize(applicationContext)
        }

        setContent {
            val navController = rememberNavController()
            LemuroidApp(
                viewModel = viewModel(
                    factory = LemuroidAppViewModel.Factory(applicationContext, sharedPreferences),
                ),
            ) {
                MainScreen(navController)
            }
        }
    }

    @Composable
    private fun MainScreen(navController: NavHostController) {
        val navBackStackEntry = navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry.value?.destination
        val currentRoute =
            currentDestination
                ?.route
                ?.let { MainRoute.findByRoute(it) }
                ?: MainRoute.HOME

        val infoDialogDisplayed =
            remember {
                mutableStateOf(false)
            }

        val selectedGameState =
            remember {
                mutableStateOf<Game?>(null)
            }

        val scanInProgress =
            remember {
                PendingOperationsMonitor(applicationContext).isDirectoryScanInProgress()
            }.collectAsState(initial = true)
                .value

        val onGameLongClick = { game: Game ->
            if (!scanInProgress) {
                selectedGameState.value = game
            }
        }

        val onGameClick = { game: Game ->
            gameInteractor.onGamePlay(game)
        }

        val onGameFavoriteToggle = { game: Game, isFavorite: Boolean ->
            gameInteractor.onFavoriteToggle(game, isFavorite)
        }

        val onHelpPressed = {
            infoDialogDisplayed.value = true
        }

        val mainUIState =
            mainViewModel.state
                .collectAsState(MainViewModel.UiState())
                .value

        LaunchedEffect(currentRoute) {
            mainViewModel.refreshSaveSyncEnabled()
        }

        val navigationSuiteType =
            when (LocalConfiguration.current.orientation) {
                Configuration.ORIENTATION_LANDSCAPE -> NavigationSuiteType.NavigationRail
                else -> NavigationSuiteType.NavigationBar
            }

        NavigationSuiteScaffold(
            modifier = Modifier.onPreviewKeyEvent { handleTabInput(it, currentRoute, navController) },
            navigationSuiteType = navigationSuiteType,
            navigationItemVerticalArrangement = Arrangement.Center,
            navigationSuiteColors = NavigationSuiteDefaults.colors(
                navigationBarContainerColor = BottomAppBarDefaults.containerColor,
                navigationRailContainerColor = BottomAppBarDefaults.containerColor,
            ),
            navigationItems = {
                FocusRestore(selectFocusKey = { currentRoute.root.route }) {
                    val focusModifier = Modifier.restoreFocusOnEnter().focusGroup()
                    if (navigationSuiteType == NavigationSuiteType.NavigationBar) {
                        Row(modifier = focusModifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            MainNavigationBar(currentRoute, navController, navigationSuiteType)
                        }
                    } else {
                        Column(modifier = focusModifier) {
                            MainNavigationBar(currentRoute, navController, navigationSuiteType)
                        }
                    }
                }
            },
        ) {
            val commonActions: @Composable RowScope.() -> Unit = {
                if (mainUIState.saveSyncEnabled) {
                    LemuroidActionSync(
                        onClick = { SaveSyncWork.enqueueManualWork(applicationContext) },
                        enabled = !mainUIState.operationInProgress,
                    )
                }
                LemuroidActionHelp(onClick = onHelpPressed)
            }

            Column(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    navController = navController,
                    startDestination = MainRoute.HOME.route,
                    enterTransition = { lemuroidNavigationEnterTransition },
                    exitTransition = { lemuroidNavigationExitTransition },
                ) {
                    composable(MainRoute.HOME) {
                        HomeScreen(
                            navController = navController,
                            commonActions = commonActions,
                            viewModel =
                                viewModel(
                                    factory =
                                        HomeViewModel.Factory(
                                            applicationContext,
                                            retrogradeDb,
                                            coresSelection,
                                            mainViewModel.gameLaunches,
                                        ),
                                ),
                            onGameClick = onGameClick,
                            onGameLongClick = onGameLongClick,
                            onOpenCoreSelection = { navController.navigateToRoute(MainRoute.SETTINGS_CORES_SELECTION) },
                        )
                    }
                    composable(MainRoute.FAVORITES) {
                        FavoritesScreen(
                            navController = navController,
                            commonActions = commonActions,
                            viewModel =
                                viewModel(
                                    factory = FavoritesViewModel.Factory(retrogradeDb),
                                ),
                            onGameClick = onGameClick,
                            onGameLongClick = onGameLongClick,
                        )
                    }
                    composable(MainRoute.SEARCH) { entry ->
                        SearchScreen(
                            navController = navController,
                            commonActions = commonActions,
                            viewModel =
                                viewModel(
                                    factory = SearchViewModel.Factory(retrogradeDb, entry.savedStateHandle),
                                ),
                            onGameClick = onGameClick,
                            onGameLongClick = onGameLongClick,
                            onGameFavoriteToggle = onGameFavoriteToggle,
                        )
                    }
                    composable(MainRoute.SYSTEMS) {
                        MetaSystemsScreen(
                            commonActions = commonActions,
                            navController = navController,
                            viewModel =
                                viewModel(
                                    factory =
                                        MetaSystemsViewModel.Factory(
                                            retrogradeDb,
                                            applicationContext,
                                        ),
                                ),
                        )
                    }
                    composable(MainRoute.SYSTEM_GAMES) { entry ->
                        val metaSystemId = entry.arguments?.getString("metaSystemId")
                        GamesScreen(
                            viewModel =
                                viewModel(
                                    factory =
                                        GamesViewModel.Factory(
                                            retrogradeDb,
                                            MetaSystemID.valueOf(metaSystemId!!),
                                        ),
                                ),
                            onGameClick = onGameClick,
                            onGameLongClick = onGameLongClick,
                            onGameFavoriteToggle = onGameFavoriteToggle,
                            navController = navController,
                        )
                    }
                    composable(MainRoute.SETTINGS) {
                        SettingsScreen(
                            commonActions = commonActions,
                            viewModel =
                                viewModel(
                                    factory =
                                        SettingsViewModel.Factory(
                                            applicationContext,
                                            settingsInteractor,
                                            saveSyncManager,
                                            FlowSharedPreferences(
                                                SharedPreferencesHelper.getLegacySharedPreferences(
                                                    applicationContext,
                                                ),
                                            ),
                                        ),
                                ),
                            navController = navController,
                        )
                    }
                    composable(MainRoute.SETTINGS_ADVANCED) {
                        AdvancedSettingsScreen(
                            viewModel =
                                viewModel(
                                    factory =
                                        AdvancedSettingsViewModel.Factory(
                                            applicationContext,
                                            settingsInteractor,
                                        ),
                                ),
                            navController = navController,
                        )
                    }
                    composable(MainRoute.SETTINGS_BIOS) {
                        BiosScreen(
                            viewModel =
                                viewModel(
                                    factory = BiosSettingsViewModel.Factory(biosManager),
                                ),
                            navController = navController,
                        )
                    }
                    composable(MainRoute.SETTINGS_CORES_SELECTION) {
                        CoresSelectionScreen(
                            viewModel =
                                viewModel(
                                    factory =
                                        CoresSelectionViewModel.Factory(
                                            applicationContext,
                                            coresSelection,
                                        ),
                                ),
                            navController = navController,
                        )
                    }
                    composable(MainRoute.SETTINGS_INPUT_DEVICES) {
                        InputDevicesSettingsScreen(
                            viewModel =
                                viewModel(
                                    factory =
                                        InputDevicesSettingsViewModel.Factory(
                                            applicationContext,
                                            inputDeviceManager,
                                        ),
                                ),
                            navController = navController,
                        )
                    }
                    composable(MainRoute.SETTINGS_SAVE_SYNC) {
                        SaveSyncSettingsScreen(
                            viewModel =
                                viewModel(
                                    factory =
                                        SaveSyncSettingsViewModel.Factory(
                                            application,
                                            saveSyncManager,
                                        ),
                                ),
                            navController = navController,
                        )
                    }
                    dialog(MainRoute.EDIT_GAME) { entry ->
                        EditGameScreen(
                            viewModel =
                                viewModel(
                                    factory =
                                        EditGameViewModel.Factory(
                                            savedState = entry.savedStateHandle,
                                            game =
                                                Json.decodeFromString(
                                                    Game.serializer(),
                                                    checkNotNull(entry.arguments?.getString("game")),
                                                ),
                                            library = lemuroidLibrary,
                                            provider = libretroMetadataProvider,
                                        ),
                                ),
                            onDismiss = { navController.popBackStack() },
                        )
                    }
                }

                AnimatedVisibility(
                    visible = mainUIState.backgroundOperation != null,
                    enter = slideInVertically { it } + expandVertically(expandFrom = Alignment.Bottom),
                    exit = slideOutVertically { it } + shrinkVertically(shrinkTowards = Alignment.Bottom),
                ) {
                    MainBackgroundOperationPanel(
                        operation = mainUIState.backgroundOperation,
                        onAction = mainViewModel::onBackgroundOperationAction,
                    )
                }
            }
        }

        MainGameContextActions(
            selectedGameState = selectedGameState,
            shortcutSupported = gameInteractor.supportShortcuts(),
            onGamePlay = { gameInteractor.onGamePlay(it) },
            onGameRestart = { gameInteractor.onGameRestart(it) },
            onFavoriteToggle = { game: Game, isFavorite: Boolean ->
                gameInteractor.onFavoriteToggle(game, isFavorite)
            },
            onCreateShortcut = { gameInteractor.onCreateShortcut(it) },
            onEditGame = { game ->
                navController.navigateToEditGame(game)
            },
        )

        if (infoDialogDisplayed.value) {
            val message =
                remember {
                    val systemFolders =
                        SystemID.entries
                            .joinToString(", ") { "<i>${it.dbname}</i>" }

                    getString(R.string.lemuroid_help_content)
                        .replace("\$SYSTEMS", systemFolders)
                }

            LemuroidAlertDialog(
                text = { HtmlText(text = message) },
                onDismissRequest = { infoDialogDisplayed.value = false },
                confirmButton = { },
            )
        }
    }

    private fun handleTabInput(
        event: ComposeKeyEvent,
        currentRoute: MainRoute,
        navController: NavHostController,
    ): Boolean {
        val keyEvent = event.nativeKeyEvent
        val direction =
            when (keyEvent.keyCode) {
                KeyEvent.KEYCODE_BUTTON_L1 -> -1
                KeyEvent.KEYCODE_BUTTON_R1 -> 1
                else -> return false
            }
        if (keyEvent.action == KeyEvent.ACTION_DOWN && keyEvent.repeatCount == 0) {
            val tabs = MainNavigationRoutes.entries
            val index = tabs.indexOfFirst { it.route == currentRoute.root }
            tabs.getOrNull(index + direction)?.let { navController.navigateToTab(it.route) }
        }
        return true
    }

    override fun activity(): Activity = this

    override fun isBusy(): Boolean = mainViewModel.state.value.operationInProgress

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            BaseGameActivity.REQUEST_PLAY_GAME -> {
                GlobalScope.safeLaunch {
                    gameLaunchTaskHandler.handleGameFinish(
                        true,
                        this@MainActivity,
                        resultCode,
                        data,
                    )
                }
            }
        }
    }

    @dagger.Module
    abstract class Module {
        @dagger.Module
        companion object {
            @Provides
            @PerActivity
            @JvmStatic
            fun settingsInteractor(
                activity: MainActivity,
                directoriesManager: DirectoriesManager,
            ) = SettingsInteractor(activity, directoriesManager)

            @Provides
            @PerActivity
            @JvmStatic
            fun gameInteractor(
                mainActivity: MainActivity,
                retrogradeDb: RetrogradeDatabase,
                shortcutsGenerator: ShortcutsGenerator,
                gameLauncher: GameLauncher,
            ) = GameInteractor(mainActivity, retrogradeDb, false, shortcutsGenerator, gameLauncher) {
                mainActivity.mainViewModel.onGameLaunched()
            }
        }
    }
}
