package com.zbankmobile.model

data class AccountDetail(
    val balance: Double,
    val transactions: List<Transaction>
)