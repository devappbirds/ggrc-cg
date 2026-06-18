package com.grem.ggrc.core

import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.grem.ggrc.component.LoadingDialog
import de.mateware.snacky.Snacky


abstract class BaseActivity<V : ViewModel> : AppCompatActivity() {


    val TAG = javaClass.simpleName

    private var _viewModel: V? = null

    val vm: V
        get() = _viewModel as V

    private var loadingDialog: LoadingDialog? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        loadingDialog = LoadingDialog(this)

        _viewModel = ViewModelProvider(this)[getViewModel()]

        initView()
        initListener()
        addObserver()
    }

    override fun onPause() {
        super.onPause()
        dismissDialog()
    }


    override fun onDestroy() {
        hideLoading()
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
    }

    abstract fun getViewModel(): Class<V>
    abstract fun initListener()
    abstract fun initView()
    abstract fun addObserver()


    /**
     * Use this to dismiss the dialog
     **/
    open fun dismissDialog() {

    }

    fun showLoading() {
        if (loadingDialog != null) {
            loadingDialog?.show()
        }
    }

    fun hideLoading() {
        if (loadingDialog != null && loadingDialog?.isShowing == true && !isDestroyed) {
            loadingDialog?.dismiss()
        }
    }

    fun showErrorMessage(message: String?, duration: Int = Snacky.LENGTH_LONG) {

        Snacky.builder()
            .setActivity(this)
            .setText(message ?: "")
            .setDuration(duration)
            .error()
            .show()


    }

    fun showSuccessMessage(message: String?, duration: Int = Snacky.LENGTH_LONG) {

        Snacky.builder()
            .setActivity(this)
            .setText(message ?: "")
            .setDuration(duration)
            .success()
            .show()
    }


    fun showInfoMessage(message: String?, duration: Int = Snacky.LENGTH_LONG) {

        Snacky.builder()
            .setActivity(this)
            .setText(message ?: "")
            .setDuration(duration)
            .info()
            .show()
    }


    fun showWarningMessage(message: String?, duration: Int = Snacky.LENGTH_LONG) {

        Snacky.builder()
            .setActivity(this)
            .setText(message ?: "")
            .setDuration(duration)
            .warning()
            .show()


    }


}
