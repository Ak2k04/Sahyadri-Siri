package com.sahyadrisiri.app.data.remote

import retrofit2.http.GET

interface SahyadriApiService {
    @GET("placeholder")
    suspend fun getPlaceholderData(): Any
}