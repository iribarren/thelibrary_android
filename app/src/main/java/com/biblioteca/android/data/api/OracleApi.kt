package com.biblioteca.android.data.api

import com.biblioteca.android.data.api.dto.OracleTablesDto
import com.biblioteca.android.data.api.dto.RandomSettingDto
import retrofit2.http.GET

interface OracleApi {
    @GET("api/oracle/tables")
    suspend fun tables(): OracleTablesDto

    @GET("api/oracle/random-setting")
    suspend fun randomSetting(): RandomSettingDto
}
