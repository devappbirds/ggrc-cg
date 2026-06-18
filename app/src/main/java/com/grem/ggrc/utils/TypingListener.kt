package com.grem.ggrc.utils

import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.widget.TextView

class TypingState(textView: TextView, listener: TypingListener) {

    companion object {
        private const val delay = 500L /*0.5 second delay*/
    }

    private val handler = Handler(Looper.getMainLooper())
    private var lastEditedAt = 0L


    private val runnable = Runnable {
        if (System.currentTimeMillis() > (lastEditedAt + delay - 500)) {
            listener.onTypingStop()
        }
    }


    init {

        textView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                handler.removeCallbacks(runnable)
                listener.onTyping()
            }

            override fun afterTextChanged(p0: Editable?) {
                lastEditedAt = System.currentTimeMillis()
                handler.postDelayed(runnable, delay)
            }
        })
    }


    interface TypingListener {
        fun onTyping()
        fun onTypingStop()
    }


}