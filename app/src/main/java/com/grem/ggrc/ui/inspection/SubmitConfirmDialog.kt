package com.grem.ggrc.ui.inspection

import android.text.Html
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentManager
import com.grem.ggrc.core.BaseDialogFragment
import com.grem.ggrc.databinding.DialogSubmitConfirmationBinding
import com.grem.ggrc.db.entities.InspectionEntity
import com.grem.ggrc.model.inspection.Item
import com.grem.ggrc.utils.Constants.INSPECTION_SCREEN_FARM_FIELD
import com.grem.ggrc.utils.Constants.INSPECTION_SCREEN_FARM_HEAD
import com.grem.ggrc.utils.Tools.roundOffDecimal
import java.math.RoundingMode


class SubmitConfirmDialog(private val listener: SubmitDialogListener) :
    BaseDialogFragment<DialogSubmitConfirmationBinding>(DialogSubmitConfirmationBinding::inflate) {

    interface SubmitDialogListener {
        fun onSubmitLater()
        fun onSubmit()
    }

    private var inspectionEntity: InspectionEntity? = null

    override fun initView() {


        inspectionEntity?.let { entity ->

            entity.inspection.details?.items?.let { items->
                setDifferences(items.filter { item -> item.isHead && item.onsiteQty != item.challanQty }, true,
                    entity.inspectionForms.firstOrNull{it.title == INSPECTION_SCREEN_FARM_HEAD}?.isCompleted == true
                )

                setDifferences(items.filter { item -> !item.isHead && item.onsiteQty != item.challanQty }, false,
                    entity.inspectionForms.firstOrNull{it.title == INSPECTION_SCREEN_FARM_FIELD}?.isCompleted == true)

            }




        }

    }

    override fun initListener() {
        binding.tvCancel.setOnClickListener {
            dismiss()
        }

        binding.tvSubmitLater.setOnClickListener {
            listener.onSubmitLater()
            dismiss()
        }

        binding.tvSubmit.setOnClickListener {
            listener.onSubmit()
            dismiss()
        }
    }

    override fun addObserver() {

    }


    fun showSubmitConfirmDialog(manager: FragmentManager, inspectionEntity: InspectionEntity) {
        this.inspectionEntity = inspectionEntity
        show(manager, tag)

    }

    private fun setDifferences(items: List<Item>, isHead: Boolean, status : Boolean) {

        if (status) {

            if (items.isNotEmpty()) {
                val strBuilder = StringBuilder()

                items.forEachIndexed { index, item ->
                    strBuilder.append("${index + 1}). ").append(item.description).append(" ")
                        .append("<b>(Diff: ${item.onsiteQty?.minus(item.challanQty ?: 0.0)?.roundOffDecimal(roundingMode = RoundingMode.HALF_UP)})</b>").append("<br>")
                }

                if (isHead) {
                    binding.groupExceptionHead.isVisible = items.isNotEmpty()
                    binding.tvExceptionHead.text =
                        Html.fromHtml(strBuilder.toString(), Html.FROM_HTML_MODE_COMPACT)
                } else {
                    binding.groupExceptionField.isVisible = items.isNotEmpty()
                    binding.tvExceptionField.text =
                        Html.fromHtml(strBuilder.toString(), Html.FROM_HTML_MODE_COMPACT)
                }


            }
        }
    }

}