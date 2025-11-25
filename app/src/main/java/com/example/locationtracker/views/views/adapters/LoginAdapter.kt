package com.example.locationtracker.views.views.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView.OnItemClickListener
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.locationtracker.R
import com.example.locationtracker.views.models.SignupModel

class LoginAdapter(mContext: Context):RecyclerView.Adapter<LoginAdapter.ViewHolder>()  {

    private var mData: List<SignupModel> =  emptyList()
    lateinit var onItemClickListener: OnItemClickListener

    fun getData(mData: List<SignupModel>){
        this.mData = mData
        notifyDataSetChanged()
    }

    fun onItemClickListener(onItemClickListener:OnItemClickListener){
        this.onItemClickListener=onItemClickListener
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoginAdapter.ViewHolder {
        val view: View = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_login, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: LoginAdapter.ViewHolder, position: Int) {
        val itemModel = mData[position]
        holder.txtUserName.text = itemModel.name
        holder.txtEmail.text = itemModel.email
        holder.itemView.setOnClickListener {
            onItemClickListener.onUserItemClick(userName = itemModel.name, email = itemModel.email, password = itemModel.password)
        }
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var txtInitial: TextView
        var txtUserName: TextView
        var txtEmail: TextView

        init {
            txtInitial = itemView.findViewById(R.id.initial)
            txtUserName = itemView.findViewById(R.id.userName)
            txtEmail = itemView.findViewById(R.id.email)
        }
    }

    interface OnItemClickListener{
        fun onUserItemClick(userName: String, email: String, password: String)
    }
}