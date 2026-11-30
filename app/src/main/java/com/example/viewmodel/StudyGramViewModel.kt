package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.R
import com.example.data.MockStudyData
import com.example.model.CarouselQuiz
import com.example.model.CarouselSlide
import com.example.model.Creator
import com.example.model.DailyQuizStory
import com.example.model.DiagramHotspot
import com.example.model.PostFormat
import com.example.model.QaComment
import com.example.model.QaReply
import com.example.model.StudentProfile
import com.example.model.StudyBoard
import com.example.model.StudyPost
import com.example.model.TopicCategory
import com.example.model.VideoNotes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class StudyGramUiState(
    val posts: List<StudyPost> = MockStudyData.initialPosts,
    val stories: List<DailyQuizStory> = MockStudyData.initialStories,
    val boards: List<StudyBoard> = MockStudyData.initialBoards,
    val creators: List<Creator> = MockStudyData.creators,
    val student: StudentProfile = MockStudyData.currentStudent,
    val searchQuery: String = "",
    val selectedExploreCategory: TopicCategory? = null,
    val selectedExploreTag: String? = null,
    val isFocusMode: Boolean = false,
    val isDarkMode: Boolean = false,
    val activeStoryId: String? = null,
    val activeSaveBoardPostId: String? = null,
    val activeQaPostId: String? = null,
    val selectedBoardId: String? = null
) {
    val filteredFeedPosts: List<StudyPost>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return posts
            return posts.filter { post ->
                post.title.lowercase().contains(q) ||
                    post.caption.lowercase().contains(q) ||
                    post.creator.name.lowercase().contains(q) ||
                    post.creator.handle.lowercase().contains(q) ||
                    post.category.label.lowercase().contains(q) ||
                    post.tags.any { it.lowercase().contains(q) }
            }
        }

    val filteredExplorePosts: List<StudyPost>
        get() {
            val q = searchQuery.trim().lowercase()
            return posts.filter { post ->
                val matchesCat = selectedExploreCategory == null || post.category == selectedExploreCategory
                val matchesTag = selectedExploreTag == null ||
                    post.tags.any { it.equals(selectedExploreTag, ignoreCase = true) }
                val matchesQuery = q.isEmpty() ||
                    post.title.lowercase().contains(q) ||
                    post.creator.name.lowercase().contains(q) ||
                    post.tags.any { it.lowercase().contains(q) }
                matchesCat && matchesTag && matchesQuery
            }
        }

    val allSavedPostIds: Set<String>
        get() = boards.flatMap { it.savedPostIds }.toSet()
}

class StudyGramViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(StudyGramUiState())
    val uiState: StateFlow<StudyGramUiState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleFocusMode() {
        _uiState.update { it.copy(isFocusMode = !it.isFocusMode) }
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun selectExploreCategory(category: TopicCategory?) {
        _uiState.update {
            it.copy(
                selectedExploreCategory = category,
                selectedExploreTag = null
            )
        }
    }

    fun selectExploreTag(tag: String?) {
        _uiState.update { it.copy(selectedExploreTag = tag) }
    }

    fun toggleHelpful(postId: String) {
        _uiState.update { state ->
            val updated = state.posts.map { post ->
                if (post.id == postId) {
                    val nextHelpful = !post.isHelpfulByMe
                    val delta = if (nextHelpful) 1 else -1
                    post.copy(
                        isHelpfulByMe = nextHelpful,
                        helpfulCount = (post.helpfulCount + delta).coerceAtLeast(0)
                    )
                } else {
                    post
                }
            }
            state.copy(posts = updated)
        }
    }

    fun answerCarouselQuiz(postId: String, optionIndex: Int) {
        _uiState.update { state ->
            var earnedXp = 0
            var solvedIncrement = 0
            val updated = state.posts.map { post ->
                if (post.id == postId && post.carouselQuiz != null) {
                    val wasUnanswered = post.selectedQuizOption == null
                    if (wasUnanswered && optionIndex == post.carouselQuiz.correctIndex) {
                        earnedXp = 25
                        solvedIncrement = 1
                    }
                    post.copy(selectedQuizOption = optionIndex)
                } else {
                    post
                }
            }
            state.copy(
                posts = updated,
                student = state.student.copy(
                    totalXp = state.student.totalXp + earnedXp,
                    quizzesSolved = state.student.quizzesSolved + solvedIncrement
                )
            )
        }
    }

    fun openStory(storyId: String) {
        _uiState.update { it.copy(activeStoryId = storyId) }
    }

    fun closeStory() {
        _uiState.update { state ->
            val currentId = state.activeStoryId
            val updatedStories = state.stories.map { story ->
                if (story.id == currentId) story.copy(isViewed = true) else story
            }
            state.copy(activeStoryId = null, stories = updatedStories)
        }
    }

    fun answerStoryQuiz(storyId: String, optionIndex: Int) {
        _uiState.update { state ->
            var earnedXp = 0
            var solvedIncrement = 0
            val updatedStories = state.stories.map { story ->
                if (story.id == storyId) {
                    if (story.selectedOption == null && optionIndex == story.correctIndex) {
                        earnedXp = story.xpReward
                        solvedIncrement = 1
                    }
                    story.copy(selectedOption = optionIndex, isViewed = true)
                } else {
                    story
                }
            }
            state.copy(
                stories = updatedStories,
                student = state.student.copy(
                    totalXp = state.student.totalXp + earnedXp,
                    quizzesSolved = state.student.quizzesSolved + solvedIncrement
                )
            )
        }
    }

    fun openSaveBoardSheet(postId: String) {
        _uiState.update { it.copy(activeSaveBoardPostId = postId) }
    }

    fun closeSaveBoardSheet() {
        _uiState.update { it.copy(activeSaveBoardPostId = null) }
    }

    fun togglePostInBoard(boardId: String, postId: String) {
        _uiState.update { state ->
            val updatedBoards = state.boards.map { board ->
                if (board.id == boardId) {
                    val exists = postId in board.savedPostIds
                    val nextIds = if (exists) board.savedPostIds - postId else board.savedPostIds + postId
                    board.copy(savedPostIds = nextIds)
                } else {
                    board
                }
            }
            state.copy(boards = updatedBoards)
        }
    }

    fun createStudyBoard(name: String, description: String, colorHex: Long, initialPostId: String? = null) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val newBoard = StudyBoard(
            id = "board_${UUID.randomUUID().toString().take(8)}",
            name = trimmed,
            description = description.trim().ifEmpty { "Custom study collection" },
            colorHex = colorHex,
            savedPostIds = if (initialPostId != null) listOf(initialPostId) else emptyList()
        )
        _uiState.update { state ->
            state.copy(boards = state.boards + newBoard)
        }
    }

    fun selectBoard(boardId: String?) {
        _uiState.update { it.copy(selectedBoardId = boardId) }
    }

    fun openQaSheet(postId: String) {
        _uiState.update { it.copy(activeQaPostId = postId) }
    }

    fun closeQaSheet() {
        _uiState.update { it.copy(activeQaPostId = null) }
    }

    fun addQaComment(postId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val student = _uiState.value.student
        val newComment = QaComment(
            id = "qa_${UUID.randomUUID().toString().take(8)}",
            authorName = student.name,
            authorHandle = student.handle,
            authorInitials = student.initials,
            avatarColorHex = 0xFF3B49DF,
            text = trimmed,
            timestamp = "Just now",
            upvotes = 1,
            isPinnedBestAnswer = false,
            replies = emptyList()
        )
        _uiState.update { state ->
            state.copy(
                posts = state.posts.map { post ->
                    if (post.id == postId) {
                        post.copy(comments = post.comments + newComment)
                    } else {
                        post
                    }
                }
            )
        }
    }

    fun addQaReply(postId: String, commentId: String, replyText: String, asAuthor: Boolean = false) {
        val trimmed = replyText.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            val post = state.posts.find { it.id == postId } ?: return@update state
            val student = state.student
            val newReply = QaReply(
                id = "rep_${UUID.randomUUID().toString().take(8)}",
                authorName = if (asAuthor) post.creator.name else student.name,
                authorHandle = if (asAuthor) post.creator.handle else student.handle,
                authorInitials = if (asAuthor) post.creator.initials else student.initials,
                avatarColorHex = if (asAuthor) post.creator.avatarColorHex else 0xFF3B49DF,
                text = trimmed,
                timestamp = "Just now",
                isOriginalPoster = asAuthor || post.isAuthoredByMe
            )
            state.copy(
                posts = state.posts.map { p ->
                    if (p.id == postId) {
                        p.copy(
                            comments = p.comments.map { c ->
                                if (c.id == commentId) c.copy(replies = c.replies + newReply) else c
                            }
                        )
                    } else {
                        p
                    }
                }
            )
        }
    }

    fun togglePinBestAnswer(postId: String, commentId: String) {
        _uiState.update { state ->
            state.copy(
                posts = state.posts.map { post ->
                    if (post.id == postId) {
                        val updatedComments = post.comments.map { comment ->
                            if (comment.id == commentId) {
                                comment.copy(isPinnedBestAnswer = !comment.isPinnedBestAnswer)
                            } else {
                                // Keep at most one pinned best answer per thread
                                comment.copy(isPinnedBestAnswer = false)
                            }
                        }.sortedByDescending { it.isPinnedBestAnswer }
                        post.copy(comments = updatedComments)
                    } else {
                        post
                    }
                }
            )
        }
    }

    fun publishNewPost(
        title: String,
        caption: String,
        category: TopicCategory,
        format: PostFormat,
        tagsRaw: String,
        customImageUri: String?,
        quizQuestion: String,
        quizOptionA: String,
        quizOptionB: String,
        quizCorrectIndex: Int,
        videoFormula: String,
        videoTakeaway: String,
        hotspotLabel: String,
        hotspotDefinition: String
    ) {
        val student = _uiState.value.student
        val meAsCreator = Creator(
            id = "c_me",
            name = student.name,
            handle = student.handle,
            role = "Student Creator",
            initials = student.initials,
            avatarColorHex = 0xFF3B49DF
        )
        val parsedTags = tagsRaw.split(",", " ")
            .map { it.trim().removePrefix("#") }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf(category.label, "StudyNotes") }

        val defaultDiagramRes = when (category) {
            TopicCategory.SCIENCE -> R.drawable.img_diagram_cell
            TopicCategory.DESIGN -> R.drawable.img_diagram_ui_grid
            TopicCategory.CODING -> R.drawable.img_carousel_algorithms
        }

        val newPost = when (format) {
            PostFormat.EDU_CAROUSEL -> StudyPost(
                id = "post_${UUID.randomUUID().toString().take(8)}",
                creator = meAsCreator,
                category = category,
                format = format,
                title = title.trim(),
                caption = caption.trim(),
                tags = parsedTags,
                timestamp = "Just now",
                readTimeLabel = "2 slides • 1 min",
                helpfulCount = 1,
                isHelpfulByMe = true,
                customImageUri = customImageUri,
                slides = listOf(
                    CarouselSlide(
                        id = "ns1",
                        stepLabel = "SLIDE 1 OF 2 • CONCEPT",
                        heading = title.trim(),
                        body = caption.trim(),
                        imageRes = if (customImageUri == null) defaultDiagramRes else null,
                        highlightTip = "Swipe to Slide 2 for the knowledge check.",
                        accentColorHex = 0xFF3B49DF
                    )
                ),
                carouselQuiz = CarouselQuiz(
                    question = quizQuestion.ifBlank { "Quick Check: Which concept was highlighted in this note?" },
                    options = listOf(
                        quizOptionA.ifBlank { "Core principle & application" },
                        quizOptionB.ifBlank { "Unrelated memorization" }
                    ),
                    correctIndex = quizCorrectIndex.coerceIn(0, 1),
                    explanation = "Great job checking your understanding right after reading!"
                ),
                isAuthoredByMe = true
            )

            PostFormat.BITE_SIZED_VIDEO -> StudyPost(
                id = "post_${UUID.randomUUID().toString().take(8)}",
                creator = meAsCreator,
                category = category,
                format = format,
                title = title.trim(),
                caption = caption.trim(),
                tags = parsedTags,
                timestamp = "Just now",
                readTimeLabel = "0:30 Reel",
                helpfulCount = 1,
                isHelpfulByMe = true,
                customImageUri = customImageUri,
                videoNotes = VideoNotes(
                    durationSeconds = 30,
                    themeMode = if (category == TopicCategory.CODING) "code" else "quantum",
                    coverRes = if (customImageUri == null) R.drawable.img_reel_quantum else null,
                    formulaOrCodeTitle = "Key Note / Snippet",
                    formulaOrCode = videoFormula.ifBlank { "// ${title.trim()}\nval focus = true" },
                    keyTakeaways = listOf(
                        videoTakeaway.ifBlank { caption.trim() },
                        "Review this card inside your Study Board before exams."
                    ),
                    captions = listOf(
                        "0:00 — ${title.trim()}",
                        "0:15 — ${videoTakeaway.ifBlank { caption.trim() }}"
                    )
                ),
                isAuthoredByMe = true
            )

            PostFormat.ANNOTATED_DIAGRAM -> StudyPost(
                id = "post_${UUID.randomUUID().toString().take(8)}",
                creator = meAsCreator,
                category = category,
                format = format,
                title = title.trim(),
                caption = caption.trim(),
                tags = parsedTags,
                timestamp = "Just now",
                readTimeLabel = "Interactive Diagram",
                helpfulCount = 1,
                isHelpfulByMe = true,
                diagramImageRes = if (customImageUri == null) defaultDiagramRes else null,
                customImageUri = customImageUri,
                diagramHotspots = listOf(
                    DiagramHotspot(
                        id = "nh1",
                        number = 1,
                        label = hotspotLabel.ifBlank { "Primary Concept" },
                        definition = hotspotDefinition.ifBlank { caption.trim() },
                        keyFact = "Added by ${student.name}",
                        xFraction = 0.50f,
                        yFraction = 0.45f
                    )
                ),
                isAuthoredByMe = true
            )
        }

        _uiState.update { state ->
            state.copy(
                posts = listOf(newPost) + state.posts,
                student = state.student.copy(totalXp = state.student.totalXp + 40)
            )
        }
    }
}
