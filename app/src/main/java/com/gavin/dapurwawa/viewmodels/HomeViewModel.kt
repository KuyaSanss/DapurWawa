package com.gavin.dapurwawa.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gavin.dapurwawa.models.Meal
import com.gavin.dapurwawa.repositories.MealRepository
import com.gavin.dapurwawa.services.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val dailyRecipe: Meal? = null,
    val recentlyViewed: List<Meal> = emptyList(),
    val isUsingFallback: Boolean = false
)

class HomeViewModel(
    private val repository: MealRepository,
    autoLoad: Boolean = true
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var requestVersion = 0

    init {
        if (autoLoad) {
            loadRandomRecipe()
        }
    }

    fun loadRandomRecipe() {
        val currentId = _uiState.value.dailyRecipe?.id
        val version = ++requestVersion
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        loadJob = viewModelScope.launch {
            try {
                val result = repository.getRandomMeal(excludeId = currentId)
                currentCoroutineContext().ensureActive()
                if (version == requestVersion) {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = null,
                            dailyRecipe = result.meal,
                            isUsingFallback = result.isFromFallback
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (version == requestVersion) {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = "Gagal memuat resep harian. Coba lagi ya!"
                        )
                    }
                }
            }
        }
    }

    fun onViewRecipe(meal: Meal? = _uiState.value.dailyRecipe) {
        val target = meal ?: return
        _uiState.update { state ->
            val updated = (listOf(target) + state.recentlyViewed.filterNot { it.id == target.id })
                .take(MAX_RECENT_RECIPES)
            state.copy(recentlyViewed = updated)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    companion object {
        const val MAX_RECENT_RECIPES = 10

        val Factory = viewModelFactory {
            initializer {
                HomeViewModel(MealRepository(ApiClient.createMealService()))
            }
        }
    }
}
