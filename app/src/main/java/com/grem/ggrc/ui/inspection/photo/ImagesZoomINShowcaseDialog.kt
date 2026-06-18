package com.grem.ggrc.ui.inspection.photo

import android.view.View
import android.view.WindowManager
import androidx.fragment.app.FragmentManager
import com.grem.ggrc.core.BaseDialogFragment
import com.grem.ggrc.databinding.DialogZoomImagesShowcaseBinding
import com.grem.ggrc.model.inspection.Photo
import com.grem.ggrc.utils.MyEntryPoint
import dagger.hilt.android.EntryPointAccessors


class ImagesZoomINShowcaseDialog :
    BaseDialogFragment<DialogZoomImagesShowcaseBinding>(DialogZoomImagesShowcaseBinding::inflate) {
    interface ImageClickListener {
        fun onImageDelete(photo: Photo)
    }

    private lateinit var filePath: String;

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        )

        dialog?.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )
    }

    override fun initView() {
        val entryPoint = EntryPointAccessors.fromApplication(
            requireContext(),
            MyEntryPoint::class.java
        )
        entryPoint.glideUtil().load(filePath).into(binding.ivImage)

        binding.ivImage.invalidate()

        binding.ivClose.setOnClickListener(View.OnClickListener {
            dismiss()
        })
    }

    override fun initListener() {
    }

    override fun addObserver() {
    }

    fun showShowCaseDialog(manager: FragmentManager, filePath: String) {
        this.filePath = filePath
        show(manager, tag)

    }
}