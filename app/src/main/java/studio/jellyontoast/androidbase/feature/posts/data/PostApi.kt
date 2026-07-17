package studio.jellyontoast.androidbase.feature.posts.data

import retrofit2.http.GET

interface PostApi {
    @GET("posts")
    suspend fun getPosts(): List<PostDto>
}
