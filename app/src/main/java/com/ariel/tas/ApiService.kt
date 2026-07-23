package com.ariel.tas
import retrofit2.Call
import retrofit2.http.GET
interface ApiService {
    @GET("v1/a8d23a9c-b132-487c-b492-a09454ae3574")
    fun getGovernmentSpots(): Call<GovernmentApiResponse>

}