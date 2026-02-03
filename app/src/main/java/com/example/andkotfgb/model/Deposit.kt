package com.example.andkotfgb.model

data class Deposit(
    val id: Int,
    val userId: Int,
    val month: Int,
    val year: Int,
    val amount: Double,
    val status: String
)