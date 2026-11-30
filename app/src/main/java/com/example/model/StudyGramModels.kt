package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class TopicCategory(val label: String, val tag: String) {
    CODING("Coding", "#Coding"),
    SCIENCE("Science", "#Science"),
    DESIGN("Design", "#Design")
}

enum class PostFormat(val label: String, val badgeText: String) {
    EDU_CAROUSEL("Edu-Carousel", "Carousel"),
    BITE_SIZED_VIDEO("Bite-Sized Video", "Reel • 45s"),
    ANNOTATED_DIAGRAM("Annotated Diagram", "Diagram")
}

data class Creator(
    val id: String,
    val name: String,
    val handle: String,
    val role: String,
    val initials: String,
    val avatarColorHex: Long,
    val verified: Boolean = true,
    val followersCount: Int = 12400
)

data class CarouselSlide(
    val id: String,
    val stepLabel: String,
    val heading: String,
    val body: String,
    val codeSnippet: String? = null,
    val highlightTip: String? = null,
    @DrawableRes val imageRes: Int? = null,
    val accentColorHex: Long = 0xFF3B49DF
)

data class CarouselQuiz(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class VideoNotes(
    val durationSeconds: Int,
    val formulaOrCodeTitle: String,
    val formulaOrCode: String,
    val keyTakeaways: List<String>,
    val captions: List<String>,
    @DrawableRes val coverRes: Int? = null,
    val themeMode: String = "quantum" // "quantum" or "code"
)

data class DiagramHotspot(
    val id: String,
    val number: Int,
    val label: String,
    val definition: String,
    val keyFact: String,
    val xFraction: Float,
    val yFraction: Float
)

data class QaReply(
    val id: String,
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val avatarColorHex: Long,
    val text: String,
    val timestamp: String,
    val isOriginalPoster: Boolean = false
)

data class QaComment(
    val id: String,
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val avatarColorHex: Long,
    val text: String,
    val timestamp: String,
    val upvotes: Int = 0,
    val isPinnedBestAnswer: Boolean = false,
    val replies: List<QaReply> = emptyList()
)

data class StudyPost(
    val id: String,
    val creator: Creator,
    val category: TopicCategory,
    val format: PostFormat,
    val title: String,
    val caption: String,
    val tags: List<String>,
    val timestamp: String,
    val readTimeLabel: String,
    val helpfulCount: Int,
    val isHelpfulByMe: Boolean = false,
    val slides: List<CarouselSlide> = emptyList(),
    val carouselQuiz: CarouselQuiz? = null,
    val selectedQuizOption: Int? = null,
    val videoNotes: VideoNotes? = null,
    @DrawableRes val diagramImageRes: Int? = null,
    val customImageUri: String? = null,
    val diagramHotspots: List<DiagramHotspot> = emptyList(),
    val comments: List<QaComment> = emptyList(),
    val isAuthoredByMe: Boolean = false
)

data class StudyBoard(
    val id: String,
    val name: String,
    val description: String,
    val colorHex: Long,
    val savedPostIds: List<String> = emptyList()
)

data class DailyQuizStory(
    val id: String,
    val creatorName: String,
    val creatorInitials: String,
    val topicTag: String,
    val ringColorHex: Long,
    val hoursRemaining: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val xpReward: Int = 25,
    val isViewed: Boolean = false,
    val selectedOption: Int? = null
)

data class StudentProfile(
    val name: String,
    val handle: String,
    val bio: String,
    val initials: String,
    val streakDays: Int,
    val totalXp: Int,
    val quizzesSolved: Int,
    val masteryByTopic: Map<TopicCategory, Float>
)

enum class AppDestination(val route: String, val label: String) {
    FEED("feed", "Feed"),
    EXPLORE("explore", "Explore"),
    CREATE("create", "Create"),
    BOARDS("boards", "Boards"),
    PROFILE("profile", "Profile")
}

fun Color.Companion.fromHex(hex: Long): Color = Color(hex)
