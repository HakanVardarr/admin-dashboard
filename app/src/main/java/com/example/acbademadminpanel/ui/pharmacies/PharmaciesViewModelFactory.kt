package com.example.acbademadminpanel.ui.pharmacies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.acbademadminpanel.data.repository.PharmacyRepository

class PharmaciesViewModelFactory(
    private val repository: PharmacyRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PharmaciesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PharmaciesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}