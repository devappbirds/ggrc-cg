package com.grem.ggrc.ui.inspection.incomplete_inspections

import android.annotation.SuppressLint
import android.text.Html
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.grem.ggrc.R
import com.grem.ggrc.databinding.InspectionListLayoutBinding
import com.grem.ggrc.db.entities.InspectionEntity
import com.google.android.material.color.MaterialColors

class IncompleteInspectionRecyclerAdapter(

    private val listener: SavedInspectionListener
) : RecyclerView.Adapter<IncompleteInspectionRecyclerAdapter.IncompleteInspectionViewHolder>() {

    interface SavedInspectionListener {
        fun onEditClick(regNo: String)
    }

    private val inspections = arrayListOf<InspectionEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncompleteInspectionViewHolder =
        IncompleteInspectionViewHolder(
            InspectionListLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: IncompleteInspectionViewHolder, position: Int) {

        val inspection = inspections[position]
        val context = holder.itemView.context


        holder.binding.tvRegNo.text =
            Html.fromHtml("Reg No: <b>${inspection.regNo}</b>", Html.FROM_HTML_MODE_COMPACT)
        holder.binding.tvSavedDateTime.text = Html.fromHtml(
            "Date & Time: <b>${inspection.savedDateTime}</b>",
            Html.FROM_HTML_MODE_COMPACT
        )

        holder.binding.icOperation.text = context.getString(R.string.la_pen)
        holder.binding.icOperation.setTextColor( MaterialColors.getColor(context, com.google.android.material.R.attr.colorPrimaryVariant, context.getColor(R.color.color_1a1a1a)))


        holder.binding.icOperation.setOnClickListener {
            listener.onEditClick(inspection.regNo)
        }


    }

    override fun getItemCount(): Int = inspections.size

    inner class IncompleteInspectionViewHolder(val binding: InspectionListLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun addInspections(inspections: List<InspectionEntity>) {
        this.inspections.clear()
        this.inspections.addAll(inspections)
        notifyDataSetChanged()
    }
}