package com.nammamistri.app.data.model

data class CreateProjectRequest(val name: String)

data class JoinProjectRequest(val project_code: String)

data class ProjectResponse(
    val project_id: String,
    val name: String,
    val project_code: String,
    val mistri_id: String,
    val created_at: String
)

data class MistriContactResponse(
    val name: String,
    val phone: String
)