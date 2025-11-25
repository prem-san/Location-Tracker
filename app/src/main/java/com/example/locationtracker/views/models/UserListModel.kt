package com.example.locationtracker.views.models

data class UserListModel(
    var users: List<SignupModel> = emptyList(),
    var error: String? = null
)
