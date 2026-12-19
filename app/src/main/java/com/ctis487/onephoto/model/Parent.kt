package com.ctis487.onephoto.model

import com.google.gson.annotations.SerializedName

class Parent(
    @SerializedName("community")
    val community: List<Post>
)
