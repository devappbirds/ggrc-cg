package com.grem.ggrc.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map


class SessionManager(private val context: Context) {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = Constants.PREFERENCES)


    private val userPreferences = stringPreferencesKey(Constants.INSPECTOR_DATA)
    private val durationPreferences = stringPreferencesKey(Constants.DURATION_SETTING)
    private val cameraPreferences = booleanPreferencesKey(Constants.CAMERA_SETTING)
    private val cleanUpLogPreferences = stringPreferencesKey(Constants.CLEAN_UP_LOG)

    suspend fun setCleanUpLog(utcString: String){
        context.dataStore.edit {
            it[cleanUpLogPreferences] = utcString
        }
    }

    suspend fun getCleanUpLog() = context.dataStore.data.map {
        it[cleanUpLogPreferences]
    }


    suspend fun setDuration(durationJson: String) {
        context.dataStore.edit {
            it[durationPreferences] = durationJson
        }
    }


    fun getDuration() = context.dataStore.data.map {
        it[durationPreferences]
    }

    suspend fun setCamera(isDefault: Boolean) {
        context.dataStore.edit {
            it[cameraPreferences] = isDefault
        }
    }


    fun getCamera() = context.dataStore.data.map {
        it[cameraPreferences]
    }

    suspend fun saveUserData(userData: String) {

        context.dataStore.edit {
            it[userPreferences] = userData
        }

    }

    suspend fun deleteUserData() = context.dataStore.edit {
        it.remove(userPreferences)
    }


    fun getUserData() = context.dataStore.data.map {
        it[userPreferences]
    }


}