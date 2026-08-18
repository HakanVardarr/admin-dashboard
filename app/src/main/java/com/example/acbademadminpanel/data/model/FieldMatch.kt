package com.example.acbademadminpanel.data.model

import com.example.acbademadminpanel.data.enum.FieldMatchLevel

data class FieldMatch(
    val nameLevel: FieldMatchLevel,
    val addressLevel: FieldMatchLevel,
    val phoneLevel: FieldMatchLevel
)