package com.ctis487.onephoto.db

/*
 * DAO for the EntryTable (one row per day).
 * Where it comes from: same annotations as OrderDAO in the WEEK14 RoomRetrofitOrders lecture example
 * (@Insert(onConflict = REPLACE), @Update, @Delete, @Query returning LiveData or a plain List).
 * getNext/getPrevious are extra queries used by the swipe gesture in DetailActivity.
 */

import androidx.lifecycle.LiveData
import androidx.room.*
import com.ctis487.onephoto.model.Entry

@Dao
interface EntryDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertEntry(entry: Entry)

    @Update
    fun updateEntry(entry: Entry): Int

    @Delete
    fun delEntry(entry: Entry): Int

    @Query("SELECT * FROM EntryTable ORDER BY date")
    fun getAll(): LiveData<List<Entry>>

    @Query("SELECT * FROM EntryTable ORDER BY date")
    fun getAllList(): List<Entry>//AI for worker

    @Query("SELECT date FROM EntryTable ORDER BY date")
    fun getAllDates(): List<String> // AI takvimi doldurmak için

    @Query("SELECT * FROM EntryTable WHERE date = :date")
    fun getEntry(date: String): Entry?// AI takvimi doldurmak için

    // used by the swipe gesture in DetailActivity
    @Query("SELECT * FROM EntryTable WHERE date > :date ORDER BY date ASC LIMIT 1")
    fun getNext(date: String): Entry?//AI for swiping photo

    @Query("SELECT * FROM EntryTable WHERE date < :date ORDER BY date DESC LIMIT 1")
    fun getPrevious(date: String): Entry?//AI for swiping photo

    @Query("SELECT COUNT(*) FROM EntryTable")
    fun getCount(): LiveData<Int>
}
