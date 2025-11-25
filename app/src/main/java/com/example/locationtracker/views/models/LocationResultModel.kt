package com.example.locationtracker.views.models

data class LocationResultModel(
    var success: Boolean = false,
    var message: String = "",
    var error: String? = null
)