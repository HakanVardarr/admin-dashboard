package com.example.acbademadminpanel.data.model

data class MatchCandidate(
    val pharmacy: Pharmacy,
    val score: Int, // 0-100
    val fieldMatch: FieldMatch
)