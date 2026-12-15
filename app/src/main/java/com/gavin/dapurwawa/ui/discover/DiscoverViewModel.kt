package com.gavin.dapurwawa.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.repository.DiscoverRepository
import com.gavin.dapurwawa.data.repository.NetworkDiscoverRepository
import com.gavin.dapurwawa.data.repository.PriceRepository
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
    private val repository: DiscoverRepository = NetworkDiscoverRepository(),
    private val priceRepository: PriceRepository = PriceRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState(ingredientOptions = INGREDIENT_OPTIONS))
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    // Request yang sedang berjalan. Dibatalkan kalau user mengubah filter lagi,
    // supaya hasil lama tidak menimpa hasil baru.
    private var loadJob: Job? = null

    init {
        loadCategories()
        loadPrices()
        loadResults()
    }

    fun onSearchQueryChange(text: String) {
        _uiState.update { it.copy(searchQuery = text) }
        // Tunggu user berhenti mengetik dulu, supaya tidak request di setiap huruf
        loadResults(waitBeforeLoading = true)
    }

    /** Centang / hapus centang satu bahan (boleh lebih dari satu). */
    fun toggleIngredient(name: String) {
        _uiState.update {
            val ingredients = if (name in it.selectedIngredients) {
                it.selectedIngredients - name
            } else {
                it.selectedIngredients + name
            }
            it.copy(selectedIngredients = ingredients)
        }
        loadResults()
    }

    fun toggleTool(tool: String) {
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
                selectedIngredients = emptySet(),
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
        if (_uiState.value.prices.isEmpty()) {
            loadPrices()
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

    /**
     * Ambil semua perkiraan harga dari DapurWawa API.
     * Kalau server mati, hasilnya kosong dan semua harga tampil "-".
     * Public karena dipanggil lagi oleh Screen setelah user memberi izin jaringan lokal.
     */
    fun loadPrices() {
        viewModelScope.launch {
            val prices = priceRepository.getAllPrices()
            _uiState.update { it.copy(prices = prices) }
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
        // Satu request per bahan (TheMealDB gratis hanya bisa 1 bahan per request)
        for (ingredient in state.selectedIngredients) {
            lists.add(repository.getRecipesByIngredient(ingredient))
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
