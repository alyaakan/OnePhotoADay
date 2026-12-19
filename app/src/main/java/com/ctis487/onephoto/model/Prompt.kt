package com.ctis487.onephoto.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ctis487.onephoto.retrofit.Constants
import com.google.gson.annotations.SerializedName

// "Photo idea of the day" shown on the add screen and on the community screen
@Entity(tableName = Constants.PROMPT)
data class Prompt(
    @PrimaryKey
    @SerializedName("id")
    val id: Int,

    @SerializedName("text")
    val text: String
)
