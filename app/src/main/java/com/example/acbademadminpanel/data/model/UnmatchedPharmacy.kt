package com.example.acbademadminpanel.data.model

import com.google.gson.annotations.SerializedName

data class UnmatchedPharmacy(
    @SerializedName("Id")
    val id: Int,
    @SerializedName("ScrapedName")
    val scrapedName: String,
    @SerializedName("ScrapedAddress")
    val scrapedAddress: String,
    @SerializedName("ScrapedPhoneNumber")
    val scrapedPhoneNumber: String,
    @SerializedName("SourceInsurance")
    val sourceInsurance: String?,
    @SerializedName("IsResolved")
    val isResolved: Boolean,
    @SerializedName("MatchedPharmacyId")
    val matchedPharmacyId: Int?,
    @SerializedName("CreatedAt")
    val createdAt: String,
    @SerializedName("UpdatedAt")
    val updatedAt: String?,
    @SerializedName("DataSource")
    val dataSource: String
)