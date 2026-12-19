package com.ctis487.onephoto.db

/*
 * DAO for the community posts. Same pattern as ProductDAO in the WEEK14 RoomRetrofitOrders lecture example.
 */

import androidx.lifecycle.LiveData
import androidx.room.*
import com.ctis487.onephoto.model.Post

@Dao
interface PostDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(posts: List<Post>)

    @Query("SELECT * FROM PostTable ORDER BY id")
    fun getAll(): LiveData<List<Post>>

    @Query("SELECT COUNT(*) FROM PostTable")
    fun getCount(): Int
}
