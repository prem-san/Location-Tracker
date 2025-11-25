package com.example.locationtracker.views.Utils

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.text.TextUtils
import android.util.Patterns
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import com.example.locationtracker.views.service.LocationService
import com.example.locationtracker.views.views.MainActivity
import com.example.locationtracker.views.views.fragments.LoginFragment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProjectUtils(mContext: Context) {

    fun showToast(mContext: Context,toast: String){
        Toast.makeText(mContext, toast, Toast.LENGTH_SHORT).show()
    }

     fun emailValidation(email: String): Boolean {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd-MMMM-yyyy, hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun logoutDialog(mContext: FragmentActivity ,message: String){
        val builder = AlertDialog.Builder(mContext)
        builder.setTitle("Alert")
        builder.setMessage(message)
        builder.setPositiveButton("Yes") { dialog, _ ->
            val intent = Intent(mContext, LocationService::class.java)
            mContext.stopService(intent)

            val sharedPref = mContext.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            sharedPref.edit().clear().apply()

            (mContext as MainActivity).loadFragment(LoginFragment(), addToBackStack = false)
        }
        builder.setNegativeButton("No"){ dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }
}