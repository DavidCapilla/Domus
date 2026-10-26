package com.domus.stool.adapters.web.dto

data class ApiErrorResponse(
    val message: String,
    val field: String? = null,
)
