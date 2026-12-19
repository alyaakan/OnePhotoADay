package com.ctis487.onephoto.db

/*
 * ROOM DATABASE - "Room library" requirement.
 * Where it comes from: copied from OrderDB in the WEEK14 RoomRetrofitOrders lecture example (singleton getInstance,
 * allowMainThreadQueries, fallbackToDestructiveMigration). Tables: EntryTable (our photos) and PostTable (community).
 */

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ctis487.onephoto.model.Entry
import com.ctis487.onephoto.model.Post
import com.ctis487.onephoto.retrofit.Constants

@Database(entities = [Entry::class,
                      Post::class], version = 2)
abstract class PhotoDB : RoomDatabase() {
    abstract fun entryDAO(): EntryDAO
    abstract fun postDAO(): PostDAO

    companion object {
        var INSTANCE: PhotoDB? = null

        fun getInstance(context: Context): PhotoDB {
            if (INSTANCE == null) {
                INSTANCE = Room.databaseBuilder(
                    context.applicationContext,
                    PhotoDB::class.java,
                    Constants.DbNAME
                )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build()
            }
            return INSTANCE!!
        }
    }
}
