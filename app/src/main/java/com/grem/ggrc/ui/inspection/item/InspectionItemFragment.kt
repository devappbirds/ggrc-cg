package com.grem.ggrc.ui.inspection.item

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentInspectionItemBinding
import com.grem.ggrc.db.entities.InspectionEntity
import com.grem.ggrc.model.inspection.InspectionForm
import com.grem.ggrc.model.inspection.Item
import com.grem.ggrc.ui.inspection.InspectionViewModel
import com.grem.ggrc.utils.Constants.INSPECTION_SCREEN_FARM_HEAD
import com.grem.ggrc.utils.Tools.hideKeyboard
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class InspectionItemFragment(
) :
    BaseFragment<FragmentInspectionItemBinding>(FragmentInspectionItemBinding::inflate),
    InspectionItemRecyclerAdapter.InspectionItemListener {

    private var viewModel: InspectionViewModel? = null

    private val adapter = InspectionItemRecyclerAdapter(this)

    private val items = arrayListOf<Item>()
    private var inspectionEntity: InspectionEntity? = null
    private var form: InspectionForm? = null

    private var resetWarningDialog: AlertDialog? = null
    private var itemTitle : String? = null


    companion object{
        fun newInstance(itemTitle: String) = InspectionItemFragment().apply {
            this.itemTitle = itemTitle
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        resetWarningDialog = createResetWarningDialog()

        viewModel =
            parentFragment?.let { ViewModelProvider(it) }?.get(InspectionViewModel::class.java)

        viewModel?.inspectionEntityLiveData?.value?.data?.let {

            inspectionEntity = it

            form = it.inspectionForms.firstOrNull { itForm ->
                itForm.title == itemTitle
            }

            it.inspection.details?.items?.filter { item ->
                if (itemTitle == INSPECTION_SCREEN_FARM_HEAD) {
                    item.isHead
                } else {
                    !item.isHead
                }
            }?.let { items -> this.items.addAll(items) }

        }
    }


    override fun initView() {

        binding.tvTitle.text = itemTitle
        binding.rvItem.adapter = adapter

        setItemsStatus(items.count { it.onsiteQty != null })

    }



    override fun initListener() {
        binding.edSearch.setOnEditorActionListener(object : TextView.OnEditorActionListener {
            override fun onEditorAction(p0: TextView?, p1: Int, p2: KeyEvent?): Boolean {
                if (p1 == EditorInfo.IME_ACTION_DONE) {

                    val searchText = p0?.text?.toString()

                    if (searchText.isNullOrBlank()) {
                        setRecyclerViewVisibility(true)
                        adapter.addItems(items)
                    } else {
                        val filteredItems = arrayListOf<Item>().apply {
                            addAll(items.filter {
                                it.description?.contains(
                                    searchText,
                                    ignoreCase = true
                                ) == true
                            })
                        }
                        adapter.addItems(filteredItems)
                        setRecyclerViewVisibility(filteredItems.isNotEmpty())
                    }


                    /*  try {
                          val itemNo = (p0?.text?.toString()?.toInt() ?: 0) - 1
                          setRecyclerViewVisibility(itemNo != -1 && itemNo < items.size)

                          if (itemNo != -1 && itemNo < items.size) {
                              adapter.addItems(arrayListOf(items[itemNo]))
                          }
                      } catch (ne: NumberFormatException) {
                          //Show all the list items if there is an exception.
                          setRecyclerViewVisibility(true)
                          adapter.addItems(items)
                      }*/
                    hideKeyboard()
                    return true
                }
                return false
            }

        })

        binding.labelClear.setOnClickListener {
            setRecyclerViewVisibility(items.isNotEmpty())
            hideKeyboard()
            binding.edSearch.setText("")
            adapter.addItems(items)
        }

        binding.layoutBackNext.llNext.setOnClickListener {
            if (!isFormCompleted(items.count { it.onsiteQty != null })) {
                showErrorMessage("Please complete $itemTitle form.")
                return@setOnClickListener
            }
            viewModel?.onNextPress()
        }

        binding.layoutBackNext.llBack.setOnClickListener {
            viewModel?.onBackPress()
        }


        binding.icCompleteAll.setOnClickListener {

            if (items.count { it.challanQty == it.onsiteQty } != items.size) {
                /**
                 * If there is a difference in challanQty and onsiteQty and user clicks on check mark and the form is completed
                 * then show a warning dialog else set the onsite value similar to Challan Qty.
                 **/
                val changeCount = items.count { it.onsiteQty != null }
                if (changeCount > 0){
                    if (activity?.isDestroyed == false) {
                        resetWarningDialog?.show()
                    }
                }else {
                   resetItemOnSiteValue()
                }

            } else {

                items.forEach { item ->
                    item.onsiteQty = null
                }

                updateListStatus()

            }


        }


    }

    private fun resetItemOnSiteValue() {
        items.forEach { item -> item.onsiteQty = item.challanQty }
        updateListStatus()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun updateListStatus() {
        adapter.notifyDataSetChanged()
        setItemsStatus(items.count { it.onsiteQty != null })
    }

    private fun setRecyclerViewVisibility(isVisible: Boolean) {
        binding.rvItem.isVisible = isVisible
        binding.tvNoData.isVisible = !binding.rvItem.isVisible

    }

    override fun addObserver() {

    }

    override fun setMenuVisibility(menuVisible: Boolean) {
        super.setMenuVisibility(menuVisible)
        if (menuVisible) {
            if (!adapter.hasItems()) {
                adapter.addItems(items)
            }

        }


    }

    override fun onItemChecked() {
        val completedCount = items.count {
            it.onsiteQty != null
        }

        setItemsStatus(completedCount)

    }

    override fun dismissDialog() {
        resetWarningDialog?.dismiss()
    }

    private fun setItemsStatus(completedCount: Int) {

        context?.let {
            binding.icCompleteAll.text = if (isFormCompleted(completedCount)) {
                it.getString(R.string.la_circle_tick)
            } else {
                it.getString(R.string.la_square_border)
            }

            val color = when (binding.icCompleteAll.text) {
                it.getString(R.string.la_circle_tick) -> {
                    it.getColor(R.color.color_70bc2c)
                }
                else -> {
                    it.getColor(R.color.color_212121)
                }
            }
            binding.icCompleteAll.setTextColor(color)
        }

        form?.let {
            it.isCompleted = isFormCompleted(completedCount)
        }

    }

    private fun isFormCompleted(completedCount: Int) = completedCount == items.size

    private fun createResetWarningDialog(): AlertDialog? {
        val builder =
            context?.let {
                AlertDialog.Builder(it)
                    .setTitle("Warning!")
                    .setMessage("This will reset the Qty changes you made.")
                    .setPositiveButton("Yes, go ahead") { _, _ ->
                        resetItemOnSiteValue()
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }

            }


        return builder?.create()
    }


}