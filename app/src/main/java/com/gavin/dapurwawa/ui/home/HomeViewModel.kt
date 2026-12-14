package com.gavin.dapurwawa.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.repository.DummyRecipes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val allRecipes: List<Recipe> = DummyRecipes.all

    private val _uiState = MutableStateFlow(
        HomeUiState(
            todayRecipe = allRecipes.firstOrNull()
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            RecentlyViewedStore.items.collect { history ->
                _uiState.update { it.copy(recentlyViewed = history) }
            }
        }
    }

    fun shuffleTodayRecipe() {
        if (allRecipes.size <= 1) return
        val currentId = _uiState.value.todayRecipe?.id
        val nextRecipe = allRecipes.filterNot { it.id == currentId }.randomOrNull()
            ?: allRecipes.random()
        _uiState.update { it.copy(todayRecipe = nextRecipe) }
    }

    fun onRecipeSelected(recipe: Recipe) {
        RecentlyViewedStore.record(recipe)
    }
}