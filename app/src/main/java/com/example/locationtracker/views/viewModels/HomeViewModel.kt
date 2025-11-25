package com.example.locationtracker.views.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.locationtracker.views.Utils.RealMRepository
import com.example.locationtracker.views.models.LocationResultModel
import com.example.locationtracker.views.models.UserLocationsModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel: ViewModel() {
    private val userLocationsLiveData: MutableLiveData<UserLocationsModel> = MutableLiveData()
    private val repository = RealMRepository()

    fun getLocationsByUser(userId: String): MutableLiveData<UserLocationsModel> {
        val userLocationsModel = UserLocationsModel()

        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.getLocationsByUser(userId).collect {
                    withContext(Dispatchers.Main) {
                        userLocationsModel.locations = it
                        userLocationsLiveData.value = userLocationsModel
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    userLocationsModel.error = e.message
                    userLocationsLiveData.value = userLocationsModel
                }
            }
        }
        return userLocationsLiveData
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}