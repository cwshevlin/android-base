package studio.jellyontoast.androidbase.feature.posts.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import studio.jellyontoast.androidbase.feature.posts.data.PostRepository
import studio.jellyontoast.androidbase.feature.posts.model.Post
import javax.inject.Inject

sealed interface PostListUiState {
    data object Loading : PostListUiState

    data class Success(val posts: List<Post>) : PostListUiState

    data class Error(val message: String) : PostListUiState
}

@HiltViewModel
class PostListViewModel
@Inject
constructor(
    private val repository: PostRepository,
) : ViewModel() {
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PostListUiState> =
        combine(repository.observePosts(), errorMessage) { posts, error ->
            when {
                posts.isNotEmpty() -> PostListUiState.Success(posts)
                error != null -> PostListUiState.Error(error)
                else -> PostListUiState.Loading
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = PostListUiState.Loading,
        )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            errorMessage.value = null
            try {
                repository.refreshPosts()
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Something went wrong"
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
