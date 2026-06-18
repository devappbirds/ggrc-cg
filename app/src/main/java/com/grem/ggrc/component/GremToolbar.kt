package com.grem.ggrc.component

import android.content.Context
import android.util.AttributeSet
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import com.grem.ggrc.R
import com.grem.ggrc.databinding.GremToolbarBinding

class GremToolbar : ConstraintLayout {

    private lateinit var binding: GremToolbarBinding

    var isLeftVisible : Boolean = false
        set(value) {
            binding.icLeft.isVisible = value
            field = value
        }

    var isRightVisible : Boolean = false
        set(value) {
            binding.icRight.isVisible = value
            field = value
        }

    constructor(context: Context) : super(context) {
        inflateLayout(context)
    }


    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        inflateLayout(context)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        inflateLayout(context)
    }

    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes) {
        inflateLayout(context)
    }


    fun setRightIcon(iconRes : Int){
        isRightVisible = true
        binding.icRight.text = context?.getString(iconRes)
    }

    fun setRightIconClick( onClick : () -> Unit){
        binding.icRight.setOnClickListener {
            onClick()
        }
    }

    fun getRightIcon() = binding.icRight

    fun setLeftIcon(iconRes : Int){
        isLeftVisible = true
        binding.icLeft.text = context?.getString(iconRes)

    }

    fun setLeftIconClick( onClick : () -> Unit){
        binding.icLeft.setOnClickListener {
            onClick()
        }
    }

    fun getLeftIcon() = binding.icLeft

    fun setTitle(title: String) {
        binding.tvTitle.text = title
    }

    private fun inflateLayout(context: Context) {
        inflate(context, R.layout.grem_toolbar, this)
        binding = GremToolbarBinding.bind(getChildAt(0))
    }

}

/*
interface ToolbarListener {
    fun onBackPress()
}*/
