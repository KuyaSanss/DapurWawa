package com.gavin.dapurwawa.ui.discover

import com.gavin.dapurwawa.data.model.CookingTool
import com.gavin.dapurwawa.data.model.Recipe

/**
 * State halaman Discover. Pakai data class (bukan sealed Loading/Success/Error)
 * karena pilihan filter harus tetap ada saat sedang loading atau error.
 * errorMessage != null artinya request terakhir gagal.
 */
data class DiscoverUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val ingredientOptions: List<String> = emptyList(),
    val selectedIngredient: String? = null,
    val selectedTools: Set<CookingTool> = emptySet(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val results: List<Recipe> = emptyList(),
) {
    val hasActiveFilter: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedIngredient != null ||
            selectedTools.isNotEmpty() ||
            selectedCategory != null
}
