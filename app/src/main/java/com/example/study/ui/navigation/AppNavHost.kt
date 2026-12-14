package com.example.study.ui.navigation

import com.example.study.ui.theme.DuoChocolate
import com.example.study.ui.theme.onColorFor
import com.example.study.ui.components.hyperBackgroundBrush
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.study.ui.dictionary.DictionaryScreen
import com.example.study.ui.favorites.FavoritesScreen
import com.example.study.ui.listening.ListeningScreen
import com.example.study.ui.match.MatchScreen
import com.example.study.ui.plan.PlanScreen
import com.example.study.ui.plan.PlanStudyMode
import com.example.study.ui.plan.PlanStudyScreen
import com.example.study.ui.quiz.QuizScreen
import com.example.study.ui.review.ReviewScreen
import com.example.study.ui.spelling.SpellingScreen
import com.example.study.ui.vocab.VocabTestScreen
import com.example.study.ui.wrongbook.WrongBookScreen
import com.example.study.ui.overview.WordOverviewScreen
import com.example.study.ui.records.RecordsScreen
import com.example.study.ui.settings.SettingsScreen
import com.example.study.ui.study.StudyScreen
import com.example.study.ui.theme.DuoBackground
import com.example.study.ui.theme.DuoGreen
import com.example.study.ui.theme.DuoTextSecondary
import androidx.compose.material.icons.filled.Person
import com.example.study.ui.my.MyScreen
import com.example.study.ui.tree.WordFamilyScreen
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.example.study.ui.theme.DuoCard
import com.example.study.ui.theme.DuoBorder
import com.example.study.ui.theme.DuoGreenSoft
import com.example.study.ui.theme.DuoTextPrimary
import androidx.compose.material3.MaterialTheme

/** 底部导航的五个页签。 */
private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem("study", "学习", Icons.Filled.School),
    BottomNavItem("favorites", "收藏", Icons.Filled.Star),
    BottomNavItem("overview", "总览", Icons.AutoMirrored.Filled.FormatListBulleted),
    BottomNavItem("my", "我的", Icons.Filled.Person)
)

