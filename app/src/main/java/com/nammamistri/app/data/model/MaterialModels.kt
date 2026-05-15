package com.nammamistri.app.data.model

data class MaterialRequest(
    val material_name: String,
    val unit: String,
    val price_per_unit: Double
)

data class MaterialResponse(
    val material_id: String,
    val material_name: String,
    val unit: String,
    val price_per_unit: Double,
    val updated_at: String
)

data class MaterialBreakdownItem(
    val material_name: String,
    val quantity: Double,
    val unit_cost: Double,
    val total_cost: Double
)

data class SaveCalculationRequest(
    val label: String,
    val length: Double,
    val width: Double,
    val height: Double,
    val thickness: Double?,
    val volume: Double,
    val material_breakdown: List<MaterialBreakdownItem>,
    val total_cost: Double
)

data class CalculationResponse(
    val calculation_id: String,
    val label: String,
    val length: Double,
    val width: Double,
    val height: Double,
    val volume: Double,
    val total_cost: Double,
    val material_breakdown: List<MaterialBreakdownItem>,
    val created_at: String
)