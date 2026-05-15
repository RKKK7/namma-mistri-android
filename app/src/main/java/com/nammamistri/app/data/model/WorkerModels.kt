package com.nammamistri.app.data.model

data class WorkerRequest(
    val name: String,
    val phone: String?,
    val wage_per_day: Double
)

data class WorkerResponse(
    val worker_id: String,
    val name: String,
    val phone: String?,
    val wage_per_day: Double,
    val created_at: String
)

data class AttendanceRequest(val date: String, val present: Boolean)

data class AttendanceResponse(
    val attendance_id: String,
    val worker_id: String,
    val date: String,
    val present: Boolean
)

data class PaymentRequest(val amount: Double, val note: String?)

data class PaymentResponse(
    val payment_id: String,
    val amount: Double,
    val note: String?,
    val paid_at: String
)

data class WorkerSummaryResponse(
    val worker_name: String,
    val wage_per_day: Double,
    val total_days_present: Int,
    val total_wage: Double,
    val total_advance: Double,
    val balance_due: Double
)