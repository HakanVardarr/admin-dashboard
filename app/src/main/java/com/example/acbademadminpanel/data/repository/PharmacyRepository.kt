package com.example.acbademadminpanel.data.repository

import com.example.acbademadminpanel.data.model.UnmatchedPharmacy
import com.example.acbademadminpanel.data.response.PharmaciesResponse

interface PharmacyRepository {
    suspend fun getUnmatchedPharmacies(): Result<List<UnmatchedPharmacy>>
    suspend fun getPharmacies(
        districtId: Int? = null,
        query: String? = null
    ): Result<PharmaciesResponse>

    suspend fun matchPharmacy(
        unmatchedId: Int,
        pharmacyId: Int
    ): Result<Unit>
}