package com.smarttank.monitor.data.network.api

import com.smarttank.monitor.data.network.model.Esp32ActionResponse
import com.smarttank.monitor.data.network.model.Esp32ModeRequest
import com.smarttank.monitor.data.network.model.Esp32PumpRequest
import com.smarttank.monitor.data.network.model.Esp32SettingsRequest
import com.smarttank.monitor.data.network.model.Esp32SettingsResponse
import com.smarttank.monitor.data.network.model.Esp32StatusResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface Esp32ApiService {

    @GET("api/status")
    suspend fun getStatus(): Response<Esp32StatusResponse>

    @GET("api/settings")
    suspend fun getSettings(): Response<Esp32SettingsResponse>

    @POST("api/settings")
    suspend fun updateSettings(@Body request: Esp32SettingsRequest): Response<Esp32ActionResponse>

    @POST("api/pump")
    suspend fun controlPump(@Body request: Esp32PumpRequest): Response<Esp32ActionResponse>

    @POST("api/mode")
    suspend fun setMode(@Body request: Esp32ModeRequest): Response<Esp32ActionResponse>

    @POST("api/calibrate")
    suspend fun calibrateEmptyTank(): Response<Esp32ActionResponse>
}
