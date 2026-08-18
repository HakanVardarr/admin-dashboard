package com.example.acbademadminpanel.util

import com.example.acbademadminpanel.data.enum.FieldMatchLevel
import com.example.acbademadminpanel.data.model.FieldMatch
import com.example.acbademadminpanel.data.model.MatchCandidate
import com.example.acbademadminpanel.data.model.Pharmacy
import com.example.acbademadminpanel.data.model.UnmatchedPharmacy

object PharmacyMatcher {

    private const val NAME_WEIGHT = 0.5
    private const val ADDRESS_WEIGHT = 0.3
    private const val PHONE_WEIGHT = 0.2

    fun findMatches(
        target: UnmatchedPharmacy,
        candidates: List<Pharmacy>
    ): List<MatchCandidate> {
        return candidates
            .map { candidate ->
                val nameScore = StringSimilarity.similarity(target.scrapedName, candidate.name)
                val addressScore = StringSimilarity.similarity(target.scrapedAddress, candidate.address)
                val phoneScore = PhoneUtils.similarity(target.scrapedPhoneNumber, candidate.phoneNumber)

                val composite = (nameScore * NAME_WEIGHT) +
                        (addressScore * ADDRESS_WEIGHT) +
                        (phoneScore * PHONE_WEIGHT)

                val fieldMatch = FieldMatch(
                    nameLevel = levelFor(nameScore),
                    addressLevel = levelFor(addressScore),
                    phoneLevel = levelFor(phoneScore)
                )

                MatchCandidate(candidate, (composite * 100).toInt(), fieldMatch)
            }
            .sortedByDescending { it.score }
    }

    private fun levelFor(score: Double): FieldMatchLevel = when {
        score >= 0.8 -> FieldMatchLevel.STRONG
        score >= 0.4 -> FieldMatchLevel.PARTIAL
        else -> FieldMatchLevel.WEAK
    }
}