package com.ctis487.onephoto.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ctis487.onephoto.retrofit.Constants
import com.google.gson.annotations.SerializedName

// Read-only community / inspiration post (replaces the friends feature)
@Entity(tableName = Constants.POST)
data class Post(
    @PrimaryKey
    @SerializedName("id")
    val id: Int,

    @SerializedName("author")
    val author: String,

    @SerializedName("caption")
    val caption: String,

    @SerializedName("mood")
    val mood: String,

    @SerializedName("imageUrl")
    val imageUrl: String
)
