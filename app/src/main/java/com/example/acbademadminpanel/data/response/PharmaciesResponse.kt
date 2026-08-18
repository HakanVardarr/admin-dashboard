package com.example.acbademadminpanel.data.response

import com.example.acbademadminpanel.data.model.Pharmacy
import com.google.gson.annotations.SerializedName

data class PharmaciesResponse(
    @SerializedName("Pharmacies")
    val pharmacies: List<Pharmacy>
)