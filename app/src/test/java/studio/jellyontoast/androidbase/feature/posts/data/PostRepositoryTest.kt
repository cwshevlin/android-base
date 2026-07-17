package studio.jellyontoast.androidbase.feature.posts.data

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import studio.jellyontoast.androidbase.feature.posts.model.Post

class PostRepositoryTest {
    private val api = mockk<PostApi>()
    private val dao = mockk<PostDao>(relaxed = true)
    private val repository = PostRepository(api, dao)

    @Test
    fun `refreshPosts maps DTOs to entities and upserts them`() = runTest {
        coEvery { api.getPosts() } returns
            listOf(
                PostDto(1, "t1", "b1"),
                PostDto(2, "t2", "b2"),
            )

        repository.refreshPosts()

        coVerify {
            dao.upsertAll(
                match { entities ->
                    entities.size == 2 && entities[0] == PostEntity(1, "t1", "b1")
                },
            )
        }
    }

    @Test
    fun `observePosts maps entities to domain models`() = runTest {
        every { dao.observePosts() } returns flowOf(listOf(PostEntity(1, "t1", "b1")))

        val result = repository.observePosts().first()

        assertEquals(listOf(Post(1, "t1", "b1")), result)
    }
}
