package com.cvs.findlocation.di.api

import com.cvs.findlocation.di.data.post.LocationRequestModel
import com.cvs.findlocation.di.data.post.LocationRequestSyncModel
import com.cvs.findlocation.di.data.response.LocationResponse
import com.cvs.findlocation.di.data.response.LoginResponseModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @GET("api/login")
    suspend fun login(
        @Query("userName") userName: String,
        @Query("password") password: String
    ): Response<LoginResponseModel>

    @POST("api/PostLocation")
    suspend fun postLocation(
        @Body request: LocationRequestModel
    ): Response<LocationResponse>

    @POST("api/PostLocationSync")
    suspend fun postLocationSync(
        @Body request: LocationRequestSyncModel
    ): Response<LocationResponse>
}