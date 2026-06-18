package com.grem.ggrc.core

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.viewbinding.ViewBinding
import de.mateware.snacky.Snacky

abstract class BaseDialogFragment<VB : ViewBinding>(private val bindingInflater: (inflater: LayoutInflater) -> VB) :
    DialogFragment() {

    private var _binding: VB? = null


    val TAG = javaClass.simpleName


    val binding: VB
        get() = _binding as VB

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        dialog?.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = bindingInflater.invoke(inflater)
        if (_binding == null) {
            throw IllegalArgumentException("Binding cannot be null")
        }


        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initListener()
        addObserver()

    }

    override fun onDestroyView() {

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

}