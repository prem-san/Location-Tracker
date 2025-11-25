package com.example.locationtracker.views.models

data class EmailCheckModel(
    var emailExists: Boolean = false,
    var email: String = "",
    var error: String? = null
)
