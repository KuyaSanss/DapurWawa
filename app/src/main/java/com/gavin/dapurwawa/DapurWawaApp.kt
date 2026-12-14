package com.gavin.dapurwawa

import android.app.Application
import android.content.Context
import com.gavin.dapurwawa.data.remote.MealDbApi
import com.gavin.dapurwawa.data.repository.AccountRepository
import com.gavin.dapurwawa.data.repository.AuthRepository
import com.gavin.dapurwawa.data.repository.RecipeRepository

class DapurWawaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(context: Context) {
    private val prefs = context.getSharedPreferences("dapur_wawa", Context.MODE_PRIVATE)
    val accountRepository = AccountRepository(prefs)
    val authRepository = AuthRepository(prefs, accountRepository)
    val recipeRepository = RecipeRepository(MealDbApi.create(), accountRepository)
}
