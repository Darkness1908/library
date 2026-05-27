package com.example.library.data.network

import retrofit2.Response
import retrofit2.http.GET

interface BookApi {
    @GET("books")
    suspend fun getBooks(): Response<BooksResponse>
}