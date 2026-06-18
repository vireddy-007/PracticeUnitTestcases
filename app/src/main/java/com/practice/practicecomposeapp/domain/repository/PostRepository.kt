package com.practice.practicecomposeapp.domain.repository

import com.practice.practicecomposeapp.domain.model.Post
import com.practice.practicecomposeapp.util.Resource
import kotlinx.coroutines.flow.Flow

interface PostRepository {
    fun getPosts(): Flow<Resource<List<Post>>>
}
