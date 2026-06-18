package com.grem.ggrc.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.grem.ggrc.db.dao.InspectionsDao
import com.grem.ggrc.db.entities.InspectionEntity

@Database(entities = [InspectionEntity::class], version = 1, exportSchema = true)
@TypeConverters(Convertors::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun getInspectionsDao(): InspectionsDao



}