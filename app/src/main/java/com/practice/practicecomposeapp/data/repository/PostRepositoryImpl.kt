package com.practice.practicecomposeapp.data.repository

import com.practice.practicecomposeapp.data.mapper.toDomainPost
import com.practice.practicecomposeapp.data.remote.PostApi
import com.practice.practicecomposeapp.domain.model.Post
import com.practice.practicecomposeapp.domain.repository.PostRepository
import com.practice.practicecomposeapp.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val api: PostApi
) : PostRepository {
    override fun getPosts(): Flow<Resource<List<Post>>> = flow {
        emit(Resource.Loading())
        try {
            val posts = api.getPosts().map { it.toDomainPost() }
            emit(Resource.Success(posts))
        } catch (e: HttpException) {
            emit(Resource.Error(e.localizedMessage ?: "An unexpected error occurred"))
        } catch (e: IOException) {
            emit(Resource.Error("Couldn't reach server. Check your internet connection."))
        }
    }
}
