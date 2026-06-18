package com.grem.ggrc.ui.inspection.past_inspections

import android.annotation.SuppressLint
import android.text.Html
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.grem.ggrc.R
import com.grem.ggrc.databinding.InspectionListLayoutBinding
import com.grem.ggrc.model.inspection.PastInspection
import com.grem.ggrc.utils.Tools.isNullOrZero
import com.grem.ggrc.utils.Tools.localToGMT
import com.google.android.material.color.MaterialColors

class PastInspectionRecyclerAdapter( private val listener: PastInspectionRecyclerAdapter.SavedInspectionListener) :
    RecyclerView.Adapter<PastInspectionRecyclerAdapter.InspectionViewHolder>() {
    interface SavedInspectionListener {
        fun onEditClick(regNo: String)
    }

    private val inspections = arrayListOf<PastInspection>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InspectionViewHolder =
        InspectionViewHolder(
            InspectionListLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: InspectionViewHolder, position: Int) {

        val inspection = inspections[position]
        val context = holder.itemView.context


        holder.binding.tvRegNo.text =
            Html.fromHtml("Reg No: <b>${inspection.farm.regNo}</b>", Html.FROM_HTML_MODE_COMPACT)
        holder.binding.tvSavedDateTime.text = Html.fromHtml(
            "Date & Time: <b>${inspection.submissionTime.localToGMT(outputFormat = "dd-MMM-yyyy hh:mm:ss a")}</b>",
            Html.FROM_HTML_MODE_COMPACT
        )

         holder.binding.icOperation.isVisible =
             !inspection.photos?.count { photo -> photo.fileId == null }.isNullOrZero()
        holder.binding.icOperation.text = context.getString(R.string.la_exclamation_circle)
        holder.binding.icOperation.setTextColor(context.getColor(R.color.color_ffcc00))

        holder.binding.icExport.isVisible =true
        holder.binding.icExport.text = context.getString(R.string.la_cloud_alt)
        holder.binding.icExport.setTextColor( MaterialColors.getColor(context, com.google.android.material.R.attr.colorPrimaryVariant, context.getColor(R.color.color_1a1a1a)))

        holder.binding.icOperation.setOnClickListener {
            Toast.makeText(context, "All photos were not included in the inspection submission.", Toast.LENGTH_LONG)
                .show()
        }

        holder.binding.icExport.setOnClickListener {
            inspection.farm.regNo?.let { it1 -> listener.onEditClick(it1) }
        }

    }

    override fun getItemCount(): Int = inspections.size

    inner class InspectionViewHolder(val binding: InspectionListLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun addInspections(inspections: List<PastInspection>) {
        this.inspections.clear()
        this.inspections.addAll(inspections)
        notifyDataSetChanged()
    }
}