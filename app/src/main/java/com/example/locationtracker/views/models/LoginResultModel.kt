package com.example.locationtracker.views.models

data class LoginResultModel(
    var success: Boolean = false,
    var message: String = "",
    var user: SignupModel? = null,
    var error: String? = null
)
