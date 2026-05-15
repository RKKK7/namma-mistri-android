package com.nammamistri.app.ui.navigation

object Routes {
    const val LOGIN            = "login"
    const val REGISTER         = "register"
    const val HOME             = "home"
    const val CREATE_PROJECT   = "create_project"
    const val JOIN_PROJECT     = "join_project"
    const val MISTRI_DASHBOARD = "mistri_dashboard/{projectId}/{projectName}"
    const val USER_DASHBOARD   = "user_dashboard/{projectId}/{projectName}"
    const val MATERIAL_LIST    = "material_list/{projectId}"
    const val CALCULATOR       = "calculator/{projectId}"
    const val LABOR_DIARY      = "labor_diary/{projectId}"
    const val WORKER_DETAIL    = "worker_detail/{workerId}/{workerName}/{projectId}"
    const val PHOTOS           = "photos/{projectId}/{isMistri}"
    const val LANGUAGE         = "language"
}