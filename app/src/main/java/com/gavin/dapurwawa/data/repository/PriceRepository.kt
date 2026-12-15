package com.gavin.dapurwawa.data.repository

import com.gavin.dapurwawa.data.remote.PriceApiClient
import com.gavin.dapurwawa.data.remote.PriceApiService
import android.util.Log
import retrofit2.HttpException
import java.io.IOException

/**
 * Perkiraan harga resep dari DapurWawa API.
 * Harga hanya informasi tambahan: kalau server mati atau resep belum punya harga,
 * hasilnya kosong / null dan aplikasi menampilkan "-" (halaman tetap jalan).
 */
class PriceRepository(
    private val api: PriceApiService = PriceApiClient.service,
) {

    /** Semua harga, dalam bentuk mealId -> harga. */
    suspend fun getAllPrices(): Map<String, Int> {
        return try {
            api.getAllPrices().associate { it.mealId to it.price }
        } catch (e: IOException) {
            Log.w("PriceRepository", "Server harga tidak bisa dihubungi", e)
            emptyMap()
        } catch (e: HttpException) {
            Log.w("PriceRepository", "Server harga membalas error " + e.code(), e)
            emptyMap()
        }
    }

    /** Harga satu resep, atau null kalau belum ada (404) / server tidak bisa dihubungi. */
    suspend fun getPrice(mealId: String): Int? {
        return try {
            api.getPrice(mealId).price
        } catch (e: IOException) {
            null
        } catch (e: HttpException) {
            null
        }
    }
}
