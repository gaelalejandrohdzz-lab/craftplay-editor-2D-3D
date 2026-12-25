package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CraftPlayDatabase
import com.example.data.CraftPlayRepository
import com.example.model.ActiveScreen
import com.example.model.StudioTab
import com.example.ui.components.NormalUserNameDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.PlaytestScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.CraftPlayTheme
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NightSlate
import com.example.ui.theme.StudioSurface
import com.example.viewmodel.CraftPlayViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = CraftPlayDatabase.getInstance(applicationContext)
        val repository = CraftPlayRepository(db.craftPlayDao())
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CraftPlayViewModel(repository) as T
            }
        }

        setContent {
            CraftPlayTheme {
                val vm: CraftPlayViewModel = viewModel(factory = factory)
                CraftPlayApp(vm)
            }
        }
    }
}

private data class NavItem(
    val tab: StudioTab,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

private val mainNavItems = listOf(
    NavItem(StudioTab.STUDIO, "Estudio", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports),
    NavItem(StudioTab.SEARCH, "Buscar", Icons.Rounded.Search, Icons.Outlined.Search),
    NavItem(StudioTab.COMMUNITY, "Comunidad", Icons.Rounded.Forum, Icons.Outlined.Forum),
    NavItem(StudioTab.MARKET, "Tienda", Icons.Rounded.Storefront, Icons.Outlined.Storefront),
    NavItem(StudioTab.PROFILE, "Perfil", Icons.Rounded.Person, Icons.Outlined.Person)
)

@Composable
private fun CraftPlayApp(vm: CraftPlayViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearStatusMessage()
    }

    val ownedItems = remember(state.marketItems) { state.marketItems.filter { it.isOwned } }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp
        val activeScreen = state.activeScreen
        val user = state.currentUser

        if (activeScreen is ActiveScreen.Main && activeScreen.tab != StudioTab.STUDIO) {
            BackHandler { vm.selectTab(StudioTab.STUDIO) }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = NightSlate,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isWide && activeScreen is ActiveScreen.Main && user != null) {
                    NavigationBar(containerColor = StudioSurface) {
                        mainNavItems.forEach { item ->
                            val selected = activeScreen.tab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = ElectricCyan.copy(alpha = 0.16f)
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide && activeScreen is ActiveScreen.Main && user != null) {
                    NavigationRail(containerColor = StudioSurface) {
                        mainNavItems.forEach { item ->
                            val selected = activeScreen.tab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    AnimatedContent(
                        targetState = activeScreen,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            is ActiveScreen.Auth -> AuthScreen(
                                onStartClick = vm::requestNormalLogin
                            )
                            is ActiveScreen.Main -> {
                                if (user != null) {
                                    when (screen.tab) {
                                        StudioTab.STUDIO -> StudioScreen(
                                            user = user,
                                            projects = state.projects,
                                            onCreateProject = { vm.createNewProject(it) },
                                            onOpenProject = vm::openProjectById,
                                            onPlayProject = vm::startPlaytestFromStudio,
                                            onDeleteProject = vm::deleteProject,
                                            onClaimVisitReward = vm::claimVisitReward,
                                            onOpenSearch = { vm.selectTab(StudioTab.SEARCH) }
                                        )
                                        StudioTab.SEARCH -> SearchScreen(
                                            user = user,
                                            query = state.searchQuery,
                                            selectedFilter = state.selectedSearchFilter,
                                            projects = state.projects,
                                            posts = state.posts,
                                            marketItems = state.marketItems,
                                            onQueryChange = vm::setSearchQuery,
                                            onSelectFilter = vm::setSearchFilter,
                                            onOpenProject = vm::openProjectById,
                                            onPlayProject = vm::startPlaytestFromStudio,
                                            onToggleLike = vm::togglePostLike,
                                            onBuyItem = vm::buyMarketItem
                                        )
                                        StudioTab.COMMUNITY -> CommunityScreen(
                                            user = user,
                                            posts = state.posts,
                                            projects = state.projects,
                                            selectedCategory = state.selectedPostCategory,
                                            onSelectCategory = vm::setPostCategoryFilter,
                                            onToggleLike = vm::togglePostLike,
                                            onCreatePost = vm::createPost
                                        )
                                        StudioTab.MARKET -> MarketScreen(
                                            user = user,
                                            items = state.marketItems,
                                            projects = state.projects,
                                            selectedCategory = state.selectedMarketCategory,
                                            onSelectCategory = vm::setMarketCategoryFilter,
                                            onBuyItem = vm::buyMarketItem,
                                            onSellItem = vm::publishItemForSale
                                        )
                                        StudioTab.PROFILE -> ProfileScreen(
                                            user = user,
                                            projects = state.projects,
                                            posts = state.posts,
                                            ownedItems = ownedItems,
                                            onSignOut = vm::signOut
                                        )
                                    }
                                }
                            }
                            is ActiveScreen.Editor -> EditorScreen(
                                editorState = state.editor,
                                ownedItems = ownedItems,
                                onBack = vm::exitEditorToStudio,
                                onTitleChange = vm::setEditorTitle,
                                onCycleSky = vm::cycleSkyTheme,
                                onUndo = vm::undoEditorChange,
                                onSave = { vm.saveEditorProject(notify = true) },
                                onPlaytest = vm::startPlaytestFromEditor,
                                onSelectCategory = vm::selectToolCategory,
                                onSelectKind = vm::selectEntityKind,
                                onToggleErase = vm::toggleEraseMode,
                                onEnemyTune = vm::updateEnemyTuning,
                                onCoinRewardChange = vm::updateCoinReward,
                                onCellTap = vm::interactWithCell,
                                onRotateIso = vm::rotateIso3D,
                                onChangeLayerY = vm::changeLayerY,
                                onAddRule = vm::addLogicRule,
                                onToggleRule = vm::toggleLogicRule,
                                onChangeRuleParam = vm::updateLogicRuleParam,
                                onDeleteRule = vm::deleteLogicRule,
                                onUpdateUiConfig = vm::updateUiConfig,
                                onImportOwnedPack = vm::importOwnedPackIntoEditor
                            )
                            is ActiveScreen.Playtest -> {
                                val proj = state.editor.project ?: state.projects.firstOrNull { it.id == screen.projectId }
                                if (proj != null && user != null) {
                                    PlaytestScreen(
                                        project = proj,
                                        onExit = vm::exitPlaytest,
                                        onClaimReward = vm::claimPlaytestReward
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Global Dialogs

        if (state.showNormalLoginDialog) {
            NormalUserNameDialog(
                onConfirm = vm::signInNormal,
                onDismiss = vm::dismissNormalLoginDialog
            )
        }
    }
}
