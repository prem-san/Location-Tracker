package com.example.locationtracker.views.views.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.view.menu.MenuView.ItemView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.locationtracker.R
import com.example.locationtracker.views.Utils.ProjectUtils
import com.example.locationtracker.views.models.LocationModel
import com.example.locationtracker.views.models.LocationResultModel
import com.example.locationtracker.views.models.UserLocationsModel
import com.example.locationtracker.views.views.MainActivity
import com.example.locationtracker.views.views.adapters.LoginAdapter.ViewHolder
import com.example.locationtracker.views.views.fragments.LocationFragment

class AddressAdapter(val mContext: FragmentActivity): RecyclerView.Adapter<AddressAdapter.ViewHolder>() {

    private var mData: List<LocationModel> = emptyList()
     var projectUtils: ProjectUtils

    init {
        projectUtils = ProjectUtils(mContext)
    }

    fun getData(mData: List<LocationModel>){
        this.mData = mData
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressAdapter.ViewHolder {
        val view: View = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_address, parent, false)
        return AddressAdapter.ViewHolder(view)
    }

    override fun onBindViewHolder(holder: AddressAdapter.ViewHolder, position: Int) {
        val itemModel = mData[position]
        holder.txtName.text = itemModel.userId
        holder.txtAddress.text = itemModel.address
        holder.txtTime.text = projectUtils.formatTime(itemModel.timestamp)

        holder.itemView.setOnClickListener {
            println("latitude--->${itemModel.latitude}")
            println("longitude--->${itemModel.longitude}")
            (mContext as MainActivity).loadFragment(LocationFragment.newInstance(userName = itemModel.userId, latitude = itemModel.latitude,
                longitude = itemModel.longitude, address = itemModel.address))
        }
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        val txtName : TextView = itemView.findViewById(R.id.name)
        val txtAddress: TextView = itemView.findViewById(R.id.address)
        val txtTime: TextView = itemView.findViewById(R.id.time)
    }
}