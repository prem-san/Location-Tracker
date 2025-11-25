package com.example.locationtracker.views.models

data class UserLocationsModel(
    var locations: List<LocationModel> = emptyList(),
    var error: String? = null
)