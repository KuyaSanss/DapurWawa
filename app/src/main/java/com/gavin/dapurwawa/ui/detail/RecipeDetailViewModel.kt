package com.gavin.dapurwawa.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.gavin.dapurwawa.DapurWawaApp
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.repository.AccountRepository
import com.gavin.dapurwawa.data.repository.PriceRepository
import com.gavin.dapurwawa.data.repository.RecipeRepository
import com.gavin.dapurwawa.ui.navigation.RecipeDetailRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

enum class DetailTab(val label: String) {
    INGREDIENTS("Ingredients"),
    INSTRUCTIONS("Instructions"),
}

sealed interface RecipeDetailUiState {
    data object Loading : RecipeDetailUiState
    data object NotFound : RecipeDetailUiState
    data class Error(val message: String) : RecipeDetailUiState
    data class Success(
        val recipe: Recipe,
        val tab: DetailTab = DetailTab.INGREDIENTS,
        val checkedIngredients: Set<Int> = emptySet(),
        val isSaved: Boolean = false,
        val price: Int? = null, // perkiraan harga dari DapurWawa API, null = belum ada
    ) : RecipeDetailUiState
}

/**
 * Detail resep. Data diambil lewat RecipeRepository (bisa resep TheMealDB,
 * resep upload user, atau resep acak), dan favorit disimpan permanen lewat
 * AccountRepository (fitur Account).
 */
class RecipeDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val recipeRepository: RecipeRepository,
    private val accountRepository: AccountRepository,
    private val priceRepository: PriceRepository = PriceRepository(),
) : ViewModel() {

    private val recipeId = savedStateHandle.toRoute<RecipeDetailRoute>().recipeId

    private val _uiState = MutableStateFlow<RecipeDetailUiState>(RecipeDetailUiState.Loading)
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    init {
        loadRecipe()
    }

    /** Ambil detail resep. Dipanggil lagi oleh tombol "Try again". */
    fun loadRecipe() {
        viewModelScope.launch {
            _uiState.value = RecipeDetailUiState.Loading
            val result = recipeRepository.getRecipe(recipeId)
            val recipe = result.getOrNull()
            val error = result.exceptionOrNull()

            _uiState.value = when {
                recipe != null -> RecipeDetailUiState.Success(
                    recipe = recipe,
                    isSaved = accountRepository.isFavorite(recipe.id),
                    price = priceRepository.getPrice(recipe.id),
                )
                error is IOException -> RecipeDetailUiState.Error("No internet connection. Check your connection and try again.")
                error is HttpException -> RecipeDetailUiState.Error("Server error (${error.code()}). Please try again later.")
                else -> RecipeDetailUiState.NotFound
            }
        }
    }

    fun selectTab(tab: DetailTab) = updateSuccess { it.copy(tab = tab) }

    fun toggleIngredient(index: Int) = updateSuccess {
        val checked = it.checkedIngredients
        it.copy(checkedIngredients = if (index in checked) checked - index else checked + index)
    }

    /** Simpan / hapus dari Favorit (tersimpan permanen, muncul di tab Favorit halaman Account). */
    fun toggleSaved() = updateSuccess {
        val isSaved = accountRepository.toggleFavorite(it.recipe)
        it.copy(isSaved = isSaved)
    }

    private fun updateSuccess(transform: (RecipeDetailUiState.Success) -> RecipeDetailUiState.Success) {
        _uiState.update { if (it is RecipeDetailUiState.Success) transform(it) else it }
    }

    companion object {
        // Repository diambil dari AppContainer (DapurWawaApp) supaya sama dengan yang dipakai Account
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DapurWawaApp
                RecipeDetailViewModel(
                    createSavedStateHandle(),
                    app.container.recipeRepository,
                    app.container.accountRepository,
                )
            }
        }
    }
}
