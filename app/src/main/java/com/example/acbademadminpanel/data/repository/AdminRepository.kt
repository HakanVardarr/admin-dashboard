package com.example.acbademadminpanel.data.repository

interface AdminRepository {
    suspend fun createAdmin(email: String, password: String): Result<Unit>
}