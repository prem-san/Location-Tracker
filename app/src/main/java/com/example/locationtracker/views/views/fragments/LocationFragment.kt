package com.example.locationtracker.views.views.fragments

import android.animation.ValueAnimator
import android.app.Dialog
import android.graphics.Color
import android.location.Address
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.example.locationtracker.R
import com.example.locationtracker.databinding.FragmentLocationBinding
import com.example.locationtracker.views.Utils.ProjectUtils
import com.example.locationtracker.views.models.LocationModel
import com.example.locationtracker.views.models.UserLocationsModel
import com.example.locationtracker.views.viewModels.HomeViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LocationFragment : Fragment(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    private var mGoolgeMap: GoogleMap? = null
    private lateinit var binding: FragmentLocationBinding
    private lateinit var homeViewModel: HomeViewModel
    private var locationHistory: List<LocationModel> = emptyList()
    lateinit var observer: Observer<UserLocationsModel>
    lateinit var projectUtils: ProjectUtils
    private var userName = ""
    private var latitude = 0.0
    private var longitude = 0.0
    private var address = ""

    companion object {
        fun newInstance(userName: String, latitude: Double, longitude: Double, address: String) =
            LocationFragment().apply {
                arguments = bundleOf(
                    "userName" to userName,
                    "latitude" to latitude,
                    "longitude" to longitude,
                    "address" to address
                )
            }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        homeViewModel = HomeViewModel()
        arguments.let {
            userName = it!!.getString("userName").toString()
            latitude = it.getDouble("latitude")
            longitude = it.getDouble("longitude")
            address = it.getString("address").toString()
        }
        val mapFragment = childFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        liveDataObserver()
        initialization()
        onClickListener()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mGoolgeMap = googleMap
        addMarker()
        mGoolgeMap?.setOnMarkerClickListener(this)
        val location = LatLng(latitude, longitude)
        mGoolgeMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
    }

    private fun liveDataObserver(){
        observer = Observer{
            if (it.locations.isNotEmpty()){
                locationHistory = it.locations
            }else{
               projectUtils.showToast(mContext = requireContext(), toast = it.error!!)
            }
        }
    }

    private fun initialization(){
        homeViewModel = HomeViewModel()
        projectUtils = ProjectUtils(mContext = requireContext())
        homeViewModel.getLocationsByUser(userId = userName).observe(requireActivity(),observer)
    }

    private fun onClickListener(){
        binding.playbackButton.setOnClickListener {
            if (locationHistory.isNotEmpty()) {
                animateMovement(locationHistory)
            } else {
                println("nomMovementHistoryFound--->")
            }
        }
    }

    private fun addMarker() {
        val location = LatLng(latitude, longitude)
        mGoolgeMap?.addMarker(
            MarkerOptions()
                .position(location)
                .title(userName)
                .snippet(address)
        )
    }

    override fun onMarkerClick(marker: Marker): Boolean {
        customDialog()
        return true
    }

    private fun customDialog() {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.location_dialog)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.findViewById<TextView>(R.id.name).text = userName
        dialog.findViewById<TextView>(R.id.address).text = address
        dialog.findViewById<ImageView>(R.id.cancelBtn).setOnClickListener { dialog.dismiss() }

        dialog.show()
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun animateMovement(history: List<LocationModel>) {
        if (history.size < 2) return

        val path = history.map { LatLng(it.latitude, it.longitude) }

        mGoolgeMap?.addPolyline(
            PolylineOptions().addAll(path).width(10f).color(Color.BLUE)
        )

        var marker = mGoolgeMap?.addMarker(
            MarkerOptions().position(path.first())
        )

        lifecycleScope.launch {
            for (i in 1 until path.size) {
                val start = path[i - 1]
                val end = path[i]
                val animator = ValueAnimator.ofFloat(0f, 1f)
                animator.duration = 1000

                animator.addUpdateListener { valueAnimator ->
                    val v = valueAnimator.animatedValue as Float
                    val lat = (1 - v) * start.latitude + v * end.latitude
                    val lng = (1 - v) * start.longitude + v * end.longitude
                    val newPos = LatLng(lat, lng)

                    marker?.position = newPos
                    mGoolgeMap?.animateCamera(CameraUpdateFactory.newLatLng(newPos))
                }

                animator.start()
                delay(1000)
            }
        }
    }
}
