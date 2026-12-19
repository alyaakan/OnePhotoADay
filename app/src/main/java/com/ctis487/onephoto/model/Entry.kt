package com.ctis487.onephoto.model

/*
 * Room entity for one day's photo. @Entity / @PrimaryKey as in the WEEK14 RoomRetrofitOrders lecture example models.
 * The photo itself is a file in app storage; only its path is saved in the database.
 */

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ctis487.onephoto.retrofit.Constants

// One row = one day. The date ("yyyy-MM-dd") is the primary key,
// so there can only be ONE photo per day.
@Entity(tableName = Constants.ENTRY)
data class Entry(
    @PrimaryKey
    var date: String = "",//date is primary key so one photo each day
    var photoPath: String = "",//galerıden kamerdan alınan fotonun yolu
    var note: String = "",
    var mood: String = "",
    var favourite: Boolean = false
)
