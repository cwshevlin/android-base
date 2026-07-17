package studio.jellyontoast.androidbase.feature.posts.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import studio.jellyontoast.androidbase.feature.posts.model.Post

/**
 * Compose UI test for the stateless [PostListContent].
 * Runs on a device/emulator (`./gradlew connectedAndroidTest`).
 */
class PostListContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsPosts_andClickInvokesCallback() {
        val posts = listOf(Post(1, "Hello title", "Body text"))
        var clickedId: Long? = null

        composeRule.setContent {
            PostListContent(
                uiState = PostListUiState.Success(posts),
                onPostClick = { clickedId = it },
                onRetry = {},
            )
        }

        composeRule.onNodeWithText("Hello title").assertIsDisplayed()
        composeRule.onNodeWithText("Hello title").performClick()
        assertEquals(1L, clickedId)
    }

    @Test
    fun showsErrorMessage() {
        composeRule.setContent {
            PostListContent(
                uiState = PostListUiState.Error("Oops"),
                onPostClick = {},
                onRetry = {},
            )
        }

        composeRule.onNodeWithText("Oops").assertIsDisplayed()
    }
}
