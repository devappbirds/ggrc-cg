package com.grem.ggrc.worker

import android.content.Context
import android.icu.util.Calendar
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.grem.ggrc.db.AppDatabase
import com.grem.ggrc.utils.SessionManager
import com.grem.ggrc.utils.Tools.cleanUpResources
import com.grem.ggrc.utils.Tools.localToGMT
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat

@HiltWorker
class CleanUpWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val appDatabase: AppDatabase,
    private val sessionManager: SessionManager
) : CoroutineWorker(context, workerParameters) {
    override suspend fun doWork(): Result {

        context.cleanUpResources(appDatabase.getInspectionsDao(),sessionManager,false)

        sessionManager.setCleanUpLog(DateTimeFormat.forPattern("dd/MM/yyyy hh:mm a")
            .print(DateTime(Calendar.getInstance().time)).localToGMT())

        return Result.success()
    }
}