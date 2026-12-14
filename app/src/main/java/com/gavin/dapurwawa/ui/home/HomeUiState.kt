package com.gavin.dapurwawa.ui.home

import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeUiState(
    val userProfile: UserProfile = UserProfile(),
    val todayRecipe: Recipe? = null,
    val recentlyViewed: List<Recipe> = emptyList(),
    val isLoading: Boolean = false,
)

/**
 * Penampung riwayat sementara di memori sebelum dihubungkan ke API Backend.
 * Panggil RecentlyViewedStore.record(recipe) setiap kali user membuka Detail Resep.
 */
object RecentlyViewedStore {
    private val _items = MutableStateFlow<List<Recipe>>(emptyList())
    val items: StateFlow<List<Recipe>> = _items.asStateFlow()

    fun record(recipe: Recipe) {
        _items.update { current ->
            val filtered = current.filterNot { it.id == recipe.id }
            (listOf(recipe) + filtered).take(10)
        }
    }
}