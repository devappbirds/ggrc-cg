package com.grem.ggrc.ui.entry_screen

import android.os.Handler
import android.os.Looper
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentSplashBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class SplashFragment : BaseFragment<FragmentSplashBinding>(FragmentSplashBinding::inflate) {


    override fun onResume() {
        super.onResume()

        Handler(Looper.getMainLooper()).postDelayed({
            navigateToDestination()
        }, 1000)
    }

    override fun initView() {

    }

    private fun navigateToDestination() {
        //val navOptions = NavOptions.Builder().setPopUpTo(R.id.splashFragment, true).build()
        navigate(R.id.action_splashFragment_to_loginFragment)
    }

    override fun initListener() {

    }

    override fun addObserver() {

    }


}