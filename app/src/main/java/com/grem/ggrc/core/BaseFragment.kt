package com.grem.ggrc.core

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.IdRes
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.viewbinding.ViewBinding
import com.grem.ggrc.component.LoadingDialog
import com.grem.ggrc.model.login.User
import com.grem.ggrc.ui.MainActivity
import com.grem.ggrc.utils.SessionManager
import com.grem.ggrc.utils.Tools.isOnBackStack
import com.google.gson.Gson
import de.mateware.snacky.Snacky
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject


abstract class BaseFragment<VB : ViewBinding>(private val bindingInflater: (inflater: LayoutInflater) -> VB) :
    Fragment() {

    val TAG = javaClass.simpleName

    //var allPermissionGranted = false


    private var _binding: VB? = null
    val binding: VB
        get() = _binding as VB


    private var loadingDialog: LoadingDialog? = null


    @Inject
    lateinit var sessionManager: SessionManager

    private var _user: User? = null
    val user: User?
        get() {
            if (_user == null) {
                _user = runBlocking {
                    Gson().fromJson(context?.let {
                        sessionManager.getUserData().first()
                    }, User::class.java)
                }
            }
            return _user
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        loadingDialog = context?.let { LoadingDialog(it) }

    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = bindingInflater.invoke(inflater)
        if (_binding == null) {
            throw IllegalArgumentException("Binding cannot be null")
        }
        showStatusBar()
        hideToolbar()

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initListener()
        addObserver()

    }

    override fun onPause() {
        super.onPause()
        dismissDialog()
    }

    override fun onDestroyView() {
        hideLoading()
        super.onDestroyView()
        _binding = null

    }

    abstract fun initView()

    /**
     * This abstract method is used to initialize all listener
     */
    abstract fun initListener()

    /**
     * This abstract method is used to initialize all observer
     */
    abstract fun addObserver()

    fun navigate(@IdRes resId: Int, bundle: Bundle? = null, navOptions: NavOptions? = null) {
        if (isAdded) {
            if (findNavController().isOnBackStack(resId)) {
                findNavController().popBackStack(resId, false)
            } else {
                findNavController().navigate(resId, bundle, navOptions)
            }
        }


    }

    fun popBackStack() {

        if (isAdded) {
            findNavController().popBackStack()
        }
    }

    fun showErrorMessage(message: String?, duration: Int = Snacky.LENGTH_LONG) {
        view?.let {
            Snacky.builder()
                .setView(it)
                .setText(message ?: "")
                .setDuration(duration)
                .error()
                .show()
        }

    }

    fun showSuccessMessage(message: String?, duration: Int = Snacky.LENGTH_LONG) {
        view?.let {
            Snacky.builder()
                .setView(it)
                .setText(message ?: "")
                .setDuration(duration)
                .success()
                .show()
        }

    }

    fun showInfoMessage(message: String?, duration: Int = Snacky.LENGTH_LONG) {
        view?.let {
            Snacky.builder()
                .setView(it)
                .setText(message ?: "")
                .setDuration(duration)
                .info()
                .show()
        }

    }

    fun showWarningMessage(message: String?, duration: Int = Snacky.LENGTH_LONG) {
        view?.let {
            Snacky.builder()
                .setView(it)
                .setText(message ?: "")
                .setDuration(duration)
                .warning()
                .show()
        }

    }


    /**
     * Use this to dismiss the dialog
     **/
    open fun dismissDialog() {

    }


    fun hideStatusBar() {
        activity?.window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN
    }

    fun showStatusBar() {
        activity?.window?.decorView?.systemUiVisibility = View.STATUS_BAR_VISIBLE
    }

    fun showLoading(showProgress: Boolean = false) {
        loadingDialog?.isShowProgress = showProgress
        loadingDialog?.show()


    }

    fun hideLoading() {


        if (loadingDialog?.isShowing == true && activity?.isDestroyed == false) {
            loadingDialog?.isShowProgress = false
            loadingDialog?.dismiss()

        }

    }

    fun hideToolbar() {
        when (val parentActivity = activity) {
            is MainActivity -> {
                parentActivity.hideToolbar()
            }
        }
    }

    fun showToolbar() {
        when (val parentActivity = activity) {
            is MainActivity -> {
                parentActivity.showToolbar()
            }
        }
    }

    fun startLocationMonitoring() {
        when (val parentActivity = activity) {
            is MainActivity -> {
                parentActivity.startLocationMonitoring()
            }
        }
    }


    fun isAllPermissionGranted(): Boolean {
        context?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                return (ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED) && ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED && (ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED) && (ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED) && (ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.READ_PHONE_STATE
                ) == PackageManager.PERMISSION_GRANTED)
            } else {
                return (ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED) && ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED && (ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED) && (ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED) && (ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED) && (ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.READ_PHONE_STATE
                ) == PackageManager.PERMISSION_GRANTED)
            }
        }
        return false
    }

    val requestPermissionsResult =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (it[Manifest.permission.CAMERA] == false && it[Manifest.permission.READ_MEDIA_IMAGES] == false && /*it[Manifest.permission.WRITE_EXTERNAL_STORAGE] == false &&*/ it[Manifest.permission.ACCESS_FINE_LOCATION] == false || it[Manifest.permission.ACCESS_COARSE_LOCATION] == false && it[Manifest.permission.READ_PHONE_STATE] == false) {
                    val message = StringBuilder()
                    message.append("Please grant ")

                    if (it?.get(Manifest.permission.CAMERA) == false) {
                        message.append("Camera")
                    }

                    if (it?.get(Manifest.permission.READ_MEDIA_IMAGES) == false) {
                        if (message.contains("Camera")) {
                            message.append(", ")
                        }
                        message.append("Storage")
                    }

                    if (it?.get(Manifest.permission.ACCESS_FINE_LOCATION) == false && it[Manifest.permission.ACCESS_COARSE_LOCATION] == false) {
                        if (message.contains("Camera") || message.contains("Storage")) {
                            message.append(", ")
                        }
                        message.append("Location")
                    }

                    if (it?.get(Manifest.permission.READ_PHONE_STATE) == false) {
                        if (message.contains("Camera") || message.contains("Storage") || message.contains(
                                "Location"
                            )
                        ) {
                            message.append(", ")
                        }
                        message.append("Read Phone State")
                    }

                    message.append(" permission(s).")

                    showErrorMessage(message.toString())
                }
            } else {
                if (it[Manifest.permission.CAMERA] == false && it[Manifest.permission.READ_EXTERNAL_STORAGE] == false && it[Manifest.permission.WRITE_EXTERNAL_STORAGE] == false && it[Manifest.permission.ACCESS_FINE_LOCATION] == false || it[Manifest.permission.ACCESS_COARSE_LOCATION] == false && it[Manifest.permission.READ_PHONE_STATE] == false) {
                    val message = StringBuilder()
                    message.append("Please grant ")

                    if (it?.get(Manifest.permission.CAMERA) == false) {
                        message.append("Camera")
                    }

                    if (it?.get(Manifest.permission.READ_EXTERNAL_STORAGE) == false) {
                        if (message.contains("Camera")) {
                            message.append(", ")
                        }
                        message.append("Storage")
                    }

                    if (it?.get(Manifest.permission.ACCESS_FINE_LOCATION) == false && it[Manifest.permission.ACCESS_COARSE_LOCATION] == false) {
                        if (message.contains("Camera") || message.contains("Storage")) {
                            message.append(", ")
                        }
                        message.append("Location")
                    }

                    if (it?.get(Manifest.permission.READ_PHONE_STATE) == false) {
                        if (message.contains("Camera") || message.contains("Storage") || message.contains(
                                "Location"
                            )
                        ) {
                            message.append(", ")
                        }
                        message.append("Read Phone State")
                    }

                    message.append(" permission(s).")

                    showErrorMessage(message.toString())
                }
            }
        }

}