package com.example.userdirectory.data.repository

import com.example.userdirectory.domain.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    /** Stream: memancarkan nilai baru setiap kali cache berubah. */
    fun observeUsers(): Flow<List<User>?>

    /** One-shot: ambil data terbaru dari server. Melempar [DataException] jika gagal. */
    suspend fun refreshUsers()
}

/** Error milik aplikasi, agar ViewModel tidak perlu mengenal HttpException dari Retrofit. */
class DataException(message: String, cause: Throwable) : Exception(message, cause)
