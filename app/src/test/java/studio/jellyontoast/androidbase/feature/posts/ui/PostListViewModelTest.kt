package studio.jellyontoast.androidbase.feature.posts.ui

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import studio.jellyontoast.androidbase.MainDispatcherRule
import studio.jellyontoast.androidbase.feature.posts.data.PostRepository
import studio.jellyontoast.androidbase.feature.posts.model.Post

@OptIn(ExperimentalCoroutinesApi::class)
class PostListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<PostRepository>()

    @Test
    fun `emits Success when the cache has posts`() = runTest {
        val posts = listOf(Post(1, "First", "Body one"), Post(2, "Second", "Body two"))
        every { repository.observePosts() } returns flowOf(posts)
        coEvery { repository.refreshPosts() } returns Unit

        val viewModel = PostListViewModel(repository)

        viewModel.uiState.test {
            assertEquals(PostListUiState.Success(posts), awaitNonLoading())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits Error when the cache is empty and the refresh fails`() = runTest {
        every { repository.observePosts() } returns flowOf(emptyList())
        coEvery { repository.refreshPosts() } throws RuntimeException("network down")

        val viewModel = PostListViewModel(repository)

        viewModel.uiState.test {
            val state = awaitNonLoading()
            assertTrue(state is PostListUiState.Error)
            assertEquals("network down", (state as PostListUiState.Error).message)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

/** Skips the initial `Loading` value emitted by `stateIn` and returns the first real state. */
private suspend fun app.cash.turbine.ReceiveTurbine<PostListUiState>.awaitNonLoading(): PostListUiState {
    var state = awaitItem()
    while (state is PostListUiState.Loading) {
        state = awaitItem()
    }
    return state
}
