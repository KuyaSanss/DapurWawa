package com.gavin.dapurwawa.ui.account

import com.gavin.dapurwawa.data.model.CookingTools
import com.gavin.dapurwawa.data.model.UserProfile
import com.gavin.dapurwawa.data.repository.DummyRecipes

/**
 * Data contoh khusus untuk @Preview halaman Account (tidak dipakai saat aplikasi jalan).
 * Foto resep tidak muncul di Preview karena gambarnya diambil dari internet.
 */
internal object AccountPreviewData {

    val profile = UserProfile(name = "Dava Karunia", bio = "Student in Surabaya who loves cheap eats")

    private val myRecipes = DummyRecipes.all.take(3).mapIndexed { index, recipe ->
        recipe.copy(
            id = "user-preview-$index",
            isUserRecipe = true,
            isPublic = index != 2,
            area = "Community",
        )
    }

    fun signedIn(tab: AccountTab): AccountUiState {
        val owned = setOf(CookingTools.KOMPOR, CookingTools.RICE_COOKER, CookingTools.TEFLON, "Air fryer")
        return AccountUiState(
            profile = profile,
            email = "dava@example.com",
            favorites = DummyRecipes.all.drop(3).take(3),
            visibleMyRecipes = myRecipes.filter { it.isPublic },
            publicCount = myRecipes.count { it.isPublic },
            privateCount = myRecipes.count { !it.isPublic },
            allTools = CookingTools.DEFAULTS + "Air fryer",
            ownedTools = owned,
            selectedTab = tab,
            showPublic = true,
            isGuest = false,
        )
    }

    fun guest() = AccountUiState(
        profile = UserProfile(name = "Guest", bio = "Sign in to save your profile, favorites and tools"),
        isGuest = true,
    )
}