@Composable
private fun HyperBottomBar(
    currentDestination: NavDestination?,
    items: List<BottomNavItem>,
    onSelect: (String) -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.12f)
                )
                .clip(shape)
                .background(DuoCard.copy(alpha = 0.94f))
                .border(1.dp, DuoBorder.copy(alpha = 0.55f), shape)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                val background by animateColorAsState(
                    targetValue = if (selected) DuoGreenSoft else Color.Transparent,
                    animationSpec = tween(durationMillis = 220),
                    label = "hyper-nav-bg"
                )
                val selectedContent = DuoChocolate
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.1f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "hyper-nav-scale"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(vertical = 7.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(background)
                        .clickable { onSelect(item.route) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) selectedContent else DuoTextSecondary,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) selectedContent else DuoTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route?.substringBefore("?")

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(hyperBackgroundBrush()),
        containerColor = Color.Transparent,
        bottomBar = {
            if (currentRoute !in setOf(
                    "dictionary", "quiz", "listening", "spelling", "match", "wrongbook", "review", "vocab",
                    "plan", "plannew", "planreview", "settings", "settings/custom", "wordtree"
                )
            ) {
                HyperBottomBar(
                    currentDestination = currentDestination,
                    items = bottomNavItems,
                    onSelect = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->        NavHost(
            navController = navController,
            startDestination = "study",
            enterTransition = {
                fadeIn(tween(durationMillis = 260, easing = FastOutSlowInEasing)) +
                    scaleIn(
                        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
                        initialScale = 0.965f
                    )
            },
            exitTransition = {
                fadeOut(tween(durationMillis = 180)) +
                    scaleOut(tween(durationMillis = 220), targetScale = 1.015f)
            },
            popEnterTransition = {
                fadeIn(tween(durationMillis = 240)) +
                    scaleIn(tween(durationMillis = 300), initialScale = 0.98f)
            },
            popExitTransition = {
                fadeOut(tween(durationMillis = 160)) +
                    scaleOut(tween(durationMillis = 200), targetScale = 1.01f)
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("study") {
                StudyScreen(
                    onOpenPlan = {
                        navController.navigate("plan") { launchSingleTop = true }
                    },
                    onOpenGame = { game, planMode ->
                        navController.navigate("$game?planMode=$planMode") { launchSingleTop = true }
                    }
                )
            }
            composable("records") {
                RecordsScreen(
                    onOpenWrongBook = {
                        navController.navigate("wrongbook") { launchSingleTop = true }
                    },
                    onOpenVocab = {
                        navController.navigate("vocab") { launchSingleTop = true }
                    }
                )
            }
            composable("favorites") { FavoritesScreen() }
            composable("my") {
                MyScreen(
                    onOpenSettings = { navController.navigate("settings") { launchSingleTop = true } },
                    onOpenWrongBook = { navController.navigate("wrongbook") { launchSingleTop = true } },
                    onOpenVocab = { navController.navigate("vocab") { launchSingleTop = true } }
                )
            }
            composable("overview") {
                WordOverviewScreen(onOpenWordTree = { navController.navigate("wordtree") { launchSingleTop = true } })
            }
            composable("wordtree") {
                WordFamilyScreen(
                    onBack = { navController.popBackStack() },
                    onOpenCustomImport = { navController.navigate("settings/custom") { launchSingleTop = true } }
                )
            }
            composable("settings") {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable("settings/custom") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    initialPage = "custom"
                )
            }
            composable("dictionary") {
                DictionaryScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = "quiz?planMode={planMode}",
                arguments = listOf(navArgument("planMode") {
                    type = NavType.BoolType
                    defaultValue = false
                })
            ) { entry ->
                QuizScreen(
                    onBack = { navController.popBackStack() },
                    planMode = entry.arguments?.getBoolean("planMode") ?: false
                )
            }
            composable(
                route = "listening?planMode={planMode}",
                arguments = listOf(navArgument("planMode") {
                    type = NavType.BoolType
                    defaultValue = false
                })
            ) { entry ->
                ListeningScreen(
                    onBack = { navController.popBackStack() },
                    planMode = entry.arguments?.getBoolean("planMode") ?: false
                )
            }
            composable(
                route = "spelling?planMode={planMode}",
                arguments = listOf(navArgument("planMode") {
                    type = NavType.BoolType
                    defaultValue = false
                })
            ) { entry ->
                SpellingScreen(
                    onBack = { navController.popBackStack() },
                    planMode = entry.arguments?.getBoolean("planMode") ?: false
                )
            }
            composable(
                route = "match?planMode={planMode}",
                arguments = listOf(navArgument("planMode") {
                    type = NavType.BoolType
                    defaultValue = false
                })
            ) { entry ->
                MatchScreen(
                    onBack = { navController.popBackStack() },
                    planMode = entry.arguments?.getBoolean("planMode") ?: false
                )
            }
            composable("wrongbook") {
                WrongBookScreen(
                    onBack = { navController.popBackStack() },
                    onStartReview = { navController.navigate("review") { launchSingleTop = true } }
                )
            }
            composable("review") {
                ReviewScreen(onBack = { navController.popBackStack() })
            }
            composable("vocab") {
                VocabTestScreen(onBack = { navController.popBackStack() })
            }
            composable("plan") {
                PlanScreen(
                    onBack = { navController.popBackStack() },
                    onStartNew = {
                        // 计划今日新词已合并进首页单词卡
                        val popped = navController.popBackStack("study", inclusive = false)
                        if (!popped) {
                            navController.navigate("study") { launchSingleTop = true }
                        }
                    },
                    onStartReview = { navController.navigate("planreview") { launchSingleTop = true } }
                )
            }
            composable("plannew") {
                PlanStudyScreen(
                    mode = PlanStudyMode.NEW,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("planreview") {
                PlanStudyScreen(
                    mode = PlanStudyMode.REVIEW,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
