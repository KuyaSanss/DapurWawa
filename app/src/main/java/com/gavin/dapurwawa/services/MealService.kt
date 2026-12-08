package com.gavin.dapurwawa.services

import com.gavin.dapurwawa.models.MealResponseDto
import retrofit2.http.GET

interface MealService {
    @GET("random.php")
    suspend fun getRandomMeal(): MealResponseDto
}
