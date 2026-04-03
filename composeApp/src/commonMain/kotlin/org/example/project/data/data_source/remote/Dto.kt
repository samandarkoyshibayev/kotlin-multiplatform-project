package org.example.project.data.data_source.remote

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(val id: Int, val name: String, val email: String)

@Serializable
data class PostDto(val id: Int, val userId: Int, val title: String, val body: String)

@Serializable
data class CommentDto(val id: Int, val postId: Int, val name: String, val body: String)