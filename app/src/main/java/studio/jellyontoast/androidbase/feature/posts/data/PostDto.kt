package studio.jellyontoast.androidbase.feature.posts.data

import kotlinx.serialization.Serializable

/** Network-facing shape of a post (JSONPlaceholder). Extra fields like `userId` are ignored. */
@Serializable
data class PostDto(
    val id: Long,
    val title: String,
    val body: String,
)

fun PostDto.toEntity(): PostEntity = PostEntity(id = id, title = title, body = body)
