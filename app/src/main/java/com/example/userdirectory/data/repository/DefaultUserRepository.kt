package com.example.userdirectory.data.repository

import com.example.userdirectory.data.local.UserLocalDataSource
import com.example.userdirectory.data.remote.UserRemoteDataSource
import com.example.userdirectory.domain.User
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

class DefaultUserRepository(
    private val remote: UserRemoteDataSource,
    private val local: UserLocalDataSource,
) : UserRepository {

    override fun observeUsers(): Flow<List<User>?> = local.observe()

    override suspend fun refreshUsers() {
        try {
            local.save(remote.fetchUsers())
        } catch (e: CancellationException) {
            throw e // pembatalan coroutine bukan error, jangan ditelan
        } catch (e: IOException) {
            throw DataException("Tidak dapat terhubung. Periksa koneksi internet.", e)
        } catch (e: HttpException) {
            throw DataException("Server bermasalah (HTTP ${e.code()}).", e)
        } catch (e: Exception) {
            throw DataException("Terjadi kesalahan saat memuat data.", e)
        }
    }
}
