package com.gavin.dapurwawa.data.repository

import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.remote.MealDbApi
import com.gavin.dapurwawa.data.remote.toRecipe
import kotlinx.coroutines.CancellationException

class RecipeRepository(
    private val api: MealDbApi,
    private val accountRepository: AccountRepository,
) {

    suspend fun getRecipe(recipeId: String): Result<Recipe> {
        if (recipeId == RANDOM_ID) return safeCall { api.random().firstRecipe() }
        accountRepository.findMyRecipe(recipeId)?.let { return Result.success(it) }

        val remote = safeCall { api.lookup(recipeId).firstRecipe() }
        if (remote.isSuccess) return remote
        return accountRepository.findFavorite(recipeId)?.let { Result.success(it) } ?: remote
    }

    private fun com.gavin.dapurwawa.data.remote.MealsResponse.firstRecipe(): Recipe =
        meals?.firstOrNull()?.toRecipe() ?: throw NoSuchElementException("Resep tidak ditemukan.")

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    companion object {
        const val RANDOM_ID = "random"
    }
}
