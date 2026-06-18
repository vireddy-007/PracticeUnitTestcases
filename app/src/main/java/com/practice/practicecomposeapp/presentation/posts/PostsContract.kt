package com.practice.practicecomposeapp.presentation.posts

import com.practice.practicecomposeapp.domain.model.Post

class PostsContract {
    sealed class Intent {
        object GetPosts : Intent()
    }

    data class State(
        val posts: List<Post> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )

    sealed class Effect {
        data class ShowSnackBar(val message: String) : Effect()
    }
}
