package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.viewmodel.StudyGramViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches StudyGram`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("StudyGram", appName)
    }

    @Test
    fun `focus mode and helpful toggle update state`() {
        val vm = StudyGramViewModel()
        assertFalse(vm.uiState.value.isFocusMode)
        vm.toggleFocusMode()
        assertTrue(vm.uiState.value.isFocusMode)

        val firstPost = vm.uiState.value.posts.first()
        val initialCount = firstPost.helpfulCount
        vm.toggleHelpful(firstPost.id)
        val updatedPost = vm.uiState.value.posts.first { it.id == firstPost.id }
        assertTrue(updatedPost.isHelpfulByMe)
        assertEquals(initialCount + 1, updatedPost.helpfulCount)
    }

    @Test
    fun `pin best answer and save to study board`() {
        val vm = StudyGramViewModel()
        val post = vm.uiState.value.posts.first()
        val secondComment = post.comments[1]
        vm.togglePinBestAnswer(post.id, secondComment.id)
        val updatedPost = vm.uiState.value.posts.first { it.id == post.id }
        assertTrue(updatedPost.comments.first { it.id == secondComment.id }.isPinnedBestAnswer)

        val boardId = vm.uiState.value.boards.first().id
        vm.togglePostInBoard(boardId, post.id)
        assertTrue(post.id in vm.uiState.value.boards.first { it.id == boardId }.savedPostIds)
    }
}
