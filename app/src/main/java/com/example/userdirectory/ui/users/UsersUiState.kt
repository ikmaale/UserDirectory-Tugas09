package com.example.userdirectory.ui.users

import com.example.userdirectory.domain.User

sealed interface UsersContent {
    data object Loading : UsersContent
    data class Error(val message: String) : UsersContent
    data object Empty : UsersContent
    data class Success(val users: List<User>) : UsersContent
}

data class UsersUiState(
    val content: UsersContent = UsersContent.Loading,
    val companies: List<String> = emptyList(),
    val selectedCompany: String? = null,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
)
