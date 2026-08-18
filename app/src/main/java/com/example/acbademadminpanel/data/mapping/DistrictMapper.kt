package com.example.acbademadminpanel.data.mapping

object DistrictMapper {

    private val districtNameToId = mapOf(
        "çankaya" to 71,
        "sincan" to 87,
    )

    fun extractDistrictName(scrapedAddress: String): String? {
        val regex = Regex("İlçe:\\s*([\\p{L}\\s]+)", RegexOption.IGNORE_CASE)
        val match = regex.find(scrapedAddress) ?: return null
        return match.groupValues[1].trim()
    }

    fun getDistrictId(districtName: String): Int? {
        return districtNameToId[normalize(districtName)]
    }

    fun getDistrictIdFromAddress(scrapedAddress: String): Int? {
        val name = extractDistrictName(scrapedAddress) ?: return null
        return getDistrictId(name)
    }

    private fun normalize(text: String): String {
        return text.trim()
            .lowercase()
            .replace("ı", "i")
            .replace("İ", "i")
    }
}