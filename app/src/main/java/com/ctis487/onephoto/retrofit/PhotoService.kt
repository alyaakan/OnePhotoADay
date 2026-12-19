package com.ctis487.onephoto.retrofit

import com.ctis487.onephoto.model.Parent
import retrofit2.Call
import retrofit2.http.GET

interface PhotoService {
    // jsonkeeper returns the whole file: badges + prompts + community posts
    @GET(Constants.JSON_PATH)
    fun getParent(): Call<Parent>
}
