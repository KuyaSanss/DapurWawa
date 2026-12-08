package com.gavin.dapurwawa.data.repository

import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.remote.MealApiClient
import com.gavin.dapurwawa.data.remote.MealApiService
import com.gavin.dapurwawa.data.remote.toRecipe
import kotlinx.coroutines.delay

/**
 * Sumber data khusus halaman Discover (search + filter).
 * Detail resep memakai RecipeRepository (milik Account), karena di sana
 * juga dicek resep upload user dan favorit.
 */
interface DiscoverRepository {
    suspend fun searchRecipes(name: String): List<Recipe>
    suspend fun getRecipesByIngredient(ingredient: String): List<Recipe>
    suspend fun getRecipesByCategory(category: String): List<Recipe>
    suspend fun getCategories(): List<String>
}

/** Data asli dari TheMealDB lewat Retrofit. Error (tidak ada internet, dll.) ditangani di ViewModel. */
class NetworkDiscoverRepository(
    private val api: MealApiService = MealApiClient.service,
) : DiscoverRepository {

    override suspend fun searchRecipes(name: String): List<Recipe> {
        val response = api.searchMeals(name)
        return response.meals.orEmpty().map { it.toRecipe() }
    }

    // filter.php hanya mengirim nama, foto, id, dan area (tanpa bahan & kategori)
    override suspend fun getRecipesByIngredient(ingredient: String): List<Recipe> {
        val response = api.filterByIngredient(ingredient)
        return response.meals.orEmpty().map { it.toRecipe() }
    }

    override suspend fun getRecipesByCategory(category: String): List<Recipe> {
        val response = api.filterByCategory(category)
        // Kategorinya sudah pasti sama dengan yang dipilih, jadi kita isi sendiri
        return response.meals.orEmpty().map { it.toRecipe().copy(category = category) }
    }

    override suspend fun getCategories(): List<String> {
        val response = api.getCategories()
        return response.meals.orEmpty().map { it.strCategory }
    }
}

/** Data dummy (isi sama dengan API) untuk Preview / tes tanpa internet. */
class DummyDiscoverRepository : DiscoverRepository {

    override suspend fun searchRecipes(name: String): List<Recipe> {
        delay(600)
        return DummyRecipes.all.filter { it.name.contains(name, ignoreCase = true) }
    }

    override suspend fun getRecipesByIngredient(ingredient: String): List<Recipe> {
        delay(600)
        return DummyRecipes.all.filter { recipe ->
            recipe.ingredients.any { it.name.equals(ingredient, ignoreCase = true) }
        }
    }

    override suspend fun getRecipesByCategory(category: String): List<Recipe> {
        delay(600)
        return DummyRecipes.all.filter { it.category == category }
    }

    override suspend fun getCategories(): List<String> {
        delay(300)
        return DummyRecipes.all.map { it.category }.distinct().sorted()
    }
}
