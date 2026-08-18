package com.example.acbademadminpanel.data.model

import com.google.gson.annotations.SerializedName


data class Pharmacy(
    @SerializedName("Id")
    val id: Int,
    @SerializedName("Name")
    val name: String,
    @SerializedName("Address")
    val address: String,
    @SerializedName("PhoneNumber")
    val phoneNumber: String,
    @SerializedName("Latitude")
    val latitude: Double,
    @SerializedName("Longitude")
    val longitude: Double,
    @SerializedName("DistrictId")
    val districtId: Int,
    @SerializedName("SupportedInsurances")
    val supportedInsurances: String?,
    @SerializedName("CreatedAt")
    val createdAt: String,
    @SerializedName("UpdatedAt")
    val updatedAt: String?,
    @SerializedName("IsOnDuty")
    val isOnDuty: Boolean
)