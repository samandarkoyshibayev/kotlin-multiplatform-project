import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import org.example.project.data.data_source.locale.AppDao
import org.example.project.data.data_source.locale.PostEntity
import org.example.project.data.data_source.locale.UserEntity
import org.example.project.data.data_source.remote.CommentDto
import org.example.project.data.data_source.remote.PostDto
import org.example.project.data.data_source.remote.UserDto
import org.example.project.domain.model.Comment
import org.example.project.domain.model.Post
import org.example.project.domain.model.User
import org.example.project.domain.repository.AppRepository
import org.example.project.domain.state.UiState

class AppRepositoryImpl(
    private val api: HttpClient,
    private val dao: AppDao
) : AppRepository {

    override fun getUsers(): Flow<UiState<List<User>>> = flow {
        emit(UiState.Loading)
        try {
            val remoteUsers: List<UserDto> = api.get("users").body()
            dao.insertUsers(remoteUsers.map { UserEntity(it.id, it.name, it.email) })
        } catch (e: Exception) {
            // Log error, continue to fetch from DB
        }

        dao.observeUsers().collect { entities ->
            if (entities.isNotEmpty()) {
                emit(UiState.Success(entities.map { User(it.id, it.name, it.email) }))
            } else {
                emit(UiState.Error("No offline data available."))
            }
        }
    }

    override fun getFavoritePosts(): Flow<List<Post>> {
        return dao.observeFavorites().map { entities ->
            entities.map { Post(it.id, it.userId, it.title, it.body, it.isFavorite) }
        }
    }

    override suspend fun toggleFavorite(postId: Int, isFavorite: Boolean) {
        dao.updateFavorite(postId, isFavorite)
    }

    override suspend fun getCommentsForPost(postId: Int): UiState<List<Comment>> {
        return try {
            val dtos: List<CommentDto> = api.get("comments?postId=$postId").body()
            UiState.Success(dtos.map { Comment(it.id, it.postId, it.name, it.body) })
        } catch (e: Exception) {
            UiState.Error("Failed to load comments.")
        }
    }

    override fun getPostsForUser(userId: Int): Flow<UiState<List<Post>>> = flow {
        emit(UiState.Loading)
        try {
            val remotePosts: List<PostDto> = api.get("posts?userId=$userId").body()
            // Keep local favorites when replacing DB data
            dao.insertPosts(remotePosts.map { PostEntity(it.id, it.userId, it.title, it.body) })
        } catch (e: Exception) {
            // Offline fallback
        }

        dao.observePosts(userId).collect { entities ->
            emit(UiState.Success(entities.map {
                Post(
                    it.id,
                    it.userId,
                    it.title,
                    it.body,
                    it.isFavorite
                )
            }))
        }
    }
}