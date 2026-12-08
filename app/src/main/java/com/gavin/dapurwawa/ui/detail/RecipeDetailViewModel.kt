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
import com.gavin.dapurwawa.data.repository.RecipeRepository
import com.gavin.dapurwawa.ui.navigation.RecipeDetailRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface DetailLoadState {
    data object Loading : DetailLoadState
    data class Success(val recipe: Recipe) : DetailLoadState
    data class Error(val message: String) : DetailLoadState
}

data class RecipeDetailUiState(
    val load: DetailLoadState = DetailLoadState.Loading,
    val isFavorite: Boolean = false,
    val ownedTools: Set<String> = emptySet(),
)

class RecipeDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val recipeRepository: RecipeRepository,
    private val accountRepository: AccountRepository,
) : ViewModel() {

    private val recipeId: String = savedStateHandle.toRoute<RecipeDetailRoute>().recipeId
    private val loadState = MutableStateFlow<DetailLoadState>(DetailLoadState.Loading)

    val uiState: StateFlow<RecipeDetailUiState> = combine(loadState, accountRepository.data) { load, data ->
        val id = (load as? DetailLoadState.Success)?.recipe?.id
        RecipeDetailUiState(
            load = (load as? DetailLoadState.Success)?.let { success ->
                data.myRecipes.find { it.id == success.recipe.id }?.let { DetailLoadState.Success(it) }
            } ?: load,
            isFavorite = id != null && data.favorites.any { it.id == id },
            ownedTools = data.ownedTools.toSet(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeDetailUiState())

    init {
        load()
    }

    fun load() {
        loadState.value = DetailLoadState.Loading
        viewModelScope.launch {
            recipeRepository.getRecipe(recipeId)
                .onSuccess { loadState.value = DetailLoadState.Success(it) }
                .onFailure { e ->
                    loadState.value = DetailLoadState.Error(
                        if (e is IOException) "Gagal terhubung ke internet. Cek koneksimu lalu coba lagi."
                        else e.message ?: "Terjadi kesalahan saat memuat resep.",
                    )
                }
        }
    }

    fun toggleFavorite(): Boolean? {
        val recipe = (loadState.value as? DetailLoadState.Success)?.recipe ?: return null
        return accountRepository.toggleFavorite(accountRepository.findMyRecipe(recipe.id) ?: recipe)
    }

    companion object {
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
