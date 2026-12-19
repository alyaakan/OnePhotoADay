package com.ctis487.onephoto.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.ctis487.onephoto.model.Badge

@Dao
interface BadgeDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(badges: List<Badge>)

    @Query("SELECT * FROM BadgeTable ORDER BY targetStreak")
    fun getAll(): LiveData<List<Badge>>

    @Query("SELECT * FROM BadgeTable ORDER BY targetStreak")
    fun getAllList(): List<Badge>

    @Query("SELECT COUNT(*) FROM BadgeTable")
    fun getCount(): Int
}
