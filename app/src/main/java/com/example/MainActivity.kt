package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AppDestination
import com.example.ui.components.DailyQuizStoryDialog
import com.example.ui.components.QaThreadSheet
import com.example.ui.components.SaveToStudyBoardSheet
import com.example.ui.components.StudyGramTopBar
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StudyBoardsScreen
import com.example.ui.theme.StudyGramTheme
import com.example.viewmodel.StudyGramViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: StudyGramViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            StudyGramTheme(darkTheme = state.isDarkMode) {
                StudyGramApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun StudyGramApp(
    viewModel: StudyGramViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestination.FEED.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val navigateTo: (AppDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column(modifier = Modifier.statusBarsPadding()) {
                    StudyGramTopBar(
                        searchQuery = state.searchQuery,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        isFocusMode = state.isFocusMode,
                        onToggleFocusMode = viewModel::toggleFocusMode,
                        isDarkMode = state.isDarkMode,
                        onToggleDarkMode = viewModel::toggleDarkMode
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.route}")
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
                if (useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(modifier = Modifier.weight(0.08f))
                        AppDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = AppDestination.FEED.route
                    ) {
                        composable(AppDestination.FEED.route) {
                            FeedScreen(
                                state = state,
                                onOpenStory = viewModel::openStory,
                                onToggleHelpful = viewModel::toggleHelpful,
                                onSelectQuizOption = viewModel::answerCarouselQuiz,
                                onOpenSaveSheet = viewModel::openSaveBoardSheet,
                                onOpenQaSheet = viewModel::openQaSheet,
                                onTagClick = { tag ->
                                    viewModel.selectExploreTag(tag)
                                    navigateTo(AppDestination.EXPLORE)
                                },
                                onClearSearch = { viewModel.updateSearchQuery("") }
                            )
                        }

                        composable(AppDestination.EXPLORE.route) {
                            ExploreScreen(
                                state = state,
                                onSelectCategory = viewModel::selectExploreCategory,
                                onSelectTag = viewModel::selectExploreTag,
                                onToggleHelpful = viewModel::toggleHelpful,
                                onSelectQuizOption = viewModel::answerCarouselQuiz,
                                onOpenSaveSheet = viewModel::openSaveBoardSheet,
                                onOpenQaSheet = viewModel::openQaSheet,
                                onCreatorClick = { creatorName ->
                                    viewModel.updateSearchQuery(creatorName)
                                }
                            )
                        }

                        composable(AppDestination.CREATE.route) {
                            CreatePostScreen(
                                onPublishPost = { title, caption, cat, format, tags, uri, qQ, qA, qB, qIdx, vF, vT, hL, hD ->
                                    viewModel.publishNewPost(
                                        title = title,
                                        caption = caption,
                                        category = cat,
                                        format = format,
                                        tagsRaw = tags,
                                        customImageUri = uri,
                                        quizQuestion = qQ,
                                        quizOptionA = qA,
                                        quizOptionB = qB,
                                        quizCorrectIndex = qIdx,
                                        videoFormula = vF,
                                        videoTakeaway = vT,
                                        hotspotLabel = hL,
                                        hotspotDefinition = hD
                                    )
                                    navigateTo(AppDestination.FEED)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Published to Feed! +40 Study XP")
                                    }
                                }
                            )
                        }

                        composable(AppDestination.BOARDS.route) {
                            StudyBoardsScreen(
                                state = state,
                                onSelectBoard = viewModel::selectBoard,
                                onCreateBoard = { name, desc, color ->
                                    viewModel.createStudyBoard(name, desc, color)
                                },
                                onToggleHelpful = viewModel::toggleHelpful,
                                onSelectQuizOption = viewModel::answerCarouselQuiz,
                                onOpenSaveSheet = viewModel::openSaveBoardSheet,
                                onOpenQaSheet = viewModel::openQaSheet,
                                onTagClick = { tag ->
                                    viewModel.selectExploreTag(tag)
                                    navigateTo(AppDestination.EXPLORE)
                                }
                            )
                        }

                        composable(AppDestination.PROFILE.route) {
                            ProfileScreen(
                                state = state,
                                onToggleFocusMode = viewModel::toggleFocusMode,
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onToggleHelpful = viewModel::toggleHelpful,
                                onSelectQuizOption = viewModel::answerCarouselQuiz,
                                onOpenSaveSheet = viewModel::openSaveBoardSheet,
                                onOpenQaSheet = viewModel::openQaSheet,
                                onTagClick = { tag ->
                                    viewModel.selectExploreTag(tag)
                                    navigateTo(AppDestination.EXPLORE)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Active Daily Quiz Story Modal
    state.activeStoryId?.let { storyId ->
        state.stories.find { it.id == storyId }?.let { story ->
            DailyQuizStoryDialog(
                story = story,
                onAnswerSelected = { idx -> viewModel.answerStoryQuiz(story.id, idx) },
                onDismiss = viewModel::closeStory
            )
        }
    }

    // Save to Study Board Modal Sheet
    state.activeSaveBoardPostId?.let { postId ->
        state.posts.find { it.id == postId }?.let { post ->
            SaveToStudyBoardSheet(
                post = post,
                boards = state.boards,
                onToggleBoard = { boardId -> viewModel.togglePostInBoard(boardId, post.id) },
                onCreateBoard = { name, desc, color ->
                    viewModel.createStudyBoard(name, desc, color, initialPostId = post.id)
                },
                onDismiss = viewModel::closeSaveBoardSheet
            )
        }
    }

    // Threaded Q&A Modal Sheet
    state.activeQaPostId?.let { postId ->
        state.posts.find { it.id == postId }?.let { post ->
            QaThreadSheet(
                post = post,
                onAddQuestion = { text -> viewModel.addQaComment(post.id, text) },
                onAddReply = { commentId, replyText, asAuthor ->
                    viewModel.addQaReply(post.id, commentId, replyText, asAuthor)
                },
                onTogglePinBestAnswer = { commentId ->
                    viewModel.togglePinBestAnswer(post.id, commentId)
                },
                onDismiss = viewModel::closeQaSheet
            )
        }
    }
}

private fun destinationIcon(dest: AppDestination, selected: Boolean): ImageVector {
    return when (dest) {
        AppDestination.FEED -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        AppDestination.EXPLORE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
        AppDestination.CREATE -> if (selected) Icons.Filled.AddBox else Icons.Outlined.AddBox
        AppDestination.BOARDS -> if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks
        AppDestination.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
    }
}
