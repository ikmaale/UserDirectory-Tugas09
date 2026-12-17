package com.example.userdirectory

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.userdirectory.data.local.InMemoryUserDataSource
import com.example.userdirectory.data.remote.RetrofitUserDataSource
import com.example.userdirectory.data.remote.UserApi
import com.example.userdirectory.data.repository.DefaultUserRepository
import com.example.userdirectory.ui.users.UsersViewModel
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Tempat merakit dependency (manual dependency injection). */
object AppContainer {
    private val api: UserApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UserApi::class.java)
    }

    private val repository by lazy {
        DefaultUserRepository(RetrofitUserDataSource(api), InMemoryUserDataSource())
    }

    val viewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer { UsersViewModel(repository) }
    }
}
