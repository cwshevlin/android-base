package studio.jellyontoast.androidbase.feature.posts.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import studio.jellyontoast.androidbase.feature.posts.model.Post
import studio.jellyontoast.androidbase.ui.theme.AndroidBaseTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostListScreen(
    onPostClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PostListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Posts") }) },
    ) { padding ->
        PostListContent(
            uiState = uiState,
            onPostClick = onPostClick,
            onRetry = viewModel::refresh,
            modifier =
            Modifier
                .fillMaxSize()
                .padding(padding),
        )
    }
}

/** Stateless content — hoisted out of [PostListScreen] so it is previewable and testable. */
@Composable
fun PostListContent(
    uiState: PostListUiState,
    onPostClick: (Long) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        PostListUiState.Loading -> LoadingState(modifier)
        is PostListUiState.Error -> ErrorState(uiState.message, onRetry, modifier)
        is PostListUiState.Success -> PostList(uiState.posts, onPostClick, modifier)
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onRetry, modifier = Modifier.padding(top = 16.dp)) {
            Text("Retry")
        }
    }
}

@Composable
private fun PostList(posts: List<Post>, onPostClick: (Long) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        items(posts, key = { it.id }) { post ->
            PostRow(post = post, onClick = { onPostClick(post.id) })
            HorizontalDivider()
        }
    }
}

@Composable
private fun PostRow(post: Post, onClick: () -> Unit) {
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Text(
            text = post.title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = post.body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PostListPreview() {
    AndroidBaseTheme {
        PostListContent(
            uiState =
            PostListUiState.Success(
                listOf(
                    Post(1, "First post", "The body of the first post"),
                    Post(2, "Second post", "The body of the second post"),
                ),
            ),
            onPostClick = {},
            onRetry = {},
        )
    }
}
