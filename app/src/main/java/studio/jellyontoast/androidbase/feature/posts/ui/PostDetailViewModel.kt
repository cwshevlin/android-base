package studio.jellyontoast.androidbase.feature.posts.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import studio.jellyontoast.androidbase.feature.posts.data.PostRepository
import studio.jellyontoast.androidbase.feature.posts.model.Post
import javax.inject.Inject

@HiltViewModel
class PostDetailViewModel
@Inject
constructor(
    savedStateHandle: SavedStateHandle,
    repository: PostRepository,
) : ViewModel() {
    private val postId: Long =
        checkNotNull(savedStateHandle["postId"]) {
            "postId navigation argument is required"
        }

    val post: StateFlow<Post?> =
        repository.observePost(postId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null,
        )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
