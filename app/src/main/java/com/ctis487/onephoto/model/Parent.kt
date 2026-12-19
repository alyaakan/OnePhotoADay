package com.ctis487.onephoto.model

import com.google.gson.annotations.SerializedName

class Parent(
    @SerializedName("badges")
    val badges: List<Badge>,
    @SerializedName("prompts")
    val prompts: List<Prompt>,
    @SerializedName("community")
    val community: List<Post>
)
