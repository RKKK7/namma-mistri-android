package com.nammamistri.app.core.network

import com.nammamistri.app.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // AUTH
    @POST("api/auth/register")
    suspend fun register(@Body req: RegisterRequest): Response<MessageResponse>

    @POST("api/auth/login")
    suspend fun login(@Body req: LoginRequest): Response<LoginResponse>

    // PROJECTS
    @POST("api/projects/create")
    suspend fun createProject(@Body req: CreateProjectRequest): Response<ProjectResponse>

    @POST("api/projects/join")
    suspend fun joinProject(@Body req: JoinProjectRequest): Response<ProjectResponse>

    @GET("api/projects/my-projects")
    suspend fun getMyProjects(): Response<List<ProjectResponse>>

    // MATERIALS
    @POST("api/materials/{project_id}")
    suspend fun addMaterial(
        @Path("project_id") projectId: String,
        @Body req: MaterialRequest
    ): Response<MaterialResponse>

    @GET("api/materials/{project_id}")
    suspend fun getMaterials(
        @Path("project_id") projectId: String
    ): Response<List<MaterialResponse>>

    @PUT("api/materials/{material_id}")
    suspend fun updateMaterial(
        @Path("material_id") materialId: String,
        @Body req: MaterialRequest
    ): Response<MaterialResponse>

    @DELETE("api/materials/{material_id}")
    suspend fun deleteMaterial(
        @Path("material_id") materialId: String
    ): Response<MessageResponse>

    // CALCULATIONS
    @POST("api/calculations/{project_id}")
    suspend fun saveCalculation(
        @Path("project_id") projectId: String,
        @Body req: SaveCalculationRequest
    ): Response<CalculationResponse>

    @GET("api/calculations/{project_id}")
    suspend fun getCalculations(
        @Path("project_id") projectId: String
    ): Response<List<CalculationResponse>>

    // WORKERS
    @POST("api/workers/{project_id}")
    suspend fun addWorker(
        @Path("project_id") projectId: String,
        @Body req: WorkerRequest
    ): Response<WorkerResponse>

    @GET("api/workers/{project_id}")
    suspend fun getWorkers(
        @Path("project_id") projectId: String
    ): Response<List<WorkerResponse>>

    @PUT("api/workers/{worker_id}")
    suspend fun updateWorker(
        @Path("worker_id") workerId: String,
        @Body req: WorkerRequest
    ): Response<WorkerResponse>

    @DELETE("api/workers/{worker_id}")
    suspend fun deleteWorker(
        @Path("worker_id") workerId: String
    ): Response<MessageResponse>

    // ATTENDANCE
    @POST("api/attendance/{worker_id}")
    suspend fun markAttendance(
        @Path("worker_id") workerId: String,
        @Body req: AttendanceRequest
    ): Response<AttendanceResponse>

    @GET("api/attendance/{worker_id}")
    suspend fun getAttendance(
        @Path("worker_id") workerId: String
    ): Response<List<AttendanceResponse>>

    // PAYMENTS
    @POST("api/payments/{worker_id}")
    suspend fun addPayment(
        @Path("worker_id") workerId: String,
        @Body req: PaymentRequest
    ): Response<PaymentResponse>

    @GET("api/payments/summary/{worker_id}")
    suspend fun getWorkerSummary(
        @Path("worker_id") workerId: String
    ): Response<WorkerSummaryResponse>

    // PHOTOS
    @Multipart
    @POST("api/photos/{project_id}")
    suspend fun uploadPhoto(
        @Path("project_id") projectId: String,
        @Part image: MultipartBody.Part,
        @Part("caption") caption: RequestBody?
    ): Response<PhotoResponse>

    @GET("api/photos/{project_id}")
    suspend fun getPhotos(
        @Path("project_id") projectId: String
    ): Response<List<PhotoResponse>>

    @DELETE("api/photos/{photo_id}")
    suspend fun deletePhoto(
        @Path("photo_id") photoId: String
    ): Response<MessageResponse>

    @GET("api/projects/{project_id}/mistri-contact")
    suspend fun getMistriContact(
        @Path("project_id") projectId: String
    ): Response<MistriContactResponse>
}