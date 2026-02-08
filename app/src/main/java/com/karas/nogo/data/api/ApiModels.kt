package com.karas.nogo.data.api

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SwipeResult(
    val isMatch: Boolean,
    val match: com.karas.nogo.data.model.Match? = null
)

@JsonClass(generateAdapter = true)
data class CreateMessageRequest(
    val senderId: String,
    val content: String
)
