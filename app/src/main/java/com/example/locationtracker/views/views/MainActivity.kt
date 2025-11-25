package com.example.locationtracker.views.views

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.locationtracker.databinding.ActivityMainBinding
import com.example.locationtracker.views.views.fragments.HomeFragment
import com.example.locationtracker.views.views.fragments.LoginFragment

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    lateinit var loginFragment: LoginFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
       binding = ActivityMainBinding.inflate(layoutInflater)
       setContentView(binding.root)
        initialization()
    }

    private fun initialization(){
        loginFragment = LoginFragment()
        val sharedPref = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getString("current_user_id", "")
        if (userId.isNullOrEmpty()) {
            loadFragment(loginFragment, false)
        } else {
            loadFragment(HomeFragment.newInstance(userName = userId), false)
        }
    }

    fun loadFragment(fragment: Fragment, addToBackStack: Boolean = true) {
        val fm = supportFragmentManager
        val fragmentTransaction = fm.beginTransaction()
        fragmentTransaction.replace(binding.mainFL.id, fragment)
        if (addToBackStack) {
            fragmentTransaction.addToBackStack(fragment.javaClass.name)
        }
        fragmentTransaction.commit()
    }
}
