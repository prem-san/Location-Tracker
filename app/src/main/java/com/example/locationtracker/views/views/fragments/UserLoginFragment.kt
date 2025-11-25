package com.example.locationtracker.views.views.fragments

import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import androidx.lifecycle.Observer
import com.example.locationtracker.R
import com.example.locationtracker.databinding.FragmentLoginBinding
import com.example.locationtracker.databinding.FragmentUserLoginBinding
import com.example.locationtracker.views.Utils.ProjectUtils
import com.example.locationtracker.views.models.LoginResultModel
import com.example.locationtracker.views.viewModels.LoginViewModel
import com.example.locationtracker.views.views.MainActivity

class UserLoginFragment : Fragment() {
    lateinit var userLoginBinding: FragmentUserLoginBinding
    private var isPasswordVisible = true
    lateinit var loginViewModel: LoginViewModel
    lateinit var observer: Observer<LoginResultModel>
    lateinit var projectUtils: ProjectUtils
    lateinit var signupFragment: SignupFragment

    companion object {
        fun newInstance() = LoginFragment()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        userLoginBinding = FragmentUserLoginBinding.inflate(layoutInflater, container, false)
        return userLoginBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initialization()
        liveDataObserver()
        onClickListener()
    }

    private fun initialization(){
        loginViewModel = LoginViewModel()
        signupFragment = SignupFragment()
        projectUtils = ProjectUtils(mContext = requireContext())
        setTextColor()
    }

    private fun liveDataObserver(){
        observer = Observer {
            if (it.success){
                projectUtils .showToast(mContext = requireContext(), toast = it.message)
                val sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                sharedPref.edit().putString("current_user_id", it.user!!.name).apply()
                (requireActivity() as MainActivity).loadFragment(HomeFragment.newInstance(userName = it.user!!.name), false)

            }else{
                projectUtils .showToast(mContext = requireContext(), toast = it.message)
            }
        }
    }

    private fun onClickListener(){
        userLoginBinding.userLoginLayout.passVisibilityView.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            togglePasswordVisibility(userLoginBinding.userLoginLayout.passwordEdt,userLoginBinding.userLoginLayout.passVisibilityView,
                isPasswordVisible)
        }
        userLoginBinding.userLoginLayout.loginBtn.setOnClickListener {
            val email = userLoginBinding.userLoginLayout.emailEdt.text.toString()
            val password = userLoginBinding.userLoginLayout.passwordEdt.text.toString()
            if (loginValidation()) {
                loginViewModel.authenticate(email = email, password = password)
                    .observe(requireActivity(), observer)
            }
        }
        userLoginBinding.userLoginLayout.txtSignupAcc.setOnClickListener {
            (requireActivity() as MainActivity).loadFragment(fragment = signupFragment)
        }
    }

    private fun loginValidation(): Boolean{
        if (userLoginBinding.userLoginLayout.emailEdt.text.toString().isEmpty()){
            projectUtils.showToast(mContext = requireContext(), toast = "Please Enter Your Email")
            return false
        }else if(userLoginBinding.userLoginLayout.passwordEdt.text.toString().isEmpty()){
            projectUtils.showToast(mContext = requireContext(), toast = "Please Enter Your Password")
            return false
        }else if(userLoginBinding.userLoginLayout.emailEdt.text.toString().isNotEmpty()
            && !projectUtils.emailValidation(userLoginBinding.userLoginLayout.emailEdt.text.toString())) {
            projectUtils.showToast(mContext = requireContext(), toast = "Please Enter Valid Email Id")
            return false
        }
        return true
    }

    private fun setTextColor() {
        val fullText = "Don’t have an account? Sign up now"
        val highlightText = "Sign up"

        val spannable = SpannableString(fullText)

        val startIndex = fullText.indexOf(highlightText)

        if (startIndex == -1) {
            userLoginBinding.userLoginLayout.txtSignupAcc.text = fullText
            return
        }

        val endIndex = startIndex + highlightText.length

        spannable.setSpan(
            ForegroundColorSpan(requireContext().getColor(R.color.purple)),
            startIndex,
            endIndex,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        spannable.setSpan(
            UnderlineSpan(),
            startIndex,
            endIndex,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        userLoginBinding.userLoginLayout.txtSignupAcc.text = spannable
    }


    private fun togglePasswordVisibility(editText: EditText, icon: ImageView, visible: Boolean) {
        if (visible) {
            editText.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            icon.setImageResource(R.drawable.baseline_visibility_24)
        } else {
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            icon.setImageResource(R.drawable.baseline_visibility_off_24)
        }
        editText.setSelection(editText.text.length)
    }
}