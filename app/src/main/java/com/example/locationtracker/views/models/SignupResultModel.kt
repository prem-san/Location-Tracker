package com.example.locationtracker.views.models

data class SignupResultModel(
    var success: Boolean = false,
    var message: String = "",
    var error: String? = null
)
