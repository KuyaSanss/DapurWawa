package com.gavin.dapurwawa.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

/** Satu data harga dari DapurWawa API (backend buatan sendiri, ada di repo terpisah: API-DapurWawa). */
@Serializable
data class RecipePriceDto(
    val mealId: String,
    val mealName: String,
    val price: Int,
)

/** Endpoint DapurWawa API untuk perkiraan harga resep. */
interface PriceApiService {

    /** Semua harga yang tersimpan. */
    @GET("prices")
    suspend fun getAllPrices(): List<RecipePriceDto>

    /** Harga satu resep. Kalau belum ada harganya, server membalas 404. */
    @GET("prices/{mealId}")
    suspend fun getPrice(@Path("mealId") mealId: String): RecipePriceDto
}

object PriceApiClient {
    // 10.0.2.2 = "localhost" komputer kita jika dilihat dari emulator Android.
    // Kalau pakai HP asli, ganti dengan IP laptop (contoh http://192.168.1.5:3000/).
    private const val BASE_URL = "http://10.0.2.2:3000/"

    private val json = Json { ignoreUnknownKeys = true }

    val service: PriceApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(PriceApiService::class.java)
}
