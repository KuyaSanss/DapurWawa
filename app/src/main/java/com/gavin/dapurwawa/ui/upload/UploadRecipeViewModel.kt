package com.gavin.dapurwawa.ui.upload

import android.app.Application
import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.gavin.dapurwawa.DapurWawaApp
import com.gavin.dapurwawa.data.model.CookingTools
import com.gavin.dapurwawa.data.model.Ingredient
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.model.RecipeCategories
import com.gavin.dapurwawa.data.repository.AccountRepository
import com.gavin.dapurwawa.ui.navigation.UploadRecipeRoute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class IngredientInput(val key: Long, val name: String = "", val measure: String = "")

data class StepInput(val key: Long, val text: String = "")

data class UploadFormState(
    val isEditing: Boolean = false,
    val imageUri: String? = null,
    val isImageLoading: Boolean = false,
    val name: String = "",
    val category: String = RecipeCategories.ALL.first(),
    val cookTime: String = "",
    val servings: String = "",
    val ingredients: List<IngredientInput> = listOf(IngredientInput(0)),
    val steps: List<StepInput> = listOf(StepInput(0)),
    val tools: Set<String> = setOf(CookingTools.KOMPOR),
    val videoUrl: String = "",
    val isPublic: Boolean = true,
    val error: String? = null,
)

class UploadRecipeViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: AccountRepository,
    private val app: Application,
) : ViewModel() {

    private val editId: String? = savedStateHandle.toRoute<UploadRecipeRoute>().editId
    private var nextKey = 1L

    private val _form = MutableStateFlow(UploadFormState())
    val form: StateFlow<UploadFormState> = _form.asStateFlow()

    init {
        editId?.let(repository::findMyRecipe)?.let { recipe ->
            _form.value = UploadFormState(
                isEditing = true,
                imageUri = recipe.imageUrl,
                name = recipe.name,
                category = recipe.category.ifBlank { RecipeCategories.ALL.first() },
                cookTime = recipe.cookTimeMinutes?.toString().orEmpty(),
                servings = recipe.servings?.toString().orEmpty(),
                ingredients = recipe.ingredients.map { IngredientInput(nextKey++, it.name, it.measure) }
                    .ifEmpty { listOf(IngredientInput(nextKey++)) },
                steps = recipe.steps.map { StepInput(nextKey++, it) }.ifEmpty { listOf(StepInput(nextKey++)) },
                tools = recipe.tools.toSet(),
                videoUrl = recipe.videoUrl.orEmpty(),
                isPublic = recipe.isPublic,
            )
        }
    }

    private fun edit(transform: (UploadFormState) -> UploadFormState) =
        _form.update { transform(it).copy(error = null) }

    fun onNameChange(value: String) = edit { it.copy(name = value.take(60)) }
    fun onCategoryChange(value: String) = edit { it.copy(category = value) }
    fun onCookTimeChange(value: String) = edit { it.copy(cookTime = value.filter(Char::isDigit).take(3)) }
    fun onServingsChange(value: String) = edit { it.copy(servings = value.filter(Char::isDigit).take(2)) }
    fun onVideoUrlChange(value: String) = edit { it.copy(videoUrl = value.trim()) }
    fun onVisibilityChange(isPublic: Boolean) = edit { it.copy(isPublic = isPublic) }

    fun onToolToggle(tool: String) = edit {
        it.copy(tools = if (tool in it.tools) it.tools - tool else it.tools + tool)
    }

    fun addIngredient() = edit { it.copy(ingredients = it.ingredients + IngredientInput(nextKey++)) }

    fun updateIngredient(key: Long, name: String? = null, measure: String? = null) = edit { state ->
        state.copy(ingredients = state.ingredients.map {
            if (it.key == key) it.copy(name = name ?: it.name, measure = measure ?: it.measure) else it
        })
    }

    fun removeIngredient(key: Long) = edit { state ->
        state.copy(ingredients = state.ingredients.filterNot { it.key == key }.ifEmpty { listOf(IngredientInput(nextKey++)) })
    }

    fun addStep() = edit { it.copy(steps = it.steps + StepInput(nextKey++)) }

    fun updateStep(key: Long, text: String) = edit { state ->
        state.copy(steps = state.steps.map { if (it.key == key) it.copy(text = text) else it })
    }

    fun removeStep(key: Long) = edit { state ->
        state.copy(steps = state.steps.filterNot { it.key == key }.ifEmpty { listOf(StepInput(nextKey++)) })
    }

    fun onImagePicked(uri: Uri) {
        _form.update { it.copy(isImageLoading = true) }
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    val dir = File(app.filesDir, "recipe_images").apply { mkdirs() }
                    val file = File(dir, "${UUID.randomUUID()}.jpg")
                    app.contentResolver.openInputStream(uri)!!.use { input ->
                        file.outputStream().use { output -> input.copyTo(output) }
                    }
                    file.toUri().toString()
                }.getOrNull()
            }
            _form.update {
                if (saved != null) it.copy(imageUri = saved, isImageLoading = false, error = null)
                else it.copy(isImageLoading = false, error = "Foto gagal dimuat, coba pilih foto lain.")
            }
        }
    }

    fun removeImage() = edit { it.copy(imageUri = null) }

    fun save(): Boolean {
        val state = _form.value
        val ingredients = state.ingredients
            .filter { it.name.isNotBlank() }
            .map { Ingredient(it.name.trim(), it.measure.trim()) }
        val steps = state.steps.map { it.text.trim() }.filter { it.isNotEmpty() }
        val video = state.videoUrl.takeIf { it.isNotBlank() }

        val error = when {
            state.name.isBlank() -> "Nama resep wajib diisi."
            ingredients.isEmpty() -> "Tambahkan minimal 1 bahan."
            steps.isEmpty() -> "Tambahkan minimal 1 langkah memasak."
            state.tools.isEmpty() -> "Pilih minimal 1 alat masak."
            video != null && !video.startsWith("http") -> "Link video harus diawali http:// atau https://"
            else -> null
        }
        if (error != null) {
            _form.update { it.copy(error = error) }
            return false
        }

        repository.saveMyRecipe(
            Recipe(
                id = editId ?: "user-${UUID.randomUUID()}",
                name = state.name.trim(),
                imageUrl = state.imageUri,
                category = state.category,
                area = "Komunitas",
                cookTimeMinutes = state.cookTime.toIntOrNull(),
                servings = state.servings.toIntOrNull(),
                ingredients = ingredients,
                steps = steps,
                tools = CookingTools.DEFAULTS.filter { it in state.tools } + state.tools.filterNot { it in CookingTools.DEFAULTS },
                videoUrl = video,
                isUserRecipe = true,
                isPublic = state.isPublic,
            ),
        )
        return true
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DapurWawaApp
                UploadRecipeViewModel(createSavedStateHandle(), app.container.accountRepository, app)
            }
        }
    }
}
