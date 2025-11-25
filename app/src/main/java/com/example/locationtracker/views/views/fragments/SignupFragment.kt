package com.example.locationtracker.views.views.fragments

import android.content.Context
import android.database.Observable
import android.opengl.Visibility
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
import com.example.locationtracker.databinding.FragmentSignupBinding
import com.example.locationtracker.views.views.MainActivity
import com.example.locationtracker.views.Utils.ProjectUtils
import com.example.locationtracker.views.models.EmailCheckModel
import com.example.locationtracker.views.models.SignupResultModel
import com.example.locationtracker.views.viewModels.LoginViewModel
import com.example.locationtracker.views.viewModels.SignupViewModel


class SignupFragment : Fragment() {

    lateinit var signupBinding: FragmentSignupBinding
    lateinit var loginFragment: UserLoginFragment
    private var isPasswordVisible = true
    private var isConfirmPasswordVisible = true
    lateinit var projectUtils: ProjectUtils
    lateinit var signupViewModel: SignupViewModel
    lateinit var observer: Observer<SignupResultModel>
    lateinit var emailObserver: Observer<EmailCheckModel>

    companion object {
        fun newInstance() = SignupFragment()
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        signupBinding = FragmentSignupBinding.inflate(layoutInflater, container,false)
        return signupBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initialization()
        liveDataObserver()
        setOnClickListener()
    }

    private fun initialization(){
        loginFragment = UserLoginFragment()
        signupViewModel = SignupViewModel()
        projectUtils = ProjectUtils(mContext = requireContext())
        setTextColor()
    }

    private fun liveDataObserver(){
        observer = Observer {
            if (it.success){
                projectUtils.showToast(mContext = requireContext(), toast = it.message)
                val name = signupBinding.signupLayout.nameEdt.text.toString().trim()
                val sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                sharedPref.edit().putString("current_user_id", name).apply()
                println("name--->$name")
                (requireActivity() as MainActivity).loadFragment(HomeFragment.newInstance(userName = name), addToBackStack = false)
            }else{
                projectUtils.showToast(mContext = requireContext(), toast = it.message)
            }
            signupBinding.signupLayout.progressBar.visibility = View.GONE
        }

        emailObserver = Observer {
            if (it.emailExists){
                projectUtils.showToast(mContext = requireContext(), toast = "${it.email} is already exist" )
            }else{
                val name = signupBinding.signupLayout.nameEdt.text.toString()
                val email = signupBinding.signupLayout.emailEdt.text.toString()
                val password = signupBinding.signupLayout.passwordEdt.text.toString()
                signupViewModel.signupUser(name = name, email = email, password = password).observe(requireActivity(),observer)
            }
        }
    }

    private fun setOnClickListener(){
        signupBinding.signupLayout.txtLoginAcc.setOnClickListener{
            (requireActivity() as MainActivity).loadFragment(fragment = loginFragment)
        }
        signupBinding.signupLayout.passVisibilityView.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            togglePasswordVisibility(editText = signupBinding.signupLayout.passwordEdt, icon = signupBinding.signupLayout.passVisibilityView,
                visible = isPasswordVisible)
        }
        signupBinding.signupLayout.confirmPassEdt.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            togglePasswordVisibility(editText = signupBinding.signupLayout.confirmPassEdt, icon = signupBinding.signupLayout.confirmPassVisibilityView,
                visible = isConfirmPasswordVisible)
        }
        signupBinding.signupLayout.signupBtn.setOnClickListener {
            if (signupValidation()){
                val email = signupBinding.signupLayout.emailEdt.text.toString()
                signupBinding.signupLayout.progressBar.visibility = View.VISIBLE
                signupViewModel.checkEmailExists(email = email).observe(requireActivity(), emailObserver)
            }
        }
    }

    private fun setTextColor() {
        val fullText = "Already have an account? Login Up"
        val highlightText = "Login Up"

        val spannable = SpannableString(fullText)

        val startIndex = fullText.indexOf(highlightText)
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

        signupBinding.signupLayout.txtLoginAcc.text = spannable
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
    private fun signupValidation(): Boolean {

        if(signupBinding.signupLayout.nameEdt.text.toString().isEmpty()){
            projectUtils.showToast(mContext = requireContext(), toast = "Please Enter Your Name")
            return false
        }else if(signupBinding.signupLayout.emailEdt.text.toString().isEmpty()){
            projectUtils.showToast(mContext = requireContext(), toast = "Please Enter Your Email")
            return false
        }else if (signupBinding.signupLayout.passwordEdt.text.toString().isEmpty()){
            projectUtils.showToast(mContext = requireContext(), toast = "Please Enter Your Password")
            return false
        }else if (signupBinding.signupLayout.confirmPassEdt.text.toString().isEmpty()){
            projectUtils.showToast(mContext = requireContext(), toast = "Please Enter Your Confirm Password")
            return false
        }else if(signupBinding.signupLayout.emailEdt.text.toString().isNotEmpty()
            && !projectUtils.emailValidation(signupBinding.signupLayout.emailEdt.text.toString())){
            projectUtils.showToast(mContext = requireContext(), toast = "Please Enter Valid Email Id")
            return false
        }else if (signupBinding.signupLayout.passwordEdt.text.toString().trim()
            != signupBinding.signupLayout.confirmPassEdt.text.toString().trim()){
            projectUtils.showToast(requireContext(), "Password and Confirm Password do not match")
            return false
        }
        return true
    }

}