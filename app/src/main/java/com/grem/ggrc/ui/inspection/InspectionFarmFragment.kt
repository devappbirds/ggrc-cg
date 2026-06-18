package com.grem.ggrc.ui.inspection

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.lifecycle.ViewModelProvider
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentInspectionFarmInfoBinding
import com.grem.ggrc.db.entities.InspectionEntity
import com.grem.ggrc.utils.Constants.INSPECTION_SCREEN_FARM_INFO
import com.grem.ggrc.utils.Tools.setTextWithLabel
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class InspectionFarmFragment() :
    BaseFragment<FragmentInspectionFarmInfoBinding>(FragmentInspectionFarmInfoBinding::inflate) {

    private var viewModel: InspectionViewModel? = null
    private var inspectionEntity : InspectionEntity? = null

    companion object{
        fun newInstance() = InspectionFarmFragment()
    }

    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

        }

        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            //Assign phone number
            inspectionEntity?.inspection?.details?.farmerPhoneNumber = p0?.toString()

            //Checking if the form is filled.
            val form = inspectionEntity?.inspectionForms?.firstOrNull {
                it.title == INSPECTION_SCREEN_FARM_INFO
            }

            form?.let { it.isCompleted = p0?.toString()?.isNotBlank() == true && p0.toString().length == 10 }

        }

        override fun afterTextChanged(p0: Editable?) {

        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel =
            parentFragment?.let { ViewModelProvider(it) }?.get(InspectionViewModel::class.java)

        inspectionEntity = viewModel?.inspectionEntityLiveData?.value?.data
    }


    override fun initView() {

        binding.tvInspectionType.setTextWithLabel("Inspection Type", inspectionEntity?.inspection?.farm?.getApplicationTypeName())
        binding.tvVillage.setTextWithLabel("Village", inspectionEntity?.inspection?.farm?.village)
        binding.tvTaluka.setTextWithLabel("Taluka", inspectionEntity?.inspection?.farm?.taluka)
        binding.tvDistrict.setTextWithLabel("District", inspectionEntity?.inspection?.farm?.district)

        binding.edContact.setText(inspectionEntity?.inspection?.details?.farmerPhoneNumber ?: "")





    }


    override fun initListener() {

        binding.layoutBackNext.llNext.setOnClickListener {

            if (binding.edContact.text?.toString()?.isBlank() == true) {
                showErrorMessage("Please enter farmer's contact number.")
                return@setOnClickListener
            }

            if (binding.edContact.text?.toString()?.length != 10) {
                showErrorMessage("Please enter a valid contact number.")
                return@setOnClickListener
            }

            viewModel?.onNextPress()
        }

        binding.layoutBackNext.llBack.setOnClickListener {
            viewModel?.onBackPress()
        }

        binding.edContact.addTextChangedListener(textWatcher)
    }

    override fun addObserver() {

    }


    override fun onDestroyView() {
        binding.edContact.removeTextChangedListener(textWatcher)
        super.onDestroyView()

    }

}