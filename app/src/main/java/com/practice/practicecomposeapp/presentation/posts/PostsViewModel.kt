package com.practice.practicecomposeapp.presentation.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.practicecomposeapp.domain.usecase.GetPostsUseCase
import com.practice.practicecomposeapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PostsContract.State())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<PostsContract.Effect>()
    val effect = _effect.asSharedFlow()

    init {
        handleIntent(PostsContract.Intent.GetPosts)
    }

    fun handleIntent(intent: PostsContract.Intent) {
        when (intent) {
            is PostsContract.Intent.GetPosts -> getPosts()
        }
    }

    private fun getPosts() {
        getPostsUseCase().onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.update {
                        it.copy(
                            posts = result.data ?: emptyList(),
                            isLoading = false,
                            error = null
                        )
                    }
                }
                is Resource.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "An unexpected error occurred"
                        )
                    }
                    _effect.emit(PostsContract.Effect.ShowSnackBar(result.message ?: "Error"))
                }
                is Resource.Loading -> {
                    _state.update {
                        it.copy(isLoading = true)
                    }
                }
            }
        }.launchIn(viewModelScope)
    }
}
