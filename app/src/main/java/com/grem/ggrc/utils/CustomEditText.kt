package com.grem.ggrc.utils

import android.content.Context
import android.text.InputFilter
import android.util.AttributeSet

class CustomEditText : androidx.appcompat.widget.AppCompatEditText {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    override fun setFilters(filters: Array<out InputFilter>?) {
        super.setFilters(arrayOf<InputFilter>(DecimalDigitsInputFilter(100, 2)))
    }
}