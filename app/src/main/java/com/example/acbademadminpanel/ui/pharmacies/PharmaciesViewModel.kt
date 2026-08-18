package com.example.acbademadminpanel.ui.pharmacies

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acbademadminpanel.data.mapping.DistrictMapper
import com.example.acbademadminpanel.data.model.MatchCandidate
import com.example.acbademadminpanel.data.model.UnmatchedPharmacy
import com.example.acbademadminpanel.data.repository.PharmacyRepository
import com.example.acbademadminpanel.util.PharmacyMatcher
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class PharmaciesViewModel(
    private val repository: PharmacyRepository
) : ViewModel() {

    private val _unmatchedPharmacies =
        MutableLiveData<UiState<List<UnmatchedPharmacy>>>()
    val unmatchedPharmacies: LiveData<UiState<List<UnmatchedPharmacy>>> = _unmatchedPharmacies

    private val _matchCandidates = MutableLiveData<UiState<List<MatchCandidate>>>()
    val matchCandidates: LiveData<UiState<List<MatchCandidate>>> = _matchCandidates

    private val _matchResult = MutableLiveData<UiState<Unit>>()
    val matchResult: LiveData<UiState<Unit>> = _matchResult

    init {
        loadUnmatchedPharmacies()
    }

    fun loadUnmatchedPharmacies() {
        _unmatchedPharmacies.value = UiState.Loading

        viewModelScope.launch {
            repository.getUnmatchedPharmacies()
                .onSuccess { list ->
                    _unmatchedPharmacies.value = UiState.Success(list)
                }
                .onFailure { error ->
                    _unmatchedPharmacies.value =
                        UiState.Error(error.message ?: "Bir hata oluştu")
                }
        }
    }

    fun findMatches(unmatched: UnmatchedPharmacy) {
        _matchCandidates.value = UiState.Loading

        viewModelScope.launch {
            val districtId = DistrictMapper.getDistrictIdFromAddress(unmatched.scrapedAddress)

            repository.getPharmacies(districtId = districtId)
                .onSuccess { pharmacies ->
                    val matches = PharmacyMatcher.findMatches(unmatched, pharmacies.pharmacies)
                    _matchCandidates.value = UiState.Success(matches)
                }
                .onFailure { error ->
                    _matchCandidates.value = UiState.Error(error.message ?: "Eşleştirme hatası")
                }
        }
    }

    fun confirmMatch(unmatchedId: Int, pharmacyId: Int) {
        _matchResult.value = UiState.Loading

        viewModelScope.launch {
            repository.matchPharmacy(unmatchedId, pharmacyId)
                .onSuccess {
                    _matchResult.value = UiState.Success(Unit)
                }
                .onFailure { error ->
                    _matchResult.value = UiState.Error(error.message ?: "Eşleştirme başarısız")
                }
        }
    }
}