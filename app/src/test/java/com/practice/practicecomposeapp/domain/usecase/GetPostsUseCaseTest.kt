package com.practice.practicecomposeapp.domain.usecase

import com.practice.practicecomposeapp.domain.model.Post
import com.practice.practicecomposeapp.domain.repository.PostRepository
import com.practice.practicecomposeapp.util.Resource
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetPostsUseCaseTest {

    private lateinit var getPostsUseCase: GetPostsUseCase
    private lateinit var repository: PostRepository

    @Before
    fun setUp() {
        // 1. Setup: Create a fake version of the repository
        repository = mockk()
        getPostsUseCase = GetPostsUseCase(repository)
    }

    @Test
    fun `When use case is invoked, it should call the repository and return the same data`() = runTest {
        // Given
        val mockPosts = listOf(
            Post(id = 1, title = "Title 1", body = "Body 1", userId = 1)
        )
        val expectedResult = Resource.Success(mockPosts)
        
        // We tell the fake repository: "When getPosts is called, return a Flow with Success"
        every { repository.getPosts() } returns flowOf(expectedResult)

        // When
        val result = getPostsUseCase()

        // Then
        result.collect { resource ->
            assertEquals(expectedResult, resource)
        }
        
        // Verify that the repository's getPosts function was actually called exactly once
        verify(exactly = 1) { repository.getPosts() }
    }
}
