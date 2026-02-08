package com.karas.nogo.data.api

import com.karas.nogo.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface NoGoApiService {

    @GET("users/nearby")
    suspend fun getNearbyUsers(
        @Query("lat") latitude: Double,
        @Query("lng") longitude: Double,
        @Query("radius") radiusKm: Int = 50,
        @Query("limit") limit: Int = 20
    ): Response<List<UserProfile>>

    @POST("users/swipe")
    suspend fun swipeUser(
        @Body swipeAction: SwipeAction
    ): Response<SwipeResult>

    @GET("matches")
    suspend fun getMatches(
        @Query("userId") userId: String
    ): Response<List<Match>>

    @POST("matches/{matchId}/messages")
    suspend fun sendMessage(
        @Path("matchId") matchId: String,
        @Body message: CreateMessageRequest
    ): Response<Message>

    @GET("matches/{matchId}/messages")
    suspend fun getMessages(
        @Path("matchId") matchId: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): Response<List<Message>>

    @PUT("users/profile")
    suspend fun updateProfile(
        @Body user: User
    ): Response<User>

    @GET("users/{userId}")
    suspend fun getUser(
        @Path("userId") userId: String
    ): Response<User>
}

