package com.grem.ggrc.ui

import com.grem.ggrc.api.ApiInterface
import com.grem.ggrc.db.AppDatabase
import javax.inject.Inject

class MainRepository @Inject constructor(
    private val apiInterface: ApiInterface,
    private val appDatabase: AppDatabase) {

    fun getInspectionsDao() = appDatabase.getInspectionsDao()

}