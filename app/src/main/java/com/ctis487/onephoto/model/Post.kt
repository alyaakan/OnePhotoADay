package com.ctis487.onephoto.model

/*
 * Community post. Same idea as Product in the WEEK14 RoomRetrofitOrders lecture example: one class is both a Room
 * @Entity and a Gson model (@SerializedName matches the JSON keys in jsonkeeper/onephoto.json).
 */

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ctis487.onephoto.retrofit.Constants
import com.google.gson.annotations.SerializedName

// Read-only community / inspiration post (replaces the friends feature)
@Entity(tableName = Constants.POST)
data class Post(
    //order ornegı gıbı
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
