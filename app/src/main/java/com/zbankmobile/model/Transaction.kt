package com.zbankmobile.model

import kotlinx.serialization.Serializable

@Serializable
data class Transaction(
    val id: String,
    val description: String,
    val amount: Double,
    val date: String
)