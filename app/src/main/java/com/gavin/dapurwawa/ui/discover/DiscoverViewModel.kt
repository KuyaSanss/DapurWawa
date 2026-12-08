package com.gavin.dapurwawa.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gavin.dapurwawa.data.model.CookingTool
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.repository.NetworkRecipeRepository
import com.gavin.dapurwawa.data.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * Bahan yang sering ada di kos. Namanya harus sama persis dengan nama bahan di TheMealDB
 * (contoh: "Carrots", bukan "Carrot"), karena dikirim langsung ke filter.php?i=
 */
private val INGREDIENT_OPTIONS = listOf(
    "Egg", "Rice", "Chicken", "Tofu", "Noodles", "Tomato",
    "Bread", "Flour", "Milk", "Garlic", "Onion", "Carrots",
)

class DiscoverViewModel(
    private val repository: RecipeRepository = NetworkRecipeRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState(ingredientOptions = INGREDIENT_OPTIONS))
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    // Request yang sedang berjalan. Dibatalkan kalau user mengubah filter lagi,
    // supaya hasil lama tidak menimpa hasil baru.
    private var loadJob: Job? = null

    init {
        loadCategories()
        loadResults()
    }

    fun onSearchQueryChange(text: String) {
        _uiState.update { it.copy(searchQuery = text) }
        // Tunggu user berhenti mengetik dulu, supaya tidak request di setiap huruf
        loadResults(waitBeforeLoading = true)
    }

    /** Pilih satu bahan; tap bahan yang sama lagi untuk membatalkan. */
    fun selectIngredient(name: String) {
        _uiState.update {
            it.copy(selectedIngredient = if (it.selectedIngredient == name) null else name)
        }
        loadResults()
    }

    fun toggleTool(tool: CookingTool) {
        _uiState.update {
            val tools = if (tool in it.selectedTools) it.selectedTools - tool else it.selectedTools + tool
            it.copy(selectedTools = tools)
        }
        loadResults()
    }

    fun selectCategory(category: String?) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadResults()
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedIngredient = null,
                selectedTools = emptySet(),
                selectedCategory = null,
            )
        }
        loadResults()
    }

    /** Dipanggil tombol "Try again" saat error. */
    fun retry() {
        if (_uiState.value.categories.isEmpty()) {
            loadCategories()
        }
        loadResults()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                val categories = repository.getCategories()
                _uiState.update { it.copy(categories = categories) }
            } catch (e: IOException) {
                // Diabaikan: pesan error sudah ditampilkan oleh loadResults()
            } catch (e: HttpException) {
                // Diabaikan juga, alasannya sama
            }
        }
    }

    private fun loadResults(waitBeforeLoading: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (waitBeforeLoading) {
                delay(500)
            }
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val results = fetchResults(_uiState.value)
                _uiState.update { it.copy(isLoading = false, results = results) }
            } catch (e: IOException) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "No internet connection. Check your connection and try again.")
                }
            } catch (e: HttpException) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Server error (${e.code()}). Please try again later.")
                }
            }
        }
    }

    /**
     * TheMealDB tidak bisa menggabungkan filter dalam satu request.
     * Jadi setiap filter yang aktif di-request sendiri-sendiri, lalu
     * hanya resep yang muncul di SEMUA hasil yang ditampilkan.
     */
    private suspend fun fetchResults(state: DiscoverUiState): List<Recipe> {
        val query = state.searchQuery.trim()
        val lists = mutableListOf<List<Recipe>>()

        // Urutan penting: hasil search punya data paling lengkap, jadi taruh di depan
        if (query.isNotEmpty()) {
            lists.add(repository.searchRecipes(query))
        }
        if (state.selectedCategory != null) {
            lists.add(repository.getRecipesByCategory(state.selectedCategory))
        }
        if (state.selectedIngredient != null) {
            lists.add(repository.getRecipesByIngredient(state.selectedIngredient))
        }
        if (lists.isEmpty()) {
            // Tidak ada filter: tampilkan resep dari search kosong
            lists.add(repository.searchRecipes(""))
        }

        var results = lists[0]
        for (otherList in lists.drop(1)) {
            val otherIds = otherList.map { it.id }
            results = results.filter { it.id in otherIds }
        }

        // Filter alat dilakukan di HP. Resep TheMealDB tidak punya data alat,
        // jadi hanya resep yang mencantumkan alat (nanti dari upload user) yang lolos.
        if (state.selectedTools.isNotEmpty()) {
            results = results.filter {
                it.tools.isNotEmpty() && state.selectedTools.containsAll(it.tools)
            }
        }
        return results
    }
}
