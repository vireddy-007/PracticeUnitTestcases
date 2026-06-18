package com.practice.practicecomposeapp.data.mapper

import com.practice.practicecomposeapp.data.remote.dto.PostDto
import com.practice.practicecomposeapp.domain.model.Post

fun PostDto.toDomainPost(): Post {
    return Post(
        id = id,
        title = title,
        body = body,
        userId = userId
    )
}
