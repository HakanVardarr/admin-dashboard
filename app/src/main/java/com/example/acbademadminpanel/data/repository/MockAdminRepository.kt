package com.example.acbademadminpanel.data.repository

import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class MockAdminRepository : AdminRepository {

    override suspend fun createAdmin(email: String, password: String): Result<Unit> {
        delay(600.milliseconds)
        return Result.success(Unit)
    }
}