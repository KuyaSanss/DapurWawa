package com.gavin.dapurwawa.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.gavin.dapurwawa.data.model.CookingTools
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.model.UserProfile
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AccountData(
    val profile: UserProfile = UserProfile(),
    val favorites: List<Recipe> = emptyList(),
    val ownedTools: List<String> = listOf(CookingTools.KOMPOR, CookingTools.RICE_COOKER),
    val myRecipes: List<Recipe> = emptyList(),
)

/**
 * Data Account (profil, favorit, alat, resep upload) milik user yang sedang login.
 * Tiap user punya data sendiri. Saat guest / belum login, [userId] null dan data
 * tidak disimpan ke HP.
 */
class AccountRepository(private val prefs: SharedPreferences) {

    private val json = Json { ignoreUnknownKeys = true }

    private var userId: String? = null

    private val _data = MutableStateFlow(AccountData())
    val data: StateFlow<AccountData> = _data.asStateFlow()

    private val _recipeSaved = MutableSharedFlow<Recipe>(extraBufferCapacity = 1)
    val recipeSaved: SharedFlow<Recipe> = _recipeSaved.asSharedFlow()

    /** Dipanggil AuthRepository saat user login / logout / masuk sebagai guest. */
    fun switchUser(newUserId: String?) {
        userId = newUserId
        _data.value = load()
    }

    private fun key(id: String) = "${KEY}_$id"

    private fun load(): AccountData {
        val id = userId ?: return AccountData()
        return prefs.getString(key(id), null)
            ?.let { runCatching { json.decodeFromString<AccountData>(it) }.getOrNull() }
            ?: AccountData()
    }

    private fun update(transform: (AccountData) -> AccountData) {
        val id = userId ?: return // guest tidak bisa menyimpan apa-apa
        val newData = _data.updateAndGet(transform)
        prefs.edit { putString(key(id), json.encodeToString(newData)) }
    }

    fun updateProfile(name: String, bio: String) = update {
        it.copy(profile = UserProfile(name = name.trim(), bio = bio.trim()))
    }

    fun isFavorite(recipeId: String): Boolean = _data.value.favorites.any { it.id == recipeId }

    fun toggleFavorite(recipe: Recipe): Boolean {
        val willBeFavorite = !isFavorite(recipe.id)
        update { data ->
            val rest = data.favorites.filterNot { it.id == recipe.id }
            data.copy(favorites = if (willBeFavorite) listOf(recipe) + rest else rest)
        }
        return willBeFavorite
    }

    fun removeFavorite(recipeId: String) = update { data ->
        data.copy(favorites = data.favorites.filterNot { it.id == recipeId })
    }

    fun findFavorite(recipeId: String): Recipe? = _data.value.favorites.find { it.id == recipeId }

    fun toggleTool(tool: String) = update { data ->
        val tools = if (tool in data.ownedTools) data.ownedTools - tool else data.ownedTools + tool
        data.copy(ownedTools = tools)
    }

    fun addTool(tool: String): Boolean {
        val name = tool.trim()
        if (name.isEmpty()) return false
        val exists = (CookingTools.DEFAULTS + _data.value.ownedTools).any { it.equals(name, ignoreCase = true) }
        if (exists) return false
        update { it.copy(ownedTools = it.ownedTools + name) }
        return true
    }

    fun removeTool(tool: String) = update { it.copy(ownedTools = it.ownedTools - tool) }

    fun findMyRecipe(recipeId: String): Recipe? = _data.value.myRecipes.find { it.id == recipeId }

    fun saveMyRecipe(recipe: Recipe) {
        update { data ->
            val exists = data.myRecipes.any { it.id == recipe.id }
            data.copy(
                myRecipes = if (exists) data.myRecipes.map { if (it.id == recipe.id) recipe else it }
                else listOf(recipe) + data.myRecipes,
                favorites = data.favorites.map { if (it.id == recipe.id) recipe else it },
            )
        }
        _recipeSaved.tryEmit(recipe)
    }

    fun setRecipeVisibility(recipeId: String, isPublic: Boolean) = update { data ->
        fun Recipe.apply() = if (id == recipeId) copy(isPublic = isPublic) else this
        data.copy(
            myRecipes = data.myRecipes.map { it.apply() },
            favorites = data.favorites.map { it.apply() },
        )
    }

    fun deleteMyRecipe(recipeId: String) = update { data ->
        data.copy(
            myRecipes = data.myRecipes.filterNot { it.id == recipeId },
            favorites = data.favorites.filterNot { it.id == recipeId },
        )
    }

    private companion object {
        const val KEY = "account_data"
    }
}
