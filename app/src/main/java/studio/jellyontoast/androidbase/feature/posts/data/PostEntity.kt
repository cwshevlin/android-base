package studio.jellyontoast.androidbase.feature.posts.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import studio.jellyontoast.androidbase.feature.posts.model.Post

/** Room persistence shape. Kept separate from [PostDto] so storage and API can diverge. */
@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val body: String,
)

fun PostEntity.toDomain(): Post = Post(id = id, title = title, body = body)
