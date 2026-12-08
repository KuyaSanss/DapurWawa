package com.gavin.dapurwawa.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/** Endpoint TheMealDB yang dipakai halaman Discover & Detail. */
interface MealApiService {

    /** Cari resep berdasarkan nama. s = "" mengembalikan beberapa resep acak. */
    @GET("search.php")
    suspend fun searchMeals(@Query("s") name: String): MealListResponse

    /** Resep yang memakai satu bahan (versi gratis hanya boleh 1 bahan). */
    @GET("filter.php")
    suspend fun filterByIngredient(@Query("i") ingredient: String): MealListResponse

    /** Resep dalam satu kategori. */
    @GET("filter.php")
    suspend fun filterByCategory(@Query("c") category: String): MealListResponse

    /** Detail lengkap satu resep. */
    @GET("lookup.php")
    suspend fun getMealDetail(@Query("i") id: String): MealListResponse

    /** Daftar nama kategori. */
    @GET("list.php?c=list")
    suspend fun getCategories(): CategoryListResponse
}

/** Satu instance Retrofit untuk seluruh aplikasi. */
object MealApiClient {
    private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

    // ignoreUnknownKeys: abaikan field JSON yang tidak ada di MealDto (misal strTags, strSource)
    private val json = Json { ignoreUnknownKeys = true }

    val service: MealApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(MealApiService::class.java)
}
