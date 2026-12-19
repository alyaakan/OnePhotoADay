package com.ctis487.onephoto.db

import androidx.room.*
import com.ctis487.onephoto.model.Prompt

@Dao
interface PromptDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(prompts: List<Prompt>)

    @Query("SELECT * FROM PromptTable ORDER BY id")
    fun getAllList(): List<Prompt>
}
