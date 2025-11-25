package com.example.locationtracker.views.views.fragments

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.locationtracker.databinding.FragmentHomeBinding
import com.example.locationtracker.views.Utils.ProjectUtils
import com.example.locationtracker.views.models.LocationResultModel
import com.example.locationtracker.views.models.UserLocationsModel
import com.example.locationtracker.views.service.LocationService
import com.example.locationtracker.views.viewModels.HomeViewModel
import com.example.locationtracker.views.views.adapters.AddressAdapter

class HomeFragment : Fragment() {
    lateinit var homeBinding: FragmentHomeBinding
    lateinit var adapter: AddressAdapter
    lateinit var homeViewModel: HomeViewModel
    lateinit var fetchObserver: Observer<UserLocationsModel>
    lateinit var projectUtils: ProjectUtils
    private var username = ""

    companion object {
        fun newInstance(userName: String) = HomeFragment().apply {
            arguments = bundleOf("userName" to userName)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        homeBinding = FragmentHomeBinding.inflate(layoutInflater, container, false)
        return homeBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        arguments?.let {
            username = it.getString("userName").toString()
        }

        liveDataObserver()
        initialization()
        onClickListener()
        adapterSetup()
    }

    private fun initialization() {
        askIgnoreBatteryOptimizations()
        homeViewModel = HomeViewModel()
        projectUtils = ProjectUtils(requireContext())
        homeBinding.homeLayout.txtWelcome.text = "Hi $username"

        if (checkLocationPermission()) {
            startLocationService()
        } else {
            requestLocationPermission()
        }

        homeViewModel.getLocationsByUser(username).observe(viewLifecycleOwner, fetchObserver)
    }


    private fun liveDataObserver(){
        fetchObserver = Observer {
            if (it.error != null){
                projectUtils.showToast(mContext = requireContext(), it.error!!)
            } else {
                if (it.locations.isNotEmpty()) {
                    adapter.getData(mData = it.locations)
                } else {
                    projectUtils.showToast(mContext = requireContext(), "No locations found yet")
                }
            }
        }
    }

    private fun onClickListener(){
        homeBinding.homeLayout.logout.setOnClickListener {
            projectUtils.logoutDialog(mContext = requireActivity(), message = "Are you sure do you want to Logout?")
        }
    }
    private fun adapterSetup() {
        homeBinding.homeLayout.addressRV.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        adapter = AddressAdapter(mContext = requireActivity())
        homeBinding.homeLayout.addressRV.adapter = adapter
    }

    private fun checkLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        requestPermissions(permissions, 1001)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001 && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            startLocationService()
        } else {
            projectUtils.showToast(requireContext(), "Location permission denied")
        }
    }

    private fun startLocationService() {
        try {
            val sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            val savedUserId = sharedPref.getString("current_user_id", "")

            if (savedUserId.isNullOrEmpty()) {
                projectUtils.showToast(requireContext(), "User not set up properly")
                return
            }

            val intent = Intent(requireContext(), LocationService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                requireContext().startForegroundService(intent)
            } else {
                requireContext().startService(intent)
            }
            projectUtils.showToast(requireContext(), "Location tracking started")

        } catch (e: Exception) {
            e.printStackTrace()
            projectUtils.showToast(requireContext(), "Failed to start service: ${e.message}")
        }
    }
    private fun askIgnoreBatteryOptimizations() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = requireContext().getSystemService(PowerManager::class.java)
            if (!pm.isIgnoringBatteryOptimizations(requireContext().packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                intent.data = Uri.parse("package:${requireContext().packageName}")
                startActivity(intent)
            }
        }
    }

}