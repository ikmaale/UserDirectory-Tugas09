package com.example.userdirectory.data.remote

import com.example.userdirectory.domain.User

interface UserRemoteDataSource {
    suspend fun fetchUsers(): List<User>
}

class RetrofitUserDataSource(private val api: UserApi) : UserRemoteDataSource {
    override suspend fun fetchUsers(): List<User> = api.getUsers().map { it.toDomain() }
}
