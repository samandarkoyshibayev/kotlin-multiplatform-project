package org.example.project.domain.model

data class User(
    val id: Int,
    val name: String,
    val email: String
)

data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val isFavorite: Boolean = false
)

data class Comment(
    val id: Int,
    val postId: Int,
    val name: String,
    val body: String
)