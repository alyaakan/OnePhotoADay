package com.ctis487.onephoto.retrofit

import android.content.Context
import com.ctis487.onephoto.db.PhotoDB
import com.ctis487.onephoto.model.Parent
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// Downloads the JSON with Retrofit and saves everything into Room.
// Used by MainActivity (first launch), BadgesActivity and CommunityActivity.
object DataDownloader {

    fun download(context: Context, onFinished: (Boolean) -> Unit) {
        val service = ApiClient.getClient().create(PhotoService::class.java)
        val request = service.getParent()
        request.enqueue(object : Callback<Parent> {
            override fun onFailure(call: Call<Parent>, t: Throwable) {
                onFinished(false)
            }

            override fun onResponse(call: Call<Parent>, response: Response<Parent>) {
                val data = response.body()
                if (!response.isSuccessful || data == null) {
                    onFinished(false)
                    return
                }
                val db = PhotoDB.getInstance(context)
                db.badgeDAO().insertAll(data.badges)
                db.promptDAO().insertAll(data.prompts)
                db.postDAO().insertAll(data.community)
                onFinished(true)
            }
        })
    }
}
