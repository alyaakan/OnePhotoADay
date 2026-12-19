package com.ctis487.onephoto.retrofit

/*
 * Retrofit client. Copied from ApiClient in the WEEK14 RoomRetrofitOrders lecture example (singleton + GsonConverterFactory).
 */

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    //orders appclient orengındeki gibi
    var retrofit: Retrofit? = null

    fun getClient(): Retrofit {
        if (retrofit == null) {
            retrofit = Retrofit.Builder()
                .baseUrl(Constants.baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!
    }
}
