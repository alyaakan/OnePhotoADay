package com.ctis487.onephoto.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ctis487.onephoto.retrofit.Constants

// One row = one day. The date ("yyyy-MM-dd") is the primary key,
// so there can only be ONE photo per day.
@Entity(tableName = Constants.ENTRY)
data class Entry(
    @PrimaryKey
    var date: String = "",
    var photoPath: String = "",
    var note: String = "",
    var mood: String = "",
    var favourite: Boolean = false
)
