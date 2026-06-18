package com.grem.ggrc.ui.home_screen

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.grem.ggrc.BuildConfig
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentHomeBinding
import com.grem.ggrc.model.QrData
import com.grem.ggrc.ui.grem_scanner.ScannerActivity
import com.grem.ggrc.utils.Constants
import com.grem.ggrc.utils.Constants.BUNDLE_QR
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.Tools.convertQrData
import com.grem.ggrc.utils.Tools.convertToJsonString
import com.grem.ggrc.utils.Tools.isInternetAvailable
import com.grem.ggrc.utils.Tools.requestAllPermissions
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {

    private val viewModel by viewModels<HomeViewModel>()


    override fun initView() {

        showToolbar()

        startLocationMonitoring()

        binding.tvVersionName.text = "App Version ${BuildConfig.VERSION_NAME}"

        binding.llPast.setOnClickListener {
            navigate(R.id.pastInspectionsFragment)
        }

        binding.llIncomplete.setOnClickListener {
            navigate(R.id.incompleteInspectionsFragment)
        }

        binding.llSettings.setOnClickListener {
            navigate(R.id.settingsFragment)
        }

        binding.llScan.setOnClickListener {
            /*val qrData =
                convertQrData("itemsH[149:1:1;150:2:2;126:1:1;586:1:1;480:1:1;581:1:1;510:1:1;613:2:2;490:1:1]|itemsF[150:4:4;560:300:300;412:300:300;246:12500:12500;270:300:300;135:4:4;260:300:300;505:250:250;381:1.86:1.86;208:186:186;209:240:240;582:1.86:1.86]|farm[2223-TEST-5747;FARMER PATIL;GUJ WATER PVT.LTD.;GOKHLANA;JASDAN;RAJKOT;D;TRUE;18001")
            openInspection(qrData)
            user?.getAccessToken()?.let {
                if (context?.isInternetAvailable() == true) {
                    viewModel.checkRegNo(qrData, it)
                } else {
                    openInspection(qrData)
                }
            }
            return@setOnClickListener*/

            if (!isAllPermissionGranted()) {
                requestAllPermissions(requestPermissionsResult)
                return@setOnClickListener
            }

            /*     val qrData = convertQrData("itemsH[149:1:1;150:2:2;126:1:1;586:1:1;480:1:1;581:1:1;510:1:1;613:2:2;490:1:1]|itemsF[150:4:4;560:300:300;412:300:300;246:12500:12500;270:300:300;135:4:4;260:300:300;505:250:250;381:1.86:1.86;208:186:186;209:240:240;582:1.86:1.86]|farm[2223-TEST-3114;FARMER PATIL;GUJ WATER PVT. LTD.;GOKHLANA;ATLADRA;VADODARA;D;TRUE;88013]\n")
                 openInspection(qrData)*/

            launchQRScanner.launch(Intent(context, ScannerActivity::class.java))
        }

    }


    override fun initListener() {

    }

    override fun addObserver() {
        viewModel.checkRegNoLiveData.observe(viewLifecycleOwner) {
            if (it != null) {

                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }

                    is Resource.Success -> {
                        hideLoading()

                        it.data?.let { qrData -> openInspection(qrData) }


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

    private val launchQRScanner = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            if (data != null) {
                val qrString = data.getStringExtra(Constants.EXTRA_QR_DATA)
                if (qrString != null) {

                    val qrData = convertQrData(qrString)
                    openInspection(qrData)
                    user?.getAccessToken()?.let {
                        if (context?.isInternetAvailable() == true) {
                            viewModel.checkRegNo(qrData, it)
                        } else {
                            openInspection(qrData)
                        }
                    }

                } else {
                    showErrorMessage(getString(R.string.str_no_qr_data))
                }

            } else {
                showErrorMessage(getString(R.string.str_invalid_qr))
            }
        }
    }

    private fun openInspection(qrData: QrData) {
        navigate(R.id.inspectionFragment, Bundle().apply {
            putString(BUNDLE_QR, qrData.convertToJsonString())
        })
    }


}

