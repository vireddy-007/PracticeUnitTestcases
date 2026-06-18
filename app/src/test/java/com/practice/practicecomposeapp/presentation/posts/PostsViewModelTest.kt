package com.practice.practicecomposeapp.presentation.posts

import app.cash.turbine.test
import com.practice.practicecomposeapp.domain.model.Post
import com.practice.practicecomposeapp.domain.usecase.GetPostsUseCase
import com.practice.practicecomposeapp.util.Resource
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PostsViewModelTest {

    private lateinit var getPostsUseCase: GetPostsUseCase
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getPostsUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `When initialized, it should fetch posts and update state to Success`() = runTest {
        // Given
        val mockPosts = listOf(Post(1, "Title", "Body", 1))
        // Use a SharedFlow so we can control when items are emitted
        val useCaseFlow = MutableSharedFlow<Resource<List<Post>>>()
        every { getPostsUseCase() } returns useCaseFlow

        // When - We create the ViewModel. It starts collecting useCaseFlow in init.
        val viewModel = PostsViewModel(getPostsUseCase)

        // Then - Start testing the state
        viewModel.state.test {
            // 1. Initial State from ViewModel (before UseCase emits anything)
            // Note: The init block triggers getPosts, but useCaseFlow hasn't emitted yet.
            val initialState = awaitItem()
            assertEquals(false, initialState.isLoading)

            // 2. Emit Loading
            useCaseFlow.emit(Resource.Loading())
            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)

            // 3. Emit Success
            useCaseFlow.emit(Resource.Success(mockPosts))
            val successState = awaitItem()
            assertEquals(mockPosts, successState.posts)
            assertEquals(false, successState.isLoading)
        }
    }

    @Test
    fun `When fetching fails, it should update state with error and emit ShowSnackBar effect`() = runTest {
        // Given
        val errorMessage = "Network Error"
        val useCaseFlow = MutableSharedFlow<Resource<List<Post>>>()
        every { getPostsUseCase() } returns useCaseFlow

        val viewModel = PostsViewModel(getPostsUseCase)

        // Then - Check both State and Effect
        viewModel.effect.test {
            val effectContext = this
            viewModel.state.test {
                val stateContext = this
                
                stateContext.awaitItem() // Initial state (isLoading = false)

                // When - Emit Loading
                useCaseFlow.emit(Resource.Loading())
                assertEquals(true, stateContext.awaitItem().isLoading)

                // When - Emit Error
                useCaseFlow.emit(Resource.Error(errorMessage))
                
                // Check State
                val errorState = stateContext.awaitItem()
                assertEquals(errorMessage, errorState.error)
                assertEquals(false, errorState.isLoading)

                // Check Effect
                val effect = effectContext.awaitItem()
                assert(effect is PostsContract.Effect.ShowSnackBar)
                assertEquals(errorMessage, (effect as PostsContract.Effect.ShowSnackBar).message)
            }
        }
    }
}
