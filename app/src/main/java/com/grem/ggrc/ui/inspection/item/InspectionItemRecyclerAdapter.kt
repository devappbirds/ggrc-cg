package com.grem.ggrc.ui.inspection.item

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.AutoTransition
import androidx.transition.TransitionManager
import com.grem.ggrc.R
import com.grem.ggrc.databinding.InspectionItemListLayoutBinding
import com.grem.ggrc.model.inspection.Item
import com.grem.ggrc.utils.LineAwesome
import com.grem.ggrc.utils.Tools.rotateMe

class InspectionItemRecyclerAdapter(private val listener: InspectionItemListener) :
    RecyclerView.Adapter<InspectionItemRecyclerAdapter.InspectionItemViewHolder>() {

    interface InspectionItemListener {
        fun onItemChecked()
    }

    private val _items = arrayListOf<Item>()

    private val items: List<Item>
        get() = _items

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InspectionItemViewHolder =
        InspectionItemViewHolder(
            InspectionItemListLayoutBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )


    override fun onBindViewHolder(holder: InspectionItemViewHolder, position: Int) {
        val context = holder.itemView.context
        val item = items[position]

        holder.binding.tvTitle.text = "${position + 1}). ${item.description}"
        holder.binding.edWoQty.setText(item.woQty.toString())
        holder.binding.edChallanQty.setText(item.challanQty.toString())
        holder.binding.edOnSiteQty.setText(
            item.onsiteQty?.toString() ?: item.challanQty?.toString() ?: ""
        )
        holder.binding.edComment.setText(item.comment)

        holder.binding.clExpanded.isVisible = item.isDown

        setItemStatus(context, holder.binding.icStatus, item)

        holder.binding.tvDone.setOnClickListener {

            holder.binding.edOnSiteQty.text?.toString()?.let {

                item.onsiteQty = try {
                    it.toDouble()
                } catch (nfe: NumberFormatException) {
                    null
                }

            }

            holder.binding.edComment.text?.toString()?.let {
                if (it.isNotBlank()) {
                    item.comment = it
                }
            }

            setItemStatus(context, holder.binding.icStatus, item)
            listener.onItemChecked()
        }

        holder.binding.icStatus.setOnClickListener {

            item.onsiteQty =
                if (holder.binding.icStatus.text.equals(context.getString(R.string.la_square_border))) {
                    item.challanQty
                } else {
                    null
                }

            holder.binding.edOnSiteQty.setText(
                item.onsiteQty?.toString() ?: item.challanQty?.toString() ?: ""
            )

            setItemStatus(context, holder.binding.icStatus, item)

            listener.onItemChecked()

        }


        holder.binding.root.setOnClickListener {
            holder.binding.clExpanded.isVisible = !holder.binding.clExpanded.isVisible
            holder.binding.icCaret.rotateMe(!holder.binding.clExpanded.isVisible)

            item.isDown = holder.binding.clExpanded.isVisible


            TransitionManager.beginDelayedTransition(
                holder.binding.root,
                AutoTransition()
            )
        }


    }

    private fun setItemStatus(context: Context, icStatus: LineAwesome, item: Item) {

        icStatus.text = if (item.onsiteQty != null) {
            if (item.onsiteQty?.equals(item.challanQty) == true) {
                context.getString(R.string.la_circle_tick)
            } else {
                context.getString(R.string.la_exclamation_circle)
            }
        } else {
            context.getString(R.string.la_square_border)
        }

        val color = when (icStatus.text) {
            context.getString(R.string.la_circle_tick) -> {
                context.getColor(R.color.color_70bc2c)
            }
            context.getString(R.string.la_exclamation_circle) -> {
                context.getColor(R.color.color_ffcc00)
            }
            else -> {
                context.getColor(R.color.color_212121)
            }
        }

        icStatus.setTextColor(color)



    }

    override fun getItemCount(): Int = _items.size


    @SuppressLint("NotifyDataSetChanged")
    fun addItems(items: ArrayList<Item>) {
        this._items.clear()
        this._items.addAll(items)
        notifyDataSetChanged()
    }

    fun hasItems() = items.isNotEmpty()

    @SuppressLint("NotifyDataSetChanged")
    fun checkAllItem() {

        _items.forEach {
            it.onsiteQty = it.challanQty
        }

        notifyDataSetChanged()

    }

    inner class InspectionItemViewHolder(
        val binding: InspectionItemListLayoutBinding,
    ) : RecyclerView.ViewHolder(binding.root) {


    }


}