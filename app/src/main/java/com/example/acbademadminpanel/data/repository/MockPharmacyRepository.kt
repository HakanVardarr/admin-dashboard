package com.example.acbademadminpanel.data.repository

import android.content.Context
import com.example.acbademadminpanel.data.model.Pharmacy
import com.example.acbademadminpanel.data.model.UnmatchedPharmacy
import com.example.acbademadminpanel.data.response.PharmaciesResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.time.Duration.Companion.milliseconds

class MockPharmacyRepository(
    private val context: Context
) : PharmacyRepository {

    private var cachedPharmacies: List<Pharmacy>? = null

    override suspend fun getUnmatchedPharmacies(): Result<List<UnmatchedPharmacy>> {
        delay(600.milliseconds)

        val mockData = listOf(
            UnmatchedPharmacy(
                id = 1,
                scrapedName = "Ayfer Muratlı Eczanesi",
                scrapedAddress = "Simon Bolivar Caddesi, No:18/D Çankaya / Ankara - İlçe: Çankaya",
                scrapedPhoneNumber = "0(312)438-81-14",
                sourceInsurance = null,
                isResolved = false,
                matchedPharmacyId = null,
                createdAt = "2026-08-12T06:17:09.423Z",
                updatedAt = null,
                dataSource = "NosyAPI (Nöbetçi)"
            ),
            UnmatchedPharmacy(
                id = 2,
                scrapedName = "Kardeş Eczanesi",
                scrapedAddress = "Osmanlı Mahallesi, Metropol Sokak, No:46/4 12. Caddesi Sincan / Ankara - İlçe: Sincan",
                scrapedPhoneNumber = "0(312)264-62-63",
                sourceInsurance = null,
                isResolved = false,
                matchedPharmacyId = null,
                createdAt = "2026-08-12T06:17:10.034Z",
                updatedAt = null,
                dataSource = "NosyAPI (Nöbetçi)"
            )
        )

        return Result.success(mockData)
    }

    override suspend fun getPharmacies(
        districtId: Int?,
        query: String?
    ): Result<PharmaciesResponse> = withContext(Dispatchers.IO){
        delay(400.milliseconds)

        return@withContext try {
            val all = cachedPharmacies ?: loadFromAssets().also { cachedPharmacies = it }

            var filtered = all

            if (districtId != null) {
                filtered = filtered.filter { it.districtId == districtId }
            }

            if (!query.isNullOrBlank()) {
                filtered = filtered.filter {
                    it.name.contains(query, ignoreCase = true) ||
                            it.address.contains(query, ignoreCase = true)
                }
            }

            Result.success(PharmaciesResponse(filtered))
        } catch (e: Exception) {
            Result.failure(e)
        }

    }

    override suspend fun matchPharmacy(
        unmatchedId: Int,
        pharmacyId: Int
    ): Result<Unit> {
        delay(500.milliseconds)
        return Result.success(Unit)
    }

    private fun loadFromAssets(): List<Pharmacy> {
        val json = context.assets.open("mock/pharmacies.json").use { stream ->
            BufferedReader(InputStreamReader(stream)).readText()
        }
        val response = Gson().fromJson(json, PharmaciesResponse::class.java)
        return response.pharmacies
    }
}