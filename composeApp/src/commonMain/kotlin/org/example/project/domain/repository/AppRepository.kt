package org.example.project.domain.repository

import kotlinx.coroutines.flow.Flow
import org.example.project.domain.model.Comment
import org.example.project.domain.model.Post
import org.example.project.domain.model.User
import org.example.project.domain.state.UiState

interface AppRepository {
    fun getUsers(): Flow<UiState<List<User>>>
    fun getPostsForUser(userId: Int): Flow<UiState<List<Post>>>
    suspend fun toggleFavorite(postId: Int, isFavorite: Boolean)
    fun getFavoritePosts(): Flow<List<Post>>
    suspend fun getCommentsForPost(postId: Int): UiState<List<Comment>>
}