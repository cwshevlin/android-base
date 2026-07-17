package studio.jellyontoast.androidbase.feature.posts.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import studio.jellyontoast.androidbase.feature.posts.model.Post
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for posts. The UI observes the local cache ([observePosts]); the
 * cache is refreshed from the network via [refreshPosts] (offline-first pattern).
 */
@Singleton
class PostRepository
@Inject
constructor(
    private val api: PostApi,
    private val dao: PostDao,
) {
    fun observePosts(): Flow<List<Post>> = dao.observePosts().map { entities -> entities.map(PostEntity::toDomain) }

    fun observePost(id: Long): Flow<Post?> = dao.observePost(id).map { entity -> entity?.toDomain() }

    suspend fun refreshPosts() {
        val remote = api.getPosts()
        dao.upsertAll(remote.map(PostDto::toEntity))
    }
}
