package com.example.locationtracker.views.views.fragments

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.locationtracker.databinding.FragmentLoginBinding
import com.example.locationtracker.views.Utils.ProjectUtils
import com.example.locationtracker.views.models.LoginResultModel
import com.example.locationtracker.views.models.UserListModel
import com.example.locationtracker.views.viewModels.LoginViewModel
import com.example.locationtracker.views.views.MainActivity
import com.example.locationtracker.views.views.adapters.LoginAdapter

class LoginFragment : Fragment(), LoginAdapter.OnItemClickListener {

    lateinit var loginBinding: FragmentLoginBinding
    lateinit var signupFragment: SignupFragment
    lateinit var loginFragment: UserLoginFragment
    lateinit var adapter: LoginAdapter
    lateinit var loginViewModel: LoginViewModel
    lateinit var observer: Observer<UserListModel>
    lateinit var projectUtils: ProjectUtils
    lateinit var homeFragment: HomeFragment
    lateinit var loginObserver: Observer<LoginResultModel>

    companion object {
        fun newInstance() = LoginFragment()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        loginBinding = FragmentLoginBinding.inflate(layoutInflater, container, false)
        return loginBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        liveDataObserver()
        adapterSetup()
        initialization()
        onClickListener()
    }

    private fun liveDataObserver(){
        observer = Observer {
            if (it.error == null){
                if (it.users.isNotEmpty()){
                    loginBinding.loginLayout.loginLayout.visibility = View.VISIBLE
                    loginBinding.loginLayout.signupLayout.visibility = View.GONE
                    val distinctUser = it.users.distinctBy { it.email }.take(5)
                    adapter.getData(mData = distinctUser)
                }else{
                    loginBinding.loginLayout.loginLayout.visibility = View.GONE
                    loginBinding.loginLayout.signupLayout.visibility = View.VISIBLE
                }
            }else{
                projectUtils.showToast(mContext = requireContext(), toast = it.error!!)
            }
        }

        loginObserver = Observer{
            if (it.success){
                val sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                sharedPref.edit().putString("current_user_id", it.user!!.name).apply()

                (requireActivity() as MainActivity).loadFragment(HomeFragment.newInstance(userName = it.user!!.name), addToBackStack = false)
            }else{
                projectUtils.showToast(mContext = requireContext(), toast = it.error!!)
            }
            loginBinding.loginLayout.progressBar.visibility = View.GONE
        }
    }

    private fun initialization(){
        loginFragment = UserLoginFragment()
        signupFragment = SignupFragment()
        homeFragment = HomeFragment()
        loginViewModel = LoginViewModel()
        projectUtils = ProjectUtils(mContext = requireContext())
        loginViewModel.getAllUsers().observe(requireActivity(), observer)
    }

    private fun onClickListener(){
        loginBinding.loginLayout.loginBtn.setOnClickListener {
            (requireActivity() as MainActivity).loadFragment(fragment = loginFragment)
        }

        loginBinding.loginLayout.signupBtn.setOnClickListener {
            (requireActivity() as MainActivity).loadFragment(fragment = signupFragment)
        }

        loginBinding.loginLayout.txtUseAnotherAccount.setOnClickListener {
            val sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            sharedPref.edit().clear().apply()
            (requireActivity() as MainActivity).loadFragment(fragment = signupFragment)
        }

    }

    private fun adapterSetup(){
        loginBinding.loginLayout.userNameRecyclerView.layoutManager = LinearLayoutManager(requireContext(),
            LinearLayoutManager.VERTICAL, false)
        adapter = LoginAdapter(mContext = requireContext())
        adapter.onItemClickListener(this)
        loginBinding.loginLayout.userNameRecyclerView.adapter = adapter
    }

    override fun onUserItemClick(userName: String, email: String, password: String) {
        loginBinding.loginLayout.progressBar.visibility = View.VISIBLE
        loginViewModel.authenticate(email = email, password = password).observe(requireActivity(),loginObserver)
    }

}