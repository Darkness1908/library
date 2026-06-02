package com.example.library.data.network

data class BookDto(
    val id: String,
    val title: String,
    val author: String,
    val year: Int,
    val shortDescription: String,
    val readStatus: String?,
    val rating: Int?,
    val startDate: String?,
    val endDate: String?,
    val updatedAt: String
)