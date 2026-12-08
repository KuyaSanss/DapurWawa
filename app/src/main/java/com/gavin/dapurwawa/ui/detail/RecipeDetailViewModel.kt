package com.gavin.dapurwawa.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.repository.NetworkRecipeRepository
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
    ) : RecipeDetailUiState
}

class RecipeDetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val repository: RecipeRepository = NetworkRecipeRepository()
    private val recipeId = savedStateHandle.toRoute<RecipeDetailRoute>().id

    private val _uiState = MutableStateFlow<RecipeDetailUiState>(RecipeDetailUiState.Loading)
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    init {
        loadRecipe()
    }

    /** Ambil detail resep dari lookup.php?i=<id>. Dipanggil lagi oleh tombol "Try again". */
    fun loadRecipe() {
        viewModelScope.launch {
            _uiState.value = RecipeDetailUiState.Loading
            try {
                val recipe = repository.getRecipe(recipeId)
                _uiState.value = if (recipe == null) {
                    RecipeDetailUiState.NotFound
                } else {
                    RecipeDetailUiState.Success(recipe)
                }
            } catch (e: IOException) {
                _uiState.value = RecipeDetailUiState.Error("No internet connection. Check your connection and try again.")
            } catch (e: HttpException) {
                _uiState.value = RecipeDetailUiState.Error("Server error (${e.code()}). Please try again later.")
            }
        }
    }

    fun selectTab(tab: DetailTab) = updateSuccess { it.copy(tab = tab) }

    fun toggleIngredient(index: Int) = updateSuccess {
        val checked = it.checkedIngredients
        it.copy(checkedIngredients = if (index in checked) checked - index else checked + index)
    }

    // TODO: simpan ke Favorites (fitur Account) saat backend sudah ada
    fun toggleSaved() = updateSuccess { it.copy(isSaved = !it.isSaved) }

    private fun updateSuccess(transform: (RecipeDetailUiState.Success) -> RecipeDetailUiState.Success) {
        _uiState.update { if (it is RecipeDetailUiState.Success) transform(it) else it }
    }
}
