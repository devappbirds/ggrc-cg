package com.grem.ggrc.ui.inspection.trial_run

import android.annotation.SuppressLint
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.grem.ggrc.R
import com.grem.ggrc.core.BaseFragment
import com.grem.ggrc.databinding.FragmentInspectionTrialRunBinding
import com.grem.ggrc.model.inspection.Inspection
import com.grem.ggrc.model.inspection.InspectionForm
import com.grem.ggrc.model.inspection.Trial
import com.grem.ggrc.ui.inspection.InspectionViewModel
import com.grem.ggrc.utils.Constants
import com.grem.ggrc.utils.Constants.INSPECTION_TYPE_DRIP
import com.grem.ggrc.utils.Constants.INSPECTION_TYPE_MINI_SPRINKLER
import com.grem.ggrc.utils.Tools.roundOffDecimal
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class InspectionTrialRunFragment() :
    BaseFragment<FragmentInspectionTrialRunBinding>(FragmentInspectionTrialRunBinding::inflate) {

    private var viewModel: InspectionViewModel? = null

    private var inspection: Inspection? = null
    private var trials: Trial? = null
    private var form: InspectionForm? = null


    companion object{
        fun newInstance() = InspectionTrialRunFragment()
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel =
            parentFragment?.let { ViewModelProvider(it) }?.get(InspectionViewModel::class.java)


        viewModel?.inspectionEntityLiveData?.value?.data?.let {

            form = it.inspectionForms.first { itForm ->
                itForm.title == Constants.INSPECTION_SCREEN_TRIAL_RUN
            }

            inspection = it.inspection
            trials = inspection?.details?.trials?.firstOrNull()
        }


    }

    override fun initView() {
        setTrials()
        setTimelineStatus()
    }


    override fun initListener() {

        binding.layoutBackNext.llNext.setOnClickListener {
            if (inspection?.farm?.skipTrialRun == false) {
                if (form?.isCompleted == false) {
                    showErrorMessage("Please complete the trial run.")
                    return@setOnClickListener
                }
            }
            viewModel?.onNextPress()
        }

        binding.layoutBackNext.llBack.setOnClickListener {
            viewModel?.onBackPress()
        }

        binding.layoutHead.edPressureReading.addTextChangedListener(textWatcher)


        binding.layoutLeakage.edHead.addTextChangedListener(textWatcher)
        binding.layoutLeakage.edMain.addTextChangedListener(textWatcher)
        binding.layoutLeakage.edSubMain.addTextChangedListener(textWatcher)
        binding.layoutLeakage.edLateral.addTextChangedListener(textWatcher)

        binding.layoutGrommetSpacing.edSpacing.addTextChangedListener(textWatcher)


        if (inspection?.farm?.applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)) {

            binding.layoutPressure.edGrommetTakeOff1.addTextChangedListener(textWatcher)
            binding.layoutPressure.edGrommetTakeOff2.addTextChangedListener(textWatcher)
            binding.layoutPressure.edGrommetTakeOff3.addTextChangedListener(textWatcher)
            binding.layoutPressure.edGrommetTakeOff4.addTextChangedListener(textWatcher)
            binding.layoutPressure.edGrommetTakeOff5.addTextChangedListener(textWatcher)

            binding.layoutPressure.edAtEnd1.addTextChangedListener(textWatcher)
            binding.layoutPressure.edAtEnd2.addTextChangedListener(textWatcher)
            binding.layoutPressure.edAtEnd3.addTextChangedListener(textWatcher)
            binding.layoutPressure.edAtEnd4.addTextChangedListener(textWatcher)
            binding.layoutPressure.edAtEnd5.addTextChangedListener(textWatcher)

            binding.layoutMiniSprinkler.edRadius.addTextChangedListener(textWatcher)

            binding.layoutGrommetSpacing.edDistance.addTextChangedListener(textWatcher)

        } else if (inspection?.farm?.applicationType.equals(INSPECTION_TYPE_DRIP, true)) {

            binding.layoutPressure.edInletPressure.addTextChangedListener(textWatcher)

            binding.layoutGrommetSpacing.edLateral.addTextChangedListener(textWatcher)

            binding.layoutGrommetCount.edCount.addTextChangedListener(textWatcher)

        }

        binding.layoutLeakage.cbAll0.setOnClickListener {
            val value = if (binding.layoutLeakage.cbAll0.isChecked) {
                "0.0"
            } else {
                ""
            }

            binding.layoutLeakage.edHead.setText(value)
            binding.layoutLeakage.edMain.setText(value)
            binding.layoutLeakage.edSubMain.setText(value)
            binding.layoutLeakage.edLateral.setText(value)
        }
    }

    override fun addObserver() {

    }

    @SuppressLint("SetTextI18n")
    private fun setTrials() {
        binding.layoutHead.tvTitle.text = "1). ${binding.layoutHead.tvTitle.text}"
        binding.layoutPressure.tvTitle.text = "2). ${binding.layoutPressure.tvTitle.text}"

        if (inspection?.farm?.applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)) {
            binding.layoutMiniSprinkler.tvTitle.text =
                "3). ${binding.layoutMiniSprinkler.tvTitle.text}"
        } else {
            binding.layoutLeakage.tvTitle.text = "3). ${binding.layoutLeakage.tvTitle.text}"
        }

        if (inspection?.farm?.applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)) {
            binding.layoutLeakage.tvTitle.text = "4). ${binding.layoutLeakage.tvTitle.text}"
        } else {
            binding.layoutGrommetSpacing.tvTitle.text =
                "4). ${binding.layoutGrommetSpacing.tvTitle.text}"
        }

        if (inspection?.farm?.applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)) {
            binding.layoutGrommetSpacing.tvTitle.text =
                "5). ${binding.layoutGrommetSpacing.tvTitle.text}"
        } else {
            binding.layoutGrommetCount.tvTitle.text =
                "5). ${binding.layoutGrommetCount.tvTitle.text}"
        }


        binding.layoutPressure.llGrommetTakeOff.isVisible =
            inspection?.farm?.applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)
        binding.layoutPressure.llAtEnd.isVisible = binding.layoutPressure.llGrommetTakeOff.isVisible
        binding.layoutPressure.llInletPressure.isVisible =
            !binding.layoutPressure.llGrommetTakeOff.isVisible


        binding.layoutMiniSprinkler.root.isVisible =
            inspection?.farm?.applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)

        binding.layoutGrommetSpacing.llDistance.isVisible =
            inspection?.farm?.applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)
        binding.layoutGrommetSpacing.llLateral.isVisible =
            !binding.layoutGrommetSpacing.llDistance.isVisible


        binding.layoutGrommetCount.root.isVisible =
            !inspection?.farm?.applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)


        setTrialsValue()

    }


    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

        }

        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

        }

        override fun afterTextChanged(p0: Editable?) {

            setTimelineStatus()
            setFormStatus()

            if (p0 === binding.layoutHead.edPressureReading.editableText) {

                trials?.headerUnitPressureGaugeReading = getValueOrNull(p0)
            }

            if (p0 === binding.layoutLeakage.edHead.editableText) {
                trials?.leakageReadingHead = getValueOrNull(p0)

            }

            if (p0 === binding.layoutLeakage.edMain.editableText) {
                trials?.leakageReadingMain = getValueOrNull(p0)


            }

            if (p0 === binding.layoutLeakage.edSubMain.editableText) {
                trials?.leakageReadingSubMain = getValueOrNull(p0)


            }

            if (p0 === binding.layoutLeakage.edLateral.editableText) {
                trials?.leakageReadingLateral = getValueOrNull(p0)

            }


            if (p0 === binding.layoutPressure.edGrommetTakeOff1.editableText || p0 === binding.layoutPressure.edInletPressure.editableText) {
                trials?.pressureOnLateralNearGrommet1 = getValueOrNull(p0)
            }

            if (p0 === binding.layoutPressure.edGrommetTakeOff2.editableText) {
                trials?.pressureOnLateralNearGrommet2 = getValueOrNull(p0)
            }
            if (p0 === binding.layoutPressure.edGrommetTakeOff3.editableText) {
                trials?.pressureOnLateralNearGrommet3 = getValueOrNull(p0)
            }
            if (p0 === binding.layoutPressure.edGrommetTakeOff4.editableText) {
                trials?.pressureOnLateralNearGrommet4 = getValueOrNull(p0)
            }
            if (p0 === binding.layoutPressure.edGrommetTakeOff5.editableText) {
                trials?.pressureOnLateralNearGrommet5 = getValueOrNull(p0)
            }

            if (p0 === binding.layoutPressure.edAtEnd1.editableText) {
                trials?.pressureOnLateralAtTheEnd1 = getValueOrNull(p0)
            }

            if (p0 === binding.layoutPressure.edAtEnd2.editableText) {
                trials?.pressureOnLateralAtTheEnd2 = getValueOrNull(p0)
            }

            if (p0 === binding.layoutPressure.edAtEnd3.editableText) {
                trials?.pressureOnLateralAtTheEnd3 = getValueOrNull(p0)
            }

            if (p0 === binding.layoutPressure.edAtEnd4.editableText) {
                trials?.pressureOnLateralAtTheEnd4 = getValueOrNull(p0)
            }

            if (p0 === binding.layoutPressure.edAtEnd5.editableText) {
                trials?.pressureOnLateralAtTheEnd5 = getValueOrNull(p0)
            }

            if (p0 === binding.layoutMiniSprinkler.edRadius.editableText) {
                trials?.miniSprinklerRadius = getValueOrNull(p0)
            }

            if (p0 === binding.layoutGrommetSpacing.edSpacing.editableText) {
                trials?.grommetSpacing = getValueOrNull(p0)
            }

            if (p0 === binding.layoutGrommetSpacing.edLateral.editableText) {
                trials?.lateralSpacing = getValueOrNull(p0)
            }

            if (p0 === binding.layoutGrommetSpacing.edDistance.editableText) {
                trials?.grommetDistance = getValueOrNull(p0)
            }

            if (p0 === binding.layoutGrommetCount.edCount.editableText) {
                trials?.grommetCount = getValueOrNull(p0)
            }

        }

    }

    private fun setFormStatus() {
        if (inspection?.farm?.skipTrialRun == false) {

            form?.isCompleted =
                binding.fl1.isSelected && binding.fl2.isSelected && binding.fl3.isSelected && binding.fl4.isSelected && binding.fl5.isSelected
        }

    }

    private fun setTrialsValue() {
        val trials = inspection?.details?.trials?.first()

        binding.layoutHead.edPressureReading.setText(
            trials?.headerUnitPressureGaugeReading?.toString().orEmpty()
        )
        binding.layoutLeakage.edHead.setText(trials?.leakageReadingHead?.toString().orEmpty())
        binding.layoutLeakage.edMain.setText(trials?.leakageReadingMain?.toString().orEmpty())
        binding.layoutLeakage.edSubMain.setText(trials?.leakageReadingSubMain?.toString().orEmpty())
        binding.layoutLeakage.edLateral.setText(trials?.leakageReadingLateral?.toString().orEmpty())


        if (inspection?.farm?.applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)) {

            binding.layoutPressure.edAtEnd1.setText(
                trials?.pressureOnLateralAtTheEnd1?.toString().orEmpty()
            )
            binding.layoutPressure.edAtEnd2.setText(
                trials?.pressureOnLateralAtTheEnd2?.toString().orEmpty()
            )
            binding.layoutPressure.edAtEnd3.setText(
                trials?.pressureOnLateralAtTheEnd3?.toString().orEmpty()
            )
            binding.layoutPressure.edAtEnd4.setText(
                trials?.pressureOnLateralAtTheEnd4?.toString().orEmpty()
            )
            binding.layoutPressure.edAtEnd5.setText(
                trials?.pressureOnLateralAtTheEnd5?.toString().orEmpty()
            )

            binding.layoutPressure.edGrommetTakeOff1.setText(
                trials?.pressureOnLateralNearGrommet1?.toString().orEmpty()
            )
            binding.layoutPressure.edGrommetTakeOff2.setText(
                trials?.pressureOnLateralNearGrommet2?.toString().orEmpty()
            )
            binding.layoutPressure.edGrommetTakeOff3.setText(
                trials?.pressureOnLateralNearGrommet3?.toString().orEmpty()
            )
            binding.layoutPressure.edGrommetTakeOff4.setText(
                trials?.pressureOnLateralNearGrommet4?.toString().orEmpty()
            )
            binding.layoutPressure.edGrommetTakeOff5.setText(
                trials?.pressureOnLateralNearGrommet5?.toString().orEmpty()
            )

            binding.layoutMiniSprinkler.edRadius.setText(
                trials?.miniSprinklerRadius?.toString().orEmpty()
            )

            binding.layoutGrommetSpacing.edSpacing.setText(
                trials?.grommetSpacing?.toString().orEmpty()
            )

            binding.layoutGrommetSpacing.edDistance.setText(
                trials?.grommetDistance?.toString().orEmpty()
            )

        } else if (inspection?.farm?.applicationType.equals(INSPECTION_TYPE_DRIP, true)) {

            binding.layoutPressure.edInletPressure.setText(
                trials?.pressureOnLateralNearGrommet1?.toString().orEmpty()
            )

            binding.layoutGrommetSpacing.edSpacing.setText(
                trials?.grommetSpacing?.toString().orEmpty()
            )
            binding.layoutGrommetSpacing.edLateral.setText(
                trials?.lateralSpacing?.toString().orEmpty()
            )


            binding.layoutGrommetCount.edCount.setText(trials?.grommetCount?.toString().orEmpty())
        }
    }


    private fun getValueOrNull(p0: Editable?): Double? {
        return try {
            p0?.toString()?.toDouble()?.roundOffDecimal()
        } catch (ne: NumberFormatException) {
            null
        }
    }


    private fun setTimelineStatus() {


        setTimelineBackGround(
            binding.fl1,
            binding.icStatus1,
            binding.divider1,
            !binding.layoutHead.edPressureReading.text?.toString().isNullOrBlank()
        )


        if (inspection?.farm?.applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)) {
            setTimelineBackGround(
                binding.fl2,
                binding.icStatus2,
                binding.divider2,
                !binding.layoutPressure.edAtEnd1.text?.toString().isNullOrBlank()
                        && !binding.layoutPressure.edAtEnd2.text?.toString().isNullOrBlank()
                        && !binding.layoutPressure.edAtEnd3.text?.toString().isNullOrBlank()
                        && !binding.layoutPressure.edAtEnd4.text?.toString().isNullOrBlank()
                        && !binding.layoutPressure.edAtEnd5.text?.toString().isNullOrBlank()
                        && !binding.layoutPressure.edGrommetTakeOff1.text?.toString()
                    .isNullOrBlank()
                        && !binding.layoutPressure.edGrommetTakeOff2.text?.toString()
                    .isNullOrBlank()
                        && !binding.layoutPressure.edGrommetTakeOff3.text?.toString()
                    .isNullOrBlank()
                        && !binding.layoutPressure.edGrommetTakeOff4.text?.toString()
                    .isNullOrBlank()
                        && !binding.layoutPressure.edGrommetTakeOff5.text?.toString()
                    .isNullOrBlank()
            )
            setTimelineBackGround(
                binding.fl3,
                binding.icStatus3,
                binding.divider3,
                !binding.layoutMiniSprinkler.edRadius.text?.toString().isNullOrBlank()
            )

            setTimelineBackGround(
                binding.fl4,
                binding.icStatus4,
                binding.divider4,
                !binding.layoutLeakage.edHead.text?.toString().isNullOrBlank() &&
                        !binding.layoutLeakage.edMain.text?.toString().isNullOrBlank() &&
                        !binding.layoutLeakage.edSubMain.text?.toString()
                            .isNullOrBlank() && !binding.layoutLeakage.edLateral.text?.toString()
                    .isNullOrBlank()
            )

            setTimelineBackGround(
                binding.fl5,
                binding.icStatus5,
                null,
                !binding.layoutGrommetSpacing.edSpacing.text?.toString()
                    .isNullOrBlank() && !binding.layoutGrommetSpacing.edDistance.text?.toString()
                    .isNullOrBlank()
            )
        } else if (inspection?.farm?.applicationType.equals(INSPECTION_TYPE_DRIP, true)) {
            setTimelineBackGround(
                binding.fl2,
                binding.icStatus2,
                binding.divider2,
                !binding.layoutPressure.edInletPressure.text?.toString().isNullOrBlank()
            )
            setTimelineBackGround(
                binding.fl3,
                binding.icStatus3,
                binding.divider3,
                !binding.layoutLeakage.edHead.text?.toString().isNullOrBlank() &&
                        !binding.layoutLeakage.edMain.text?.toString().isNullOrBlank() &&
                        !binding.layoutLeakage.edSubMain.text?.toString()
                            .isNullOrBlank() && !binding.layoutLeakage.edLateral.text?.toString()
                    .isNullOrBlank()
            )
            setTimelineBackGround(
                binding.fl4,
                binding.icStatus4,
                binding.divider4,
                !binding.layoutGrommetSpacing.edSpacing.text?.toString()
                    .isNullOrBlank() && !binding.layoutGrommetSpacing.edLateral.text?.toString()
                    .isNullOrBlank()
            )
            setTimelineBackGround(
                binding.fl5,
                binding.icStatus5,
                null,
                !binding.layoutGrommetCount.edCount.text?.toString().isNullOrBlank()
            )
        }
    }

    private fun setTimelineBackGround(
        frameLayout: FrameLayout,
        textView: TextView,
        dividerView: View?,
        isCompleted: Boolean
    ) {

        frameLayout.isSelected = isCompleted


        val background = frameLayout.background as GradientDrawable
        background.mutate()
        if (isCompleted) {
            context?.getColor(R.color.white)?.let { textView.setTextColor(it) }
            context?.getColor(R.color.color_689F38)?.let {
                background.setColor(it)
                dividerView?.setBackgroundColor(it)
            }
        } else {
            context?.getColor(R.color.color_689F38)?.let { textView.setTextColor(it) }
            context?.getColor(R.color.white)?.let {
                background.setColor(it)
                dividerView?.setBackgroundColor(it)
            }
        }

    }


}