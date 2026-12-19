package com.ctis487.onephoto.retrofit

/*
 * Retrofit service interface - "Retrofit JSON" requirement. Same as OrderService in the WEEK14 RoomRetrofitOrders lecture example.
 * The JSON is hosted on jsonkeeper.com (one of the hosts listed in the project requirements).
 */

import com.ctis487.onephoto.model.Parent
import retrofit2.Call
import retrofit2.http.GET

interface PhotoService {
    // jsonkeeper returns the whole file (community posts)
    @GET(Constants.JSON_PATH)
    fun getParent(): Call<Parent>
}
