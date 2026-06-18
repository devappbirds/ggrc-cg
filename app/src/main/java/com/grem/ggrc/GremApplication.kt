package com.grem.ggrc

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration

import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import java.util.*
import javax.inject.Inject

@HiltAndroidApp
class GremApplication : Application(), Configuration.Provider {
    private var mActivityTransitionTimer: Timer? = null
    private var mActivityTransitionTimerTask: TimerTask? = null
    var wasInBackground = false
    private val MAX_ACTIVITY_TRANSITION_TIME_MS: Long = 2000
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(applicationContext)


    }

    override fun getWorkManagerConfiguration(): Configuration =
        Configuration.Builder().setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(android.util.Log.DEBUG).build()

    fun startActivityTransitionTimer() {
        this.mActivityTransitionTimer = Timer()
        this.mActivityTransitionTimerTask = object : TimerTask() {
            override fun run() {
                wasInBackground = true
            }
        }
        mActivityTransitionTimer!!.schedule(
            mActivityTransitionTimerTask,
            MAX_ACTIVITY_TRANSITION_TIME_MS
        )
    }

    fun stopActivityTransitionTimer() {
        if (mActivityTransitionTimerTask != null) {
            mActivityTransitionTimerTask!!.cancel()
        }
        if (mActivityTransitionTimer != null) {
            mActivityTransitionTimer!!.cancel()
        }
        wasInBackground = false
    }


}