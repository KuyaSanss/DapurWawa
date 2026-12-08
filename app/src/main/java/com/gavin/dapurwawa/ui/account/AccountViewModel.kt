package com.gavin.dapurwawa.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gavin.dapurwawa.DapurWawaApp
import com.gavin.dapurwawa.data.model.CookingTools
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.model.UserProfile
import com.gavin.dapurwawa.data.repository.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AccountTab(val label: String) {
    FAVORITES("Favorit"),
    MY_RECIPES("Resep Saya"),
    TOOLS("Alat Saya"),
}

data class AccountUiState(
    val profile: UserProfile = UserProfile(),
    val favorites: List<Recipe> = emptyList(),
    val visibleMyRecipes: List<Recipe> = emptyList(),
    val publicCount: Int = 0,
    val privateCount: Int = 0,
    val allTools: List<String> = CookingTools.DEFAULTS,
    val ownedTools: Set<String> = emptySet(),
    val selectedTab: AccountTab = AccountTab.FAVORITES,
    val showPublic: Boolean = true,
) {
    val uploadedCount: Int get() = publicCount + privateCount
}

class AccountViewModel(
    private val repository: AccountRepository,
) : ViewModel() {

    private val selectedTab = MutableStateFlow(AccountTab.FAVORITES)
    private val showPublic = MutableStateFlow(true)

    val uiState: StateFlow<AccountUiState> = combine(
        repository.data,
        selectedTab,
        showPublic,
    ) { data, tab, public ->
        AccountUiState(
            profile = data.profile,
            favorites = data.favorites,
            visibleMyRecipes = data.myRecipes.filter { it.isPublic == public },
            publicCount = data.myRecipes.count { it.isPublic },
            privateCount = data.myRecipes.count { !it.isPublic },
            allTools = CookingTools.DEFAULTS + data.ownedTools.filterNot { it in CookingTools.DEFAULTS },
            ownedTools = data.ownedTools.toSet(),
            selectedTab = tab,
            showPublic = public,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountUiState())

    init {
        viewModelScope.launch {
            repository.recipeSaved.collect { recipe ->
                selectedTab.value = AccountTab.MY_RECIPES
                showPublic.value = recipe.isPublic
            }
        }
    }

    fun selectTab(tab: AccountTab) {
        selectedTab.value = tab
    }

    fun setShowPublic(public: Boolean) {
        showPublic.value = public
    }

    fun updateProfile(name: String, bio: String) = repository.updateProfile(name, bio)

    fun removeFavorite(recipeId: String) = repository.removeFavorite(recipeId)

    fun toggleTool(tool: String) = repository.toggleTool(tool)

    fun addTool(tool: String): Boolean = repository.addTool(tool)

    fun removeCustomTool(tool: String) = repository.removeTool(tool)

    fun toggleVisibility(recipe: Recipe) = repository.setRecipeVisibility(recipe.id, !recipe.isPublic)

    fun deleteRecipe(recipeId: String) = repository.deleteMyRecipe(recipeId)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DapurWawaApp
                AccountViewModel(app.container.accountRepository)
            }
        }
    }
}
