package com.nammamistri.app.data.model

data class PhotoResponse(
    val photo_id: String,
    val image_url: String,
    val caption: String?,
    val uploaded_at: String
)