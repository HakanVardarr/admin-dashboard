package com.example.acbademadminpanel.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.acbademadminpanel.data.repository.AdminRepository
import com.example.acbademadminpanel.ui.pharmacies.UiState
import kotlinx.coroutines.launch

class CreateAdminViewModel(
    private val repository: AdminRepository
) : ViewModel() {

    private val _createResult = MutableLiveData<UiState<Unit>>()
    val createResult: LiveData<UiState<Unit>> = _createResult

    fun createAdmin(email: String, password: String) {
        _createResult.value = UiState.Loading

        viewModelScope.launch {
            repository.createAdmin(email, password)
                .onSuccess { _createResult.value = UiState.Success(Unit) }
                .onFailure { error ->
                    _createResult.value = UiState.Error(error.message ?: "Admin oluşturulamadı")
                }
        }
    }
}

class CreateAdminViewModelFactory(
    private val repository: AdminRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreateAdminViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CreateAdminViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}