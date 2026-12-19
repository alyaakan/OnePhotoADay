package com.ctis487.onephoto.model

/*
 * Top level of our JSON file. Same idea as Parent in the WEEK14 RoomRetrofitOrders lecture example.
 */

import com.google.gson.annotations.SerializedName

class Parent(
    //order ornegı gıbı
    @SerializedName("community")
    val community: List<Post>
)
