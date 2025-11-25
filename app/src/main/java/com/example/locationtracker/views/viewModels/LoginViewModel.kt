package com.example.locationtracker.views.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.locationtracker.views.Utils.RealMRepository
import com.example.locationtracker.views.models.LoginResultModel
import com.example.locationtracker.views.models.UserListModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.Exception

class LoginViewModel: ViewModel() {
    private val loginLiveData: MutableLiveData<LoginResultModel> = MutableLiveData()
    private val userLiveData: MutableLiveData<UserListModel> = MutableLiveData()
    private val repository = RealMRepository()

    fun authenticate(email: String, password: String): MutableLiveData<LoginResultModel>{
        val loginResultModel = LoginResultModel()
        viewModelScope.launch(Dispatchers.Default) {
            try {
                repository.getUserByEmail(email = email).collect {
                    withContext(Dispatchers.Main) {
                        if (it == null) {
                            loginResultModel.success = false
                            loginResultModel.message = "User not found"
                        } else if (it.password != password) {
                            loginResultModel.success = false
                            loginResultModel.message = "Invalid Password"
                        } else {
                            loginResultModel.success = true
                            loginResultModel.message = "Login Successful"
                            loginResultModel.user = it
                        }
                        loginLiveData.value = loginResultModel
                    }
                }

            }catch (e: Exception){
                withContext(Dispatchers.Main) {
                    loginResultModel.success = false
                    loginResultModel.error = e.message
                    loginLiveData.value = loginResultModel
                }
            }
        }
        return loginLiveData
    }

    fun getAllUsers(): MutableLiveData<UserListModel> {
        val usersModel = UserListModel()

        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.getAllUsers().collect {
                    withContext(Dispatchers.Main) {
                        usersModel.users = it
                        userLiveData.value = usersModel
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    usersModel.error = e.message
                    userLiveData.value = usersModel
                }
            }
        }
        return userLiveData
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}