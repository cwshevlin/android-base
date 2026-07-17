package studio.jellyontoast.androidbase.feature.posts.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY id")
    fun observePosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :id")
    fun observePost(id: Long): Flow<PostEntity?>

    @Upsert
    suspend fun upsertAll(posts: List<PostEntity>)
}
