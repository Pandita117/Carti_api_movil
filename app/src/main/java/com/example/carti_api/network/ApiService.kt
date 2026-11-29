package com.example.carti_api.network

import retrofit2.Call
import retrofit2.http.GET
import com.example.carti_api.data.*
import retrofit2.http.*



interface ApiService {

    @GET("v1/songs")
    fun getSongs(): Call<List<SongDTO>>

    @GET("v1/songs/{id}")
    fun getSong(@Path("id") id: Long): Call<SongDTO>

    @POST("v1/songs")
    fun createSong(@Body body: SongRequest): Call<SongDTO>

    @PUT("v1/songs/{id}")
    fun updateSong(@Path("id") id: Long, @Body body: SongRequest): Call<SongDTO>

    @DELETE("v1/songs{id}")
    fun deleteSong(@Path("id") id: Long, @Body body: SongRequest): Call<Map<String, String>>

    @GET("v1/albums")
    fun getAlbums(): Call<List<AlbumDTO>>

    @POST("v1/albums")
    fun createAlbum(@Body body: AlbumRequest): Call<AlbumDTO>

    @PUT("v1/albums/{id}")
    fun updateAlbum(@Path("id") id: Long, @Body body: AlbumRequest): Call<AlbumDTO>

    @DELETE("v1/albums/{id}")
    fun deleteAlbum(@Path("id") id: Long): Call<Map<String, String>>
}