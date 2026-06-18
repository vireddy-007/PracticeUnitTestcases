package com.practice.practicecomposeapp.domain.usecase

import com.practice.practicecomposeapp.domain.model.Post
import com.practice.practicecomposeapp.domain.repository.PostRepository
import com.practice.practicecomposeapp.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPostsUseCase @Inject constructor(
    private val repository: PostRepository
) {
    operator fun invoke(): Flow<Resource<List<Post>>> {
        return repository.getPosts()
    }
}
