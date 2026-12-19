package com.ctis487.onephoto.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ctis487.onephoto.retrofit.Constants
import com.google.gson.annotations.SerializedName

@Entity(tableName = Constants.BADGE)
data class Badge(
    @PrimaryKey
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String,

    // badge is earned when the best streak reaches this number of days
    @SerializedName("targetStreak")
    val targetStreak: Int,

    @SerializedName("icon")
    val icon: String
)
