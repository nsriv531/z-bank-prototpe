package com.zbankmobile.model

import kotlinx.serialization.Serializable

@Serializable
data class Account(
    val id: String,
    val number: String,
    val type: String, // Chequing | Savings | TFSA
    val balance: Double
)