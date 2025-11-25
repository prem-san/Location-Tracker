package com.example.locationtracker.views.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.locationtracker.views.Utils.RealMRepository
import com.example.locationtracker.views.models.EmailCheckModel
import com.example.locationtracker.views.models.SignupResultModel
import com.example.locationtracker.views.models.UserDataModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.Exception

class SignupViewModel: ViewModel() {
    private val signupResultLiveData: MutableLiveData<SignupResultModel> = MutableLiveData()
    private val emailCheckLiveData: MutableLiveData<EmailCheckModel> = MutableLiveData()
    private val repository = RealMRepository()

    fun checkEmailExists(email: String): MutableLiveData<EmailCheckModel> {
        val emailCheckModel = EmailCheckModel()
        viewModelScope.launch(Dispatchers.Default) {
            try {
                repository.checkEmailExists(email = email).collect {
                    withContext(Dispatchers.Main) {
                        emailCheckModel.emailExists = it
                        emailCheckModel.email = email
                        emailCheckLiveData.value = emailCheckModel
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    emailCheckModel.error = e.message
                    emailCheckLiveData.value = emailCheckModel
                }
            }
        }
        return emailCheckLiveData
    }

    fun signupUser(name: String, email: String, password: String): MutableLiveData<SignupResultModel> {
        val signupResultModel = SignupResultModel()
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val emailExists = repository.checkEmailExists(email).first()

                if (emailExists) {
                    withContext(Dispatchers.Main) {
                        signupResultModel.success = false
                        signupResultModel.message = "Email already exists"
                        signupResultLiveData.value = signupResultModel
                    }
                    return@launch
                }
                val success = repository.createUser(name = name, email = email, password = password)
                withContext(Dispatchers.Main) {
                    signupResultModel.success = success
                    signupResultModel.message =
                        if (success) "Signup successful" else "Signup failed"
                    signupResultLiveData.value = signupResultModel
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    signupResultModel.success = false
                    signupResultModel.error = e.message
                    signupResultLiveData.value = signupResultModel
                }
            }
        }
        return signupResultLiveData
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}
