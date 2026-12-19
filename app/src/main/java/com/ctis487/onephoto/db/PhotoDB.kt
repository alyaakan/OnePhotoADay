package com.ctis487.onephoto.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ctis487.onephoto.model.Badge
import com.ctis487.onephoto.model.Entry
import com.ctis487.onephoto.model.Post
import com.ctis487.onephoto.model.Prompt
import com.ctis487.onephoto.retrofit.Constants

@Database(entities = [Entry::class,
                      Badge::class,
                      Prompt::class,
                      Post::class], version = 1)
abstract class PhotoDB : RoomDatabase() {
    abstract fun entryDAO(): EntryDAO
    abstract fun badgeDAO(): BadgeDAO
    abstract fun promptDAO(): PromptDAO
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
