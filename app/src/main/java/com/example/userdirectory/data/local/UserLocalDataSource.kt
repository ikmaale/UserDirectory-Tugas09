package com.example.userdirectory.data.local

import com.example.userdirectory.domain.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface UserLocalDataSource {
    /** null = belum pernah berhasil memuat data; list kosong = berhasil tapi datanya kosong. */
    fun observe(): Flow<List<User>?>
    fun save(users: List<User>)
}

/** Cache di memori. Hilang jika proses aplikasi dimatikan. */
class InMemoryUserDataSource : UserLocalDataSource {
    private val cache = MutableStateFlow<List<User>?>(null)

    override fun observe(): Flow<List<User>?> = cache.asStateFlow()

    override fun save(users: List<User>) {
        cache.value = users
    }
}
