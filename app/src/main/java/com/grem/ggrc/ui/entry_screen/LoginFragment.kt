package com.grem.ggrc.ui.entry_screen

import androidx.fragment.app.viewModels
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentLoginBinding
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.Tools.convertToJsonString
import com.grem.ggrc.utils.Tools.getAndroidDeviceId
import com.grem.ggrc.utils.Tools.isInternetAvailable
import com.grem.ggrc.utils.Tools.requestAllPermissions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking


@AndroidEntryPoint
class LoginFragment : BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::inflate) {

    private val viewModel by viewModels<EntranceViewModel>()

    override fun initView() {

        showToolbar()

        binding.tvDeviceId.text = context?.getAndroidDeviceId()

        binding.tvLogin.setOnClickListener {
            if (isAllPermissionGranted()) {
                if (context?.isInternetAvailable() == true) {
                    context?.let { viewModel.userLogin("password", "inspector", it.getAndroidDeviceId()) }
                } else {
                    //check if there is the token.
                    if (user?.getAccessToken() != null) {
                        navigateToHome()
                    } else {
                        showErrorMessage("Please connect to the internet.")
                    }
                }
            } else {
                requestAllPermissions(requestPermissionsResult)
            }
        }
    }


    override fun initListener() {

    }

    override fun addObserver() {
        viewModel.userDataLive.observe(viewLifecycleOwner) {
            if (it != null) {
                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }
                    is Resource.Success -> {
                        hideLoading()

                        runBlocking {
                            it.data?.convertToJsonString()
                                ?.let { response -> sessionManager.saveUserData(response) }
                        }

                        showSuccessMessage("Logged-in Successfully.")
                        navigateToHome()


                    }
                    is Resource.Error -> {
                        hideLoading()
                        showErrorMessage(it.message)


                    }
                    is Resource.Empty -> {}

                }
            }
        }
    }

    private fun navigateToHome() {
        navigate(R.id.action_loginFragment_to_homeScreenFragment)
    }


}