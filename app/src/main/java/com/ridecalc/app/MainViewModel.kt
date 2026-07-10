package com.ridecalc.app

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    val minPerKm = MutableLiveData<Float>()
    val costPerKm = MutableLiveData<Float>()
    val costPerMin = MutableLiveData<Float>()
    val fixedCost = MutableLiveData<Float>()
    val overlayEnabled = MutableLiveData<Boolean>()
    val showOverDiDi = MutableLiveData<Boolean>()

    fun observeRepository(repository: RideCalcRepository) {
        minPerKm.value = repository.minPerKm.value
        costPerKm.value = repository.costPerKm.value
        costPerMin.value = repository.costPerMin.value
        fixedCost.value = repository.fixedCost.value
        overlayEnabled.value = repository.overlayEnabled.value
        showOverDiDi.value = repository.showOverDiDi.value

        repository.minPerKm.asStateFlow().onEach { minPerKm.value = it }.launchIn(viewModelScope)
        repository.costPerKm.asStateFlow().onEach { costPerKm.value = it }.launchIn(viewModelScope)
        repository.costPerMin.asStateFlow().onEach { costPerMin.value = it }.launchIn(viewModelScope)
        repository.fixedCost.asStateFlow().onEach { fixedCost.value = it }.launchIn(viewModelScope)
        repository.overlayEnabled.asStateFlow().onEach { overlayEnabled.value = it }.launchIn(viewModelScope)
        repository.showOverDiDi.asStateFlow().onEach { showOverDiDi.value = it }.launchIn(viewModelScope)
    }
}