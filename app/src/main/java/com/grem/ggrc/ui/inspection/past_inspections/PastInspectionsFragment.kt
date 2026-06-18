package com.grem.ggrc.ui.inspection.past_inspections

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentPastInspectionsBinding
import com.grem.ggrc.model.inspection.PastInspection
import com.grem.ggrc.ui.MainViewModel
import com.grem.ggrc.ui.inspection.InspectionViewModel
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.Tools.convertToJsonString
import com.grem.ggrc.utils.TypingState
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class PastInspectionsFragment :
    BaseFragment<FragmentPastInspectionsBinding>(FragmentPastInspectionsBinding::inflate),
    PastInspectionRecyclerAdapter.SavedInspectionListener {

    private var activityViewModel: MainViewModel? = null

    private val viewModel by viewModels<InspectionViewModel>()

    private val adapter = PastInspectionRecyclerAdapter(this)

    private var inspections: List<PastInspection>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityViewModel = activity?.let { ViewModelProvider(it) }?.get(MainViewModel::class.java)

        user?.getAccessToken()?.let {
            viewModel.getCompletedInspections(JsonArray().apply {
                add(JsonObject().apply {
                    addProperty("property", "inspectorId")
                    addProperty("operator", "equal")
                    addProperty("value", user?.inspectorId)
                })
            }.convertToJsonString(), it, "-inspectionDate", "farm.regNo,photos", null)
        }
    }

    override fun initView() {

        binding.toolbar.apply {
            setTitle("Past Inspections")
            setLeftIcon(R.string.la_caret_left)
            setLeftIconClick { popBackStack() }
        }

        binding.rvInspection.adapter = adapter
    }


    override fun initListener() {

        TypingState(binding.edSearch, object : TypingState.TypingListener {
            override fun onTyping() {

            }

            override fun onTypingStop() {
                inspections?.let {

                    val searchText = binding.edSearch.text?.toString()


                    if (!searchText.isNullOrBlank()) {

                        val filteredInspections = it.filter { itInspection ->

                            itInspection.farm.regNo?.contains(searchText, ignoreCase = true) == true
                        }

                        adapter.addInspections(filteredInspections)
                        setRecyclerVisibility(filteredInspections)


                    } else {
                        adapter.addInspections(getLatestInspections(it))
                        setRecyclerVisibility(it)
                    }

                }
            }
        })

    }

    override fun addObserver() {
        viewModel.completedInspectionsLiveData.observe(viewLifecycleOwner) {
            if (it != null) {

                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }
                    is Resource.Success -> {
                        hideLoading()


                        inspections = it.data?.data

                        setRecyclerVisibility(inspections)

                        inspections?.let { latestInspection ->
                            adapter.addInspections(
                                getLatestInspections(latestInspection)
                            )
                        }


                    }
                    is Resource.Error -> {
                        hideLoading()
                        showErrorMessage(it.message)

                    }
                    is Resource.Empty -> {}

                }
            }

        }
        activityViewModel?.exportLiveData?.observe(viewLifecycleOwner) {
            if (it != null) {
                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }
                    is Resource.Success -> {
                        hideLoading()
                        if (it.data?.split("|")?.get(0).equals("1", ignoreCase = true))
                            showSuccessMessage(it.data?.split("|")?.get(1))
                        else
                            showErrorMessage(it.data?.split("|")?.get(1))
                    }
                    is Resource.Error -> {
                        hideLoading()
                    }
                    is Resource.Empty -> {}
                }
            }
        }


    }

    private fun setRecyclerVisibility(inspections: List<PastInspection>?) {
        binding.rvInspection.isVisible = !inspections.isNullOrEmpty()
        binding.tvNoData.isVisible = !binding.rvInspection.isVisible
    }

    private fun getLatestInspections(inspections: List<PastInspection>) = inspections.take(10)
    override fun onEditClick(regNo: String) {
        activityViewModel?.exportSubmittedData(regNo)
    }
}
