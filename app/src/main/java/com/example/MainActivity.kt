package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.effects.GlitchableText
import com.example.ui.effects.SanityDeltaBanner
import com.example.ui.effects.SanityGlitchOverlay
import com.example.ui.effects.SanityMeterPill
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.CodexHomeScreen
import com.example.ui.screens.EntryDetailScreen
import com.example.ui.screens.GrimoireScreen
import com.example.ui.screens.SanitySanctuarySheet
import com.example.ui.theme.AbyssalVoid
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.EldritchTeal
import com.example.ui.theme.MythosCodexTheme
import com.example.ui.theme.ObsidianDepth
import com.example.ui.viewmodel.MythosViewModel

private const val ROUTE_CODEX = "codex"
private const val ROUTE_ARCHIVE = "archive"
private const val ROUTE_GRIMOIRE = "grimoire"
private const val ROUTE_DETAIL_PATTERN = "detail/{entryId}"
private fun detailRoute(entryId: String) = "detail/$entryId"

private enum class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    CODEX(
        route = ROUTE_CODEX,
        labelRes = R.string.nav_codex,
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
    ),
    ARCHIVE(
        route = ROUTE_ARCHIVE,
        labelRes = R.string.nav_archive,
        selectedIcon = Icons.Filled.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
    ),
    GRIMOIRE(
        route = ROUTE_GRIMOIRE,
        labelRes = R.string.nav_grimoire,
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
    ),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            MythosCodexTheme {
                MythosCodexApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MythosCodexApp(
    viewModel: MythosViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_CODEX
    val isDetailRoute = currentRoute.startsWith("detail/")

    fun navigateToTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openEntry(entryId: String) {
        navController.navigate(detailRoute(entryId))
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssalVoid),
    ) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Adaptive NavigationRail for medium / expanded screens (tablets & foldables)
            if (useNavRail && !isDetailRoute) {
                NavigationRail(
                    containerColor = ObsidianDepth,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding(),
                ) {
                    Spacer(modifier = Modifier.weight(0.2f))
                    TopDestination.entries.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTopTab(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes),
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(dest.labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = EldritchTeal,
                                selectedTextColor = EldritchTeal,
                                indicatorColor = BasaltElevated,
                            ),
                            modifier = Modifier.testTag("nav_rail_${dest.route}"),
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = AbyssalVoid,
                contentWindowInsets = if (isDetailRoute) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                topBar = {
                    if (!isDetailRoute) {
                        TopAppBar(
                            title = {
                                GlitchableText(
                                    text = when (currentRoute) {
                                        ROUTE_ARCHIVE -> stringResource(R.string.nav_archive)
                                        ROUTE_GRIMOIRE -> stringResource(R.string.grimoire_title)
                                        else -> stringResource(R.string.app_name)
                                    },
                                    sanityState = uiState.sanityState,
                                    glitchIntensity = uiState.glitchIntensity,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                )
                            },
                            actions = {
                                SanityMeterPill(
                                    sanityScore = uiState.sanityScore,
                                    sanityState = uiState.sanityState,
                                    onClick = { viewModel.openSanitySheet() },
                                    modifier = Modifier.padding(end = 12.dp),
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent,
                                scrolledContainerColor = ObsidianDepth.copy(alpha = 0.94f),
                            ),
                        )
                    }
                },
                bottomBar = {
                    if (!useNavRail && !isDetailRoute) {
                        NavigationBar(
                            containerColor = ObsidianDepth,
                            tonalElevation = 4.dp,
                        ) {
                            TopDestination.entries.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTopTab(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EldritchTeal,
                                        selectedTextColor = EldritchTeal,
                                        indicatorColor = BasaltElevated,
                                    ),
                                    modifier = Modifier.testTag("nav_bar_${dest.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_CODEX,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    composable(ROUTE_CODEX) {
                        CodexHomeScreen(
                            uiState = uiState,
                            onEntryClick = ::openEntry,
                            onCategoryClick = { category ->
                                viewModel.onCategorySelected(category)
                                navigateToTopTab(ROUTE_ARCHIVE)
                            },
                            onRandomEncounter = {
                                openEntry(viewModel.pickRandomEncounterId())
                            },
                            onOpenSanitySheet = { viewModel.openSanitySheet() },
                        )
                    }

                    composable(ROUTE_ARCHIVE) {
                        ArchiveScreen(
                            uiState = uiState,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onCategorySelected = viewModel::onCategorySelected,
                            onSortOrderSelected = viewModel::onSortOrderSelected,
                            onEntryClick = ::openEntry,
                            onToggleBookmark = viewModel::onToggleBookmark,
                        )
                    }

                    composable(ROUTE_GRIMOIRE) {
                        GrimoireScreen(
                            uiState = uiState,
                            onEntryClick = ::openEntry,
                            onToggleBookmark = viewModel::onToggleBookmark,
                            onOpenSanitySheet = { viewModel.openSanitySheet() },
                        )
                    }

                    composable(
                        route = ROUTE_DETAIL_PATTERN,
                        arguments = listOf(navArgument("entryId") { type = NavType.StringType }),
                    ) { entry ->
                        val entryId = entry.arguments?.getString("entryId").orEmpty()
                        EntryDetailScreen(
                            entryId = entryId,
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onRelatedEntryClick = ::openEntry,
                            onToggleBookmark = viewModel::onToggleBookmark,
                            onUnsealClassified = viewModel::onUnsealClassifiedExcerpt,
                            onOpenSanitySheet = { viewModel.openSanitySheet() },
                            onRecordOpened = viewModel::onEntryOpened,
                        )
                    }
                }
            }
        }

        // Global non-blocking Sanity visual glitch & eldritch vignette atmosphere overlay
        SanityGlitchOverlay(
            sanityScore = uiState.sanityScore,
            sanityState = uiState.sanityState,
            glitchIntensity = uiState.glitchIntensity,
        )

        // Floating Sanity Delta feedback toast banner
        SanityDeltaBanner(
            banner = uiState.sanityBanner,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp),
        )
    }

    if (uiState.isSanitySheetOpen) {
        SanitySanctuarySheet(
            uiState = uiState,
            onPerformRitual = viewModel::onPerformRitual,
            onSelectGlitchIntensity = viewModel::onSetGlitchIntensity,
            onDismiss = viewModel::closeSanitySheet,
        )
    }
}
