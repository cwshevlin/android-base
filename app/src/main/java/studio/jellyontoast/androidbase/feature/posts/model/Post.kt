package studio.jellyontoast.androidbase.feature.posts.model

/** Domain model consumed by the UI layer. Independent of network and persistence shapes. */
data class Post(
    val id: Long,
    val title: String,
    val body: String,
)
