package org.example.project.presentation.post_list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.getScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.project.domain.model.Post
import org.example.project.domain.repository.AppRepository
import org.example.project.domain.state.UiState
import org.example.project.presentation.components.ErrorState
import org.example.project.presentation.components.LoadingState
import org.example.project.presentation.post_detail.PostDetailScreen
import org.koin.core.parameter.parametersOf

class PostListScreenModel(private val repo: AppRepository, private val userId: Int) : ScreenModel {
    private val _state = MutableStateFlow<UiState<List<Post>>>(UiState.Loading)
    val state = _state.asStateFlow()
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private var currentData: List<Post>? = null
    private var job: Job? = null

    init {
        loadPosts()
    }
    fun loadPosts() {
        job?.cancel()
        job = screenModelScope.launch {
            repo.getPostsForUser(userId).collect { result ->
                when (result) {
                    is UiState.Success -> {
                        currentData = result.data
                        _state.value = result
                        _isRefreshing.value = false
                    }
                    is UiState.Error -> {
                        if (currentData != null) {
                            // If we have offline data, ignore the network error and keep showing data
                            _state.value = UiState.Success(currentData!!)
                        } else {
                            _state.value = result
                        }
                        _isRefreshing.value = false
                    }
                    is UiState.Loading -> {
                        // Only show the full-screen loading spinner if we don't have data yet
                        if (currentData == null) {
                            _state.value = result
                        }
                    }
                }
            }
        }
    }
    fun refresh() {
        _isRefreshing.value = true
        loadPosts()
    }
    fun toggleFav(postId: Int, isFav: Boolean) {
        screenModelScope.launch { repo.toggleFavorite(postId, isFav) }
    }
}

class PostListScreen(private val userId: Int) : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = getScreenModel<PostListScreenModel> { parametersOf(userId) }

        val state by screenModel.state.collectAsState()
        val isRefreshing by screenModel.isRefreshing.collectAsState()

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Author's Posts", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { screenModel.refresh() },
                modifier = Modifier.padding(padding).fillMaxSize()
            ) {
                when (val st = state) {
                    is UiState.Loading -> LoadingState()
                    is UiState.Error -> ErrorState(st.message) { screenModel.loadPosts() }
                    is UiState.Success -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(st.data) { post ->
                                ElevatedCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { navigator.push(PostDetailScreen(post)) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.Top) {
                                            Text(
                                                text = post.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            IconToggleButton(
                                                checked = post.isFavorite,
                                                onCheckedChange = { screenModel.toggleFav(post.id, it) }
                                            ) {
                                                Icon(
                                                    imageVector = if (post.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                    contentDescription = "Favorite",
                                                    tint = if (post.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = post.body,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}