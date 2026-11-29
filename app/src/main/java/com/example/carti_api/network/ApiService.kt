package com.example.carti_api.network

import okhttp3.Call
import retrofit2.http.GET
import com.example.carti_api.data.SongDTO


interface ApiService {

    @GET("v1/songs")
    fun  getSongs(): Call<List<SongDTO>>

