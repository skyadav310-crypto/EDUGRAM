package com.example

import com.example.model.PostFormat
import com.example.model.TopicCategory
import com.example.viewmodel.StudyGramViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun focus_and_dark_mode_toggles_work() {
        val vm = StudyGramViewModel()
        assertFalse(vm.uiState.value.isFocusMode)
        assertFalse(vm.uiState.value.isDarkMode)

        vm.toggleFocusMode()
        vm.toggleDarkMode()

        assertTrue(vm.uiState.value.isFocusMode)
        assertTrue(vm.uiState.value.isDarkMode)
    }

    @Test
    fun helpful_upvote_and_carousel_quiz_award_xp() {
        val vm = StudyGramViewModel()
        val carouselPost = vm.uiState.value.posts.first { it.format == PostFormat.EDU_CAROUSEL }
        val initialHelpful = carouselPost.helpfulCount
        val initialXp = vm.uiState.value.student.totalXp

        vm.toggleHelpful(carouselPost.id)
        val updatedPost = vm.uiState.value.posts.first { it.id == carouselPost.id }
        assertTrue(updatedPost.isHelpfulByMe)
        assertEquals(initialHelpful + 1, updatedPost.helpfulCount)

        val correctIdx = carouselPost.carouselQuiz!!.correctIndex
        vm.answerCarouselQuiz(carouselPost.id, correctIdx)
        assertEquals(initialXp + 25, vm.uiState.value.student.totalXp)
    }

    @Test
    fun qa_best_answer_pinning_and_study_board_saving() {
        val vm = StudyGramViewModel()
        val post = vm.uiState.value.posts.first()
        val secondComment = post.comments[1]

        vm.togglePinBestAnswer(post.id, secondComment.id)
        val updated = vm.uiState.value.posts.first { it.id == post.id }
        assertTrue(updated.comments.first { it.id == secondComment.id }.isPinnedBestAnswer)
        assertEquals(1, updated.comments.count { it.isPinnedBestAnswer })

        vm.createStudyBoard("Exam Sprint", "Final week notes", 0xFF3B49DF, initialPostId = post.id)
        val createdBoard = vm.uiState.value.boards.last()
        assertEquals("Exam Sprint", createdBoard.name)
        assertTrue(post.id in createdBoard.savedPostIds)
    }

    @Test
    fun publish_new_post_prepends_to_feed() {
        val vm = StudyGramViewModel()
        val initialCount = vm.uiState.value.posts.size

        vm.publishNewPost(
            title = "Jetpack Compose Recomposition Rules",
            caption = "Understand positional memoization and stability.",
            category = TopicCategory.CODING,
            format = PostFormat.BITE_SIZED_VIDEO,
            tagsRaw = "Compose, Kotlin",
            customImageUri = null,
            quizQuestion = "",
            quizOptionA = "",
            quizOptionB = "",
            quizCorrectIndex = 0,
            videoFormula = "@Immutable data class UiState(...)",
            videoTakeaway = "Stable parameters let Compose skip unchanged subtrees.",
            hotspotLabel = "",
            hotspotDefinition = ""
        )

        assertEquals(initialCount + 1, vm.uiState.value.posts.size)
        assertEquals("Jetpack Compose Recomposition Rules", vm.uiState.value.posts.first().title)
    }
}
