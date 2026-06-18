package com.grem.ggrc.db.dao

import android.database.sqlite.SQLiteException
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.grem.ggrc.db.entities.InspectionEntity

@Dao
interface InspectionsDao {

    @Query("SELECT * FROM inspections WHERE regNo = :regNo AND isSubmitted = :isSubmitted")
    suspend fun getInspection(
        regNo: String,
        isSubmitted: Boolean,
    ): InspectionEntity?

   /* @Query("UPDATE inspections SET isSubmitted=:isSubmitted WHERE regNo =:regNo")
    suspend fun updateInspectionStatus(
        regNo: String,
        isSubmitted: Boolean,
    ): Int*/

    @Query("SELECT * FROM inspections WHERE isSubmitted = :isSubmitted")
    suspend fun getInspections(
        isSubmitted: Boolean,
    ): List<InspectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    @Throws(SQLiteException::class)
    suspend fun insertInspection(inspection: InspectionEntity): Long


}