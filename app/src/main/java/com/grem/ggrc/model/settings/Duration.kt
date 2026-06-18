package com.grem.ggrc.model.settings

import java.util.concurrent.TimeUnit

data class Duration(val name : String, val value : Int, val timeUnit: TimeUnit){
    override fun toString(): String {
        return value.toString()
    }
}