package com.grem.ggrc.ui.inspection.trial_run

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.grem.ggrc.databinding.*
import com.grem.ggrc.model.inspection.Trial
import com.grem.ggrc.utils.Constants.INSPECTION_TRIAL_GROMMET_COUNT
import com.grem.ggrc.utils.Constants.INSPECTION_TRIAL_GROMMET_SPACING
import com.grem.ggrc.utils.Constants.INSPECTION_TRIAL_HEAD_PRESSURE
import com.grem.ggrc.utils.Constants.INSPECTION_TRIAL_LEAKAGE_READING
import com.grem.ggrc.utils.Constants.INSPECTION_TRIAL_MINI_SPRINKLER
import com.grem.ggrc.utils.Constants.INSPECTION_TRIAL_PRESSURE_LATERAL
import com.grem.ggrc.utils.Constants.INSPECTION_TYPE_MINI_SPRINKLER

/** Keeping this, in-case client wants it. */
class TrialRunRecyclerAdapter(private val applicationType: String, private val trial : Trial) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        when (viewType) {
            INSPECTION_TRIAL_HEAD_PRESSURE -> {
                HeadUnitPressureViewHolder(
                    LayoutHeadUnitPressureBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    ), TextChangeListener()
                )
            }
            INSPECTION_TRIAL_PRESSURE_LATERAL -> {
                PressureLateralViewHolder(
                    LayoutPressureLateralBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    ), TextChangeListener()
                )
            }
            INSPECTION_TRIAL_MINI_SPRINKLER -> {
                MiniSprinklerRadiusViewHolder(
                    LayoutMiniSprinklerRadiusBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    ), TextChangeListener()
                )
            }
            INSPECTION_TRIAL_LEAKAGE_READING -> {
                LeakageReadingViewHolder(
                    LayoutLeakageReadingBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    ), TextChangeListener()
                )
            }
            INSPECTION_TRIAL_GROMMET_COUNT -> {
                GrommetCountViewHolder(
                    LayoutGrommetCountBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    ), TextChangeListener()
                )
            }
            else -> {
                GrommetSpacingViewHolder(
                    LayoutGrommetSpacingBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    ), TextChangeListener()
                )
            }
        }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        when (holder) {
            is HeadUnitPressureViewHolder -> {
                (holder.listener as TextChangeListener).setHolder(
                    trial,
                    holder
                )
            }
            is PressureLateralViewHolder -> {



                (holder.listener as TextChangeListener).setHolder(trial, holder)



            }
            is MiniSprinklerRadiusViewHolder -> {
                (holder.listener as TextChangeListener).setHolder(
                    trial,
                    holder
                )
            }
            is LeakageReadingViewHolder -> {
                (holder.listener as TextChangeListener).setHolder(
                    trial,
                    holder
                )
            }
            is GrommetSpacingViewHolder -> {
                (holder.listener as TextChangeListener).setHolder(
                    trial,
                    holder
                )
            }
            is GrommetCountViewHolder -> {
                (holder.listener as TextChangeListener).setHolder(
                    trial,
                    holder
                )
            }

        }
    }

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        when (holder) {
            is HeadUnitPressureViewHolder -> {
                holder.enableTextWatcher()
            }
            is PressureLateralViewHolder -> {
                holder.enableTextWatcher()
            }
            is MiniSprinklerRadiusViewHolder -> {
                holder.enableTextWatcher()
            }
            is LeakageReadingViewHolder -> {
                holder.enableTextWatcher()
            }
            is GrommetSpacingViewHolder -> {
                holder.enableTextWatcher()
            }
            is GrommetCountViewHolder -> {
                holder.enableTextWatcher()
            }

        }
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        when (holder) {
            is HeadUnitPressureViewHolder -> {
                holder.removeTextWatcher()
            }
            is PressureLateralViewHolder -> {
                holder.removeTextWatcher()
            }
            is MiniSprinklerRadiusViewHolder -> {
                holder.removeTextWatcher()
            }
            is LeakageReadingViewHolder -> {
                holder.removeTextWatcher()
            }
            is GrommetSpacingViewHolder -> {
                holder.removeTextWatcher()
            }
            is GrommetCountViewHolder -> {
                holder.removeTextWatcher()
            }

        }
    }

    override fun getItemCount(): Int = 5

    override fun getItemViewType(position: Int): Int = when(position){
        0 -> {
            INSPECTION_TRIAL_HEAD_PRESSURE
        }
        1 -> {
            INSPECTION_TRIAL_PRESSURE_LATERAL
        }
        2 -> {
            if (applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)){
                INSPECTION_TRIAL_MINI_SPRINKLER
            }else {
                INSPECTION_TRIAL_LEAKAGE_READING
            }
        }
        3 -> {
            if (applicationType.equals(INSPECTION_TYPE_MINI_SPRINKLER, true)){
                INSPECTION_TRIAL_LEAKAGE_READING
            }else {
                INSPECTION_TRIAL_GROMMET_SPACING
            }

        }
        else ->{
            INSPECTION_TRIAL_GROMMET_COUNT
        }
    }


    private inner class HeadUnitPressureViewHolder(
        val binding: LayoutHeadUnitPressureBinding,
        val listener: TextWatcher
    ) :
        RecyclerView.ViewHolder(binding.root) {
        fun enableTextWatcher() {
            binding.edPressureReading.addTextChangedListener(listener)
        }

        fun removeTextWatcher() {
            binding.edPressureReading.removeTextChangedListener(listener)
        }
    }

    private inner class PressureLateralViewHolder(
        val binding: LayoutPressureLateralBinding,
        val listener: TextWatcher
    ) :
        RecyclerView.ViewHolder(binding.root) {
        fun enableTextWatcher() {
            //TODO impl logic
        }

        fun removeTextWatcher() {
            //TODO impl logic
        }
    }

    private inner class MiniSprinklerRadiusViewHolder(
        val binding: LayoutMiniSprinklerRadiusBinding,
        val listener: TextWatcher
    ) :
        RecyclerView.ViewHolder(binding.root) {
        fun enableTextWatcher() {
            binding.edRadius.addTextChangedListener(listener)
        }

        fun removeTextWatcher() {
            binding.edRadius.removeTextChangedListener(listener)
        }
    }

    private inner class LeakageReadingViewHolder(
        val binding: LayoutLeakageReadingBinding,
        val listener: TextWatcher
    ) :
        RecyclerView.ViewHolder(binding.root) {
        fun enableTextWatcher() {
            binding.edHead.addTextChangedListener(listener)
            binding.edMain.addTextChangedListener(listener)
            binding.edSubMain.addTextChangedListener(listener)
            binding.edLateral.addTextChangedListener(listener)
        }

        fun removeTextWatcher() {
            binding.edHead.removeTextChangedListener(listener)
            binding.edMain.removeTextChangedListener(listener)
            binding.edSubMain.removeTextChangedListener(listener)
            binding.edLateral.removeTextChangedListener(listener)
        }
    }

    private inner class GrommetSpacingViewHolder(
        val binding: LayoutGrommetSpacingBinding,
        val listener: TextWatcher
    ) :
        RecyclerView.ViewHolder(binding.root) {
        fun enableTextWatcher() {
            binding.edSpacing.addTextChangedListener(listener)
            binding.edDistance.addTextChangedListener(listener)
        }

        fun removeTextWatcher() {
            binding.edSpacing.removeTextChangedListener(listener)
            binding.edDistance.removeTextChangedListener(listener)
        }


    }

    private inner class GrommetCountViewHolder(
        val binding: LayoutGrommetCountBinding,
        val listener: TextWatcher
    ) :
        RecyclerView.ViewHolder(binding.root) {
        fun enableTextWatcher() {
            binding.edCount.addTextChangedListener(listener)
        }

        fun removeTextWatcher() {
            binding.edCount.removeTextChangedListener(listener)
        }
    }


    private inner class TextChangeListener : TextWatcher {

        //private var editTexts = arrayListOf<EditText>()
        private var holder: RecyclerView.ViewHolder? = null
        private var trial: Trial? = null

        fun setHolder(trial: Trial, holder: RecyclerView.ViewHolder) {
            this.holder = holder
            this.trial = trial
        }

        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }

        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {


        }

        override fun afterTextChanged(p0: Editable?) {
            when (holder) {
                is HeadUnitPressureViewHolder -> {
                    //TODO impl complete logic
                }
                is PressureLateralViewHolder -> {
                    //TODO impl complete logic
                }
                is MiniSprinklerRadiusViewHolder -> {
                    //TODO impl complete logic
                }
                is LeakageReadingViewHolder -> {
                    //TODO impl complete logic
                }
                is GrommetSpacingViewHolder -> {
                    //TODO impl complete logic
                }
                is GrommetCountViewHolder -> {
                    //TODO impl complete logic
                }

            }
        }

    }
}