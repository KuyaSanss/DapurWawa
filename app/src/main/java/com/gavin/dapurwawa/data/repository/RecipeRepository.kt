package com.gavin.dapurwawa.data.repository

import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.remote.MealApiClient
import com.gavin.dapurwawa.data.remote.MealApiService
import com.gavin.dapurwawa.data.remote.toRecipe
import kotlinx.coroutines.delay

/**
 * Sumber data resep. ViewModel hanya mengenal interface ini,
 * jadi bisa pakai data asli (Network) atau data dummy (untuk Preview).
 */
interface RecipeRepository {
    suspend fun searchRecipes(name: String): List<Recipe>
    suspend fun getRecipesByIngredient(ingredient: String): List<Recipe>
    suspend fun getRecipesByCategory(category: String): List<Recipe>
    suspend fun getCategories(): List<String>
    suspend fun getRecipe(id: String): Recipe?
}

/** Data asli dari TheMealDB lewat Retrofit. Error (tidak ada internet, dll.) ditangani di ViewModel. */
class NetworkRecipeRepository(
    private val api: MealApiService = MealApiClient.service,
) : RecipeRepository {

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

    override suspend fun getRecipe(id: String): Recipe? {
        val response = api.getMealDetail(id)
        return response.meals?.firstOrNull()?.toRecipe()
    }
}

/** Data dummy (isi sama dengan API) untuk Preview / tes tanpa internet. */
class DummyRecipeRepository : RecipeRepository {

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

    override suspend fun getRecipe(id: String): Recipe? {
        delay(300)
        return DummyRecipes.all.find { it.id == id }
    }
}
